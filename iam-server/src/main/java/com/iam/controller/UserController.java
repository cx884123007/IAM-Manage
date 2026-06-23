package com.iam.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iam.common.Result;
import com.iam.dto.*;
import com.iam.service.UserService;
import com.iam.vo.BizAccountVO;
import com.iam.vo.UserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    @PreAuthorize("hasAuthority('system:user:query')")
    public Result<Page<UserVO>> list(UserQueryDTO query) {
        return Result.success(userService.getUserPage(query));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:user:query')")
    public Result<UserVO> getById(@PathVariable Long id) {
        return Result.success(userService.getUserById(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('system:user:add')")
    public Result<?> create(@Valid @RequestBody UserCreateDTO dto) {
        userService.createUser(dto);
        return Result.success("创建成功");
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('system:user:edit')")
    public Result<?> update(@PathVariable Long id, @Valid @RequestBody UserUpdateDTO dto) {
        userService.updateUser(id, dto);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:user:delete')")
    public Result<?> delete(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success("删除成功");
    }

    @PutMapping("/{id}/reset-password")
    @PreAuthorize("hasAuthority('system:user:edit')")
    public Result<?> resetPassword(@PathVariable Long id, @Valid @RequestBody PasswordResetDTO dto) {
        userService.resetPassword(id, dto);
        return Result.success("密码重置成功");
    }

    @PutMapping("/profile")
    public Result<?> updateProfile(@Valid @RequestBody UserUpdateDTO dto) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Long userId = (Long) auth.getPrincipal();
        userService.updateProfile(userId, dto);
        return Result.success("更新成功");
    }

    @PutMapping("/profile/password")
    public Result<?> changePassword(@Valid @RequestBody ChangePasswordDTO dto) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Long userId = (Long) auth.getPrincipal();
        userService.changePassword(userId, dto);
        return Result.success("密码修改成功");
    }

    @GetMapping("/available-accounts")
    @PreAuthorize("hasAuthority('system:user:query')")
    public Result<List<BizAccountVO>> getAvailableAccounts() {
        return Result.success(userService.getAvailableAccounts());
    }
}
