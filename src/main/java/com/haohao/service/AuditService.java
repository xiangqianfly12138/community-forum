package com.haohao.service;

import com.haohao.entity.dto.AuditQueryDTO;
import com.haohao.entity.dto.CommentAuditDTO;
import com.haohao.entity.vo.AuditRecordVO;
import com.haohao.entity.vo.PageVO;

/**
 * 审核服务接口
 *
 * @author haohao
 */
public interface AuditService {

    /**
     * 审核评论
     *
     * @param userId   审核人ID
     * @param auditDTO 审核信息
     */
    void auditComment(Long userId, CommentAuditDTO auditDTO);

    /**
     * 审核帖子（记录审核日志）
     *
     * @param userId      审核人ID
     * @param postId      帖子ID
     * @param auditStatus 审核状态
     * @param auditRemark 审核备注
     */
    void auditPost(Long userId, Long postId, Integer auditStatus, String auditRemark);

    /**
     * 自动审核内容（敏感词检测）
     *
     * @param content    内容
     * @param targetId   目标ID
     * @param targetType 目标类型：1-帖子 2-评论
     * @return 是否通过审核
     */
    boolean autoAudit(String content, Long targetId, Integer targetType);

    /**
     * 分页查询审核记录
     *
     * @param queryDTO 查询条件
     * @return 审核记录列表
     */
    PageVO<AuditRecordVO> getAuditRecords(AuditQueryDTO queryDTO);

    /**
     * 获取待审核数量
     *
     * @param targetType 目标类型：1-帖子 2-评论
     * @return 待审核数量
     */
    Long getPendingCount(Integer targetType);
}
