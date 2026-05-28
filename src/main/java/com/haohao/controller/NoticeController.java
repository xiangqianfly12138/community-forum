package com.haohao.controller;

import com.haohao.common.Result;
import com.haohao.entity.po.Notice;
import com.haohao.entity.vo.PageVO;
import com.haohao.security.LoginUser;
import com.haohao.service.NoticeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/admin/notice")
@RequiredArgsConstructor
@Tag(name = "公告管理", description = "后台公告发布")
public class NoticeController {

    private final NoticeService noticeService;

    @Operation(summary = "发布公告")
    @PreAuthorize("hasAnyRole('ADMIN','MODERATOR')")
    @PostMapping
    public Result<Void> publish(@AuthenticationPrincipal LoginUser loginUser,
                                @RequestBody Map<String, String> payload) {
        String title = payload.get("title");
        String content = payload.get("content");
        Integer type = payload.get("type") != null ? Integer.valueOf(payload.get("type")) : 1;
        noticeService.publishNotice(loginUser.getUserId(), title, content, type);
        return Result.success();
    }

    @Operation(summary = "公告列表（分页）")
    @PreAuthorize("hasAnyRole('ADMIN','MODERATOR')")
    @GetMapping
    public Result<PageVO<Notice>> list(@RequestParam(defaultValue = "1") Integer pageNum,
                                       @RequestParam(defaultValue = "10") Integer pageSize,
                                       @RequestParam(required = false) String keyword,
                                       @RequestParam(required = false) Integer type) {
        return Result.success(noticeService.listNotices(pageNum, pageSize, keyword, type));
    }

    @Operation(summary = "更新公告")
    @PreAuthorize("hasAnyRole('ADMIN','MODERATOR')")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id,
                               @AuthenticationPrincipal LoginUser loginUser,
                               @RequestBody Map<String, String> payload) {
        String title = payload.get("title");
        String content = payload.get("content");
        Integer status = payload.get("status") != null ? Integer.valueOf(payload.get("status")) : 1;
        Integer type = payload.get("type") != null ? Integer.valueOf(payload.get("type")) : null;
        noticeService.updateNotice(loginUser.getUserId(), id, title, content, status, type);
        return Result.success();
    }

    @Operation(summary = "删除公告")
    @PreAuthorize("hasAnyRole('ADMIN','MODERATOR')")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        noticeService.deleteNotice(id);
        return Result.success();
    }
}

