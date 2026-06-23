package com.iam.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iam.common.Result;
import com.iam.dto.LogQueryDTO;
import com.iam.service.LogService;
import com.iam.vo.LoginLogVO;
import com.iam.vo.OperationLogVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/logs")
@RequiredArgsConstructor
public class LogController {

    private final LogService logService;

    @GetMapping("/operation")
    @PreAuthorize("hasAuthority('system:log:operation')")
    public Result<Page<OperationLogVO>> operationLogs(LogQueryDTO query) {
        return Result.success(logService.getOperationLogPage(query));
    }

    @GetMapping("/operation/{id}")
    @PreAuthorize("hasAuthority('system:log:operation')")
    public Result<OperationLogVO> operationDetail(@PathVariable Long id) {
        return Result.success(logService.getOperationLogDetail(id));
    }

    @GetMapping("/login")
    @PreAuthorize("hasAuthority('system:log:login')")
    public Result<Page<LoginLogVO>> loginLogs(LogQueryDTO query) {
        return Result.success(logService.getLoginLogPage(query));
    }
}
