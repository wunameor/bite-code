package com.wunamor.system.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.wunamor.common.core.domain.entity.BaseDO;
import java.io.Serializable;
import lombok.Data;

/**
 * 后台管理员表
 * @TableName tb_sys_user
 */
@TableName(value ="tb_sys_user")
@Data
public class SysUserDO extends BaseDO implements Serializable {
    /**
     * id（主键）
     */
    @TableId
    private Long userId;

    /**
     * 管理员名称
     */
    private String userName;

    /**
     * 密码哈希（BCrypt），禁止存明文
     */
    private String password;

    /**
     * 状态：1 启用，0 禁用
     */
    private Integer status;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}