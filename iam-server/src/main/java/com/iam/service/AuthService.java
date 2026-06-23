package com.iam.service;

import com.iam.dto.LoginRequest;
import com.iam.dto.RegisterRequest;
import com.iam.vo.LoginVO;
import com.iam.vo.UserInfoVO;

public interface AuthService {
    LoginVO login(LoginRequest request, String ip, String userAgent);
    void register(RegisterRequest request);
    void logout(String token);
    UserInfoVO getCurrentUserInfo(Long userId);
    LoginVO refreshToken(String refreshToken);

    /** 业务系统用户信息端点：根据JWT scope返回biz_account字段 */
    java.util.Map<String, Object> getUserinfo(String token);
}
