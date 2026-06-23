package com.iam.vo;
import lombok.Data;
import java.time.LocalDateTime;
@Data
public class IntegrationVO {
    private Long id; private String name; private String code; private String description;
    private String baseUrl; private Integer hasSync; private Integer hasAuth;
    private Integer status; private LocalDateTime createTime;
}
