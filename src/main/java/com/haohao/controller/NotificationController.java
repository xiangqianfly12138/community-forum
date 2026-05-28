package com.haohao.controller;

import com.haohao.common.Result;
import com.haohao.entity.vo.NotificationVO;
import com.haohao.security.LoginUser;
import com.haohao.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 通知控制器
 *
 * @author haohao
 */
@Slf4j
@RestController
@RequestMapping("/notification")
@RequiredArgsConstructor
@Tag(name = "通知管理", description = "用户通知相关接口")
public class NotificationController {

    private final NotificationService notificationService;

    /**
     * 获取用户通知列表
     */
    @Operation(summary = "获取用户通知列表")
    @GetMapping("/list")
    public Result<List<NotificationVO>> getNotifications(
            @AuthenticationPrincipal LoginUser loginUser,
            @Parameter(description = "是否已读：0-未读 1-已读") @RequestParam(required = false) Integer isRead,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "50") Integer pageSize) {
        List<NotificationVO> notifications = notificationService.getUserNotifications(loginUser.getUserId(), isRead, pageNum, pageSize);
        return Result.success(notifications);
    }

    /**
     * 获取未读通知数量
     */
    @Operation(summary = "获取未读通知数量")
    @GetMapping("/unread-count")
    public Result<Long> getUnreadCount(@AuthenticationPrincipal LoginUser loginUser) {
        Long count = notificationService.getUnreadCount(loginUser.getUserId());
        return Result.success(count);
    }

    /**
     * 标记为已读
     */
    @Operation(summary = "标记为已读")
    @PutMapping("/{id}/read")
    public Result<Void> markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        return Result.success();
    }

    /**
     * 标记全部为已读
     */
    @Operation(summary = "标记全部为已读")
    @PutMapping("/read-all")
    public Result<Void> markAllAsRead(@AuthenticationPrincipal LoginUser loginUser) {
        notificationService.markAllAsRead(loginUser.getUserId());
        return Result.success();
    }

    /**
     * 删除通知
     */
    @Operation(summary = "删除通知")
    @DeleteMapping("/{id}")
    public Result<Void> deleteNotification(@PathVariable Long id) {
        notificationService.deleteNotification(id);
        return Result.success();
    }

    /**
     * 删除当前用户的所有已读通知
     */
    @Operation(summary = "删除已读通知")
    @DeleteMapping("/read")
    public Result<Void> deleteRead(@AuthenticationPrincipal LoginUser loginUser) {
        notificationService.deleteReadNotifications(loginUser.getUserId());
        return Result.success();
    }
}
