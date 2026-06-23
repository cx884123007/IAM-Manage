package com.iam.entity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;
@Data
@TableName("sys_oauth_config")
public class OauthConfig implements Serializable {
    @TableId(type = IdType.AUTO) private Long id;
    private Long integrationId; private String clientId; private String clientSecret;
    private String authUrl; private String tokenUrl; private String redirectUri;
    private String scope; private String grantType; private Integer status;
    @TableLogic private Integer deleted;
    @TableField(fill = FieldFill.INSERT) private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE) private LocalDateTime updateTime;
}
