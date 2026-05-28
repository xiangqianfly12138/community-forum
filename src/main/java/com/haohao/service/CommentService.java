package com.haohao.service;

import com.haohao.entity.dto.CommentCreateDTO;
import com.haohao.entity.vo.CommentVO;
import com.haohao.entity.vo.PageVO;

import java.util.List;

/**
 * 评论服务接口
 *
 * @author haohao
 */
public interface CommentService {

    /**
     * 创建评论
     *
     * @param userId    用户ID
     * @param createDTO 创建信息
     * @param clientIp  客户端IP地址
     * @return 评论ID
     */
    Long createComment(Long userId, CommentCreateDTO createDTO, String clientIp);

    /**
     * 删除评论
     *
     * @param userId    用户ID
     * @param commentId 评论ID
     */
    void deleteComment(Long userId, Long commentId);

    /**
     * 获取帖子的评论列表（分页）
     *
     * @param postId 帖子ID
     * @param userId 当前用户ID（可为空）
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 评论分页列表
     */
    PageVO<CommentVO> getPostComments(Long postId, Long userId, Integer pageNum, Integer pageSize);

    /**
     * 获取子评论列表（分页）
     *
     * @param commentId 父评论ID
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 子评论分页列表
     */
    PageVO<CommentVO> getChildComments(Long commentId, Integer pageNum, Integer pageSize);

    /**
     * 获取用户的评论列表
     *
     * @param userId 用户ID
     * @return 评论列表
     */
    List<CommentVO> getUserComments(Long userId);

    /**
     * 管理员获取评论列表
     */
    PageVO<CommentVO> getAdminCommentList(String keyword, Integer auditStatus, Integer pageNum, Integer pageSize);

    /**
     * 管理员删除评论
     */
    void adminDeleteComment(Long commentId);
}
