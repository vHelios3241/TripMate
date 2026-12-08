package com.tripmate;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;

/**
 * 采用 JWT 无状态认证，不需要 Spring Security 自动配置的内存用户和随机密码
 */
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
@MapperScan("com.tripmate.**.mapper")
public class TripmateBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(TripmateBackendApplication.class, args);
    }
}
