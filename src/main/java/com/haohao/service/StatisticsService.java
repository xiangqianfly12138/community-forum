package com.haohao.service;

import com.haohao.entity.vo.*;

import java.util.List;

/**
 * 统计服务接口
 *
 * @author haohao
 */
public interface StatisticsService {

    /**
     * 获取总览统计数据
     *
     * @return 总览统计数据
     */
    OverviewStatisticsVO getOverviewStatistics();

    /**
     * 获取用户统计数据
     *
     * @return 用户统计数据
     */
    UserStatisticsVO getUserStatistics();

    /**
     * 获取用户增长趋势
     *
     * @param days 天数
     * @return 趋势数据
     */
    List<TrendDataVO> getUserTrend(Integer days);

    /**
     * 获取帖子统计数据
     *
     * @return 帖子统计数据
     */
    PostStatisticsVO getPostStatistics();

    /**
     * 获取帖子增长趋势
     *
     * @param days 天数
     * @return 趋势数据
     */
    List<TrendDataVO> getPostTrend(Integer days);

    /**
     * 获取板块统计列表
     *
     * @return 板块统计列表
     */
    List<SectionStatisticsVO> getSectionStatistics();

    /**
     * 获取板块帖子趋势
     *
     * @param sectionId 板块ID
     * @param days      天数
     * @return 趋势数据
     */
    List<TrendDataVO> getSectionPostTrend(Long sectionId, Integer days);
}
