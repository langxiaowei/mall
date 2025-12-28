// gateway-server/src/main/java/com/example/gatewayserver/config/RateLimitConfig.java
package com.example.gatewayserver.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import reactor.core.publisher.Mono;

@Configuration
public class RateLimitConfig {

    /**
     * 优先按用户限流（从网关透传/或前端带的 x-user-id），没有则按 IP 限流。
     * yml 里用 '#{@gatewayKeyResolver}' 调用它。
     */
    @Bean(name = "gatewayKeyResolver")
    //KeyResolver 是一个接口 Mono<String> resolve(ServerWebExchange exchange); 表示——从请求中提取出一个“唯一键”，用于限流判断。
    public KeyResolver gatewayKeyResolver() {
        // 这个 lambda 就是实现了 KeyResolver#resolve(exchange)
        return exchange -> {
            // 1) 优先用网关在 AuthFilter 里加的用户标识：x-user-id
            String uid = exchange.getRequest().getHeaders().getFirst("x-user-id");
            if (uid != null && !uid.isEmpty()) {
                // 返回限流用的“键”：比如 "UID:1"
                return Mono.just("UID:" + uid);
            }

            // 2) 没有用户标识就回退到IP：先取代理头 X-Forwarded-For
            String ip = exchange.getRequest().getHeaders().getFirst("X-Forwarded-For");
            if (ip == null || ip.isEmpty()) {
                // 3) 还没有则取真实远端IP（没有反代时）
                ip = exchange.getRequest().getRemoteAddress() != null
                        ? exchange.getRequest().getRemoteAddress().getAddress().getHostAddress()
                        : "unknown";
            }

            // 返回限流键："IP:xxx.xxx.xxx.xxx"
            return Mono.just("IP:" + ip);
        };
    }
}

/*
public interface KeyResolver {
    Mono<String> resolve(ServerWebExchange exchange);
}
“一个抽象方法的接口 → 可以直接用 Lambda 表达式实现。”
Lambda 写的内容，其实就是那个抽象方法的“方法体”。

 */