package com.iam.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("sys_auth_code")
public class AuthCode implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String code;
    private String clientId;
    private String redirectUri;
    private String scope;
    private String state;
    private String accountNo;
    private Integer used;
    private LocalDateTime expireTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
