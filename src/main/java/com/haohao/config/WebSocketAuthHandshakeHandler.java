package com.haohao.config;

import com.haohao.security.UserDetailsServiceImpl;
import com.haohao.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;

import java.security.Principal;
import java.util.Map;

/**
 * 在握手阶段基于 token 建立 Principal，确保 convertAndSendToUser 能找到订阅者
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketAuthHandshakeHandler extends DefaultHandshakeHandler {

    private final JwtUtils jwtUtils;
    private final UserDetailsServiceImpl userDetailsService;

    @Override
    @Nullable
    protected Principal determineUser(@NonNull ServerHttpRequest request,
                                      @NonNull WebSocketHandler wsHandler,
                                      @NonNull Map<String, Object> attributes) {
        // 从查询参数 token 或 header Authorization 获取 JWT
        String token = null;
        var uri = request.getURI();
        if (uri.getQuery() != null) {
            for (String pair : uri.getQuery().split("&")) {
                var kv = pair.split("=", 2);
                if (kv.length == 2 && "token".equalsIgnoreCase(kv[0])) {
                    token = kv[1];
                    break;
                }
            }
        }
        if (token == null || token.isEmpty()) {
            var authHeader = request.getHeaders().getFirst("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                token = authHeader.substring(7);
            }
        }

        if (token == null || token.isEmpty()) {
            return super.determineUser(request, wsHandler, attributes);
        }

        try {
            if (jwtUtils.validateToken(token)) {
                String username = jwtUtils.getUsernameFromToken(token);
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                Authentication auth = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());
                return auth;
            }
        } catch (Exception e) {
            // ignore invalid token to avoid刷屏
        }

        return super.determineUser(request, wsHandler, attributes);
    }
}

