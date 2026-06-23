package com.iam.controller;

import com.iam.common.Result;
import com.iam.common.exception.BusinessException;
import com.iam.dto.OAuthTokenRequest;
import com.iam.service.OAuthService;
import com.iam.vo.OAuthTokenResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/oauth")
@RequiredArgsConstructor
public class OAuthController {

    private final OAuthService oauthService;

    /** 显示独立登录页 */
    @GetMapping("/authorize")
    public String authorizePage(@RequestParam String client_id,
                                @RequestParam String redirect_uri,
                                @RequestParam(required = false, defaultValue = "") String scope,
                                @RequestParam(required = false, defaultValue = "") String state,
                                Model model) {
        // 验证客户端
        oauthService.validateClient(client_id, redirect_uri);
        model.addAttribute("client_id", client_id);
        model.addAttribute("redirect_uri", redirect_uri);
        model.addAttribute("scope", scope);
        model.addAttribute("state", state);
        return "oauth-authorize";
    }

    /** 处理登录表单，验证后重定向回业务系统回调地址并携带 code */
    @PostMapping("/authorize")
    public String authorize(@RequestParam String client_id,
                            @RequestParam String redirect_uri,
                            @RequestParam(required = false, defaultValue = "") String scope,
                            @RequestParam(required = false, defaultValue = "") String state,
                            @RequestParam String accountNo,
                            @RequestParam String password,
                            Model model) {
        try {
            String code = oauthService.generateAuthCode(client_id, redirect_uri, scope, state, accountNo, password);

            // 构造回调 URL
            String sep = redirect_uri.contains("?") ? "&" : "?";
            String redirectUrl = redirect_uri + sep + "code=" + code;
            if (!state.isBlank()) {
                redirectUrl += "&state=" + state;
            }
            return "redirect:" + redirectUrl;
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("client_id", client_id);
            model.addAttribute("redirect_uri", redirect_uri);
            model.addAttribute("scope", scope);
            model.addAttribute("state", state);
            return "oauth-authorize";
        }
    }

    /** Token 交换端点（JSON API） */
    @PostMapping("/token")
    @ResponseBody
    public Result<OAuthTokenResponse> token(@Valid @RequestBody OAuthTokenRequest request) {
        OAuthTokenResponse resp = oauthService.exchangeToken(
                request.getCode(), request.getClient_id(),
                request.getClient_secret(), request.getGrant_type());
        return Result.success(resp);
    }
}
