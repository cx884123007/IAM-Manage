package com.iam.controller;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iam.common.Result; import com.iam.common.annotation.OperationLog;
import com.iam.dto.IntegrationCreateDTO; import com.iam.dto.IntegrationUpdateDTO;
import com.iam.service.IntegrationService; import com.iam.vo.IntegrationVO;
import jakarta.validation.Valid; import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/integrations") @RequiredArgsConstructor
public class IntegrationController {
    private final IntegrationService service;
    @GetMapping @PreAuthorize("hasAuthority('integration:system:query')")
    public Result<Page<IntegrationVO>> list(@RequestParam(defaultValue="1") Integer page, @RequestParam(defaultValue="10") Integer pageSize, @RequestParam(required=false) String name, @RequestParam(required=false) Integer status) {
        return Result.success(service.getPage(page, pageSize, name, status)); }
    @GetMapping("/{id}") @PreAuthorize("hasAuthority('integration:system:query')")
    public Result<IntegrationVO> getById(@PathVariable Long id) { return Result.success(service.getById(id)); }
    @PostMapping @PreAuthorize("hasAuthority('integration:system:add')") @OperationLog(module="系统集成", action="新增系统")
    public Result<?> create(@Valid @RequestBody IntegrationCreateDTO dto) { service.create(dto); return Result.success("创建成功"); }
    @PutMapping("/{id}") @PreAuthorize("hasAuthority('integration:system:edit')") @OperationLog(module="系统集成", action="编辑系统")
    public Result<?> update(@PathVariable Long id, @Valid @RequestBody IntegrationUpdateDTO dto) { service.update(id, dto); return Result.success("更新成功"); }
    @DeleteMapping("/{id}") @PreAuthorize("hasAuthority('integration:system:delete')") @OperationLog(module="系统集成", action="删除系统")
    public Result<?> delete(@PathVariable Long id) { service.delete(id); return Result.success("删除成功"); }
}
