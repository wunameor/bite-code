package com.wunamor.common.security.config;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * 安全内核自动配置。
 *
 * <p>只注册配置属性，不依赖 Servlet；网关和业务服务都可以加载。
 */
@AutoConfiguration
@EnableConfigurationProperties({JwtProperties.class, IgnoreWhiteProperties.class})
public class SecurityAutoConfiguration {
}
