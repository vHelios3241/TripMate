package com.tripmate.config;

import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus 插件配置
 *
 * <p>分页插件必须注册到 MybatisPlusInterceptor 才会生效，
 * 否则 {@code selectPage} 不会执行 count 查询，也不会拼接 limit 条件。</p>
 *
 * <p>这里不写死数据库类型：PaginationInnerInterceptor 会根据连接元数据自动识别，
 * 生产环境的 MySQL 与测试环境的 H2 都能正确生成分页 SQL。</p>
 */
@Configuration
public class MybatisPlusConfig {

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor());
        return interceptor;
    }
}
