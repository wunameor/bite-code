package com.wunamor.common.security.web.config;

import com.wunamor.common.redis.service.OjRedisService;
import com.wunamor.common.security.config.IgnoreWhiteProperties;
import com.wunamor.common.security.config.JwtProperties;
import com.wunamor.common.security.config.SecurityAutoConfiguration;
import com.wunamor.common.security.web.interceptor.AuthInterceptor;
import com.wunamor.common.security.web.service.TokenService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Servlet 安全自动配置。
 *
 * <p>只有配置了 {@code security.enabled=true} 才注册令牌服务和登录拦截器。
 * 这样未启用鉴权的业务模块即使引入了依赖，也不会拦截 Swagger 等现有接口。
 */
@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnProperty(prefix = "security", name = "enabled", havingValue = "true")
@AutoConfigureAfter(SecurityAutoConfiguration.class)
public class SecurityWebAutoConfiguration {

    /**
     * 注册登录令牌服务。
     *
     * @param redisService  Redis 操作服务
     * @param jwtProperties JWT 配置
     * @return 令牌服务
     */
    @Bean
    @ConditionalOnMissingBean
    public TokenService tokenService(OjRedisService redisService, JwtProperties jwtProperties) {
        return new TokenService(redisService, jwtProperties);
    }

    /**
     * 注册登录拦截器。
     *
     * @param tokenService          令牌服务
     * @param jwtProperties         JWT 配置
     * @param ignoreWhiteProperties 白名单配置
     * @return 登录拦截器
     */
    @Bean
    @ConditionalOnMissingBean
    public AuthInterceptor authInterceptor(TokenService tokenService,
                                           JwtProperties jwtProperties,
                                           IgnoreWhiteProperties ignoreWhiteProperties) {
        return new AuthInterceptor(tokenService, jwtProperties, ignoreWhiteProperties);
    }

    /**
     * 把登录拦截器注册到 Spring MVC。
     *
     * @param authInterceptor 登录拦截器
     * @return MVC 配置器
     */
    @Bean
    public WebMvcConfigurer securityWebMvcConfigurer(AuthInterceptor authInterceptor) {
        return new WebMvcConfigurer() {
            @Override
            public void addInterceptors(InterceptorRegistry registry) {
                registry.addInterceptor(authInterceptor).addPathPatterns("/**");
            }
        };
    }
}
