package com.haohao.entity.po;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 审核记录实体类
 *
 * @author haohao
 */
@Data
public class ForumAudit implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 审核ID */
    private Long id;

    /** 目标ID */
    private Long targetId;

    /** 目标类型：1-帖子 2-评论 */
    private Integer targetType;

    /** 审核类型：1-自动审核 2-人工审核 */
    private Integer auditType;

    /** 审核人ID */
    private Long auditUserId;

    /** 审核结果：0-待审核 1-通过 2-不通过 */
    private Integer auditStatus;

    /** 审核备注 */
    private String auditRemark;

    /** 违规类型 */
    private String violationType;

    /** 创建时间 */
    private LocalDateTime createTime;
}
