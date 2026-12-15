package com.wunamor.common.web.config;

import com.wunamor.common.web.exception.GlobalExceptionHandler;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;

/**
 * Web 公共能力自动配置。
 *
 * <p>业务服务引入 oj-common-web 依赖后自动注册全局异常处理器，
 * 无需在启动类上额外加 {@code @ComponentScan}。
 */
@AutoConfiguration
public class WebAutoConfiguration {

    /**
     * 注册全局异常处理器。
     *
     * @return 全局异常处理器实例
     */
    @Bean
    public GlobalExceptionHandler globalExceptionHandler() {
        return new GlobalExceptionHandler();
    }
}
