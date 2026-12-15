package com.wunamor.common.swagger.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;

/**
 * 接口文档配置。
 *
 * <p>通过自动配置加载，业务服务引入 oj-common-swagger 依赖后即可访问：
 * <ul>
 *     <li>文档页面：/swagger-ui/index.html</li>
 *     <li>文档数据：/v3/api-docs</li>
 * </ul>
 */
@AutoConfiguration
public class SwaggerConfig {

    /**
     * 定义 OpenAPI 文档的基本信息。
     *
     * @return 包含标题、描述和版本的文档对象
     */
    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("在线 OJ 系统")
                        .description("在线 OJ 系统接口文档")
                        .version("v1"));
    }
}
