package com.haohao.controller;

import com.haohao.common.Result;
import com.haohao.entity.dto.AdminNotificationDTO;
import com.haohao.entity.vo.NotificationVO;
import com.haohao.entity.vo.PageVO;
import com.haohao.security.LoginUser;
import com.haohao.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端通知管理
 */
@Slf4j
@RestController
@RequestMapping("/admin/notifications")
@RequiredArgsConstructor
@Tag(name = "通知管理", description = "后台通知发布/查询")
@PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
public class NotificationAdminController {

    private final NotificationService notificationService;

    @Operation(summary = "分页查询通知")
    @GetMapping
    public Result<PageVO<NotificationVO>> page(
            @Parameter(description = "关键词（匹配内容）") @RequestParam(required = false) String keyword,
            @Parameter(description = "发送方式：1-广播 2-单发") @RequestParam(required = false) Integer sendType,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageVO<NotificationVO> pageVO = notificationService.getAdminNotificationPage(keyword, sendType, pageNum, pageSize);
        return Result.success(pageVO);
    }

    @Operation(summary = "创建通知（广播或单发）")
    @PostMapping
    public Result<Void> create(@AuthenticationPrincipal LoginUser loginUser,
                               @Valid @RequestBody AdminNotificationDTO dto) {
        String content = buildContent(dto.getTitle(), dto.getContent());
        notificationService.createAdminNotification(loginUser.getUserId(), content, dto.getSendType(), dto.getTargetUserId());
        return Result.success();
    }

    @Operation(summary = "更新通知内容")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id,
                               @Valid @RequestBody AdminNotificationDTO dto) {
        String content = buildContent(dto.getTitle(), dto.getContent());
        notificationService.updateAdminNotification(id, content);
        return Result.success();
    }

    private String buildContent(String title, String content) {
        String body = content == null ? "" : content.trim();
        if (title != null && !title.trim().isEmpty()) {
            return title.trim() + "：" + body;
        }
        return body;
    }
}

