package com.note.platform.modules.auth;

import com.note.platform.common.ApiResponse;
import java.util.Map;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @PostMapping("/register")
    public ApiResponse<Void> register(@RequestBody(required = false) Map<String, Object> payload) {
        return ApiResponse.scaffold("[scaffold] register endpoint");
    }

    @PostMapping("/login")
    public ApiResponse<Void> login(@RequestBody(required = false) Map<String, Object> payload) {
        return ApiResponse.scaffold("[scaffold] login endpoint");
    }

    @PostMapping("/refresh")
    public ApiResponse<Void> refresh(@RequestBody(required = false) Map<String, Object> payload) {
        return ApiResponse.scaffold("[scaffold] refresh token endpoint");
    }

    @PostMapping("/2fa/send")
    public ApiResponse<Void> send2fa(@RequestBody(required = false) Map<String, Object> payload) {
        return ApiResponse.scaffold("[scaffold] send 2fa code endpoint");
    }

    @PostMapping("/2fa/verify")
    public ApiResponse<Void> verify2fa(@RequestBody(required = false) Map<String, Object> payload) {
        return ApiResponse.scaffold("[scaffold] verify 2fa endpoint");
    }
}
