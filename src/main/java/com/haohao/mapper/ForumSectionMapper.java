package com.haohao.mapper;

import com.haohao.entity.po.ForumSection;
import com.haohao.entity.vo.SectionVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 板块Mapper接口
 *
 * @author haohao
 */
@Mapper
public interface ForumSectionMapper {

    /**
     * 根据ID查询板块
     */
    ForumSection selectById(@Param("id") Long id);

    /**
     * 查询所有板块列表
     */
    List<SectionVO> selectList(@Param("status") Integer status);

    /**
     * 插入板块
     */
    int insert(ForumSection section);

    /**
     * 更新板块
     */
    int updateById(ForumSection section);

    /**
     * 逻辑删除板块
     */
    int deleteById(@Param("id") Long id);

    /**
     * 增加帖子数量
     */
    int incrementPostCount(@Param("id") Long id);

    /**
     * 减少帖子数量
     */
    int decrementPostCount(@Param("id") Long id);
}
