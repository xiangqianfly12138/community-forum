package com.haohao.controller;

import com.haohao.common.Result;
import com.haohao.entity.dto.CommentCreateDTO;
import com.haohao.entity.vo.CommentVO;
import com.haohao.entity.vo.PageVO;
import com.haohao.entity.vo.PostListVO;
import com.haohao.security.LoginUser;
import com.haohao.service.CommentService;
import com.haohao.service.InteractionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 评论互动控制器
 *
 * @author haohao
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@Tag(name = "评论互动", description = "评论、点赞、收藏相关接口")
public class CommentController {

    private final CommentService commentService;
    private final InteractionService interactionService;

    /**
     * 发表评论
     *
     * @param createDTO 创建评论DTO
     * @return 评论ID
     */
    @Operation(summary = "发表评论")
    @PostMapping("/comment")
    public Result<Long> createComment(
            @AuthenticationPrincipal LoginUser loginUser,
            @Valid @RequestBody CommentCreateDTO createDTO,
            HttpServletRequest request) {
        // 获取客户端IP地址
        String clientIp = request.getHeader("X-Forwarded-For");
        if (clientIp == null || clientIp.isEmpty() || "unknown".equalsIgnoreCase(clientIp)) {
            clientIp = request.getHeader("X-Real-IP");
        }
        if (clientIp == null || clientIp.isEmpty() || "unknown".equalsIgnoreCase(clientIp)) {
            clientIp = request.getRemoteAddr();
        }
        
        Long commentId = commentService.createComment(loginUser.getUserId(), createDTO, clientIp);
        return Result.success(commentId);
    }

    /**
     * 删除评论
     *
     * @param commentId 评论ID
     */
    @Operation(summary = "删除评论")
    @DeleteMapping("/comment/{commentId}")
    public Result<Void> deleteComment(
            @AuthenticationPrincipal LoginUser loginUser,
            @Parameter(description = "评论ID") @PathVariable Long commentId) {
        commentService.deleteComment(loginUser.getUserId(), commentId);
        return Result.success();
    }

    /**
     * 获取帖子评论列表(分页)
     *
     * @param postId 帖子ID
     * @return 评论列表
     */
    @Operation(summary = "获取帖子评论列表(分页)")
    @GetMapping("/post/{postId}/comments")
    public Result<PageVO<CommentVO>> getPostComments(
            @AuthenticationPrincipal LoginUser loginUser,
            @Parameter(description = "帖子ID") @PathVariable Long postId,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = loginUser != null ? loginUser.getUserId() : null;
        PageVO<CommentVO> comments = commentService.getPostComments(postId, userId, pageNum, pageSize);
        return Result.success(comments);
    }

    /**
     * 获取子评论列表(分页)
     *
     * @param commentId 父评论ID
     * @return 子评论列表
     */
    @Operation(summary = "获取子评论列表(分页)")
    @GetMapping("/comment/{commentId}/replies")
    public Result<PageVO<CommentVO>> getChildComments(
            @Parameter(description = "父评论ID") @PathVariable Long commentId,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "5") Integer pageSize) {
        PageVO<CommentVO> children = commentService.getChildComments(commentId, pageNum, pageSize);
        return Result.success(children);
    }

    /**
     * 获取我的评论列表
     *
     * @return 评论列表
     */
    @Operation(summary = "获取我的评论列表")
    @GetMapping("/user/comments")
    public Result<List<CommentVO>> getMyComments(
            @AuthenticationPrincipal LoginUser loginUser) {
        List<CommentVO> comments = commentService.getUserComments(loginUser.getUserId());
        return Result.success(comments);
    }

    /**
     * 点赞/取消点赞帖子
     *
     * @param postId 帖子ID
     * @return 是否点赞成功
     */
    @Operation(summary = "点赞/取消点赞帖子")
    @PostMapping("/post/{postId}/like")
    public Result<Boolean> likePost(
            @AuthenticationPrincipal LoginUser loginUser,
            @Parameter(description = "帖子ID") @PathVariable Long postId) {
        boolean liked = interactionService.likePost(loginUser.getUserId(), postId);
        return Result.success(liked);
    }

    /**
     * 点赞/取消点赞评论
     *
     * @param commentId 评论ID
     * @return 是否点赞成功
     */
    @Operation(summary = "点赞/取消点赞评论")
    @PostMapping("/comment/{commentId}/like")
    public Result<Boolean> likeComment(
            @AuthenticationPrincipal LoginUser loginUser,
            @Parameter(description = "评论ID") @PathVariable Long commentId) {
        boolean liked = interactionService.likeComment(loginUser.getUserId(), commentId);
        return Result.success(liked);
    }

    /**
     * 检查是否已点赞帖子
     *
     * @param postId 帖子ID
     * @return 是否已点赞
     */
    @Operation(summary = "检查是否已点赞帖子")
    @GetMapping("/post/{postId}/liked")
    public Result<Boolean> hasLikedPost(
            @AuthenticationPrincipal LoginUser loginUser,
            @Parameter(description = "帖子ID") @PathVariable Long postId) {
        boolean liked = interactionService.hasLikedPost(loginUser.getUserId(), postId);
        return Result.success(liked);
    }

    /**
     * 收藏/取消收藏帖子
     *
     * @param postId 帖子ID
     * @return 是否收藏成功
     */
    @Operation(summary = "收藏/取消收藏帖子")
    @PostMapping("/post/{postId}/collect")
    public Result<Boolean> collectPost(
            @AuthenticationPrincipal LoginUser loginUser,
            @Parameter(description = "帖子ID") @PathVariable Long postId) {
        boolean collected = interactionService.collectPost(loginUser.getUserId(), postId);
        return Result.success(collected);
    }

    /**
     * 检查是否已收藏帖子
     *
     * @param postId 帖子ID
     * @return 是否已收藏
     */
    @Operation(summary = "检查是否已收藏帖子")
    @GetMapping("/post/{postId}/collected")
    public Result<Boolean> hasCollectedPost(
            @AuthenticationPrincipal LoginUser loginUser,
            @Parameter(description = "帖子ID") @PathVariable Long postId) {
        boolean collected = interactionService.hasCollectedPost(loginUser.getUserId(), postId);
        return Result.success(collected);
    }

    /**
     * 获取我的收藏列表
     *
     * @return 收藏列表
     */
    @Operation(summary = "获取我的收藏列表")
    @GetMapping("/user/collects")
    public Result<List<PostListVO>> getMyCollects(
            @AuthenticationPrincipal LoginUser loginUser) {
        List<PostListVO> collects = interactionService.getUserCollects(loginUser.getUserId());
        return Result.success(collects);
    }

    // ==================== 管理员接口 ====================

    /**
     * 管理员获取评论列表
     */
    @Operation(summary = "管理员获取评论列表")
    @GetMapping("/admin/comments")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    public Result<PageVO<CommentVO>> getAdminCommentList(
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "审核状态") @RequestParam(required = false) Integer auditStatus,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer pageSize) {
        PageVO<CommentVO> pageVO = commentService.getAdminCommentList(keyword, auditStatus, pageNum, pageSize);
        return Result.success(pageVO);
    }

    /**
     * 管理员删除评论
     */
    @Operation(summary = "管理员删除评论")
    @DeleteMapping("/admin/comment/{commentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    public Result<Void> adminDeleteComment(@PathVariable Long commentId) {
        commentService.adminDeleteComment(commentId);
        return Result.success();
    }
}
