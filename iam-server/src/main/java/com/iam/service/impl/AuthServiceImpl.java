package com.iam.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.iam.common.exception.BusinessException;
import com.iam.dto.LoginRequest;
import com.iam.dto.RegisterRequest;
import com.iam.entity.*;
import com.iam.mapper.*;
import com.iam.security.JwtTokenProvider;
import com.iam.service.AuthService;
import com.iam.service.ScopeMappingService;
import com.iam.vo.LoginVO;
import com.iam.vo.MenuVO;
import com.iam.vo.UserInfoVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final UserRoleMapper userRoleMapper;
    private final RoleMapper roleMapper;
    private final RolePermissionMapper rolePermissionMapper;
    private final PermissionMapper permissionMapper;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;
    private final LoginLogMapper loginLogMapper;
    private final ScopeMappingService scopeMappingService;
    private final BizAccountMapper bizAccountMapper;
    private final DeptMapper deptMapper;

    @Override
    public LoginVO login(LoginRequest request, String ip, String userAgent) {
        String accountNo = request.getAccountNo();

        // 1. 根据 accountNo 查 biz_account
        BizAccount account = bizAccountMapper.selectOne(
                new LambdaQueryWrapper<BizAccount>().eq(BizAccount::getAccountNo, accountNo));
        if (account == null) {
            recordLoginLog(null, accountNo, ip, userAgent, 0, "账号不存在");
            throw new BusinessException("账号或密码错误");
        }

        // 2. 检查状态
        if (account.getStatus() != null && account.getStatus() != 1) {
            recordLoginLog(null, accountNo, ip, userAgent, 0, "账号已禁用");
            throw new BusinessException("账号已被禁用，请联系管理员");
        }

        // 3. 验证密码
        if (account.getPassword() == null || account.getPassword().isEmpty()
                || !passwordEncoder.matches(request.getPassword(), account.getPassword())) {
            recordLoginLog(null, accountNo, ip, userAgent, 0, "密码错误");
            throw new BusinessException("账号或密码错误");
        }

        // 4. 检查后台登录权限
        if (account.getBackendLogin() == null || account.getBackendLogin() != 1) {
            recordLoginLog(null, accountNo, ip, userAgent, 0, "无后台登录权限");
            throw new BusinessException("该账号无后台登录权限");
        }

        // 5. 找关联的 sys_user
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getAccountNo, accountNo));
        if (user == null) {
            recordLoginLog(null, accountNo, ip, userAgent, 0, "未关联系统用户");
            throw new BusinessException("该账号未关联后台用户");
        }

        // 6. 生成 JWT（scope 仅 OAuth 流程使用，登录不传）
        String accessToken = jwtTokenProvider.generateAccessToken(user.getId(), user.getUsername(), null, accountNo);
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getId(), user.getUsername(), null, accountNo);

        recordLoginLog(user.getId(), accountNo, ip, userAgent, 1, "登录成功");
        log.info("用户 {} (accountNo={}) 登录成功", user.getUsername(), accountNo);

        return LoginVO.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(7200000L)
                .build();
    }

    @Override
    @Transactional
    public void register(RegisterRequest request) {
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername()));
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname() != null ? request.getNickname() : request.getUsername());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setStatus(1);
        userMapper.insert(user);

        // Assign default 'user' role
        Role defaultRole = roleMapper.selectOne(
                new LambdaQueryWrapper<Role>().eq(Role::getCode, "user"));
        if (defaultRole != null) {
            UserRole userRole = new UserRole();
            userRole.setUserId(user.getId());
            userRole.setRoleId(defaultRole.getId());
            userRoleMapper.insert(userRole);
        }
    }

    @Override
    public void logout(String token) {
        // JWT is stateless; client discards token.
        // Could implement a token blacklist with Redis if needed.
        log.info("User logged out");
    }

    @Override
    public UserInfoVO getCurrentUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        UserInfoVO info = new UserInfoVO();
        info.setId(user.getId());
        info.setUsername(user.getUsername());
        info.setAccountNo(user.getAccountNo());
        info.setNickname(user.getNickname());
        info.setEmail(user.getEmail());
        info.setPhone(user.getPhone());
        info.setAvatar(user.getAvatar());
        info.setGender(user.getGender());
        info.setDeptId(user.getDeptId());
        info.setStatus(user.getStatus());

        // Get user roles
        List<UserRole> userRoles = userRoleMapper.selectList(
                new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, userId));
        List<Long> roleIds = userRoles.stream().map(UserRole::getRoleId).toList();

        Set<String> roleCodes = new HashSet<>();
        Set<Long> permissionIds = new HashSet<>();

        if (!roleIds.isEmpty()) {
            List<Role> roles = roleMapper.selectBatchIds(roleIds);
            roleCodes = roles.stream().map(Role::getCode).collect(Collectors.toSet());

            // Get all permissions from roles
            List<RolePermission> rolePermissions = rolePermissionMapper.selectList(
                    new LambdaQueryWrapper<RolePermission>().in(RolePermission::getRoleId, roleIds));
            permissionIds = rolePermissions.stream()
                    .map(RolePermission::getPermissionId)
                    .collect(Collectors.toSet());
        }

        Set<String> permissionCodes = new HashSet<>();
        List<MenuVO> menus = new ArrayList<>();

        if (!permissionIds.isEmpty()) {
            List<Permission> permissions = permissionMapper.selectBatchIds(permissionIds);
            // Filter enabled menu permissions
            List<Permission> enabledPerms = permissions.stream()
                    .filter(p -> p.getStatus() == 1)
                    .toList();

            permissionCodes = enabledPerms.stream()
                    .filter(p -> p.getPermissionCode() != null && !p.getPermissionCode().isEmpty())
                    .map(Permission::getPermissionCode)
                    .collect(Collectors.toSet());

            // Build menu tree from menu-type permissions
            List<Permission> menuPerms = enabledPerms.stream()
                    .filter(p -> "menu".equals(p.getType()) && p.getVisible() == 1)
                    .sorted(Comparator.comparingInt(Permission::getSort))
                    .toList();

            menus = buildMenuTree(menuPerms, 0L);
        }

        info.setRoles(new ArrayList<>(roleCodes));
        info.setPermissions(permissionCodes);
        info.setMenus(menus);

        return info;
    }

    @Override
    public LoginVO refreshToken(String refreshToken) {
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new BusinessException(401, "刷新令牌无效或已过期");
        }
        Long userId = jwtTokenProvider.getUserId(refreshToken);
        String username = jwtTokenProvider.getUsername(refreshToken);
        String accountNo = jwtTokenProvider.getAccountNo(refreshToken);

        String newAccessToken = jwtTokenProvider.generateAccessToken(userId, username, null, accountNo);
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(userId, username, null, accountNo);

        return LoginVO.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .expiresIn(7200000L)
                .build();
    }

    // ========== /auth/userinfo 字段提取器 ==========

    /** biz_account 字段 → 取值函数 */
    private static final Map<String, BiFunction<BizAccount, DeptMapper, Object>> USERINFO_EXTRACTORS = new LinkedHashMap<>();
    static {
        USERINFO_EXTRACTORS.put("id",          (a, dm) -> a.getId());
        USERINFO_EXTRACTORS.put("accountNo",   (a, dm) -> a.getAccountNo());
        USERINFO_EXTRACTORS.put("name",        (a, dm) -> a.getName());
        USERINFO_EXTRACTORS.put("phone",       (a, dm) -> a.getPhone());
        USERINFO_EXTRACTORS.put("email",       (a, dm) -> a.getEmail());
        USERINFO_EXTRACTORS.put("deptId",      (a, dm) -> a.getDeptId());
        USERINFO_EXTRACTORS.put("deptName",    (a, dm) -> {
            if (a.getDeptId() != null) {
                Dept d = dm.selectById(a.getDeptId());
                return d != null ? d.getName() : null;
            }
            return null;
        });
        USERINFO_EXTRACTORS.put("status",      (a, dm) -> a.getStatus());
        USERINFO_EXTRACTORS.put("description", (a, dm) -> a.getDescription());
    }

    @Override
    public Map<String, Object> getUserinfo(String token) {
        // 1. 校验 JWT
        if (!jwtTokenProvider.validateToken(token))
            throw new BusinessException(401, "令牌无效或已过期");

        // 2. 提取 accountNo + scope
        String accountNo = jwtTokenProvider.getAccountNo(token);
        if (accountNo == null || accountNo.isBlank())
            throw new BusinessException(400, "令牌中未关联业务账号(accountNo)");
        String scope = jwtTokenProvider.getScope(token);

        // 3. 查 biz_account + 检查状态
        BizAccount account = bizAccountMapper.selectOne(
            new LambdaQueryWrapper<BizAccount>().eq(BizAccount::getAccountNo, accountNo));
        if (account == null)
            throw new BusinessException(404, "业务账号不存在: " + accountNo);
        if (account.getStatus() != null && account.getStatus() != 1)
            throw new BusinessException(403, "账号已被禁用，请联系管理员");

        // 4. 解析 scope → 允许的字段集合
        Set<String> allowedFields;
        if (scope == null || scope.isBlank()) {
            allowedFields = Set.of("accountNo");  // 默认只返回 accountNo
        } else {
            List<String> scopeCodes = Arrays.asList(scope.trim().split("\\s+"));
            allowedFields = scopeMappingService.resolveFields(scopeCodes);
            if (allowedFields.isEmpty()) allowedFields = Set.of("accountNo");
        }

        // 5. 按字段提取器取值
        Map<String, Object> result = new LinkedHashMap<>();
        for (String field : allowedFields) {
            BiFunction<BizAccount, DeptMapper, Object> extractor = USERINFO_EXTRACTORS.get(field);
            if (extractor != null) {
                Object value = extractor.apply(account, deptMapper);
                if (value != null) result.put(field, value);
            }
        }
        // 确保 accountNo 始终在返回中
        if (!result.containsKey("accountNo")) {
            result.put("accountNo", account.getAccountNo());
        }
        return result;
    }

    // ===============================================

    private List<MenuVO> buildMenuTree(List<Permission> permissions, Long parentId) {
        List<MenuVO> tree = new ArrayList<>();
        for (Permission perm : permissions) {
            if (perm.getParentId().equals(parentId)) {
                MenuVO menu = new MenuVO();
                menu.setId(perm.getId());
                menu.setParentId(perm.getParentId());
                menu.setName(perm.getName());
                menu.setPath(perm.getPath());
                menu.setComponent(perm.getComponent());
                menu.setIcon(perm.getIcon());
                menu.setSort(perm.getSort());
                menu.setChildren(buildMenuTree(permissions, perm.getId()));
                tree.add(menu);
            }
        }
        return tree;
    }

    private void recordLoginLog(Long userId, String username, String ip, String userAgent, int status, String message) {
        LoginLog log = new LoginLog();
        log.setUserId(userId);
        log.setUsername(username);
        log.setIp(ip);
        log.setBrowser(parseBrowser(userAgent));
        log.setOs(parseOS(userAgent));
        log.setStatus(status);
        log.setMessage(message);
        loginLogMapper.insert(log);
    }

    private String parseBrowser(String userAgent) {
        if (userAgent == null) return "";
        if (userAgent.contains("Chrome")) return "Chrome";
        if (userAgent.contains("Firefox")) return "Firefox";
        if (userAgent.contains("Safari")) return "Safari";
        if (userAgent.contains("Edge")) return "Edge";
        return "Unknown";
    }

    private String parseOS(String userAgent) {
        if (userAgent == null) return "";
        if (userAgent.contains("Windows")) return "Windows";
        if (userAgent.contains("Mac")) return "macOS";
        if (userAgent.contains("Linux")) return "Linux";
        return "Unknown";
    }
}
