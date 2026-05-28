package com.haohao.entity.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 私信会话概览
 */
@Data
public class SessionVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long friendId;
    private String friendNickname;
    private String friendAvatar;

    private String lastContent;
    private LocalDateTime lastTime;

    /** 未读数量（对当前用户而言） */
    private Long unreadCount;
}

