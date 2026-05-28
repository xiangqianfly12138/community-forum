package com.haohao.mapper;

import com.haohao.entity.po.ForumComment;
import com.haohao.entity.vo.CommentVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 评论Mapper接口
 *
 * @author haohao
 */
@Mapper
public interface ForumCommentMapper {

    /**
     * 根据ID查询评论
     */
    ForumComment selectById(@Param("id") Long id);

    /**
     * 查询帖子的一级评论列表(分页)
     */
    List<CommentVO> selectByPostId(@Param("postId") Long postId, @Param("offset") Integer offset, @Param("limit") Integer limit);

    /**
     * 查询帖子的一级评论总数
     */
    Long selectTopCommentCount(@Param("postId") Long postId);

    /**
     * 查询评论的子评论列表(分页)
     */
    List<CommentVO> selectByParentId(@Param("parentId") Long parentId, @Param("offset") Integer offset, @Param("limit") Integer limit);

    /**
     * 查询子评论数量
     */
    Long selectReplyCount(@Param("parentId") Long parentId);

    /**
     * 查询用户的评论列表
     */
    List<CommentVO> selectByUserId(@Param("userId") Long userId);

    /**
     * 插入评论
     */
    int insert(ForumComment comment);

    /**
     * 更新评论
     */
    int updateById(ForumComment comment);

    /**
     * 逻辑删除评论
     */
    int deleteById(@Param("id") Long id);

    /**
     * 更新点赞数
     */
    int updateLikeCount(@Param("id") Long id, @Param("delta") int delta);

    /**
     * 查询评论总数
     */
    Long selectCountByPostId(@Param("postId") Long postId);

    /**
     * 管理员查询评论列表
     */
    List<CommentVO> selectAdminList(@Param("keyword") String keyword, 
                                     @Param("auditStatus") Integer auditStatus,
                                     @Param("offset") Integer offset, 
                                     @Param("limit") Integer limit);

    /**
     * 管理员查询评论总数
     */
    Long selectAdminCount(@Param("keyword") String keyword, @Param("auditStatus") Integer auditStatus);
}
