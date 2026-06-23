package com.iam.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class DeptVO {
    private Long id;
    private Long parentId;
    private String name;
    private Integer sort;
    private Integer status;
    private String type;
    private Long groupParentId;
    private Integer accountCount;
    private List<DeptVO> children = new ArrayList<>();
}
