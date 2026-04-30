package com.aicode.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * API 网关服务启动类
 *
 * 端口: 9090（前端所有请求统一经由网关转发至后端 8080）
 *
 * 功能：
 *   - 统一路由转发
 *   - JWT 身份认证
 *   - 请求日志记录
 *   - 全局 CORS 配置
 */
@SpringBootApplication
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
}
