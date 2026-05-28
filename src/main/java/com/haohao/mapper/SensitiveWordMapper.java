package com.haohao.mapper;

import com.haohao.entity.po.SensitiveWord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 敏感词Mapper接口
 *
 * @author haohao
 */
@Mapper
public interface SensitiveWordMapper {

    /**
     * 根据ID查询
     */
    SensitiveWord selectById(@Param("id") Long id);

    /**
     * 查询所有启用的敏感词
     */
    List<SensitiveWord> selectAllEnabled();

    /**
     * 查询所有敏感词
     */
    List<SensitiveWord> selectAll(@Param("status") Integer status);

    /**
     * 插入敏感词
     */
    int insert(SensitiveWord sensitiveWord);

    /**
     * 更新敏感词
     */
    int updateById(SensitiveWord sensitiveWord);

    /**
     * 删除敏感词
     */
    int deleteById(@Param("id") Long id);

    /**
     * 批量导入敏感词
     */
    int batchInsert(@Param("list") List<SensitiveWord> list);
}
