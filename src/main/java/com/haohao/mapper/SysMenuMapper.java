package com.haohao.mapper;

import com.haohao.entity.po.SysMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 菜单权限Mapper接口
 *
 * @author haohao
 */
@Mapper
public interface SysMenuMapper {

    /**
     * 根据ID查询菜单
     */
    SysMenu selectById(@Param("id") Long id);

    /**
     * 查询用户的权限标识列表
     */
    List<String> selectPermsByUserId(@Param("userId") Long userId);

    /**
     * 查询用户的菜单列表
     */
    List<SysMenu> selectMenusByUserId(@Param("userId") Long userId);

    /**
     * 根据角色ID查询菜单列表
     */
    List<SysMenu> selectMenusByRoleId(@Param("roleId") Long roleId);

    /**
     * 查询所有菜单
     */
    List<SysMenu> selectList();

    /**
     * 插入菜单
     */
    int insert(SysMenu menu);

    /**
     * 更新菜单
     */
    int updateById(SysMenu menu);

    /**
     * 删除菜单
     */
    int deleteById(@Param("id") Long id);
}
