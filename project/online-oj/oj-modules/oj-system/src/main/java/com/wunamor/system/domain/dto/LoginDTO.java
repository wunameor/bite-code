package com.wunamor.system.domain.dto;

import lombok.Data;

@Data
public class LoginDTO {
    /**
     * 管理员名称
     */
    private String userName;

    /**
     * 密码哈希（BCrypt），禁止存明文
     */
    private String password;
}
