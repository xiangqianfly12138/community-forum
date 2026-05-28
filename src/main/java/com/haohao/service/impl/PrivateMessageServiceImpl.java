package com.haohao.service.impl;

import com.haohao.CommunityForumApplication;
import com.haohao.entity.po.PrivateMessage;
import com.haohao.entity.po.SysUser;
import com.haohao.entity.vo.PageVO;
import com.haohao.entity.vo.PrivateMessageVO;
import com.haohao.entity.vo.SessionVO;
import com.haohao.entity.vo.UnreadStat;
import com.haohao.exception.BusinessException;
import com.haohao.mapper.PrivateMessageMapper;
import com.haohao.mapper.SysUserMapper;
import com.haohao.service.PrivateMessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
public class PrivateMessageServiceImpl implements PrivateMessageService {

    private final PrivateMessageMapper privateMessageMapper;
    private final SysUserMapper userMapper;
    private final SimpMessagingTemplate messagingTemplate;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    @SuppressWarnings("null")
    public void sendMessage(Long fromUserId, Long toUserId, String content) {
        if (Objects.equals(fromUserId, toUserId)) {
            throw new BusinessException("不能给自己发私信");
        }
        SysUser toUser = userMapper.selectById(toUserId);
        if (toUser == null) {
            throw new BusinessException("用户不存在");
        }
        PrivateMessage message = new PrivateMessage();
        message.setFromUserId(fromUserId);
        message.setToUserId(toUserId);
        message.setContent(content);
        message.setIsRead(0);
        message.setIsDeleted(0);
        message.setIsRecalled(0);
        message.setCreateTime(LocalDateTime.now());
        privateMessageMapper.insert(message);

        // 推送实时私信给接收方
        try {
            // 使用对方的用户名作为 STOMP 用户目的地，需与 WebSocket 鉴权中设置的 Principal 名称一致
            String userDest = java.util.Objects.requireNonNull(toUser.getUsername());
            messagingTemplate.convertAndSendToUser(
                    userDest,
                    "/queue/privateMessage",
                    message
            );
        } catch (Exception e) {
            // 推送失败不影响发送
            log.warn("推送私信实时消息失败, toUserId: {}", toUserId, e);
        }

        clearUnreadCache(toUserId);
    }

    @Override
    public PageVO<PrivateMessageVO> listMessages(Long userId, Long friendId, Integer pageNum, Integer pageSize) {
        int page = (pageNum == null || pageNum < 1) ? 1 : pageNum;
        int size = (pageSize == null || pageSize < 1) ? 20 : pageSize;
        int offset = (page - 1) * size;
        List<PrivateMessageVO> list = privateMessageMapper.selectMessages(userId, friendId, offset, size);
        long total = privateMessageMapper.countMessages(userId, friendId);
        return new PageVO<>(page, size, total, list);
    }

    @Override
    public List<SessionVO> listSessions(Long userId) {
        List<PrivateMessageVO> all = privateMessageMapper.selectAllByUser(userId);
        if (all == null || all.isEmpty()) {
            return new ArrayList<>();
        }
        Map<Long, Long> unreadMap = new LinkedHashMap<>();
        for (UnreadStat stat : getUnreadStats(userId)) {
            if (stat.getFriendId() != null) {
                unreadMap.put(stat.getFriendId(), stat.getUnreadCount() == null ? 0L : stat.getUnreadCount());
            }
        }
        // 以最新消息遍历构建会话
        Map<Long, SessionVO> sessionMap = new LinkedHashMap<>();
        for (PrivateMessageVO msg : all) {
            Long friendId = Objects.equals(msg.getFromUserId(), userId) ? msg.getToUserId() : msg.getFromUserId();
            if (sessionMap.containsKey(friendId)) {
                continue;
            }
            SessionVO vo = new SessionVO();
            vo.setFriendId(friendId);
            vo.setLastContent(msg.getContent());
            vo.setLastTime(msg.getCreateTime());
            // 未读数
            Long unread = unreadMap.getOrDefault(friendId, 0L);
            vo.setUnreadCount(unread);
            // 用户信息
            SysUser friend = userMapper.selectById(friendId);
            if (friend != null) {
                vo.setFriendNickname(friend.getNickname());
                vo.setFriendAvatar(friend.getAvatar());
            }
            sessionMap.put(friendId, vo);
        }
        return new ArrayList<>(sessionMap.values());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markRead(Long userId, Long friendId) {
        privateMessageMapper.markRead(userId, friendId);
        clearUnreadCache(userId);
    }

    @Override
    public List<UnreadStat> getUnreadStats(Long userId) {
        String key = com.haohao.common.CacheConstants.PM_UNREAD_KEY + userId;
        @SuppressWarnings("unchecked")
        List<UnreadStat> cached = CommunityForumApplication.CacheHelper.getValue(redisTemplate, key, List.class);
        if (cached != null) {
            //noinspection unchecked
            return new ArrayList<>((List<UnreadStat>) cached);
        }
        List<UnreadStat> stats = privateMessageMapper.countUnreadByFriend(userId);
        CommunityForumApplication.CacheHelper.setValue(redisTemplate, key, stats, com.haohao.common.CacheConstants.UNREAD_TTL, 5);
        return stats;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMessage(Long userId, Long messageId) {
        PrivateMessageVO message = privateMessageMapper.selectById(messageId);
        if (message == null) {
            throw new BusinessException("消息不存在");
        }
        // 只能删除自己发送或接收的消息
        if (!Objects.equals(message.getFromUserId(), userId) && !Objects.equals(message.getToUserId(), userId)) {
            throw new BusinessException("无权删除此消息");
        }
        int result = privateMessageMapper.deleteMessage(messageId, userId);
        if (result == 0) {
            throw new BusinessException("删除失败");
        }
        clearUnreadCache(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recallMessage(Long userId, Long messageId) {
        PrivateMessageVO message = privateMessageMapper.selectById(messageId);
        if (message == null) {
            throw new BusinessException("消息不存在");
        }
        // 只能撤回自己发送的消息
        if (!Objects.equals(message.getFromUserId(), userId)) {
            throw new BusinessException("只能撤回自己发送的消息");
        }
        // 检查是否已撤回
        if (message.getIsRecalled() != null && message.getIsRecalled() == 1) {
            throw new BusinessException("消息已被撤回");
        }
        int result = privateMessageMapper.recallMessage(messageId, userId);
        if (result == 0) {
            throw new BusinessException("撤回失败，可能已超过2分钟或消息不存在");
        }
    }

    private void clearUnreadCache(Long userId) {
        if (userId == null) {
            return;
        }
        String key = com.haohao.common.CacheConstants.PM_UNREAD_KEY + userId;
        redisTemplate.delete(key);
    }
}

