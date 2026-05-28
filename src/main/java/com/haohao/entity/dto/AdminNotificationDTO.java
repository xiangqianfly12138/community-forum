package com.haohao.entity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 管理端通知创建/更新 DTO
 */
@Data
public class AdminNotificationDTO {

    /** 标题（可选） */
    private String title;

    /** 内容 */
    @NotBlank(message = "通知内容不能为空")
    private String content;

    /** 发送方式：1-广播（除超管） 2-单发 */
    @NotNull(message = "发送方式不能为空")
    private Integer sendType;

    /** 单发目标用户ID（sendType=2 必填） */
    private Long targetUserId;
}

