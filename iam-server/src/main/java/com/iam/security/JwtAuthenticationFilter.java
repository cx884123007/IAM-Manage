package com.iam.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.iam.entity.Permission;
import com.iam.entity.RolePermission;
import com.iam.entity.UserRole;
import com.iam.mapper.PermissionMapper;
import com.iam.mapper.RolePermissionMapper;
import com.iam.mapper.UserRoleMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;
    private final UserRoleMapper userRoleMapper;
    private final RolePermissionMapper rolePermissionMapper;
    private final PermissionMapper permissionMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                     HttpServletResponse response,
                                     FilterChain filterChain) throws ServletException, IOException {
        String token = resolveToken(request);

        if (StringUtils.hasText(token) && jwtTokenProvider.validateToken(token)) {
            Long userId = jwtTokenProvider.getUserId(token);

            // SSO/OAuth token，无 userId，不放行（仅能访问 permitAll 端点如 /auth/userinfo）
            if (userId != null) {
                String username = jwtTokenProvider.getUsername(token);

                // 加载用户权限作为 Spring Security GrantedAuthority
                List<SimpleGrantedAuthority> authorities = loadAuthorities(userId);

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(userId, null, authorities);
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }

        filterChain.doFilter(request, response);
    }

    /**
     * 从数据库加载用户的所有权限编码，转为 GrantedAuthority 列表
     */
    private List<SimpleGrantedAuthority> loadAuthorities(Long userId) {
        try {
            // 1. 获取用户的角色 ID 列表
            List<Long> roleIds = userRoleMapper.selectList(
                    new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, userId))
                    .stream().map(UserRole::getRoleId).toList();

            if (roleIds.isEmpty()) return Collections.emptyList();

            // 2. 获取这些角色关联的权限 ID 列表
            List<Long> permissionIds = rolePermissionMapper.selectList(
                    new LambdaQueryWrapper<RolePermission>().in(RolePermission::getRoleId, roleIds))
                    .stream().map(RolePermission::getPermissionId).toList();

            if (permissionIds.isEmpty()) return Collections.emptyList();

            // 3. 查询启用的权限，提取 permission_code
            return permissionMapper.selectBatchIds(permissionIds).stream()
                    .filter(p -> p.getStatus() == 1 && p.getPermissionCode() != null && !p.getPermissionCode().isEmpty())
                    .map(p -> new SimpleGrantedAuthority(p.getPermissionCode()))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Failed to load authorities for userId={}", userId, e);
            return Collections.emptyList();
        }
    }

    private String resolveToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
