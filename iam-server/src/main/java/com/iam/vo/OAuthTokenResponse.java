package com.iam.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OAuthTokenResponse {
    private String accessToken;
    private String refreshToken;
    private String tokenType;
    private Long expiresIn;
    private String scope;
}
