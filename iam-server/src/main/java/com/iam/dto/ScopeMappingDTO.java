package com.iam.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ScopeMappingDTO {

    @NotBlank(message = "Scope编码不能为空")
    private String scopeCode;

    @NotBlank(message = "显示名称不能为空")
    private String displayName;

    @NotBlank(message = "字段映射不能为空")
    private String fieldMapping;

    private String description;
    private Integer status;
}
