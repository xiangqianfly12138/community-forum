package com.haohao.entity.po;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 角色与菜单关联
 */
@Data
public class SysRoleMenu implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 角色ID */
    private Long roleId;

    /** 菜单ID */
    private Long menuId;
}

