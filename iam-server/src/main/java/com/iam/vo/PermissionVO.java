package com.iam.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class PermissionVO {
    private Long id;
    private Long parentId;
    private String name;
    private String type;
    private String path;
    private String component;
    private String icon;
    private String permissionCode;
    private Integer sort;
    private Integer visible;
    private Integer status;
    private List<PermissionVO> children = new ArrayList<>();
}
