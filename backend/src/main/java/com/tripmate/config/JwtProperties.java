package com.tripmate.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * JWT配置类
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    /**
     * JWT的密钥
     */
    private String secret;

    /**
     * JWT的过期时间（小时）
     */
    private long expirationHours = 2;
}