package com.example.gatewayserver.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;  // ✅ 新增 import
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@Component
public class AuthFilter implements GlobalFilter, Ordered {

    @Autowired
    private AllowPathProperties props; // 里边有 allowPaths

    @Value("${jwt.secret}")  // ✅ 新增：从 application.yml 读取密钥
    private String secret;
//    String secret = props.getSecret();

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, org.springframework.cloud.gateway.filter.GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();

        // 1. 白名单放行
        if (props.getAllowPaths() != null) {
            for (String p : props.getAllowPaths()) {
                if (path.startsWith(p)) {
                    return chain.filter(exchange);
                }
            }
        }

        // 2. 获取 token（Header 或 URL 参数）
        String auth = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION); //Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
        String token = null;
        if (auth != null && auth.startsWith("Bearer ")) { //这个字符串是不是以 "Bearer " 开头的
            token = auth.substring(7); //substring(7) 表示从下标 7 开始截取字符串。
        } else {
            token = exchange.getRequest().getHeaders().getFirst("token");//token: eyJhbGciOiJIUzI1NiJ9...
            if (token == null || token.isEmpty()) {
                token = exchange.getRequest().getQueryParams().getFirst("token");//GET /order/add?cids=5&token=xxxxxx
            }
        }

        if (token == null || token.isEmpty()) {
            return unauthorized(exchange, "Missing token");
        }

        // 3. 校验 JWT
        try {
            Claims claims = Jwts.parser()   //它代表 JWT 的有效载荷（payload），即存放用户信息的那一部分。
                    .setSigningKey(secret.getBytes(StandardCharsets.UTF_8)) // ✅ 改这里用统一密钥
                    .parseClaimsJws(token)
                    .getBody();

            String userId = String.valueOf(claims.get("userId"));
            ServerHttpRequest newReq = exchange.getRequest()
                    .mutate()  //.mutate() 表示复制当前请求的基础上进行修改。
                    //.header("x-user-id", userId)
                    //就是在请求头中新增一对键值："x-user-id" 是键，userId 是它的值。
                    .header("x-user-id", userId) //表示往请求头中新增一个 x-user-id 字段。本质上就是 复制原请求，在它的头部再加一个新字段。
                    .build(); //.build() 生成新的请求对象
            //网关验证 token 后，把解出的 userId 放进请求头中，让下游微服务（比如 order、cart、user-center）能直接知道是谁发的请求，
            //而不需要自己再去解析 token。
            ServerWebExchange newEx = exchange.mutate().request(newReq).build();
            return chain.filter(newEx);

        } catch (ExpiredJwtException e) {
            return unauthorized(exchange, "Token expired");
        } catch (Exception e) {
            return unauthorized(exchange, "Invalid token");
        }
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String msg) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        byte[] body;
        try {
            Map<String, Object> m = new HashMap<>();
            m.put("code", 401);
            m.put("msg", msg);
            body = new ObjectMapper().writeValueAsBytes(m);
        } catch (Exception ex) {
            body = ("{\"code\":401,\"msg\":\"" + msg + "\"}").getBytes(StandardCharsets.UTF_8);
        }
        return exchange.getResponse().writeWith(
                Mono.just(exchange.getResponse().bufferFactory().wrap(body)));
    }

    @Override
    public int getOrder() {
        return -100;
    }
}