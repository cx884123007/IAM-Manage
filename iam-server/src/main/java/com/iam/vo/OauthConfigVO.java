package com.iam.vo;
import lombok.Data;
import java.time.LocalDateTime;
@Data
public class OauthConfigVO {
    private Long id; private Long integrationId; private String integrationName;
    private String clientId; private String clientSecret; private String authUrl; private String tokenUrl;
    private String redirectUri; private String scope; private String grantType;
    private Integer status; private LocalDateTime createTime;
}
