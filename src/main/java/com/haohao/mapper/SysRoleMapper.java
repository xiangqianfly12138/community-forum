package com.haohao.mapper;

import com.haohao.entity.po.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色Mapper接口
 *
 * @author haohao
 */
@Mapper
public interface SysRoleMapper {

    /**
     * 根据ID查询角色
     */
    SysRole selectById(@Param("id") Long id);

    /**
     * 根据角色标识查询角色
     */
    SysRole selectByRoleKey(@Param("roleKey") String roleKey);

    /**
     * 查询用户的角色列表
     */
    List<SysRole> selectRolesByUserId(@Param("userId") Long userId);

    /**
     * 查询用户的角色标识列表
     */
    List<String> selectRoleKeysByUserId(@Param("userId") Long userId);

    /**
     * 查询所有角色
     */
    List<SysRole> selectList();

    /**
     * 插入角色
     */
    int insert(SysRole role);

    /**
     * 更新角色
     */
    int updateById(SysRole role);

    /**
     * 删除角色
     */
    int deleteById(@Param("id") Long id);
}
