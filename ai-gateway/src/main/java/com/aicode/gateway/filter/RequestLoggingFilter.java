package com.aicode.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.InetSocketAddress;
import java.util.UUID;

/**
 * 网关请求日志全局过滤器
 *
 * 执行顺序: -200（最先执行，覆盖所有请求）
 * 职责：
 *   1. 为每个请求生成唯一 RequestId
 *   2. 记录请求入口日志（方法、路径、客户端IP）
 *   3. 记录响应出口日志（状态码、耗时）
 *   4. 将 RequestId 写入响应头，方便前端排查问题
 */
@Slf4j
@Component
public class RequestLoggingFilter implements GlobalFilter, Ordered {

    @Override
    public int getOrder() {
        return -200;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();

        // 生成请求唯一 ID（取 UUID 前8位，简洁可读）
        String requestId = UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        long startTime = System.currentTimeMillis();

        // 获取客户端真实 IP（优先取 X-Forwarded-For）
        String clientIp = getClientIp(request);

        log.info("[GW] --> {} {} | ip={} | reqId={}",
                request.getMethod(),
                request.getPath().value(),
                clientIp,
                requestId);

        // 将 requestId 注入请求头，透传给后端（可用于链路追踪）
        ServerHttpRequest mutatedRequest = request.mutate()
                .header("X-Request-Id", requestId)
                .build();

        return chain.filter(exchange.mutate().request(mutatedRequest).build())
                .then(Mono.fromRunnable(() -> {
                    long duration = System.currentTimeMillis() - startTime;
                    int statusCode = exchange.getResponse().getStatusCode() != null
                            ? exchange.getResponse().getStatusCode().value() : 0;

                    log.info("[GW] <-- {} {} | status={} | time={}ms | reqId={}",
                            request.getMethod(),
                            request.getPath().value(),
                            statusCode,
                            duration,
                            requestId);

                    // 将 requestId 写入响应头
                    exchange.getResponse().getHeaders().add("X-Request-Id", requestId);
                }));
    }

    /**
     * 获取客户端真实 IP（兼容 Nginx 反向代理）
     */
    private String getClientIp(ServerHttpRequest request) {
        String forwarded = request.getHeaders().getFirst("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        InetSocketAddress remoteAddress = request.getRemoteAddress();
        return remoteAddress != null ? remoteAddress.getHostString() : "unknown";
    }
}
