package com.iam.controller;

import com.iam.common.Result;
import com.iam.common.annotation.OperationLog;
import com.iam.dto.ScopeMappingDTO;
import com.iam.service.ScopeMappingService;
import com.iam.vo.ScopeMappingVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/scope-mappings")
@RequiredArgsConstructor
public class ScopeMappingController {

    private final ScopeMappingService service;

    @GetMapping
    @PreAuthorize("hasAuthority('integration:scope:query')")
    public Result<List<ScopeMappingVO>> list() {
        return Result.success(service.getList());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('integration:scope:query')")
    public Result<ScopeMappingVO> getById(@PathVariable Long id) {
        return Result.success(service.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('integration:scope:add')")
    @OperationLog(module = "系统集成", action = "新增Scope映射")
    public Result<?> create(@Valid @RequestBody ScopeMappingDTO dto) {
        service.save(dto);
        return Result.success("创建成功");
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('integration:scope:edit')")
    @OperationLog(module = "系统集成", action = "编辑Scope映射")
    public Result<?> update(@PathVariable Long id, @Valid @RequestBody ScopeMappingDTO dto) {
        service.update(id, dto);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('integration:scope:delete')")
    @OperationLog(module = "系统集成", action = "删除Scope映射")
    public Result<?> delete(@PathVariable Long id) {
        service.delete(id);
        return Result.success("删除成功");
    }
}
