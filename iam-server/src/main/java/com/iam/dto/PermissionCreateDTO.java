package com.iam.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PermissionCreateDTO {

    private Long parentId;

    @NotBlank(message = "权限名称不能为空")
    private String name;

    @NotBlank(message = "权限类型不能为空")
    private String type;

    private String path;
    private String component;
    private String icon;
    private String permissionCode;
    private Integer sort;
    private Integer visible;
    private Integer status;
}
