package com.iam.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.iam.common.exception.BusinessException;
import com.iam.entity.AuthCode;
import com.iam.entity.BizAccount;
import com.iam.entity.OauthConfig;
import com.iam.mapper.AuthCodeMapper;
import com.iam.mapper.BizAccountMapper;
import com.iam.mapper.OauthConfigMapper;
import com.iam.security.JwtTokenProvider;
import com.iam.service.OAuthService;
import com.iam.vo.OAuthTokenResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OAuthServiceImpl implements OAuthService {

    private final OauthConfigMapper oauthConfigMapper;
    private final AuthCodeMapper authCodeMapper;
    private final BizAccountMapper bizAccountMapper;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;

    @Override
    public OauthConfig validateClient(String clientId, String redirectUri) {
        OauthConfig config = oauthConfigMapper.selectOne(
                new LambdaQueryWrapper<OauthConfig>()
                        .eq(OauthConfig::getClientId, clientId)
                        .eq(OauthConfig::getStatus, 1));
        if (config == null) {
            throw new BusinessException("无效的client_id");
        }
        if (config.getRedirectUri() != null && !config.getRedirectUri().isBlank()
                && !config.getRedirectUri().equals(redirectUri)) {
            throw new BusinessException("redirect_uri与注册的不匹配");
        }
        return config;
    }

    @Override
    @Transactional
    public String generateAuthCode(String clientId, String redirectUri, String scope, String state,
                                    String accountNo, String password) {
        // 1. 验证客户端
        validateClient(clientId, redirectUri);

        // 2. 查 biz_account
        BizAccount account = bizAccountMapper.selectOne(
                new LambdaQueryWrapper<BizAccount>().eq(BizAccount::getAccountNo, accountNo));
        if (account == null) {
            throw new BusinessException("账号或密码错误");
        }

        // 3. 检查状态
        if (account.getStatus() != null && account.getStatus() != 1) {
            throw new BusinessException("账号已被禁用，请联系管理员");
        }

        // 4. 验证密码
        if (account.getPassword() == null || account.getPassword().isEmpty()
                || !passwordEncoder.matches(password, account.getPassword())) {
            throw new BusinessException("账号或密码错误");
        }

        // 5. 生成授权码
        String code = UUID.randomUUID().toString().replace("-", "");
        AuthCode authCode = new AuthCode();
        authCode.setCode(code);
        authCode.setClientId(clientId);
        authCode.setRedirectUri(redirectUri);
        authCode.setScope(scope != null ? scope : "");
        authCode.setState(state != null ? state : "");
        authCode.setAccountNo(accountNo);
        authCode.setUsed(0);
        authCode.setExpireTime(LocalDateTime.now().plusMinutes(5));
        authCodeMapper.insert(authCode);

        log.info("OAuth auth code generated for client={}, accountNo={}, scope={}", clientId, accountNo, scope);
        return code;
    }

    @Override
    @Transactional
    public OAuthTokenResponse exchangeToken(String code, String clientId, String clientSecret, String grantType) {
        // 1. 验证 grant_type
        if (!"authorization_code".equals(grantType)) {
            throw new BusinessException("不支持的grant_type，仅支持authorization_code");
        }

        // 2. 验证客户端
        OauthConfig config = oauthConfigMapper.selectOne(
                new LambdaQueryWrapper<OauthConfig>()
                        .eq(OauthConfig::getClientId, clientId)
                        .eq(OauthConfig::getStatus, 1));
        if (config == null) {
            throw new BusinessException("无效的client_id");
        }
        if (config.getClientSecret() == null || !config.getClientSecret().equals(clientSecret)) {
            throw new BusinessException("client_id或client_secret无效");
        }

        // 3. 查授权码
        AuthCode authCode = authCodeMapper.selectOne(
                new LambdaQueryWrapper<AuthCode>()
                        .eq(AuthCode::getCode, code)
                        .eq(AuthCode::getUsed, 0));
        if (authCode == null || authCode.getExpireTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException("授权码无效或已过期");
        }

        // 4. 标记已使用
        authCode.setUsed(1);
        authCodeMapper.updateById(authCode);

        // 5. 生成 JWT（无 userId，仅 scope+accountNo，仅能访问 /auth/userinfo）
        String scope = authCode.getScope();
        String accountNo = authCode.getAccountNo();
        String accessToken = jwtTokenProvider.generateAccessToken(null, accountNo, scope, accountNo);
        String refreshToken = jwtTokenProvider.generateRefreshToken(null, accountNo, scope, accountNo);

        // 6. 清理过期/已用 code
        authCodeMapper.delete(new LambdaQueryWrapper<AuthCode>()
                .lt(AuthCode::getExpireTime, LocalDateTime.now())
                .or().eq(AuthCode::getUsed, 1));

        return OAuthTokenResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("bearer")
                .expiresIn(7200000L)
                .scope(scope)
                .build();
    }
}
