package com.haohao.controller;

import com.haohao.common.Result;
import com.haohao.entity.vo.PageVO;
import com.haohao.entity.vo.PrivateMessageVO;
import com.haohao.entity.vo.SessionVO;
import com.haohao.entity.vo.UnreadStat;
import com.haohao.security.LoginUser;
import com.haohao.service.PrivateMessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/message")
@RequiredArgsConstructor
@Tag(name = "私信", description = "私信消息接口")
public class PrivateMessageController {

    private final PrivateMessageService privateMessageService;

    @Operation(summary = "发送私信")
    @PostMapping("/send")
    public Result<Void> send(@AuthenticationPrincipal LoginUser loginUser,
                             @NotNull @RequestParam Long toUserId,
                             @NotBlank @RequestParam String content) {
        privateMessageService.sendMessage(loginUser.getUser().getId(), toUserId, content);
        return Result.success();
    }

    @Operation(summary = "获取与指定好友的消息列表")
    @GetMapping("/list")
    public Result<PageVO<PrivateMessageVO>> list(@AuthenticationPrincipal LoginUser loginUser,
                                                 @NotNull @RequestParam Long friendId,
                                                 @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
                                                 @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") Integer pageSize) {
        PageVO<PrivateMessageVO> page = privateMessageService.listMessages(loginUser.getUser().getId(), friendId, pageNum, pageSize);
        return Result.success(page);
    }

    @Operation(summary = "会话列表（互相关注好友 + 最近消息）")
    @GetMapping("/sessions")
    public Result<List<SessionVO>> sessions(@AuthenticationPrincipal LoginUser loginUser) {
        List<SessionVO> list = privateMessageService.listSessions(loginUser.getUser().getId());
        return Result.success(list);
    }

    @Operation(summary = "将与某好友的消息标记为已读")
    @PutMapping("/read")
    public Result<Void> markRead(@AuthenticationPrincipal LoginUser loginUser,
                                 @NotNull @RequestParam Long friendId) {
        privateMessageService.markRead(loginUser.getUser().getId(), friendId);
        return Result.success();
    }

    @Operation(summary = "未读统计（按好友分组）")
    @GetMapping("/unread-stats")
    public Result<List<UnreadStat>> unreadStats(@AuthenticationPrincipal LoginUser loginUser) {
        List<UnreadStat> stats = privateMessageService.getUnreadStats(loginUser.getUser().getId());
        return Result.success(stats);
    }

    @Operation(summary = "删除消息")
    @DeleteMapping("/delete")
    public Result<Void> deleteMessage(@AuthenticationPrincipal LoginUser loginUser,
                                       @NotNull @RequestParam Long messageId) {
        privateMessageService.deleteMessage(loginUser.getUser().getId(), messageId);
        return Result.success();
    }

    @Operation(summary = "撤回消息（2分钟内）")
    @PutMapping("/recall")
    public Result<Void> recallMessage(@AuthenticationPrincipal LoginUser loginUser,
                                       @NotNull @RequestParam Long messageId) {
        privateMessageService.recallMessage(loginUser.getUser().getId(), messageId);
        return Result.success();
    }
}

