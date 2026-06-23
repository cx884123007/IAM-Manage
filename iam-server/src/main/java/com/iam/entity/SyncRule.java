package com.iam.entity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;
@Data
@TableName("sys_sync_rule")
public class SyncRule implements Serializable {
    @TableId(type = IdType.AUTO) private Long id;
    private Long integrationId; private String name;
    private String dataObject; private String syncType;
    private String pushUrl; private String conditionsJson;
    private Integer pullEnabled; private String apiKey;
    private Integer status; @TableLogic private Integer deleted;
    @TableField(fill = FieldFill.INSERT) private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE) private LocalDateTime updateTime;
}
