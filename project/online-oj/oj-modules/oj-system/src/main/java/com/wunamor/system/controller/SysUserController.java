package com.wunamor.system.controller;


import com.wunamor.system.domain.dto.LoginDTO;
import com.wunamor.system.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/sysuser")
@RestController
public class SysUserController {

    @Autowired
    private SysUserService sysUserService;

    @PostMapping("/login")
    public String login(LoginDTO loginDTO) {
        return sysUserService.login(loginDTO);
    }
}
