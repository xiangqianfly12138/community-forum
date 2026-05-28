package com.haohao.entity.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class UnreadStat implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long friendId;
    private Long unreadCount;
}

