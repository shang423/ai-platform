package com.aicode.gateway.filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.List;

/**
 * 网关 JWT 认证全局过滤器
 *
 * 执行顺序: -100（在日志过滤器之后执行）
 * 职责：
 *   1. 白名单路径直接放行（注册、登录）
 *   2. 校验请求头中的 JWT Token
 *   3. 认证通过后，将 userId/username 注入转发请求头，供后端使用
 *   4. 认证失败直接响应 401，不透传到后端
 */
@Slf4j
@Component
public class JwtAuthFilter implements GlobalFilter, Ordered {

    /** 与 backend 使用完全相同的 secret */
    @Value("${jwt.secret}")
    private String secret;

    /** 不需要认证的白名单路径 */
    private static final List<String> WHITE_LIST = List.of(
            "/api/user/register",
            "/api/user/login"
    );

    @Override
    public int getOrder() {
        return -100;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getPath().value();

        // 白名单路径直接放行
        if (WHITE_LIST.contains(path)) {
            return chain.filter(exchange);
        }

        String authHeader = exchange.getRequest().getHeaders().getFirst("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("[JWT] 请求缺少 Token: {}", path);
            return writeUnauthorized(exchange, "未登录，请先登录");
        }

        String token = authHeader.substring(7);
        try {
            Key key = Keys.hmacShaKeyFor(secret.getBytes());
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            String userId   = claims.getSubject();
            String username = claims.get("username", String.class);

            log.debug("[JWT] 认证通过: userId={}, path={}", userId, path);

            // 将用户信息注入转发请求头，后端通过 X-User-Id 获取
            ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
                    .header("X-User-Id",  userId)
                    .header("X-Username", username)
                    .build();

            return chain.filter(exchange.mutate().request(mutatedRequest).build());

        } catch (Exception e) {
            log.warn("[JWT] Token 无效: {}, path={}", e.getMessage(), path);
            return writeUnauthorized(exchange, "Token 已过期或无效，请重新登录");
        }
    }

    /**
     * 向客户端直接响应 401
     */
    private Mono<Void> writeUnauthorized(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        String body = String.format(
                "{\"code\":401,\"message\":\"%s\",\"data\":null}", message);
        DataBuffer buffer = response.bufferFactory()
                .wrap(body.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }
}
