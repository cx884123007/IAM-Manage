package com.iam.dto;
import jakarta.validation.constraints.NotBlank; import lombok.Data;
@Data
public class OauthConfigDTO {
    private Long integrationId; private String clientId; private String clientSecret;
    private String authUrl; private String tokenUrl; private String redirectUri;
    private String scope; private String grantType; private Integer status;
}
