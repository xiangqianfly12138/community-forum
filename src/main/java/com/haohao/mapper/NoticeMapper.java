package com.haohao.mapper;

import com.haohao.entity.po.Notice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface NoticeMapper {

    int insert(Notice notice);

    List<Notice> selectPage(@Param("offset") int offset,
                            @Param("limit") int limit,
                            @Param("keyword") String keyword,
                            @Param("type") Integer type);

    long count(@Param("keyword") String keyword,
               @Param("type") Integer type);

    Notice selectById(@Param("id") Long id);

    int update(Notice notice);

    int delete(@Param("id") Long id);
}

