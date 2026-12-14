package com.wunamor.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wunamor.system.domain.entity.SysUserDO;
import com.wunamor.system.service.SysUserService;
import com.wunamor.system.mapper.SysUserMapper;
import org.springframework.stereotype.Service;

/**
* @author Study
* @description 针对表【tb_sys_user(后台管理员表)】的数据库操作Service实现
* @createDate 2026-12-14 20:33:47
*/
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUserDO>
    implements SysUserService{

}




