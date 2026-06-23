package com.iam.controller;
import com.iam.common.Result;
import com.iam.service.SyncRuleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
@Slf4j @RestController @RequestMapping("/api/v1/integration") @RequiredArgsConstructor
public class IntegrationPullController {
    private final SyncRuleService syncRuleService;
    @GetMapping("/pull")
    public Result<List<Map<String,Object>>> pull(
            @RequestParam String system,
            @RequestParam String timestamp,
            @RequestHeader("X-Api-Key") String apiKey) {
        log.info("Pull request: system={}, timestamp={}", system, timestamp);
        return Result.success(syncRuleService.pullData(system, timestamp, apiKey));
    }
}
