package com.haohao.service.impl;

import com.haohao.common.Constants;
import com.haohao.common.ResultCode;
import com.haohao.entity.dto.CommentCreateDTO;
import com.haohao.entity.po.ForumComment;
import com.haohao.entity.po.ForumPost;
import com.haohao.entity.vo.CommentVO;
import com.haohao.entity.vo.PageVO;
import com.haohao.exception.BusinessException;
import com.haohao.mapper.ForumCommentMapper;
import com.haohao.mapper.ForumPostMapper;
import com.haohao.service.CommentService;
import com.haohao.service.NotificationService;
import com.haohao.service.SensitiveWordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 评论服务实现类
 *
 * @author haohao
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final ForumCommentMapper commentMapper;
    private final ForumPostMapper postMapper;
    private final NotificationService notificationService;
    private final SensitiveWordService sensitiveWordService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createComment(Long userId, CommentCreateDTO createDTO, String clientIp) {
        // 校验帖子是否存在
        ForumPost post = postMapper.selectById(createDTO.getPostId());
        if (post == null) {
            throw new BusinessException("帖子不存在");
        }

        // 如果是回复评论，校验父评论是否存在
        ForumComment parentComment = null;
        if (createDTO.getParentId() != null && createDTO.getParentId() > 0) {
            parentComment = commentMapper.selectById(createDTO.getParentId());
            if (parentComment == null) {
                throw new BusinessException("回复的评论不存在");
            }
        }

        // 创建评论（先做敏感词脱敏，避免存库原文）
        String filteredContent = sensitiveWordService.replaceSensitiveWords(createDTO.getContent(), "*");

        // 创建评论
        ForumComment comment = new ForumComment();
        comment.setPostId(createDTO.getPostId());
        comment.setUserId(userId);
        comment.setParentId(createDTO.getParentId() != null ? createDTO.getParentId() : 0L);
        comment.setReplyUserId(createDTO.getReplyUserId());
        comment.setContent(filteredContent);
        comment.setLikeCount(0);
        comment.setAuditStatus(Constants.AUDIT_PASS); // 默认审核通过，可改为待审核
        comment.setStatus(Constants.STATUS_NORMAL);
        comment.setCreateTime(LocalDateTime.now());
        comment.setUpdateTime(LocalDateTime.now());
        comment.setDeleted(Constants.NOT_DELETED);

        comment.setIp(clientIp); // 设置客户端IP地址
        commentMapper.insert(comment);

        // 更新帖子评论数
        postMapper.updateCommentCount(createDTO.getPostId(), 1);

        // 发送通知
        if (parentComment != null) {
            // 回复评论：只通知被回复的人（replyUserId），不再冒泡父评论作者
            Long notifyUserId = createDTO.getReplyUserId();
            if (notifyUserId != null && notifyUserId > 0) {
                // targetId 为当前回复的评论ID，targetType=2
                notificationService.sendCommentNotification(userId, notifyUserId,
                        comment.getId(), 2, createDTO.getContent());
            } else {
                log.warn("回复评论缺少 replyUserId，不发送通知。commentId={}, parentId={}", comment.getId(), parentComment.getId());
            }
        } else {
            // 评论帖子，通知帖子作者
            notificationService.sendCommentNotification(userId, post.getUserId(), 
                    createDTO.getPostId(), 1, createDTO.getContent());
        }

        log.info("评论创建成功, commentId: {}, postId: {}", comment.getId(), createDTO.getPostId());
        return comment.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteComment(Long userId, Long commentId) {
        ForumComment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }

        // 校验是否是评论作者
        if (!comment.getUserId().equals(userId)) {
            throw new BusinessException("无权删除他人的评论");
        }

        commentMapper.deleteById(commentId);

        // 更新帖子评论数
        postMapper.updateCommentCount(comment.getPostId(), -1);

        log.info("评论删除成功, commentId: {}", commentId);
    }

    @Override
    public PageVO<CommentVO> getPostComments(Long postId, Long userId, Integer pageNum, Integer pageSize) {
        int offset = (pageNum - 1) * pageSize;
        // 查询一级评论(分页)
        List<CommentVO> comments = commentMapper.selectByPostId(postId, offset, pageSize);
        Long total = commentMapper.selectTopCommentCount(postId);

        // 处理IP归属地和子评论数量 + 敏感词脱敏
        for (CommentVO comment : comments) {
            comment.setContent(sensitiveWordService.replaceSensitiveWords(comment.getContent(), "*"));
            // IP归属地（简化处理，只显示前缀）
            if (comment.getIp() != null && !comment.getIp().isEmpty()) {
                comment.setIpLocation(getIpLocation(comment.getIp()));
            }
            // 子评论默认不加载，前端展开时单独请求
            comment.setChildren(new ArrayList<>());
            comment.setLiked(false); // TODO: 查询点赞状态
        }

        return new PageVO<>(pageNum, pageSize, total, comments);
    }

    @Override
    public PageVO<CommentVO> getChildComments(Long commentId, Integer pageNum, Integer pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<CommentVO> children = commentMapper.selectByParentId(commentId, offset, pageSize);
        Long total = commentMapper.selectReplyCount(commentId);

        // 处理IP归属地 + 敏感词脱敏
        for (CommentVO child : children) {
            child.setContent(sensitiveWordService.replaceSensitiveWords(child.getContent(), "*"));
            if (child.getIp() != null && !child.getIp().isEmpty()) {
                child.setIpLocation(getIpLocation(child.getIp()));
            }
        }

        return new PageVO<>(pageNum, pageSize, total, children);
    }

    /**
     * 获取IP归属地（简化处理）
     */
    private String getIpLocation(String ip) {
        if (ip == null || ip.isEmpty()) {
            return "未知";
        }
        // 简化处理：显示IP前缀，实际项目可以接入IP归属地查询服务
        if (ip.startsWith("192.168.") || ip.startsWith("10.") || ip.startsWith("127.")) {
            return "局域网";
        }
        return "IP属地";
    }

    @Override
    public List<CommentVO> getUserComments(Long userId) {
        List<CommentVO> list = commentMapper.selectByUserId(userId);
        if (list != null) {
            for (CommentVO vo : list) {
                vo.setContent(sensitiveWordService.replaceSensitiveWords(vo.getContent(), "*"));
            }
        }
        return list;
    }

    @Override
    public PageVO<CommentVO> getAdminCommentList(String keyword, Integer auditStatus, Integer pageNum, Integer pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<CommentVO> list = commentMapper.selectAdminList(keyword, auditStatus, offset, pageSize);
        Long total = commentMapper.selectAdminCount(keyword, auditStatus);
        if (list != null) {
            for (CommentVO vo : list) {
                vo.setContent(sensitiveWordService.replaceSensitiveWords(vo.getContent(), "*"));
            }
        }
        return new PageVO<>(pageNum, pageSize, total, list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminDeleteComment(Long commentId) {
        ForumComment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        commentMapper.deleteById(commentId);
        postMapper.updateCommentCount(comment.getPostId(), -1);
        log.info("管理员删除评论成功, commentId: {}", commentId);
    }
}
