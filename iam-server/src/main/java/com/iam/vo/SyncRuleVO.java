package com.iam.vo;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
@Data
public class SyncRuleVO {
    private Long id; private Long integrationId; private String integrationName;
    private String name; private String dataObject; private String syncType;
    private String pushUrl; private String conditionsJson; private List<ConditionVO> conditions;
    private Integer pullEnabled; private String apiKey;
    private Integer status; private LocalDateTime createTime;
}
