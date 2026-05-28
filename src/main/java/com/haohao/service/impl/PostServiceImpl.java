package com.haohao.service.impl;

import com.haohao.CommunityForumApplication;
import com.haohao.common.CacheConstants;
import com.haohao.common.Constants;
import com.haohao.common.ResultCode;
import com.haohao.entity.dto.PostCreateDTO;
import com.haohao.entity.dto.PostQueryDTO;
import com.haohao.entity.dto.PostUpdateDTO;
import com.haohao.entity.po.ForumPost;
import com.haohao.entity.po.ForumSection;
import com.haohao.entity.vo.PageVO;
import com.haohao.entity.vo.PostListVO;
import com.haohao.entity.vo.PostVO;
import com.haohao.entity.vo.SectionVO;
import com.haohao.exception.BusinessException;
import com.haohao.mapper.ForumCommentMapper;
import com.haohao.mapper.ForumPostMapper;
import com.haohao.mapper.ForumSectionMapper;
import com.haohao.service.InteractionService;
import com.haohao.service.NotificationService;
import com.haohao.service.PostService;
import com.haohao.service.SensitiveWordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 帖子服务实现类
 *
 * @author haohao
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {

    private final ForumPostMapper postMapper;
    private final ForumSectionMapper sectionMapper;
    private final ForumCommentMapper commentMapper;
    private final InteractionService interactionService;
    private final NotificationService notificationService;
    private final SensitiveWordService sensitiveWordService;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createPost(Long userId, PostCreateDTO createDTO) {
        // 校验板块是否存在
        ForumSection section = sectionMapper.selectById(createDTO.getSectionId());
        if (section == null) {
            throw new BusinessException("板块不存在");
        }
        if (!Constants.STATUS_NORMAL.equals(section.getStatus())) {
            throw new BusinessException("板块已禁用");
        }

        // 敏感词替换，保证存库内容已脱敏
        String filteredTitle = sensitiveWordService.replaceSensitiveWords(createDTO.getTitle(), "*");
        String filteredContent = sensitiveWordService.replaceSensitiveWords(createDTO.getContent(), "*");

        // 创建帖子
        ForumPost post = new ForumPost();
        post.setSectionId(createDTO.getSectionId());
        post.setUserId(userId);
        post.setTitle(filteredTitle);
        post.setContent(filteredContent);
        post.setSummary(generateSummary(filteredContent));
        post.setCoverImage(createDTO.getCoverImage());
        post.setViewCount(0);
        post.setLikeCount(0);
        post.setCommentCount(0);
        post.setCollectCount(0);
        post.setIsTop(0);
        post.setIsEssence(0);
        post.setAuditStatus(Constants.AUDIT_PENDING);
        post.setStatus(createDTO.getStatus() != null ? createDTO.getStatus() : 1);
        post.setCreateTime(LocalDateTime.now());
        post.setUpdateTime(LocalDateTime.now());
        post.setDeleted(Constants.NOT_DELETED);

        // 如果是发布状态，设置发布时间
        if (Integer.valueOf(1).equals(post.getStatus())) {
            post.setPublishTime(LocalDateTime.now());
        }

        postMapper.insert(post);

        // 增加板块帖子数
        sectionMapper.incrementPostCount(createDTO.getSectionId());

        log.info("帖子创建成功, postId: {}, userId: {}", post.getId(), userId);
        clearPostCache(post.getId());
        return post.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePost(Long userId, PostUpdateDTO updateDTO) {
        // 查询帖子
        ForumPost post = postMapper.selectById(updateDTO.getId());
        if (post == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }

        // 校验是否是作者本人
        if (!post.getUserId().equals(userId)) {
            throw new BusinessException("无权修改他人的帖子");
        }

        // 校验板块
        if (updateDTO.getSectionId() != null && !updateDTO.getSectionId().equals(post.getSectionId())) {
            ForumSection section = sectionMapper.selectById(updateDTO.getSectionId());
            if (section == null || !Constants.STATUS_NORMAL.equals(section.getStatus())) {
                throw new BusinessException("板块不存在或已禁用");
            }
            // 更新板块帖子数
            sectionMapper.decrementPostCount(post.getSectionId());
            sectionMapper.incrementPostCount(updateDTO.getSectionId());
        }

        // 更新帖子
        String filteredTitle = sensitiveWordService.replaceSensitiveWords(updateDTO.getTitle(), "*");
        String filteredContent = sensitiveWordService.replaceSensitiveWords(updateDTO.getContent(), "*");

        post.setSectionId(updateDTO.getSectionId() != null ? updateDTO.getSectionId() : post.getSectionId());
        post.setTitle(filteredTitle);
        post.setContent(filteredContent);
        post.setSummary(generateSummary(filteredContent));
        post.setCoverImage(updateDTO.getCoverImage());
        post.setUpdateTime(LocalDateTime.now());

        postMapper.updateById(post);
        log.info("帖子更新成功, postId: {}", post.getId());
        clearPostCache(post.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePost(Long userId, Long postId) {
        ForumPost post = postMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }

        // 校验是否是作者本人（管理员不受限制）
        if (!post.getUserId().equals(userId)) {
            throw new BusinessException("无权删除他人的帖子");
        }

        postMapper.deleteById(postId);
        sectionMapper.decrementPostCount(post.getSectionId());

        log.info("帖子删除成功, postId: {}, userId: {}", postId, userId);
        clearPostCache(postId);
    }

    @Override
    public PostVO getPostDetail(Long postId, Long userId) {
        String cacheKey = CacheConstants.POST_DETAIL_KEY + postId;
        PostVO cached = CommunityForumApplication.CacheHelper.getValue(redisTemplate, cacheKey, PostVO.class);
        if (cached != null) {
            return enrichPostDetail(copyPostVO(sanitizePostVO(cached)), userId, postId);
        }

        PostVO postVO = sanitizePostVO(postMapper.selectDetailById(postId));
        if (postVO == null) {
            CommunityForumApplication.CacheHelper.setNull(redisTemplate, cacheKey, CacheConstants.POST_DETAIL_TTL, 15);
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }

        // 查询实际的评论数量（只统计已审核通过的评论）
        Long actualCommentCount = commentMapper.selectCountByPostId(postId);
        postVO.setCommentCount(actualCommentCount.intValue());

        // 叠加缓存中的点赞/收藏增量（未刷盘）
        Integer likeDelta = getDelta(CacheConstants.POST_LIKE_DELTA_KEY, postId);
        Integer collectDelta = getDelta(CacheConstants.POST_COLLECT_DELTA_KEY, postId);
        if (likeDelta != null && likeDelta != 0) {
            postVO.setLikeCount(postVO.getLikeCount() + likeDelta);
        }
        if (collectDelta != null && collectDelta != 0) {
            postVO.setCollectCount(postVO.getCollectCount() + collectDelta);
        }

        // 缓存基础数据（不包含与当前用户绑定的 liked/collected）
        CommunityForumApplication.CacheHelper.setValue(redisTemplate, cacheKey, postVO, CacheConstants.POST_DETAIL_TTL, 15);

        return enrichPostDetail(copyPostVO(postVO), userId, postId);
    }

    @Override
    public PageVO<PostListVO> getPostList(PostQueryDTO queryDTO, Long currentUserId) {
        boolean cacheable = !Boolean.TRUE.equals(queryDTO.getBypassCache()); // 后台管理可选择绕过缓存
        PageVO<PostListVO> pageFromCache = null;
        String cacheKey = null;
        if (cacheable) {
            cacheKey = buildPostListKey(queryDTO);
            // 缓存中存的是无用户态的列表，这里直接返回即可
            @SuppressWarnings("unchecked")
            PageVO<PostListVO> cached = (PageVO<PostListVO>) CommunityForumApplication.CacheHelper.getValue(redisTemplate, cacheKey, PageVO.class);
            pageFromCache = cached;
        }

        if (pageFromCache != null) {
            return attachUserInteractions(pageFromCache, currentUserId);
        }

        // 查询总数
        Long total = postMapper.selectCount(queryDTO);
        if (total == 0) {
            PageVO<PostListVO> empty = new PageVO<>(queryDTO.getPageNum(), queryDTO.getPageSize(), 0L, List.of());
            if (cacheable) {
                CommunityForumApplication.CacheHelper.setValue(redisTemplate, cacheKey, empty, CacheConstants.POST_LIST_TTL, 10);
            }
            return empty;
        }

        // 查询列表
        List<PostListVO> list = postMapper.selectList(queryDTO);

        PageVO<PostListVO> pageVO = new PageVO<>(queryDTO.getPageNum(), queryDTO.getPageSize(), total, list);
        if (cacheable) {
            CommunityForumApplication.CacheHelper.setValue(redisTemplate, cacheKey, pageVO, CacheConstants.POST_LIST_TTL, 10);
        }
        return attachUserInteractions(pageVO, currentUserId);
    }

    @Override
    public List<PostListVO> getUserPosts(Long userId, Integer status, Integer auditStatus) {
        return postMapper.selectByUserId(userId, status, auditStatus);
    }

    @Override
    public void incrementViewCount(Long postId) {
        postMapper.incrementViewCount(postId);
        clearPostCache(postId);
    }

    @Override
    public void setTopStatus(Long postId, Integer isTop) {
        ForumPost post = postMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        postMapper.updateTopStatus(postId, isTop);
        log.info("帖子置顶状态更新, postId: {}, isTop: {}", postId, isTop);
        clearPostCache(postId);
    }

    @Override
    public void setEssenceStatus(Long postId, Integer isEssence) {
        ForumPost post = postMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        postMapper.updateEssenceStatus(postId, isEssence);
        log.info("帖子精华状态更新, postId: {}, isEssence: {}", postId, isEssence);
        clearPostCache(postId);
    }

    @Override
    public void auditPost(Long postId, Integer auditStatus, String auditRemark) {
        ForumPost post = postMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        postMapper.updateAuditStatus(postId, auditStatus, auditRemark);

        // 审核拒绝时通知作者
        if (auditStatus != null && auditStatus == Constants.AUDIT_REJECT) {
            String reason = (auditRemark != null && !auditRemark.isBlank()) ? auditRemark : "帖子审核未通过";
            String content = "帖子《" + post.getTitle() + "》审核未通过，原因：" + reason;
            notificationService.sendAuditRejectNotification(post.getUserId(), 1, postId, content);
        }

        log.info("帖子审核完成, postId: {}, auditStatus: {}", postId, auditStatus);
        clearPostCache(postId);
    }

    @Override
    public List<SectionVO> getSectionList() {
        return sectionMapper.selectList(Constants.STATUS_NORMAL);
    }

    @Override
    public PageVO<PostListVO> getFollowingPosts(Long userId, Integer pageNum, Integer pageSize, Long currentUserId) {
        int offset = (pageNum - 1) * pageSize;

        // 查询总数
        Long total = postMapper.countByFollowingUsers(userId);
        if (total == 0) {
            return new PageVO<>(pageNum, pageSize, 0L, List.of());
        }

        // 查询列表
        List<PostListVO> list = postMapper.selectByFollowingUsers(userId, offset, pageSize);

        // 填充当前用户的点赞/收藏状态
        if (currentUserId != null && !list.isEmpty()) {
            for (PostListVO post : list) {
                post.setLiked(interactionService.hasLikedPost(currentUserId, post.getId()));
                post.setCollected(interactionService.hasCollectedPost(currentUserId, post.getId()));
            }
        }

        return new PageVO<>(pageNum, pageSize, total, list);
    }

    /**
     * 生成摘要（截取前200字符）
     */
    private String generateSummary(String content) {
        if (content == null) {
            return null;
        }
        // 去除HTML标签
        String text = content.replaceAll("<[^>]+>", "").replaceAll("\\s+", " ").trim();
        if (text.length() > 200) {
            return text.substring(0, 200) + "...";
        }
        return text;
    }

    /**
     * 构造帖子列表缓存 key（仅匿名或无需个性化时使用）
     */
    private String buildPostListKey(PostQueryDTO queryDTO) {
        String keywordHash = (queryDTO.getKeyword() == null || queryDTO.getKeyword().isBlank())
                ? "0"
                : Integer.toHexString(queryDTO.getKeyword().hashCode());
        return CacheConstants.POST_LIST_KEY +
                "p" + Objects.toString(queryDTO.getPageNum(), "1") +
                ":ps" + Objects.toString(queryDTO.getPageSize(), "10") +
                ":s" + Objects.toString(queryDTO.getSectionId(), "0") +
                ":a" + Objects.toString(queryDTO.getAuditStatus(), "0") +
                ":st" + Objects.toString(queryDTO.getStatus(), "0") +
                ":t" + Objects.toString(queryDTO.getIsTop(), "0") +
                ":e" + Objects.toString(queryDTO.getIsEssence(), "0") +
                ":o" + Objects.toString(queryDTO.getOrderBy(), "c") +
                ":ot" + Objects.toString(queryDTO.getOrderType(), "d") +
                ":k" + keywordHash;
    }

    /**
     * 复制一份 PostVO，避免向缓存对象写入用户态字段
     */
    private PostVO copyPostVO(PostVO src) {
        if (src == null) {
            return null;
        }
        PostVO target = new PostVO();
        target.setId(src.getId());
        target.setSectionId(src.getSectionId());
        target.setSectionName(src.getSectionName());
        target.setUserId(src.getUserId());
        target.setUsername(src.getUsername());
        target.setNickname(src.getNickname());
        target.setAvatar(src.getAvatar());
        target.setTitle(src.getTitle());
        target.setContent(src.getContent());
        target.setSummary(src.getSummary());
        target.setCoverImage(src.getCoverImage());
        target.setViewCount(src.getViewCount());
        target.setLikeCount(src.getLikeCount());
        target.setCommentCount(src.getCommentCount());
        target.setCollectCount(src.getCollectCount());
        target.setIsTop(src.getIsTop());
        target.setIsEssence(src.getIsEssence());
        target.setAuditStatus(src.getAuditStatus());
        target.setStatus(src.getStatus());
        target.setPublishTime(src.getPublishTime());
        target.setCreateTime(src.getCreateTime());
        return target;
    }

    /**
     * 给帖子详情填充用户态字段
     */
    private PostVO enrichPostDetail(PostVO postVO, Long userId, Long postId) {
        if (postVO == null) {
            return null;
        }
        if (userId != null) {
            postVO.setLiked(interactionService.hasLikedPost(userId, postId));
            postVO.setCollected(interactionService.hasCollectedPost(userId, postId));
        } else {
            postVO.setLiked(false);
            postVO.setCollected(false);
        }
        return postVO;
    }

    private Integer getDelta(String prefix, Long postId) {
        Object val = redisTemplate.opsForValue().get(prefix + postId);
        if (val instanceof Number) {
            return ((Number) val).intValue();
        }
        return null;
    }

    /**
     * 为帖子列表填充用户态的 liked/collected 状态，并在返回前做一层敏感词脱敏，
     * 避免污染缓存的无用户态数据。
     */
    private PageVO<PostListVO> attachUserInteractions(PageVO<PostListVO> basePage, Long currentUserId) {
        if (basePage == null) {
            return null;
        }

        List<PostListVO> baseList = basePage.getList();
        if (baseList == null || baseList.isEmpty()) {
            return basePage;
        }

        // 复制列表，避免向缓存对象写入用户态字段或脱敏内容
        List<PostListVO> copyList = baseList.stream().map(this::copyPostListVO).collect(Collectors.toList());
        for (PostListVO post : copyList) {
            // 敏感词脱敏（兼容历史数据）
            post.setTitle(sensitiveWordService.replaceSensitiveWords(post.getTitle(), "*"));
            post.setSummary(sensitiveWordService.replaceSensitiveWords(post.getSummary(), "*"));

            // 仅在登录态下填充点赞/收藏状态
            if (currentUserId != null) {
                post.setLiked(interactionService.hasLikedPost(currentUserId, post.getId()));
                post.setCollected(interactionService.hasCollectedPost(currentUserId, post.getId()));
            }
        }

        PageVO<PostListVO> view = new PageVO<>(basePage.getPageNum(), basePage.getPageSize(), basePage.getTotal(), copyList);
        view.setPages(basePage.getPages());
        return view;
    }

    /**
     * 复制一份 PostListVO，便于在缓存数据基础上追加用户态字段
     */
    private PostListVO copyPostListVO(PostListVO src) {
        if (src == null) {
            return null;
        }
        PostListVO target = new PostListVO();
        target.setId(src.getId());
        target.setSectionId(src.getSectionId());
        target.setSectionName(src.getSectionName());
        target.setUserId(src.getUserId());
        target.setUsername(src.getUsername());
        target.setNickname(src.getNickname());
        target.setAvatar(src.getAvatar());
        target.setTitle(src.getTitle());
        target.setSummary(src.getSummary());
        target.setCoverImage(src.getCoverImage());
        target.setViewCount(src.getViewCount());
        target.setLikeCount(src.getLikeCount());
        target.setCommentCount(src.getCommentCount());
        target.setCollectCount(src.getCollectCount());
        target.setIsTop(src.getIsTop());
        target.setIsEssence(src.getIsEssence());
        target.setAuditStatus(src.getAuditStatus());
        target.setLiked(null);
        target.setCollected(null);
        target.setPublishTime(src.getPublishTime());
        target.setCreateTime(src.getCreateTime());
        return target;
    }

    /**
     * 脱敏帖子详情/列表对象（标题、摘要、内容）
     */
    private PostVO sanitizePostVO(PostVO src) {
        if (src == null) {
            return null;
        }
        src.setTitle(sensitiveWordService.replaceSensitiveWords(src.getTitle(), "*"));
        src.setSummary(sensitiveWordService.replaceSensitiveWords(src.getSummary(), "*"));
        src.setContent(sensitiveWordService.replaceSensitiveWords(src.getContent(), "*"));
        return src;
    }

    /**
     * 清理与帖子相关的缓存（详情 + 短 TTL 列表依赖自动过期）
     */
    private void clearPostCache(Long postId) {
        String detailKey = CacheConstants.POST_DETAIL_KEY + postId;
        redisTemplate.delete(detailKey);
        // 列表缓存使用短 TTL，这里不做大范围扫描以避免阻塞
    }
}
