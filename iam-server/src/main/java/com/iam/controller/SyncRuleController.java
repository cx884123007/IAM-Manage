package com.iam.controller;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iam.common.Result; import com.iam.common.annotation.OperationLog;
import com.iam.dto.SyncRuleCreateDTO; import com.iam.dto.SyncRuleUpdateDTO;
import com.iam.service.SyncRuleService; import com.iam.vo.SyncRuleVO;
import jakarta.validation.Valid; import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/sync-rules") @RequiredArgsConstructor
public class SyncRuleController {
    private final SyncRuleService service;
    @GetMapping @PreAuthorize("hasAuthority('integration:sync:query')")
    public Result<Page<SyncRuleVO>> list(@RequestParam(defaultValue="1") Integer page, @RequestParam(defaultValue="10") Integer pageSize, @RequestParam(required=false) Long integrationId) {
        return Result.success(service.getPage(page, pageSize, integrationId)); }
    @GetMapping("/{id}") @PreAuthorize("hasAuthority('integration:sync:query')")
    public Result<SyncRuleVO> getById(@PathVariable Long id) { return Result.success(service.getById(id)); }
    @PostMapping @PreAuthorize("hasAuthority('integration:sync:add')") @OperationLog(module="系统集成", action="新增同步规则")
    public Result<?> create(@Valid @RequestBody SyncRuleCreateDTO dto) { service.create(dto); return Result.success("创建成功"); }
    @PutMapping("/{id}") @PreAuthorize("hasAuthority('integration:sync:edit')") @OperationLog(module="系统集成", action="编辑同步规则")
    public Result<?> update(@PathVariable Long id, @Valid @RequestBody SyncRuleUpdateDTO dto) { service.update(id, dto); return Result.success("更新成功"); }
    @DeleteMapping("/{id}") @PreAuthorize("hasAuthority('integration:sync:delete')") @OperationLog(module="系统集成", action="删除同步规则")
    public Result<?> delete(@PathVariable Long id) { service.delete(id); return Result.success("删除成功"); }
}
