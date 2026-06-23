package com.iam.entity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;
@Data
@TableName("sys_sync_log")
public class SyncLog implements Serializable {
    @TableId(type = IdType.AUTO) private Long id;
    private Long ruleId; private Integer status; private Integer records;
    private String errorMsg; private Long duration; private LocalDateTime syncTime;
    private LocalDateTime createTime;
}
