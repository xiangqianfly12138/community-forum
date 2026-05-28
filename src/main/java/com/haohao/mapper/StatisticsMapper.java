package com.haohao.mapper;

import com.haohao.entity.vo.SectionStatisticsVO;
import com.haohao.entity.vo.TrendDataVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 统计Mapper接口
 *
 * @author haohao
 */
@Mapper
public interface StatisticsMapper {

    // ==================== 用户统计 ====================

    /**
     * 统计总用户数
     */
    Long countTotalUsers();

    /**
     * 统计今日新增用户数
     */
    Long countTodayNewUsers();

    /**
     * 统计本周新增用户数
     */
    Long countWeekNewUsers();

    /**
     * 统计本月新增用户数
     */
    Long countMonthNewUsers();

    /**
     * 统计活跃用户数（近7天有登录）
     */
    Long countActiveUsers();

    /**
     * 统计禁用用户数
     */
    Long countDisabledUsers();

    /**
     * 查询用户增长趋势
     */
    List<TrendDataVO> selectUserTrend(@Param("days") Integer days);

    // ==================== 帖子统计 ====================

    /**
     * 统计总帖子数
     */
    Long countTotalPosts();

    /**
     * 统计今日新增帖子数
     */
    Long countTodayNewPosts();

    /**
     * 统计本周新增帖子数
     */
    Long countWeekNewPosts();

    /**
     * 统计本月新增帖子数
     */
    Long countMonthNewPosts();

    /**
     * 统计待审核帖子数
     */
    Long countPendingPosts();

    /**
     * 统计精华帖数
     */
    Long countEssencePosts();

    /**
     * 统计置顶帖数
     */
    Long countTopPosts();

    /**
     * 统计总浏览量
     */
    Long countTotalViews();

    /**
     * 统计总评论数
     */
    Long countTotalComments();

    /**
     * 统计总点赞数
     */
    Long countTotalLikes();

    /**
     * 查询帖子增长趋势
     */
    List<TrendDataVO> selectPostTrend(@Param("days") Integer days);

    // ==================== 板块统计 ====================

    /**
     * 查询板块统计列表
     */
    List<SectionStatisticsVO> selectSectionStatistics();

    /**
     * 查询板块帖子趋势
     */
    List<TrendDataVO> selectSectionPostTrend(@Param("sectionId") Long sectionId, @Param("days") Integer days);
}
