package com.haohao.mapper;

import com.haohao.entity.dto.PostQueryDTO;
import com.haohao.entity.po.ForumPost;
import com.haohao.entity.vo.PostListVO;
import com.haohao.entity.vo.PostVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 帖子Mapper接口
 *
 * @author haohao
 */
@Mapper
public interface ForumPostMapper {

    /**
     * 根据ID查询帖子
     */
    ForumPost selectById(@Param("id") Long id);

    /**
     * 查询帖子详情（包含作者和板块信息）
     */
    PostVO selectDetailById(@Param("id") Long id);

    /**
     * 分页查询帖子列表
     */
    List<PostListVO> selectList(PostQueryDTO queryDTO);

    /**
     * 查询帖子总数
     */
    Long selectCount(PostQueryDTO queryDTO);

    /**
     * 插入帖子
     */
    int insert(ForumPost post);

    /**
     * 更新帖子
     */
    int updateById(ForumPost post);

    /**
     * 逻辑删除帖子
     */
    int deleteById(@Param("id") Long id);

    /**
     * 增加浏览量
     */
    int incrementViewCount(@Param("id") Long id);

    /**
     * 更新点赞数
     */
    int updateLikeCount(@Param("id") Long id, @Param("delta") int delta);

    /**
     * 更新评论数
     */
    int updateCommentCount(@Param("id") Long id, @Param("delta") int delta);

    /**
     * 更新收藏数
     */
    int updateCollectCount(@Param("id") Long id, @Param("delta") int delta);

    /**
     * 设置置顶状态
     */
    int updateTopStatus(@Param("id") Long id, @Param("isTop") Integer isTop);

    /**
     * 设置精华状态
     */
    int updateEssenceStatus(@Param("id") Long id, @Param("isEssence") Integer isEssence);

    /**
     * 更新审核状态
     */
    int updateAuditStatus(@Param("id") Long id, @Param("auditStatus") Integer auditStatus, 
                          @Param("auditRemark") String auditRemark);

    /**
     * 查询用户的帖子列表
     */
    List<PostListVO> selectByUserId(@Param("userId") Long userId,
                                   @Param("status") Integer status,
                                   @Param("auditStatus") Integer auditStatus);

    /**
     * 查询关注用户的帖子列表（分页）
     */
    List<PostListVO> selectByFollowingUsers(@Param("userId") Long userId, 
                                             @Param("offset") Integer offset, 
                                             @Param("pageSize") Integer pageSize);

    /**
     * 查询关注用户的帖子总数
     */
    Long countByFollowingUsers(@Param("userId") Long userId);
}
