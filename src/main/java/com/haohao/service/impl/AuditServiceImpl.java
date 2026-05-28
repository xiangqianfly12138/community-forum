package com.haohao.service.impl;

import com.haohao.common.Constants;
import com.haohao.common.ResultCode;
import com.haohao.entity.dto.AuditQueryDTO;
import com.haohao.entity.dto.CommentAuditDTO;
import com.haohao.entity.po.ForumAudit;
import com.haohao.entity.po.ForumComment;
import com.haohao.entity.po.ForumPost;
import com.haohao.entity.vo.AuditRecordVO;
import com.haohao.entity.vo.PageVO;
import com.haohao.exception.BusinessException;
import com.haohao.mapper.ForumAuditMapper;
import com.haohao.mapper.ForumCommentMapper;
import com.haohao.mapper.ForumPostMapper;
import com.haohao.service.AuditService;
import com.haohao.service.NotificationService;
import com.haohao.service.SensitiveWordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 审核服务实现类
 *
 * @author haohao
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditServiceImpl implements AuditService {

    private final ForumAuditMapper auditMapper;
    private final ForumPostMapper postMapper;
    private final ForumCommentMapper commentMapper;
    private final SensitiveWordService sensitiveWordService;
    private final NotificationService notificationService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditComment(Long userId, CommentAuditDTO auditDTO) {
        // 检查评论是否存在
        ForumComment comment = commentMapper.selectById(auditDTO.getCommentId());
        if (comment == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST, "评论不存在");
        }

        // 更新评论审核状态
        ForumComment update = new ForumComment();
        update.setId(auditDTO.getCommentId());
        update.setAuditStatus(auditDTO.getAuditStatus());
        commentMapper.updateById(update);

        // 记录审核日志
        ForumAudit audit = new ForumAudit();
        audit.setTargetId(auditDTO.getCommentId());
        audit.setTargetType(2); // 2-评论
        audit.setAuditType(2); // 2-人工审核
        audit.setAuditUserId(userId);
        audit.setAuditStatus(auditDTO.getAuditStatus());
        audit.setAuditRemark(auditDTO.getAuditRemark());
        audit.setViolationType(auditDTO.getViolationType());
        audit.setCreateTime(LocalDateTime.now());
        auditMapper.insert(audit);

        // 审核拒绝时发送系统通知
        if (auditDTO.getAuditStatus() != null && auditDTO.getAuditStatus() == 2) {
            String reason = auditDTO.getAuditRemark() != null ? auditDTO.getAuditRemark() : "评论审核未通过";
            String content = "评论「" + abbreviate(comment.getContent(), 20) + "」审核未通过，原因：" + reason;
            notificationService.sendAuditRejectNotification(comment.getUserId(), 2, auditDTO.getCommentId(), content);
        }

        log.info("评论审核完成, commentId: {}, auditStatus: {}", auditDTO.getCommentId(), auditDTO.getAuditStatus());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditPost(Long userId, Long postId, Integer auditStatus, String auditRemark) {
        // 检查帖子是否存在
        ForumPost post = postMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST, "帖子不存在");
        }

        // 更新帖子审核状态
        postMapper.updateAuditStatus(postId, auditStatus, auditRemark);

        // 记录审核日志
        ForumAudit audit = new ForumAudit();
        audit.setTargetId(postId);
        audit.setTargetType(1); // 1-帖子
        audit.setAuditType(2); // 2-人工审核
        audit.setAuditUserId(userId);
        audit.setAuditStatus(auditStatus);
        audit.setAuditRemark(auditRemark);
        audit.setCreateTime(LocalDateTime.now());
        auditMapper.insert(audit);

        // 审核拒绝时发送系统通知
        if (auditStatus != null && auditStatus == 2) {
            String reason = auditRemark != null ? auditRemark : "帖子审核未通过";
            String content = "帖子《" + post.getTitle() + "》审核未通过，原因：" + reason;
            notificationService.sendAuditRejectNotification(post.getUserId(), 1, postId, content);
        }

        log.info("帖子审核完成, postId: {}, auditStatus: {}", postId, auditStatus);
    }

    private String abbreviate(String text, int max) {
        if (text == null) return "";
        String plain = text.replaceAll("<[^>]+>", "").replaceAll("\\s+", " ").trim();
        if (plain.length() <= max) return plain;
        return plain.substring(0, max) + "...";
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean autoAudit(String content, Long targetId, Integer targetType) {
        // 检测敏感词
        List<String> sensitiveWords = sensitiveWordService.detectSensitiveWords(content);

        boolean passed = sensitiveWords.isEmpty();
        Integer auditStatus = passed ? Constants.AUDIT_PASS : Constants.AUDIT_REJECT;

        // 记录审核日志
        ForumAudit audit = new ForumAudit();
        audit.setTargetId(targetId);
        audit.setTargetType(targetType);
        audit.setAuditType(1); // 1-自动审核
        audit.setAuditStatus(auditStatus);
        audit.setCreateTime(LocalDateTime.now());

        if (!passed) {
            audit.setViolationType("敏感词");
            audit.setAuditRemark("检测到敏感词: " + String.join(", ", sensitiveWords));
        } else {
            audit.setAuditRemark("自动审核通过");
        }

        auditMapper.insert(audit);

        log.info("自动审核完成, targetId: {}, targetType: {}, passed: {}", targetId, targetType, passed);
        return passed;
    }

    @Override
    public PageVO<AuditRecordVO> getAuditRecords(AuditQueryDTO queryDTO) {
        // 计算分页参数
        int offset = (queryDTO.getPageNum() - 1) * queryDTO.getPageSize();
        queryDTO.setPageNum(offset);

        // 查询数据
        List<AuditRecordVO> records = auditMapper.selectList(queryDTO);
        Long total = auditMapper.selectCount(queryDTO);

        // 构建分页结果
        PageVO<AuditRecordVO> pageVO = new PageVO<>();
        pageVO.setList(records);
        pageVO.setTotal(total);
        pageVO.setPageNum(queryDTO.getPageNum());
        pageVO.setPageSize(queryDTO.getPageSize());
        pageVO.setPages((int) Math.ceil((double) total / queryDTO.getPageSize()));

        return pageVO;
    }

    @Override
    public Long getPendingCount(Integer targetType) {
        AuditQueryDTO queryDTO = new AuditQueryDTO();
        queryDTO.setTargetType(targetType);
        queryDTO.setAuditStatus(Constants.AUDIT_PENDING);
        if (targetType == 1) {
            return auditMapper.selectPostCount(queryDTO);
        } else if (targetType == 2) {
            return auditMapper.selectCommentCount(queryDTO);
        }
        return 0L;
    }
}
