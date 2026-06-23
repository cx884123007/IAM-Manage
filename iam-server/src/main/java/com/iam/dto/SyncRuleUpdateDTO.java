package com.iam.dto;
import lombok.Data;
import java.util.List;
@Data
public class SyncRuleUpdateDTO {
    private String name; private Long integrationId;
    private String dataObject; private String syncType;
    private String pushUrl; private Integer pullEnabled;
    private List<ConditionDTO> conditions; private Integer status;
}
