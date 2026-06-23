package com.iam.dto;
import lombok.Data;
@Data
public class ConditionDTO {
    private String field;     // 字段名
    private String operator;  // eq/ne/like/gt/lt/in
    private String value;     // 字段值
    private String logicOp;   // AND/OR (最后一条为null)
}
