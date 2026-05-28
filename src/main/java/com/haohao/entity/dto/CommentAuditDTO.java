package com.haohao.entity.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 评论审核DTO
 *
 * @author haohao
 */
@Data
public class CommentAuditDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 评论ID */
    @NotNull(message = "评论ID不能为空")
    private Long commentId;

    /** 审核状态：1-通过 2-不通过 */
    @NotNull(message = "审核状态不能为空")
    private Integer auditStatus;

    /** 审核备注 */
    private String auditRemark;

    /** 违规类型 */
    private String violationType;
}
