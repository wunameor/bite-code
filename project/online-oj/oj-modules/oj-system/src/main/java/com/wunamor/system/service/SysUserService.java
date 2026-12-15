package com.wunamor.system.service;

import com.wunamor.system.domain.dto.LoginDTO;
import com.wunamor.system.domain.entity.SysUserDO;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author Study
* @description 针对表【tb_sys_user(后台管理员表)】的数据库操作Service
* @createDate 2026-12-14 20:33:47
*/
public interface SysUserService extends IService<SysUserDO> {

    /**
     * 管理员用户登录
     * @param loginDTO
     * @return
     */
    String login(LoginDTO loginDTO);
}
