package com.haohao.entity.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 用户统计VO
 *
 * @author haohao
 */
@Data
public class UserStatisticsVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 总用户数 */
    private Long totalUsers;

    /** 今日新增用户数 */
    private Long todayNewUsers;

    /** 本周新增用户数 */
    private Long weekNewUsers;

    /** 本月新增用户数 */
    private Long monthNewUsers;

    /** 活跃用户数（近7天有登录） */
    private Long activeUsers;

    /** 禁用用户数 */
    private Long disabledUsers;
}
