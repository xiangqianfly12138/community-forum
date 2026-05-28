package com.haohao.service;

import com.haohao.entity.po.SysMenu;
import com.haohao.entity.po.SysRole;

import java.util.List;

/**
 * 权限管理服务
 */
public interface PermissionService {

    /**
     * 可管理的角色列表（不含超级管理员）
     */
    List<SysRole> listManageableRoles();

    /**
     * 全部菜单
     */
    List<SysMenu> listAllMenus();

    /**
     * 指定角色的菜单ID列表
     */
    List<Long> getMenuIdsByRoleId(Long roleId);

    /**
     * 更新指定角色的菜单权限
     */
    void updateRoleMenus(Long operatorId, Long roleId, List<Long> menuIds);
}

