package com.haohao.mapper;

import com.haohao.entity.po.PrivateMessage;
import com.haohao.entity.vo.PrivateMessageVO;
import com.haohao.entity.vo.UnreadStat;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PrivateMessageMapper {

    int insert(PrivateMessage message);

    List<PrivateMessageVO> selectMessages(@Param("userId") Long userId,
                                          @Param("friendId") Long friendId,
                                          @Param("offset") Integer offset,
                                          @Param("limit") Integer limit);

    Long countMessages(@Param("userId") Long userId,
                       @Param("friendId") Long friendId);

    Long countUnread(@Param("userId") Long userId, @Param("friendId") Long friendId);

    int markRead(@Param("userId") Long userId, @Param("friendId") Long friendId);

    /**
     * 查询所有参与的消息（用于会话汇总）
     */
    List<PrivateMessageVO> selectAllByUser(@Param("userId") Long userId);

    /**
     * 按好友统计未读数量
     */
    List<UnreadStat> countUnreadByFriend(@Param("userId") Long userId);

    /**
     * 删除消息
     */
    int deleteMessage(@Param("messageId") Long messageId, @Param("userId") Long userId);

    /**
     * 撤回消息（2分钟内）
     */
    int recallMessage(@Param("messageId") Long messageId, @Param("userId") Long userId);

    /**
     * 根据ID查询消息
     */
    PrivateMessageVO selectById(@Param("messageId") Long messageId);
}

