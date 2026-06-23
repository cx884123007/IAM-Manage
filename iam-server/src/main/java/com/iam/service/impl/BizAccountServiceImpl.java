package com.iam.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iam.common.exception.BusinessException;
import com.iam.dto.BizAccountCreateDTO;
import com.iam.dto.BizAccountQueryDTO;
import com.iam.dto.BizAccountUpdateDTO;
import com.iam.entity.BizAccount;
import com.iam.entity.Dept;
import com.iam.entity.User;
import com.iam.entity.UserRole;
import com.iam.mapper.BizAccountMapper;
import com.iam.mapper.DeptMapper;
import com.iam.mapper.UserMapper;
import com.iam.mapper.UserRoleMapper;
import com.iam.service.BizAccountService;
import com.iam.vo.BizAccountVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class BizAccountServiceImpl implements BizAccountService {

    private final BizAccountMapper bizAccountMapper;
    private final DeptMapper deptMapper;
    private final UserMapper userMapper;
    private final UserRoleMapper userRoleMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Page<BizAccountVO> getPage(BizAccountQueryDTO query) {
        LambdaQueryWrapper<BizAccount> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(query.getName())) {
            wrapper.like(BizAccount::getName, query.getName());
        }
        if (StringUtils.hasText(query.getAccountNo())) {
            wrapper.like(BizAccount::getAccountNo, query.getAccountNo());
        }
        if (query.getStatus() != null) {
            wrapper.eq(BizAccount::getStatus, query.getStatus());
        }
        if (query.getBackendLogin() != null) {
            wrapper.eq(BizAccount::getBackendLogin, query.getBackendLogin());
        }
        if (query.getDeptId() != null) {
            wrapper.eq(BizAccount::getDeptId, query.getDeptId());
        }
        wrapper.orderByDesc(BizAccount::getCreateTime);

        Page<BizAccount> page = new Page<>(query.getPage(), query.getPageSize());
        Page<BizAccount> result = bizAccountMapper.selectPage(page, wrapper);

        Page<BizAccountVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(this::toVO).toList());
        return voPage;
    }

    @Override
    public BizAccountVO getById(Long id) {
        BizAccount account = bizAccountMapper.selectById(id);
        if (account == null) throw new BusinessException("账号不存在");
        return toVO(account);
    }

    @Override
    @Transactional
    public void create(BizAccountCreateDTO dto) {
        if (bizAccountMapper.selectCount(
                new LambdaQueryWrapper<BizAccount>().eq(BizAccount::getAccountNo, dto.getAccountNo())) > 0) {
            throw new BusinessException("账号编号已存在");
        }

        BizAccount account = new BizAccount();
        account.setName(dto.getName());
        account.setAccountNo(dto.getAccountNo());
        account.setPassword(dto.getPassword() != null && !dto.getPassword().isBlank()
                ? passwordEncoder.encode(dto.getPassword()) : "");
        account.setPhone(dto.getPhone());
        account.setEmail(dto.getEmail());
        account.setDeptId(dto.getDeptId());
        account.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        account.setBackendLogin(0);
        account.setDescription(dto.getDescription());
        bizAccountMapper.insert(account);
    }

    @Override
    @Transactional
    public void update(Long id, BizAccountUpdateDTO dto) {
        BizAccount account = bizAccountMapper.selectById(id);
        if (account == null) throw new BusinessException("账号不存在");

        if (StringUtils.hasText(dto.getAccountNo()) && !dto.getAccountNo().equals(account.getAccountNo())) {
            if (bizAccountMapper.selectCount(
                    new LambdaQueryWrapper<BizAccount>().eq(BizAccount::getAccountNo, dto.getAccountNo())) > 0) {
                throw new BusinessException("账号编号已存在");
            }
            account.setAccountNo(dto.getAccountNo());
        }

        if (dto.getName() != null) account.setName(dto.getName());
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            String encoded = passwordEncoder.encode(dto.getPassword());
            account.setPassword(encoded);
            // 同步更新 sys_user.password
            User linkedUser = userMapper.selectOne(
                    new LambdaQueryWrapper<User>().eq(User::getAccountNo, account.getAccountNo()));
            if (linkedUser != null) {
                linkedUser.setPassword(encoded);
                userMapper.updateById(linkedUser);
            }
        }
        if (dto.getPhone() != null) account.setPhone(dto.getPhone());
        if (dto.getEmail() != null) account.setEmail(dto.getEmail());
        if (dto.getDeptId() != null) account.setDeptId(dto.getDeptId());
        if (dto.getStatus() != null) account.setStatus(dto.getStatus());
        // backendLogin 变更处理
        if (dto.getBackendLogin() != null) {
            if (dto.getBackendLogin() == 1 && (account.getBackendLogin() == null || account.getBackendLogin() == 0)) {
                // 开启后台登录：如果还没有关联 sys_user，不自动创建（应由用户管理页面授权）
                // 这里仅设标志，不自动创建 sys_user
            } else if (dto.getBackendLogin() == 0 && account.getBackendLogin() != null && account.getBackendLogin() == 1) {
                // 关闭后台登录：删除关联的 sys_user
                User linkedUser = userMapper.selectOne(
                        new LambdaQueryWrapper<User>().eq(User::getAccountNo, account.getAccountNo()));
                if (linkedUser != null) {
                    userRoleMapper.delete(new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, linkedUser.getId()));
                    userMapper.deleteById(linkedUser.getId());
                }
            }
            account.setBackendLogin(dto.getBackendLogin());
        }
        if (dto.getDescription() != null) account.setDescription(dto.getDescription());
        bizAccountMapper.updateById(account);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        BizAccount account = bizAccountMapper.selectById(id);
        if (account == null) throw new BusinessException("账号不存在");

        // 如有关联 sys_user，一并删除
        User linkedUser = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getAccountNo, account.getAccountNo()));
        if (linkedUser != null) {
            userRoleMapper.delete(new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, linkedUser.getId()));
            userMapper.deleteById(linkedUser.getId());
        }
        bizAccountMapper.deleteById(id);
    }

    private BizAccountVO toVO(BizAccount account) {
        BizAccountVO vo = new BizAccountVO();
        vo.setId(account.getId());
        vo.setName(account.getName());
        vo.setAccountNo(account.getAccountNo());
        vo.setPhone(account.getPhone());
        vo.setEmail(account.getEmail());
        vo.setDeptId(account.getDeptId());
        vo.setStatus(account.getStatus());
        vo.setBackendLogin(account.getBackendLogin());
        vo.setDescription(account.getDescription());
        vo.setCreateTime(account.getCreateTime());

        if (account.getDeptId() != null) {
            Dept dept = deptMapper.selectById(account.getDeptId());
            if (dept != null) vo.setDeptName(dept.getName());
        }
        return vo;
    }
}
