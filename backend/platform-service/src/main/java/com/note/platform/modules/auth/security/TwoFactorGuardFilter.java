package com.note.platform.modules.auth.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.note.platform.common.ApiResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class TwoFactorGuardFilter extends OncePerRequestFilter {

    private static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();
    private static final List<String> SENSITIVE_PATTERNS = List.of(
            "/api/trace/request",
            "/api/admin/events/**/freeze",
            "/api/admin/risk/config"
    );

    private final ObjectMapper objectMapper;

    public TwoFactorGuardFilter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        if (!HttpMethod.POST.matches(request.getMethod()) || !isSensitivePath(request.getRequestURI())) {
            filterChain.doFilter(request, response);
            return;
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof AuthPrincipal principal)) {
            filterChain.doFilter(request, response);
            return;
        }

        if (!principal.twoFactorVerified()) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            objectMapper.writeValue(response.getWriter(), ApiResponse.fail("2FA verification required for this action"));
            return;
        }

        filterChain.doFilter(request, response);
    }

    private boolean isSensitivePath(String requestUri) {
        return SENSITIVE_PATTERNS.stream().anyMatch(pattern -> PATH_MATCHER.match(pattern, requestUri));
    }
}
