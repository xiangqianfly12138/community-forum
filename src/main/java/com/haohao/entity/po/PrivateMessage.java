package com.haohao.entity.po;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 私信消息
 */
@Data
public class PrivateMessage implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    /** 发送者 */
    private Long fromUserId;

    /** 接收者 */
    private Long toUserId;

    /** 内容 */
    private String content;

    /** 是否已读 0 未读 1 已读（相对接收者） */
    private Integer isRead;

    /** 是否删除 0 未删除 1 已删除 */
    private Integer isDeleted;

    /** 是否撤回 0 未撤回 1 已撤回 */
    private Integer isRecalled;

    /** 创建时间 */
    private LocalDateTime createTime;
}

