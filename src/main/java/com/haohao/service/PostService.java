package com.haohao.service;

import com.haohao.entity.dto.PostCreateDTO;
import com.haohao.entity.dto.PostQueryDTO;
import com.haohao.entity.dto.PostUpdateDTO;
import com.haohao.entity.vo.PageVO;
import com.haohao.entity.vo.PostListVO;
import com.haohao.entity.vo.PostVO;
import com.haohao.entity.vo.SectionVO;

import java.util.List;

/**
 * 帖子服务接口
 *
 * @author haohao
 */
public interface PostService {

    /**
     * 创建帖子
     *
     * @param userId    用户ID
     * @param createDTO 创建信息
     * @return 帖子ID
     */
    Long createPost(Long userId, PostCreateDTO createDTO);

    /**
     * 更新帖子
     *
     * @param userId    用户ID
     * @param updateDTO 更新信息
     */
    void updatePost(Long userId, PostUpdateDTO updateDTO);

    /**
     * 删除帖子
     *
     * @param userId 用户ID
     * @param postId 帖子ID
     */
    void deletePost(Long userId, Long postId);

    /**
     * 获取帖子详情
     *
     * @param postId 帖子ID
     * @param userId 当前用户ID（可为空）
     * @return 帖子详情
     */
    PostVO getPostDetail(Long postId, Long userId);

    /**
     * 分页查询帖子列表
     *
     * @param queryDTO 查询条件
     * @param currentUserId 当前用户ID（可为null）
     * @return 分页结果
     */
    PageVO<PostListVO> getPostList(PostQueryDTO queryDTO, Long currentUserId);

    /**
     * 获取用户的帖子列表
     *
     * @param userId 用户ID
     * @param status 状态
     * @return 帖子列表
     */
    List<PostListVO> getUserPosts(Long userId, Integer status, Integer auditStatus);

    /**
     * 增加浏览量
     *
     * @param postId 帖子ID
     */
    void incrementViewCount(Long postId);

    /**
     * 设置置顶状态
     *
     * @param postId 帖子ID
     * @param isTop  是否置顶
     */
    void setTopStatus(Long postId, Integer isTop);

    /**
     * 设置精华状态
     *
     * @param postId    帖子ID
     * @param isEssence 是否精华
     */
    void setEssenceStatus(Long postId, Integer isEssence);

    /**
     * 审核帖子
     *
     * @param postId      帖子ID
     * @param auditStatus 审核状态
     * @param auditRemark 审核备注
     */
    void auditPost(Long postId, Integer auditStatus, String auditRemark);

    /**
     * 获取所有板块列表
     *
     * @return 板块列表
     */
    List<SectionVO> getSectionList();

    /**
     * 获取关注用户的帖子列表（分页）
     *
     * @param userId   当前用户ID
     * @param pageNum  页码
     * @param pageSize 每页数量
     * @param currentUserId 当前用户ID（用于填充点赞/收藏状态）
     * @return 分页结果
     */
    PageVO<PostListVO> getFollowingPosts(Long userId, Integer pageNum, Integer pageSize, Long currentUserId);
}
