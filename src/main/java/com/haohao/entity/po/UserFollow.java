package com.haohao.entity.po;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户关注关系
 */
@Data
public class UserFollow {

    private Long id;

    /** 关注发起人 */
    private Long userId;

    /** 被关注用户 */
    private Long targetUserId;

    private LocalDateTime createTime;
}

