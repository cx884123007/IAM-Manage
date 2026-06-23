package com.iam.controller;
import com.iam.common.Result; import com.iam.common.annotation.OperationLog;
import com.iam.dto.OauthConfigDTO; import com.iam.service.OauthConfigService; import com.iam.vo.OauthConfigVO;
import jakarta.validation.Valid; import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/v1/oauth-configs") @RequiredArgsConstructor
public class OauthConfigController {
    private final OauthConfigService service;
    @GetMapping @PreAuthorize("hasAuthority('integration:auth:query')")
    public Result<List<OauthConfigVO>> list(@RequestParam(required=false) Long integrationId) { return Result.success(service.getList(integrationId)); }
    @GetMapping("/{id}") @PreAuthorize("hasAuthority('integration:auth:query')")
    public Result<OauthConfigVO> getById(@PathVariable Long id) { return Result.success(service.getById(id)); }
    @PostMapping @PreAuthorize("hasAuthority('integration:auth:add')") @OperationLog(module="系统集成", action="新增OAuth配置")
    public Result<?> create(@Valid @RequestBody OauthConfigDTO dto) { service.save(dto); return Result.success("创建成功"); }
    @PutMapping("/{id}") @PreAuthorize("hasAuthority('integration:auth:edit')") @OperationLog(module="系统集成", action="编辑OAuth配置")
    public Result<?> update(@PathVariable Long id, @Valid @RequestBody OauthConfigDTO dto) { service.update(id, dto); return Result.success("更新成功"); }
    @DeleteMapping("/{id}") @PreAuthorize("hasAuthority('integration:auth:delete')") @OperationLog(module="系统集成", action="删除OAuth配置")
    public Result<?> delete(@PathVariable Long id) { service.delete(id); return Result.success("删除成功"); }
}
