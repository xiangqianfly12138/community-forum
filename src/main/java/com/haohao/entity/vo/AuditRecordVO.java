package com.haohao.entity.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 审核记录VO
 *
 * @author haohao
 */
@Data
public class AuditRecordVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 审核ID */
    private Long id;

    /** 目标ID */
    private Long targetId;

    /** 目标类型：1-帖子 2-评论 */
    private Integer targetType;

    /** 目标类型名称 */
    private String targetTypeName;

    /** 目标内容 */
    private String targetContent;

    /** 目标标题（帖子时有） */
    private String targetTitle;

    /** 作者ID */
    private Long authorId;

    /** 作者昵称 */
    private String authorNickname;

    /** 审核类型：1-自动审核 2-人工审核 */
    private Integer auditType;

    /** 审核类型名称 */
    private String auditTypeName;

    /** 审核人ID */
    private Long auditUserId;

    /** 审核人昵称 */
    private String auditUserNickname;

    /** 审核结果：0-待审核 1-通过 2-不通过 */
    private Integer auditStatus;

    /** 审核状态名称 */
    private String auditStatusName;

    /** 审核备注 */
    private String auditRemark;

    /** 违规类型 */
    private String violationType;

    /** 创建时间 */
    private LocalDateTime createTime;
}
