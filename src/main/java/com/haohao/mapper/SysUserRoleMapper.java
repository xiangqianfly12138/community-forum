package com.haohao.mapper;

import com.haohao.entity.po.SysUserRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户角色关联Mapper接口
 *
 * @author haohao
 */
@Mapper
public interface SysUserRoleMapper {

    /**
     * 插入用户角色关联
     */
    int insert(SysUserRole userRole);

    /**
     * 批量插入用户角色关联
     */
    int batchInsert(@Param("list") List<SysUserRole> list);

    /**
     * 根据用户ID删除
     */
    int deleteByUserId(@Param("userId") Long userId);

    /**
     * 根据用户ID查询角色ID列表
     */
    List<Long> selectRoleIdsByUserId(@Param("userId") Long userId);
}
