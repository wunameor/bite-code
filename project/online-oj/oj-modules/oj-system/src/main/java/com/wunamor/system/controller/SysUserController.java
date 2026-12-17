package com.wunamor.system.controller;

import com.wunamor.common.core.domain.Result;
import com.wunamor.common.security.domain.LoginUser;
import com.wunamor.common.security.enums.UserIdentity;
import com.wunamor.common.security.web.annotation.RequireIdentity;
import com.wunamor.common.security.web.context.LoginUserContext;
import com.wunamor.system.domain.dto.LoginDTO;
import com.wunamor.system.service.SysUserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后台管理员接口。
 */
@RequireIdentity(UserIdentity.ADMIN)
@RestController
@RequestMapping("/sysuser")
public class SysUserController {

    @Autowired
    private SysUserService sysUserService;

    /**
     * 管理员登录，校验通过后签发 JWT。
     *
     * @param loginDTO 登录请求体
     * @return JWT 令牌
     */
    @PostMapping("/login")
    public Result<String> login(@RequestBody @Valid LoginDTO loginDTO) {
        return Result.ok(sysUserService.login(loginDTO));
    }

    /**
     * 获取当前登录管理员信息，用于验证登录拦截。
     *
     * @return 当前登录用户
     */
    @GetMapping("/me")
    public Result<LoginUser> me() {
        return Result.ok(LoginUserContext.getLoginUser());
    }
}
