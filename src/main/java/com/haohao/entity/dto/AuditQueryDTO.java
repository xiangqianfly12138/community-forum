package com.haohao.entity.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 审核查询DTO
 *
 * @author haohao
 */
@Data
public class AuditQueryDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 目标类型：1-帖子 2-评论 */
    private Integer targetType;

    /** 审核状态：0-待审核 1-通过 2-不通过 */
    private Integer auditStatus;

    /** 审核类型：1-自动审核 2-人工审核 */
    private Integer auditType;

    /** 关键词 */
    private String keyword;

    /** 开始时间 */
    private String startTime;

    /** 结束时间 */
    private String endTime;

    /** 页码 */
    private Integer pageNum = 1;

    /** 每页数量 */
    private Integer pageSize = 10;
}
