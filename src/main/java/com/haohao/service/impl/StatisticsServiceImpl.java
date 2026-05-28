package com.haohao.service.impl;

import com.haohao.entity.vo.*;
import com.haohao.mapper.StatisticsMapper;
import com.haohao.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 统计服务实现类
 *
 * @author haohao
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private final StatisticsMapper statisticsMapper;

    @Override
    public OverviewStatisticsVO getOverviewStatistics() {
        OverviewStatisticsVO overview = new OverviewStatisticsVO();

        // 用户统计
        UserStatisticsVO userStats = getUserStatistics();
        overview.setUserStats(userStats);

        // 帖子统计
        PostStatisticsVO postStats = getPostStatistics();
        overview.setPostStats(postStats);

        // 今日数据
        Map<String, Long> todayData = new HashMap<>();
        todayData.put("newUsers", userStats.getTodayNewUsers());
        todayData.put("newPosts", postStats.getTodayNewPosts());
        todayData.put("totalViews", statisticsMapper.countTotalViews());
        todayData.put("totalComments", statisticsMapper.countTotalComments());
        overview.setTodayData(todayData);

        // 本周数据
        Map<String, Long> weekData = new HashMap<>();
        weekData.put("newUsers", userStats.getWeekNewUsers());
        weekData.put("newPosts", postStats.getWeekNewPosts());
        overview.setWeekData(weekData);

        return overview;
    }

    @Override
    public UserStatisticsVO getUserStatistics() {
        UserStatisticsVO stats = new UserStatisticsVO();
        stats.setTotalUsers(statisticsMapper.countTotalUsers());
        stats.setTodayNewUsers(statisticsMapper.countTodayNewUsers());
        stats.setWeekNewUsers(statisticsMapper.countWeekNewUsers());
        stats.setMonthNewUsers(statisticsMapper.countMonthNewUsers());
        stats.setActiveUsers(statisticsMapper.countActiveUsers());
        stats.setDisabledUsers(statisticsMapper.countDisabledUsers());
        return stats;
    }

    @Override
    public List<TrendDataVO> getUserTrend(Integer days) {
        if (days == null || days <= 0) {
            days = 7; // 默认7天
        }
        return statisticsMapper.selectUserTrend(days);
    }

    @Override
    public PostStatisticsVO getPostStatistics() {
        PostStatisticsVO stats = new PostStatisticsVO();
        stats.setTotalPosts(statisticsMapper.countTotalPosts());
        stats.setTodayNewPosts(statisticsMapper.countTodayNewPosts());
        stats.setWeekNewPosts(statisticsMapper.countWeekNewPosts());
        stats.setMonthNewPosts(statisticsMapper.countMonthNewPosts());
        stats.setPendingPosts(statisticsMapper.countPendingPosts());
        stats.setEssencePosts(statisticsMapper.countEssencePosts());
        stats.setTopPosts(statisticsMapper.countTopPosts());
        stats.setTotalViews(statisticsMapper.countTotalViews());
        stats.setTotalComments(statisticsMapper.countTotalComments());
        stats.setTotalLikes(statisticsMapper.countTotalLikes());
        return stats;
    }

    @Override
    public List<TrendDataVO> getPostTrend(Integer days) {
        if (days == null || days <= 0) {
            days = 7; // 默认7天
        }
        return statisticsMapper.selectPostTrend(days);
    }

    @Override
    public List<SectionStatisticsVO> getSectionStatistics() {
        return statisticsMapper.selectSectionStatistics();
    }

    @Override
    public List<TrendDataVO> getSectionPostTrend(Long sectionId, Integer days) {
        if (days == null || days <= 0) {
            days = 7; // 默认7天
        }
        return statisticsMapper.selectSectionPostTrend(sectionId, days);
    }
}
