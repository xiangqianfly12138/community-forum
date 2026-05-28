package com.haohao.controller;

import com.haohao.common.Result;
import com.haohao.entity.vo.*;
import com.haohao.service.StatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 数据统计控制器
 *
 * @author haohao
 */
@Slf4j
@RestController
@RequestMapping("/admin/statistics")
@RequiredArgsConstructor
@Tag(name = "数据统计", description = "数据统计分析接口")
@PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
public class StatisticsController {

    private final StatisticsService statisticsService;

    /**
     * 获取总览统计数据
     */
    @Operation(summary = "获取总览统计数据")
    @GetMapping("/overview")
    public Result<OverviewStatisticsVO> getOverviewStatistics() {
        OverviewStatisticsVO statistics = statisticsService.getOverviewStatistics();
        return Result.success(statistics);
    }

    // ==================== 用户统计 ====================

    /**
     * 获取用户统计数据
     */
    @Operation(summary = "获取用户统计数据")
    @GetMapping("/user")
    public Result<UserStatisticsVO> getUserStatistics() {
        UserStatisticsVO statistics = statisticsService.getUserStatistics();
        return Result.success(statistics);
    }

    /**
     * 获取用户增长趋势
     */
    @Operation(summary = "获取用户增长趋势")
    @GetMapping("/user/trend")
    public Result<List<TrendDataVO>> getUserTrend(
            @Parameter(description = "天数，默认7天") @RequestParam(required = false, defaultValue = "7") Integer days) {
        List<TrendDataVO> trend = statisticsService.getUserTrend(days);
        return Result.success(trend);
    }

    // ==================== 帖子统计 ====================

    /**
     * 获取帖子统计数据
     */
    @Operation(summary = "获取帖子统计数据")
    @GetMapping("/post")
    public Result<PostStatisticsVO> getPostStatistics() {
        PostStatisticsVO statistics = statisticsService.getPostStatistics();
        return Result.success(statistics);
    }

    /**
     * 获取帖子增长趋势
     */
    @Operation(summary = "获取帖子增长趋势")
    @GetMapping("/post/trend")
    public Result<List<TrendDataVO>> getPostTrend(
            @Parameter(description = "天数，默认7天") @RequestParam(required = false, defaultValue = "7") Integer days) {
        List<TrendDataVO> trend = statisticsService.getPostTrend(days);
        return Result.success(trend);
    }

    // ==================== 板块统计 ====================

    /**
     * 获取板块统计列表
     */
    @Operation(summary = "获取板块统计列表")
    @GetMapping("/section")
    public Result<List<SectionStatisticsVO>> getSectionStatistics() {
        List<SectionStatisticsVO> statistics = statisticsService.getSectionStatistics();
        return Result.success(statistics);
    }

    /**
     * 获取板块帖子趋势
     */
    @Operation(summary = "获取板块帖子趋势")
    @GetMapping("/section/{sectionId}/trend")
    public Result<List<TrendDataVO>> getSectionPostTrend(
            @PathVariable Long sectionId,
            @Parameter(description = "天数，默认7天") @RequestParam(required = false, defaultValue = "7") Integer days) {
        List<TrendDataVO> trend = statisticsService.getSectionPostTrend(sectionId, days);
        return Result.success(trend);
    }
}
