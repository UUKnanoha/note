package com.note.platform.modules.auth;

import com.note.platform.common.ApiResponse;
import com.note.platform.modules.auth.dto.AuthTokensResponse;
import com.note.platform.modules.auth.dto.LoginRequest;
import com.note.platform.modules.auth.dto.LogoutRequest;
import com.note.platform.modules.auth.dto.RefreshRequest;
import com.note.platform.modules.auth.dto.RegisterRequest;
import com.note.platform.modules.auth.dto.TwoFactorSendResponse;
import com.note.platform.modules.auth.dto.TwoFactorVerifyRequest;
import com.note.platform.modules.auth.security.AuthPrincipal;
import com.note.platform.modules.auth.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ApiResponse<AuthTokensResponse> register(@Valid @RequestBody RegisterRequest request, HttpServletRequest httpRequest) {
        AuthTokensResponse response = authService.register(
                request,
                clientKey(httpRequest),
                clientIp(httpRequest),
                userAgent(httpRequest)
        );
        return ApiResponse.ok("register success", response);
    }

    @PostMapping("/login")
    public ApiResponse<AuthTokensResponse> login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        AuthTokensResponse response = authService.login(
                request,
                clientKey(httpRequest),
                clientIp(httpRequest),
                userAgent(httpRequest)
        );
        return ApiResponse.ok("login success", response);
    }

    @PostMapping("/refresh")
    public ApiResponse<AuthTokensResponse> refresh(@Valid @RequestBody RefreshRequest request, HttpServletRequest httpRequest) {
        AuthTokensResponse response = authService.refresh(
                request,
                clientKey(httpRequest),
                clientIp(httpRequest),
                userAgent(httpRequest)
        );
        return ApiResponse.ok("refresh success", response);
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(@Valid @RequestBody LogoutRequest request) {
        authService.logout(request);
        return ApiResponse.ok("logout success", null);
    }

    @PostMapping("/2fa/send")
    public ApiResponse<TwoFactorSendResponse> send2fa(
            @AuthenticationPrincipal AuthPrincipal principal,
            HttpServletRequest httpRequest) {
        TwoFactorSendResponse response = authService.send2fa(principal.userId(), clientKey(httpRequest));
        return ApiResponse.ok("2fa code sent", response);
    }

    @PostMapping("/2fa/verify")
    public ApiResponse<AuthTokensResponse> verify2fa(
            @AuthenticationPrincipal AuthPrincipal principal,
            @Valid @RequestBody TwoFactorVerifyRequest request,
            HttpServletRequest httpRequest) {
        AuthTokensResponse response = authService.verify2fa(
                principal.userId(),
                request,
                clientKey(httpRequest),
                clientIp(httpRequest),
                userAgent(httpRequest)
        );
        return ApiResponse.ok("2fa verify success", response);
    }

    private String clientKey(HttpServletRequest request) {
        return clientIp(request);
    }

    private String clientIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private String userAgent(HttpServletRequest request) {
        String userAgent = request.getHeader("User-Agent");
        return userAgent == null ? "unknown" : userAgent;
    }
}
