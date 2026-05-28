package com.haohao.service;

import com.haohao.entity.vo.PageVO;
import com.haohao.entity.vo.PrivateMessageVO;
import com.haohao.entity.vo.SessionVO;

import java.util.List;

public interface PrivateMessageService {

    void sendMessage(Long fromUserId, Long toUserId, String content);

    PageVO<PrivateMessageVO> listMessages(Long userId, Long friendId, Integer pageNum, Integer pageSize);

    List<SessionVO> listSessions(Long userId);

    void markRead(Long userId, Long friendId);

    /**
     * 获取未读统计（按好友分组）
     */
    List<com.haohao.entity.vo.UnreadStat> getUnreadStats(Long userId);

    /**
     * 删除消息
     */
    void deleteMessage(Long userId, Long messageId);

    /**
     * 撤回消息（2分钟内）
     */
    void recallMessage(Long userId, Long messageId);
}

