package com.iam.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iam.common.exception.BusinessException;
import com.iam.dto.*;
import com.iam.entity.*;
import com.iam.mapper.*;
import com.iam.service.UserService;
import com.iam.vo.BizAccountVO;
import com.iam.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final UserRoleMapper userRoleMapper;
    private final RoleMapper roleMapper;
    private final DeptMapper deptMapper;
    private final BizAccountMapper bizAccountMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Page<UserVO> getUserPage(UserQueryDTO query) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(query.getUsername())) {
            wrapper.like(User::getUsername, query.getUsername());
        }
        if (StringUtils.hasText(query.getNickname())) {
            wrapper.like(User::getNickname, query.getNickname());
        }
        if (StringUtils.hasText(query.getAccountNo())) {
            wrapper.like(User::getAccountNo, query.getAccountNo());
        }
        if (query.getStatus() != null) {
            wrapper.eq(User::getStatus, query.getStatus());
        }
        if (query.getDeptId() != null) {
            wrapper.eq(User::getDeptId, query.getDeptId());
        }
        wrapper.orderByDesc(User::getCreateTime);

        Page<User> page = new Page<>(query.getPage(), query.getPageSize());
        Page<User> userPage = userMapper.selectPage(page, wrapper);

        Page<UserVO> voPage = new Page<>(userPage.getCurrent(), userPage.getSize(), userPage.getTotal());
        voPage.setRecords(userPage.getRecords().stream().map(this::toVO).collect(Collectors.toList()));
        return voPage;
    }

    @Override
    public UserVO getUserById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) throw new BusinessException("用户不存在");
        return toVO(user);
    }

    @Override
    @Transactional
    public void createUser(UserCreateDTO dto) {
        // 1. 查 biz_account
        BizAccount account = bizAccountMapper.selectById(dto.getBizAccountId());
        if (account == null) throw new BusinessException("业务账号不存在");

        // 2. 检查是否已有后台权限
        if (account.getBackendLogin() != null && account.getBackendLogin() == 1) {
            throw new BusinessException("该业务账号已具备后台登录权限");
        }
        // 检查 accountNo 是否已被其他 sys_user 关联
        if (userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getAccountNo, account.getAccountNo())) > 0) {
            throw new BusinessException("该账号编号已关联后台用户");
        }

        // 3. 设 backend_login=1，更新 biz_account
        account.setBackendLogin(1);
        bizAccountMapper.updateById(account);

        // 4. 创建 sys_user
        User user = new User();
        user.setUsername(account.getAccountNo());
        user.setAccountNo(account.getAccountNo());
        user.setPassword(account.getPassword() != null ? account.getPassword() : "");
        user.setNickname(account.getName());
        user.setEmail(account.getEmail());
        user.setPhone(account.getPhone());
        user.setDeptId(account.getDeptId());
        user.setStatus(1);
        userMapper.insert(user);

        // 5. 分配角色
        if (dto.getRoleIds() != null && !dto.getRoleIds().isEmpty()) {
            for (Long roleId : dto.getRoleIds()) {
                UserRole ur = new UserRole();
                ur.setUserId(user.getId());
                ur.setRoleId(roleId);
                userRoleMapper.insert(ur);
            }
        }
    }

    @Override
    @Transactional
    public void updateUser(Long id, UserUpdateDTO dto) {
        User user = userMapper.selectById(id);
        if (user == null) throw new BusinessException("用户不存在");

        if (dto.getNickname() != null) user.setNickname(dto.getNickname());
        if (dto.getEmail() != null) user.setEmail(dto.getEmail());
        if (dto.getPhone() != null) user.setPhone(dto.getPhone());
        if (dto.getGender() != null) user.setGender(dto.getGender());
        if (dto.getDeptId() != null) user.setDeptId(dto.getDeptId());
        if (dto.getStatus() != null) user.setStatus(dto.getStatus());
        userMapper.updateById(user);

        // Update roles
        if (dto.getRoleIds() != null) {
            userRoleMapper.delete(new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, id));
            for (Long roleId : dto.getRoleIds()) {
                UserRole ur = new UserRole();
                ur.setUserId(id);
                ur.setRoleId(roleId);
                userRoleMapper.insert(ur);
            }
        }
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) throw new BusinessException("用户不存在");

        // 撤销后台登录权限（不删除 biz_account）
        if (StringUtils.hasText(user.getAccountNo())) {
            BizAccount account = bizAccountMapper.selectOne(
                    new LambdaQueryWrapper<BizAccount>().eq(BizAccount::getAccountNo, user.getAccountNo()));
            if (account != null) {
                account.setBackendLogin(0);
                bizAccountMapper.updateById(account);
            }
        }

        userRoleMapper.delete(new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, id));
        userMapper.deleteById(id);
    }

    @Override
    public void resetPassword(Long id, PasswordResetDTO dto) {
        User user = userMapper.selectById(id);
        if (user == null) throw new BusinessException("用户不存在");

        String encoded = passwordEncoder.encode(dto.getNewPassword());
        // 更新 sys_user
        user.setPassword(encoded);
        userMapper.updateById(user);
        // 同步更新 biz_account
        if (StringUtils.hasText(user.getAccountNo())) {
            BizAccount account = bizAccountMapper.selectOne(
                    new LambdaQueryWrapper<BizAccount>().eq(BizAccount::getAccountNo, user.getAccountNo()));
            if (account != null) {
                account.setPassword(encoded);
                bizAccountMapper.updateById(account);
            }
        }
    }

    @Override
    public void updateProfile(Long userId, UserUpdateDTO dto) {
        User user = userMapper.selectById(userId);
        if (user == null) throw new BusinessException("用户不存在");
        if (dto.getNickname() != null) user.setNickname(dto.getNickname());
        if (dto.getEmail() != null) user.setEmail(dto.getEmail());
        if (dto.getPhone() != null) user.setPhone(dto.getPhone());
        if (dto.getGender() != null) user.setGender(dto.getGender());
        userMapper.updateById(user);
    }

    @Override
    public void changePassword(Long userId, ChangePasswordDTO dto) {
        User user = userMapper.selectById(userId);
        if (user == null) throw new BusinessException("用户不存在");
        if (!StringUtils.hasText(user.getAccountNo())) throw new BusinessException("该用户未关联业务账号");

        // 验证旧密码（从 biz_account 取）
        BizAccount account = bizAccountMapper.selectOne(
                new LambdaQueryWrapper<BizAccount>().eq(BizAccount::getAccountNo, user.getAccountNo()));
        if (account == null) throw new BusinessException("关联的业务账号不存在");
        if (account.getPassword() == null || !passwordEncoder.matches(dto.getOldPassword(), account.getPassword())) {
            throw new BusinessException("旧密码不正确");
        }

        String encoded = passwordEncoder.encode(dto.getNewPassword());
        // 更新 biz_account
        account.setPassword(encoded);
        bizAccountMapper.updateById(account);
        // 同步 sys_user
        user.setPassword(encoded);
        userMapper.updateById(user);
    }

    @Override
    public List<BizAccountVO> getAvailableAccounts() {
        // 返回 backend_login=0 且 status=1 的 biz_account
        List<BizAccount> accounts = bizAccountMapper.selectList(
                new LambdaQueryWrapper<BizAccount>()
                        .eq(BizAccount::getStatus, 1)
                        .and(w -> w.eq(BizAccount::getBackendLogin, 0).or().isNull(BizAccount::getBackendLogin))
                        .orderByDesc(BizAccount::getCreateTime));
        return accounts.stream().map(this::bizAccountToVO).collect(Collectors.toList());
    }

    private UserVO toVO(User user) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setAccountNo(user.getAccountNo());
        vo.setNickname(user.getNickname());
        vo.setEmail(user.getEmail());
        vo.setPhone(user.getPhone());
        vo.setAvatar(user.getAvatar());
        vo.setGender(user.getGender());
        vo.setDeptId(user.getDeptId());
        vo.setStatus(user.getStatus());
        vo.setCreateTime(user.getCreateTime());

        // backendLogin from biz_account
        if (StringUtils.hasText(user.getAccountNo())) {
            BizAccount account = bizAccountMapper.selectOne(
                    new LambdaQueryWrapper<BizAccount>().eq(BizAccount::getAccountNo, user.getAccountNo()));
            vo.setBackendLogin(account != null && account.getBackendLogin() != null && account.getBackendLogin() == 1);
        }

        // Department name
        if (user.getDeptId() != null) {
            Dept dept = deptMapper.selectById(user.getDeptId());
            if (dept != null) vo.setDeptName(dept.getName());
        }

        // Roles
        List<UserRole> userRoles = userRoleMapper.selectList(
                new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, user.getId()));
        List<Long> roleIds = userRoles.stream().map(UserRole::getRoleId).toList();
        vo.setRoleIds(roleIds);
        if (!roleIds.isEmpty()) {
            List<Role> roles = roleMapper.selectBatchIds(roleIds);
            vo.setRoleNames(roles.stream().map(Role::getName).collect(Collectors.toList()));
        }
        return vo;
    }

    private BizAccountVO bizAccountToVO(BizAccount a) {
        BizAccountVO vo = new BizAccountVO();
        vo.setId(a.getId());
        vo.setName(a.getName());
        vo.setAccountNo(a.getAccountNo());
        vo.setPhone(a.getPhone());
        vo.setEmail(a.getEmail());
        vo.setDeptId(a.getDeptId());
        vo.setStatus(a.getStatus());
        vo.setBackendLogin(a.getBackendLogin());
        vo.setDescription(a.getDescription());
        vo.setCreateTime(a.getCreateTime());
        if (a.getDeptId() != null) {
            Dept dept = deptMapper.selectById(a.getDeptId());
            if (dept != null) vo.setDeptName(dept.getName());
        }
        return vo;
    }
}
