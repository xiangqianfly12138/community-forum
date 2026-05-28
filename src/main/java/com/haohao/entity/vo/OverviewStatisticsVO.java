package com.haohao.entity.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Map;

/**
 * 总览统计VO
 *
 * @author haohao
 */
@Data
public class OverviewStatisticsVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 用户统计 */
    private UserStatisticsVO userStats;

    /** 帖子统计 */
    private PostStatisticsVO postStats;

    /** 今日数据 */
    private Map<String, Long> todayData;

    /** 本周数据 */
    private Map<String, Long> weekData;
}
