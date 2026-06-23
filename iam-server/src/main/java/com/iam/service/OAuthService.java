package com.iam.service;

import com.iam.dto.OAuthTokenRequest;
import com.iam.entity.OauthConfig;
import com.iam.vo.OAuthTokenResponse;

public interface OAuthService {
    OauthConfig validateClient(String clientId, String redirectUri);
    String generateAuthCode(String clientId, String redirectUri, String scope, String state, String accountNo, String password);
    OAuthTokenResponse exchangeToken(String code, String clientId, String clientSecret, String grantType);
}
