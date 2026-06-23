package com.iam.entity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;
@Data
@TableName("sys_integration")
public class Integration implements Serializable {
    @TableId(type = IdType.AUTO) private Long id;
    private String name; private String code; private String description;
    private String baseUrl; private Integer hasSync; private Integer hasAuth;
    private Integer status; @TableLogic private Integer deleted;
    @TableField(fill = FieldFill.INSERT) private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE) private LocalDateTime updateTime;
}
