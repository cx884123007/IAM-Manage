package com.iam.controller;

import com.iam.common.Result;
import com.iam.dto.DeptCreateDTO;
import com.iam.dto.DeptUpdateDTO;
import com.iam.service.DeptService;
import com.iam.vo.DeptVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/depts")
@RequiredArgsConstructor
public class DeptController {

    private final DeptService deptService;

    @GetMapping("/tree")
    @PreAuthorize("hasAuthority('system:dept:query')")
    public Result<List<DeptVO>> tree(
            @RequestParam(required = false) String type,
            @RequestParam(required = false, defaultValue = "admin") String view) {
        return Result.success(deptService.getDeptTree(type, view));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:dept:query')")
    public Result<DeptVO> getById(@PathVariable Long id) {
        return Result.success(deptService.getDeptById(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('system:dept:add')")
    public Result<?> create(@Valid @RequestBody DeptCreateDTO dto) {
        deptService.createDept(dto);
        return Result.success("创建成功");
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('system:dept:edit')")
    public Result<?> update(@PathVariable Long id, @Valid @RequestBody DeptUpdateDTO dto) {
        deptService.updateDept(id, dto);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:dept:delete')")
    public Result<?> delete(@PathVariable Long id) {
        deptService.deleteDept(id);
        return Result.success("删除成功");
    }
}
