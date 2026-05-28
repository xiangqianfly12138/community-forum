package com.haohao.controller;

import com.haohao.common.Result;
import com.haohao.entity.dto.AuditQueryDTO;
import com.haohao.entity.dto.CommentAuditDTO;
import com.haohao.entity.dto.SensitiveWordDTO;
import com.haohao.entity.po.SensitiveWord;
import com.haohao.entity.vo.AuditRecordVO;
import com.haohao.entity.vo.PageVO;
import com.haohao.security.LoginUser;
import com.haohao.service.AuditService;
import com.haohao.service.PostService;
import com.haohao.service.SensitiveWordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 审核管理控制器
 *
 * @author haohao
 */
@Slf4j
@RestController
@RequestMapping("/admin/audit")
@RequiredArgsConstructor
@Tag(name = "审核管理", description = "内容审核相关接口")
@PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
public class AuditController {

    private final AuditService auditService;
    private final PostService postService;
    private final SensitiveWordService sensitiveWordService;

    /**
     * 审核帖子
     */
    @Operation(summary = "审核帖子")
    @PutMapping("/post/{postId}")
    public Result<Void> auditPost(
            @AuthenticationPrincipal LoginUser loginUser,
            @PathVariable Long postId,
            @Parameter(description = "审核状态：1-通过 2-不通过") @RequestParam Integer auditStatus,
            @Parameter(description = "审核备注") @RequestParam(required = false) String auditRemark) {
        // 调用帖子服务的审核方法
        postService.auditPost(postId, auditStatus, auditRemark);
        // 记录审核日志
        auditService.auditPost(loginUser.getUser().getId(), postId, auditStatus, auditRemark);
        return Result.success();
    }

    /**
     * 审核评论
     */
    @Operation(summary = "审核评论")
    @PutMapping("/comment")
    public Result<Void> auditComment(
            @AuthenticationPrincipal LoginUser loginUser,
            @Valid @RequestBody CommentAuditDTO auditDTO) {
        auditService.auditComment(loginUser.getUser().getId(), auditDTO);
        return Result.success();
    }

    /**
     * 查询审核记录
     */
    @Operation(summary = "查询审核记录")
    @GetMapping("/records")
    public Result<PageVO<AuditRecordVO>> getAuditRecords(AuditQueryDTO queryDTO) {
        PageVO<AuditRecordVO> pageVO = auditService.getAuditRecords(queryDTO);
        return Result.success(pageVO);
    }

    /**
     * 获取待审核数量统计
     */
    @Operation(summary = "获取待审核数量统计")
    @GetMapping("/pending-count")
    public Result<Map<String, Long>> getPendingCount() {
        Map<String, Long> result = new HashMap<>();
        result.put("postCount", auditService.getPendingCount(1)); // 帖子
        result.put("commentCount", auditService.getPendingCount(2)); // 评论
        return Result.success(result);
    }

    // ==================== 敏感词管理 ====================

    /**
     * 获取敏感词列表
     */
    @Operation(summary = "获取敏感词列表")
    @GetMapping("/sensitive-words")
    public Result<List<SensitiveWord>> getSensitiveWords(
            @Parameter(description = "状态：0-禁用 1-启用") @RequestParam(required = false) Integer status) {
        List<SensitiveWord> list = sensitiveWordService.getAllSensitiveWords(status);
        return Result.success(list);
    }

    /**
     * 添加敏感词
     */
    @Operation(summary = "添加敏感词")
    @PostMapping("/sensitive-word")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Long> addSensitiveWord(@Valid @RequestBody SensitiveWordDTO dto) {
        Long id = sensitiveWordService.addSensitiveWord(dto);
        return Result.success(id);
    }

    /**
     * 更新敏感词
     */
    @Operation(summary = "更新敏感词")
    @PutMapping("/sensitive-word")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> updateSensitiveWord(@Valid @RequestBody SensitiveWordDTO dto) {
        sensitiveWordService.updateSensitiveWord(dto);
        return Result.success();
    }

    /**
     * 删除敏感词
     */
    @Operation(summary = "删除敏感词")
    @DeleteMapping("/sensitive-word/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> deleteSensitiveWord(@PathVariable Long id) {
        sensitiveWordService.deleteSensitiveWord(id);
        return Result.success();
    }

    /**
     * 批量导入敏感词
     */
    @Operation(summary = "批量导入敏感词")
    @PostMapping("/sensitive-words/batch")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Integer> batchImportSensitiveWords(@RequestBody List<SensitiveWordDTO> words) {
        int count = sensitiveWordService.batchImport(words);
        return Result.success(count);
    }

    /**
     * 刷新敏感词缓存
     */
    @Operation(summary = "刷新敏感词缓存")
    @PostMapping("/sensitive-words/refresh")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> refreshSensitiveWords() {
        sensitiveWordService.refreshCache();
        return Result.success();
    }

    /**
     * 检测文本中的敏感词
     */
    @Operation(summary = "检测文本中的敏感词")
    @PostMapping("/detect")
    public Result<List<String>> detectSensitiveWords(@RequestParam String content) {
        List<String> words = sensitiveWordService.detectSensitiveWords(content);
        return Result.success(words);
    }
}
