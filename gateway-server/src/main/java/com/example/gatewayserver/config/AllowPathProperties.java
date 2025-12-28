package com.example.gatewayserver.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@ConfigurationProperties(prefix = "security.jwt") // 把配置文件（application.yml / application.properties）中的配置项自动绑定到 Java 类的属性上。
public class AllowPathProperties {

    /** JWT 签名密钥（临时放 yml，后面再迁到配置中心/环境变量） */
    private String secret;

    /** 网关放行（不鉴权）的路径列表，支持通配 */
    private List<String> allowPaths;

    // getter / setter
    public String getSecret() { return secret; }
    public void setSecret(String secret) { this.secret = secret; }

    public List<String> getAllowPaths() { return allowPaths; }
    public void setAllowPaths(List<String> allowPaths) { this.allowPaths = allowPaths; }
}