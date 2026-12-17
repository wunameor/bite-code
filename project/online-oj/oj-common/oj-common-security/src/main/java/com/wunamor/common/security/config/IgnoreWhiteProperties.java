package com.wunamor.common.security.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * 鉴权白名单配置。
 *
 * <p>对应 {@code security.ignore.whites}，网关和业务服务都使用同一份规则。
 */
@ConfigurationProperties(prefix = "security.ignore")
public class IgnoreWhiteProperties {

    /** 无需登录校验的路径规则，支持 Ant 风格通配符 */
    private List<String> whites = new ArrayList<>();

    public List<String> getWhites() {
        return whites;
    }

    public void setWhites(List<String> whites) {
        this.whites = whites;
    }
}
