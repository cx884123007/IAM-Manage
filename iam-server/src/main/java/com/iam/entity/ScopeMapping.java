package com.iam.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Data
@TableName("sys_scope_mapping")
public class ScopeMapping implements Serializable {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @TableId(type = IdType.AUTO)
    private Long id;

    private String scopeCode;
    private String displayName;
    private String fieldMapping;
    private String description;
    private Integer status;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** JSON → List<String> */
    public List<String> getFieldList() {
        if (fieldMapping == null || fieldMapping.isBlank()) return Collections.emptyList();
        try {
            return MAPPER.readValue(fieldMapping, new TypeReference<List<String>>() {});
        } catch (Exception e) { return Collections.emptyList(); }
    }

    /** List<String> → JSON */
    public void setFieldList(List<String> fields) {
        try {
            this.fieldMapping = MAPPER.writeValueAsString(fields);
        } catch (Exception e) { this.fieldMapping = "[]"; }
    }
}
