package com.haohao.controller;

import com.haohao.common.Result;
import com.haohao.entity.dto.PostCreateDTO;
import com.haohao.entity.dto.PostQueryDTO;
import com.haohao.entity.dto.PostUpdateDTO;
import com.haohao.entity.vo.PageVO;
import com.haohao.entity.vo.PostListVO;
import com.haohao.entity.vo.PostVO;
import com.haohao.security.LoginUser;
import com.haohao.service.PostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 帖子控制器
 *
 * @author haohao
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@Tag(name = "帖子管理", description = "帖子相关接口")
public class PostController {

    private final PostService postService;

    /**
     * 创建帖子
     * @param loginUser
     * @param createDTO
     * @return
     */
    @Operation(summary = "创建帖子")
    @PostMapping("/post")
    public Result<Long> createPost(@AuthenticationPrincipal LoginUser loginUser,
                                   @Valid @RequestBody PostCreateDTO createDTO) {
        Long postId = postService.createPost(loginUser.getUser().getId(), createDTO);
        return Result.success(postId);
    }

    /**
     * 更新帖子
     * @param loginUser
     * @param updateDTO
     * @return
     */
    @Operation(summary = "更新帖子")
    @PutMapping("/post")
    public Result<Void> updatePost(@AuthenticationPrincipal LoginUser loginUser,
                                   @Valid @RequestBody PostUpdateDTO updateDTO) {
        postService.updatePost(loginUser.getUser().getId(), updateDTO);
        return Result.success();
    }

    /**
     * 删除帖子
     * @param loginUser
     * @param postId
     * @return
     */
    @Operation(summary = "删除帖子")
    @DeleteMapping("/post/{postId}")
    public Result<Void> deletePost(@AuthenticationPrincipal LoginUser loginUser,
                                   @PathVariable Long postId) {
        postService.deletePost(loginUser.getUser().getId(), postId);
        return Result.success();
    }

    /**
     * 获取帖子详情
     * @param postId
     * @param loginUser
     * @return
     */
    @Operation(summary = "获取帖子详情")
    @GetMapping("/post/{postId}")
    public Result<PostVO> getPostDetail(@PathVariable Long postId,
                                        @AuthenticationPrincipal LoginUser loginUser) {
        Long userId = loginUser != null ? loginUser.getUser().getId() : null;
        PostVO postVO = postService.getPostDetail(postId, userId);
        // 增加浏览量
        postService.incrementViewCount(postId);
        return Result.success(postVO);
    }

    /**
     * 分页查询帖子列表
     * @param queryDTO
     * @param loginUser 可选的登录用户
     * @return
     */
    @Operation(summary = "分页查询帖子列表")
    @GetMapping("/posts")
    public Result<PageVO<PostListVO>> getPostList(
            PostQueryDTO queryDTO,
            @AuthenticationPrincipal LoginUser loginUser) {
        // 公开接口默认只查询已发布且审核通过的帖子
        if (queryDTO.getStatus() == null) {
            queryDTO.setStatus(1);
        }
        if (queryDTO.getAuditStatus() == null) {
            queryDTO.setAuditStatus(1);
        }
        Long currentUserId = loginUser != null ? loginUser.getUserId() : null;
        PageVO<PostListVO> pageVO = postService.getPostList(queryDTO, currentUserId);
        return Result.success(pageVO);
    }

    /**
     * 获取我的帖子列表
     * @param loginUser
     * @param status
     * @return
     */
    @Operation(summary = "获取我的帖子列表")
    @GetMapping("/user/posts")
    public Result<List<PostListVO>> getMyPosts(@AuthenticationPrincipal LoginUser loginUser,
                                               @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        List<PostListVO> list = postService.getUserPosts(loginUser.getUser().getId(), status, null);
        return Result.success(list);
    }

    /**
     * 获取用户帖子列表
     * @param userId
     * @return
     */
    @Operation(summary = "获取用户帖子列表")
    @GetMapping("/user/{userId}/posts")
    public Result<List<PostListVO>> getUserPosts(@PathVariable Long userId) {
        // 公开接口只查看已发布的帖子
        List<PostListVO> list = postService.getUserPosts(userId, 1, 1);
        return Result.success(list);
    }

    /**
     * 获取关注用户的帖子列表（分页）
     * @param loginUser
     * @param pageNum
     * @param pageSize
     * @return
     */
    @Operation(summary = "获取关注用户的帖子列表")
    @GetMapping("/posts/following")
    public Result<PageVO<PostListVO>> getFollowingPosts(
            @AuthenticationPrincipal LoginUser loginUser,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = loginUser != null ? loginUser.getUserId() : null;
        if (userId == null) {
            return Result.success(new PageVO<>(pageNum, pageSize, 0L, List.of()));
        }
        PageVO<PostListVO> pageVO = postService.getFollowingPosts(userId, pageNum, pageSize, userId);
        return Result.success(pageVO);
    }

    // ==================== 管理员接口 ====================

    /**
     * 设置帖子置顶状态
     */
    @Operation(summary = "设置帖子置顶状态")
    @PutMapping("/admin/post/{postId}/top")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    public Result<Void> setTopStatus(@PathVariable Long postId,
                                     @Parameter(description = "是否置顶：0-否 1-是") @RequestParam Integer isTop) {
        postService.setTopStatus(postId, isTop);
        return Result.success();
    }

    /**
     * 设置帖子精华状态
     */
    @Operation(summary = "设置帖子精华状态")
    @PutMapping("/admin/post/{postId}/essence")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    public Result<Void> setEssenceStatus(@PathVariable Long postId,
                                         @Parameter(description = "是否精华：0-否 1-是") @RequestParam Integer isEssence) {
        postService.setEssenceStatus(postId, isEssence);
        return Result.success();
    }

    /**
     * 审核帖子
     */
    @Operation(summary = "审核帖子")
    @PutMapping("/admin/post/{postId}/audit")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    public Result<Void> auditPost(@PathVariable Long postId,
                                  @Parameter(description = "审核状态：1-通过 2-不通过") @RequestParam Integer auditStatus,
                                  @Parameter(description = "审核备注") @RequestParam(required = false) String auditRemark) {
        postService.auditPost(postId, auditStatus, auditRemark);
        return Result.success();
    }

    /**
     * 管理员查询帖子列表（包含未审核的）
     */
    @Operation(summary = "管理员查询帖子列表")
    @GetMapping("/admin/posts")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    public Result<PageVO<PostListVO>> getAdminPostList(
            PostQueryDTO queryDTO,
            @AuthenticationPrincipal LoginUser loginUser) {
        Long currentUserId = loginUser != null ? loginUser.getUserId() : null;
        queryDTO.setBypassCache(true); // 后台管理实时查询，不走缓存
        PageVO<PostListVO> pageVO = postService.getPostList(queryDTO, currentUserId);
        return Result.success(pageVO);
    }
}
