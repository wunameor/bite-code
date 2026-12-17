package com.wunamor.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wunamor.common.core.domain.BaseDO;
import com.wunamor.common.core.enums.ResultCodeEnum;
import com.wunamor.common.core.exception.BizException;
import com.wunamor.common.security.domain.LoginUser;
import com.wunamor.common.security.enums.UserIdentity;
import com.wunamor.common.security.utils.BCryptUtils;
import com.wunamor.common.security.web.service.TokenService;
import com.wunamor.system.domain.dto.LoginDTO;
import com.wunamor.system.domain.entity.SysUserDO;
import com.wunamor.system.mapper.SysUserMapper;
import com.wunamor.system.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 后台管理员服务实现。
 *
 * @author Study
 * @description 针对表【tb_sys_user(后台管理员表)】的数据库操作Service实现
 */
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUserDO>
        implements SysUserService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private TokenService tokenService;

    /**
     * 管理员登录。
     *
     * <p>校验用户存在、账号启用和 BCrypt 密码后，签发管理员身份 JWT，
     * 并把登录用户信息写入 Redis。
     *
     * @param loginDTO 登录请求
     * @return JWT 令牌
     */
    @Override
    public String login(LoginDTO loginDTO) {
        SysUserDO sysUserDO = selectByName(loginDTO.getUserName());
        if (sysUserDO == null) {
            throw new BizException(ResultCodeEnum.FAILED_USER_NOT_EXISTS);
        }
        if (Integer.valueOf(0).equals(sysUserDO.getStatus())) {
            throw new BizException(ResultCodeEnum.FAILED_USER_BANNED);
        }
        if (!BCryptUtils.matchesPassword(loginDTO.getPassword(), sysUserDO.getPassword())) {
            throw new BizException(ResultCodeEnum.FAILED_LOGIN);
        }

        // 组装公共登录用户，后续普通用户登录也使用同一模型
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(sysUserDO.getUserId());
        loginUser.setUserName(sysUserDO.getUserName());
        loginUser.setIdentity(UserIdentity.ADMIN.getValue());
        loginUser.setLoginTime(LocalDateTime.now());
        return tokenService.createToken(loginUser);
    }

    /**
     * 根据管理员名称查询登录所需字段。
     *
     * @param name 管理员名称
     * @return 管理员记录；不存在返回 null
     */
    private SysUserDO selectByName(String name) {
        return sysUserMapper.selectOne(new LambdaQueryWrapper<SysUserDO>()
                .select(SysUserDO::getUserId, SysUserDO::getUserName, SysUserDO::getPassword,
                        SysUserDO::getStatus, BaseDO::getCreateBy, BaseDO::getCreateTime)
                .eq(SysUserDO::getUserName, name));
    }
}
