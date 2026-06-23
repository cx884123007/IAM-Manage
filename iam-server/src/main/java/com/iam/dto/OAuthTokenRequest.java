package com.iam.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class OAuthTokenRequest {

    @NotBlank(message = "授权码不能为空")
    private String code;

    @NotBlank(message = "client_id不能为空")
    private String client_id;

    @NotBlank(message = "client_secret不能为空")
    private String client_secret;

    private String grant_type = "authorization_code";
}
