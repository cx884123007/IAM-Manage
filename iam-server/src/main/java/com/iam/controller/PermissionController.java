package com.iam.controller;

import com.iam.common.Result;
import com.iam.dto.PermissionCreateDTO;
import com.iam.dto.PermissionUpdateDTO;
import com.iam.service.PermissionService;
import com.iam.vo.PermissionVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/permissions")
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionService permissionService;

    @GetMapping("/tree")
    @PreAuthorize("hasAuthority('system:perm:query')")
    public Result<List<PermissionVO>> tree() {
        return Result.success(permissionService.getPermissionTree());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:perm:query')")
    public Result<PermissionVO> getById(@PathVariable Long id) {
        return Result.success(permissionService.getPermissionById(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('system:perm:add')")
    public Result<?> create(@Valid @RequestBody PermissionCreateDTO dto) {
        permissionService.createPermission(dto);
        return Result.success("创建成功");
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('system:perm:edit')")
    public Result<?> update(@PathVariable Long id, @Valid @RequestBody PermissionUpdateDTO dto) {
        permissionService.updatePermission(id, dto);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:perm:delete')")
    public Result<?> delete(@PathVariable Long id) {
        permissionService.deletePermission(id);
        return Result.success("删除成功");
    }
}
