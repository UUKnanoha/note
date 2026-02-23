package com.note.platform.modules.auth.service;

import com.note.platform.modules.auth.domain.UserAccount;
import com.note.platform.modules.auth.dto.AuthTokensResponse;
import com.note.platform.modules.auth.dto.LoginRequest;
import com.note.platform.modules.auth.dto.LogoutRequest;
import com.note.platform.modules.auth.dto.RefreshRequest;
import com.note.platform.modules.auth.dto.RegisterRequest;
import com.note.platform.modules.auth.dto.TwoFactorSendResponse;
import com.note.platform.modules.auth.dto.TwoFactorVerifyRequest;
import com.note.platform.modules.auth.repository.UserAccountRepository;
import com.note.platform.modules.auth.security.AuthProperties;
import com.note.platform.modules.auth.security.AuthPrincipal;
import com.note.platform.modules.auth.security.JwtService;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final TwoFactorService twoFactorService;
    private final OtpMailService otpMailService;
    private final RiskThrottleService riskThrottleService;
    private final RefreshTokenService refreshTokenService;
    private final AuthProperties authProperties;

    public AuthService(
            UserAccountRepository userAccountRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            TwoFactorService twoFactorService,
            OtpMailService otpMailService,
            RiskThrottleService riskThrottleService,
            RefreshTokenService refreshTokenService,
            AuthProperties authProperties) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.twoFactorService = twoFactorService;
        this.otpMailService = otpMailService;
        this.riskThrottleService = riskThrottleService;
        this.refreshTokenService = refreshTokenService;
        this.authProperties = authProperties;
    }

    public AuthTokensResponse register(RegisterRequest request, String clientKey, String clientIp, String userAgent) {
        riskThrottleService.check("auth:register:" + clientKey, 10, 300);
        if (userAccountRepository.existsByUsername(request.username())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already exists");
        }
        if (userAccountRepository.existsByEmail(request.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }
        if (StringUtils.hasText(request.phone()) && userAccountRepository.existsByPhone(request.phone())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Phone already exists");
        }

        String encodedPassword = passwordEncoder.encode(request.password());
        long userId = userAccountRepository.create(
                request.username(),
                request.email(),
                blankToNull(request.phone()),
                encodedPassword,
                "USER",
                "ACTIVE"
        );
        UserAccount user = userAccountRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to load user"));
        return issueTokenPair(user, false, clientIp, userAgent);
    }

    public AuthTokensResponse login(LoginRequest request, String clientKey, String clientIp, String userAgent) {
        riskThrottleService.check("auth:login:" + clientKey, 20, 300);

        String loginId = blankToNull(request.username());
        if (loginId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "username is required");
        }

        UserAccount user = userAccountRepository.findByLoginId(loginId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Username or password is invalid"));

        if (!user.isActive()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account is disabled");
        }

        if (user.lockedUntil() != null && user.lockedUntil().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Account is temporarily locked");
        }

        if (!passwordEncoder.matches(request.password(), user.passwordHash())) {
            userAccountRepository.recordLoginFailure(
                    user.id(),
                    authProperties.getMaxLoginFailures(),
                    authProperties.getLockMinutes()
            );
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Username or password is invalid");
        }

        userAccountRepository.updateLastLoginAt(user.id());
        return issueTokenPair(user, false, clientIp, userAgent);
    }

    public AuthTokensResponse refresh(RefreshRequest request, String clientKey, String clientIp, String userAgent) {
        riskThrottleService.check("auth:refresh:" + clientKey, 40, 300);
        String oldRefreshToken = request.refreshToken();
        AuthPrincipal principal = jwtService.parseRefreshPrincipal(oldRefreshToken);
        UserAccount user = userAccountRepository.findById(principal.userId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
        if (!user.isActive()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account is disabled");
        }

        refreshTokenService.validateUsable(user.id(), oldRefreshToken);
        AuthTokensResponse response = issueTokenPair(user, false, clientIp, userAgent);
        refreshTokenService.rotate(oldRefreshToken, response.refreshToken());
        return response;
    }

    public void logout(LogoutRequest request) {
        jwtService.parseRefreshPrincipal(request.refreshToken());
        refreshTokenService.revoke(request.refreshToken(), "LOGOUT");
    }

    public TwoFactorSendResponse send2fa(long userId, String clientKey) {
        riskThrottleService.check("auth:2fa_send:user:" + userId, 5, 600);
        riskThrottleService.check("auth:2fa_send:client:" + clientKey, 10, 600);
        UserAccount user = findActiveUser(userId);
        TwoFactorService.OtpIssue issue = twoFactorService.issueOtp(user.id());
        otpMailService.sendOtp(user.email(), issue.code(), issue.expiresInSeconds());
        String devCode = twoFactorService.shouldReturnDevCode() ? issue.code() : null;
        return new TwoFactorSendResponse("OTP has been sent to your email", devCode, issue.expiresInSeconds());
    }

    public AuthTokensResponse verify2fa(
            long userId,
            TwoFactorVerifyRequest request,
            String clientKey,
            String clientIp,
            String userAgent) {
        riskThrottleService.check("auth:2fa_verify:user:" + userId, 10, 600);
        riskThrottleService.check("auth:2fa_verify:client:" + clientKey, 30, 600);
        UserAccount user = findActiveUser(userId);
        twoFactorService.verifyOtp(user.id(), request.code());

        String accessToken = jwtService.generateTwoFactorAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);
        refreshTokenService.persistToken(
                user.id(),
                refreshToken,
                jwtService.refreshTokenExpiresAtFromNow(),
                clientIp,
                userAgent
        );
        return new AuthTokensResponse(
                user.id(),
                user.username(),
                user.normalizedRole(),
                accessToken,
                refreshToken,
                jwtService.accessTokenExpiresInSeconds()
        );
    }

    public Optional<UserAccount> findById(long userId) {
        return userAccountRepository.findById(userId);
    }

    private UserAccount findActiveUser(long userId) {
        UserAccount user = userAccountRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
        if (!user.isActive()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account is disabled");
        }
        return user;
    }

    private AuthTokensResponse issueTokenPair(
            UserAccount user,
            boolean twoFactorVerified,
            String clientIp,
            String userAgent) {
        String accessToken = jwtService.generateAccessToken(user, twoFactorVerified);
        String refreshToken = jwtService.generateRefreshToken(user);
        refreshTokenService.persistToken(
                user.id(),
                refreshToken,
                jwtService.refreshTokenExpiresAtFromNow(),
                clientIp,
                userAgent
        );
        return new AuthTokensResponse(
                user.id(),
                user.username(),
                user.normalizedRole(),
                accessToken,
                refreshToken,
                jwtService.accessTokenExpiresInSeconds()
        );
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
