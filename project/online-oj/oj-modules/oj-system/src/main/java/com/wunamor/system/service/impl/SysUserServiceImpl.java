package com.wunamor.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wunamor.common.core.domain.BaseDO;
import com.wunamor.system.domain.dto.LoginDTO;
import com.wunamor.system.domain.entity.SysUserDO;
import com.wunamor.system.service.SysUserService;
import com.wunamor.system.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
* @author Study
* @description 针对表【tb_sys_user(后台管理员表)】的数据库操作Service实现
* @createDate 2026-12-14 20:33:47
*/
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUserDO>
    implements SysUserService{

    @Autowired
    private SysUserMapper sysUserMapper;

    @Override
    public String login(LoginDTO loginDTO) {
        SysUserDO sysUserDO = selectByName(loginDTO.getUserName());
        if (sysUserDO != null && !sysUserDO.getPassword().equals(loginDTO.getPassword())) {
            // 这里应该是抛异常
        }

        // 生成令牌
        return "";
    }


    private SysUserDO selectByName(String name) {
        return sysUserMapper.selectOne(new LambdaQueryWrapper<SysUserDO>()
                .select(SysUserDO::getUserId, SysUserDO::getUserName, SysUserDO::getPassword, BaseDO::getCreateBy, BaseDO::getCreateTime)
                .eq(SysUserDO::getUserName, name)
        );
    }
}




