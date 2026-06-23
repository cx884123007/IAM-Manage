package com.iam.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("biz_account")
public class BizAccount implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;
    private String accountNo;
    private String password;
    private String phone;
    private String email;
    private Long deptId;
    private Integer status;
    private Integer backendLogin;
    private String description;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
