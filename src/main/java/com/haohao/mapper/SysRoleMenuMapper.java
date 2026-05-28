package com.haohao.mapper;

import com.haohao.entity.po.SysRoleMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色菜单关联Mapper
 */
@Mapper
public interface SysRoleMenuMapper {

    /**
     * 根据角色ID查询菜单ID列表
     */
    List<Long> selectMenuIdsByRoleId(@Param("roleId") Long roleId);

    /**
     * 根据角色ID删除
     */
    int deleteByRoleId(@Param("roleId") Long roleId);

    /**
     * 批量插入
     */
    int batchInsert(@Param("list") List<SysRoleMenu> list);
}

