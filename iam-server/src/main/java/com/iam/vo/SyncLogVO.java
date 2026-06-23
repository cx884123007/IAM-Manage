package com.iam.vo;
import lombok.Data;
import java.time.LocalDateTime;
@Data
public class SyncLogVO {
    private Long id; private Long ruleId; private String ruleName;
    private Integer status; private Integer records; private String errorMsg;
    private Long duration; private LocalDateTime syncTime;
}
