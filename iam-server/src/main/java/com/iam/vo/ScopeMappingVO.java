package com.iam.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ScopeMappingVO {
    private Long id;
    private String scopeCode;
    private String displayName;
    private String fieldMapping;
    private String description;
    private Integer status;
    private LocalDateTime createTime;
}
