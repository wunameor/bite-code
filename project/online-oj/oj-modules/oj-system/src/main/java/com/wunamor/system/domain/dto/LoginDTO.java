package com.wunamor.system.domain.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 管理员登录请求参数。
 */
@Data
public class LoginDTO {

    /** 管理员名称 */
    @NotBlank(message = "管理员名称不能为空")
    private String userName;

    /** 登录明文密码，仅用于校验，不落库 */
    @NotBlank(message = "密码不能为空")
    private String password;
}
