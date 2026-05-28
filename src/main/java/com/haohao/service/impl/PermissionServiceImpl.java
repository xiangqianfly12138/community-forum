package com.haohao.service.impl;

import com.haohao.common.Constants;
import com.haohao.entity.po.SysMenu;
import com.haohao.entity.po.SysRole;
import com.haohao.entity.po.SysRoleMenu;
import com.haohao.exception.BusinessException;
import com.haohao.mapper.SysMenuMapper;
import com.haohao.mapper.SysRoleMapper;
import com.haohao.mapper.SysRoleMenuMapper;
import org.springframework.data.redis.core.RedisTemplate;
import com.haohao.service.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 权限管理
 */
@Service
@RequiredArgsConstructor
public class PermissionServiceImpl implements PermissionService {

    private final SysRoleMapper roleMapper;
    private final SysMenuMapper menuMapper;
    private final SysRoleMenuMapper roleMenuMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public List<SysRole> listManageableRoles() {
        List<SysRole> roles = roleMapper.selectList();
        if (CollectionUtils.isEmpty(roles)) {
            return new ArrayList<>();
        }
        List<SysRole> result = new ArrayList<>();
        for (SysRole role : roles) {
            if (Constants.ROLE_ADMIN.equals(role.getRoleKey())) {
                continue;
            }
            if (role.getStatus() != null && !Constants.STATUS_NORMAL.equals(role.getStatus())) {
                continue;
            }
            result.add(role);
        }
        return result;
    }

    @Override
    public List<SysMenu> listAllMenus() {
        return menuMapper.selectList();
    }

    @Override
    public List<Long> getMenuIdsByRoleId(Long roleId) {
        return roleMenuMapper.selectMenuIdsByRoleId(roleId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRoleMenus(Long operatorId, Long roleId, List<Long> menuIds) {
        SysRole target = roleMapper.selectById(roleId);
        if (target == null) {
            throw new BusinessException("角色不存在");
        }
        if (Constants.ROLE_ADMIN.equals(target.getRoleKey())) {
            throw new BusinessException("不可修改超级管理员权限");
        }
        if (target.getStatus() != null && !Constants.STATUS_NORMAL.equals(target.getStatus())) {
            throw new BusinessException("角色已被禁用");
        }

        // 去重
        Set<Long> uniqueMenuIds = new HashSet<>();
        if (menuIds != null) {
            uniqueMenuIds.addAll(menuIds);
        }

        // 重置后重新绑定
        roleMenuMapper.deleteByRoleId(roleId);

        if (uniqueMenuIds.isEmpty()) {
            clearUserAuthCache();
            return;
        }
        List<SysRoleMenu> relations = new ArrayList<>();
        for (Long menuId : uniqueMenuIds) {
            SysRoleMenu relation = new SysRoleMenu();
            relation.setRoleId(roleId);
            relation.setMenuId(menuId);
            relations.add(relation);
        }
        roleMenuMapper.batchInsert(relations);
        clearUserAuthCache();
    }

    /**
     * 清理所有用户的菜单/权限缓存
     */
    private void clearUserAuthCache() {
        var menuKeys = redisTemplate.keys(com.haohao.common.CacheConstants.USER_MENU_KEY + "*");
        if (menuKeys != null && !menuKeys.isEmpty()) {
            redisTemplate.delete(menuKeys);
        }
        var permKeys = redisTemplate.keys(com.haohao.common.CacheConstants.USER_PERM_KEY + "*");
        if (permKeys != null && !permKeys.isEmpty()) {
            redisTemplate.delete(permKeys);
        }
    }
}

