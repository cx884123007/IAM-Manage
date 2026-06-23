package com.iam.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iam.common.Result;
import com.iam.common.annotation.OperationLog;
import com.iam.dto.BizAccountCreateDTO;
import com.iam.dto.BizAccountQueryDTO;
import com.iam.dto.BizAccountUpdateDTO;
import com.iam.service.BizAccountService;
import com.iam.vo.BizAccountVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
public class BizAccountController {

    private final BizAccountService bizAccountService;

    @GetMapping
    @PreAuthorize("hasAuthority('biz:account:query')")
    public Result<Page<BizAccountVO>> list(BizAccountQueryDTO query) {
        return Result.success(bizAccountService.getPage(query));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('biz:account:query')")
    public Result<BizAccountVO> getById(@PathVariable Long id) {
        return Result.success(bizAccountService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('biz:account:add')")
    @OperationLog(module = "账号管理", action = "新增账号")
    public Result<?> create(@Valid @RequestBody BizAccountCreateDTO dto) {
        bizAccountService.create(dto);
        return Result.success("创建成功");
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('biz:account:edit')")
    @OperationLog(module = "账号管理", action = "编辑账号")
    public Result<?> update(@PathVariable Long id, @Valid @RequestBody BizAccountUpdateDTO dto) {
        bizAccountService.update(id, dto);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('biz:account:delete')")
    @OperationLog(module = "账号管理", action = "删除账号")
    public Result<?> delete(@PathVariable Long id) {
        bizAccountService.delete(id);
        return Result.success("删除成功");
    }
}
