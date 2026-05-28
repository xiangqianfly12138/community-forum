package com.haohao.service.impl;

import com.haohao.CommunityForumApplication;
import com.haohao.common.CacheConstants;
import com.haohao.common.Constants;
import com.haohao.entity.po.Notification;
import com.haohao.entity.po.SysUser;
import com.haohao.entity.vo.PageVO;
import com.haohao.entity.vo.NotificationVO;
import com.haohao.mapper.NotificationMapper;
import com.haohao.mapper.SysRoleMapper;
import com.haohao.mapper.SysUserMapper;
import com.haohao.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

/**
 * 通知服务实现类
 *
 * @author haohao
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationMapper notificationMapper;
    private final SysUserMapper sysUserMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SimpMessagingTemplate messagingTemplate;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendLikeNotification(Long fromUserId, Long toUserId, Long targetId, Integer targetType) {
        // 不给自己发通知
        if (fromUserId.equals(toUserId)) {
            return;
        }

        Notification notification = new Notification();
        notification.setUserId(toUserId);
        notification.setType(1); // 1-点赞
        notification.setFromUserId(fromUserId);
        notification.setTargetId(targetId);
        notification.setTargetType(targetType);
        notification.setContent(targetType == 1 ? "赞了你的帖子" : "赞了你的评论");
        notification.setIsRead(0);
        notification.setCreateTime(LocalDateTime.now());

        notificationMapper.insert(notification);

        // 通过WebSocket发送实时通知
        sendWebSocketNotification(toUserId, notification);
        clearUnreadCache(toUserId);
        clearListCache(toUserId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendCommentNotification(Long fromUserId, Long toUserId, Long targetId, Integer targetType, String content) {
        // 不给自己发通知
        if (fromUserId.equals(toUserId)) {
            return;
        }

        Notification notification = new Notification();
        notification.setUserId(toUserId);
        notification.setType(targetType == 1 ? 2 : 3); // 2-评论 3-回复
        notification.setFromUserId(fromUserId);
        notification.setTargetId(targetId);
        notification.setTargetType(targetType);
        
        String shortContent = content.length() > 50 ? content.substring(0, 50) + "..." : content;
        notification.setContent(targetType == 1 ? "评论了你的帖子：" + shortContent : "回复了你：" + shortContent);
        notification.setIsRead(0);
        notification.setCreateTime(LocalDateTime.now());

        notificationMapper.insert(notification);

        // 通过WebSocket发送实时通知
        sendWebSocketNotification(toUserId, notification);
        clearUnreadCache(toUserId);
        clearListCache(toUserId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendCollectNotification(Long fromUserId, Long toUserId, Long postId) {
        // 不给自己发通知
        if (fromUserId.equals(toUserId)) {
            return;
        }

        Notification notification = new Notification();
        notification.setUserId(toUserId);
        notification.setType(4); // 4-收藏
        notification.setFromUserId(fromUserId);
        notification.setTargetId(postId);
        notification.setTargetType(1); // 1-帖子
        notification.setContent("收藏了你的帖子");
        notification.setIsRead(0);
        notification.setCreateTime(LocalDateTime.now());

        notificationMapper.insert(notification);

        // 通过WebSocket发送实时通知
        sendWebSocketNotification(toUserId, notification);
        clearUnreadCache(toUserId);
        clearListCache(toUserId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendSystemNotification(Long toUserId, String content) {
        Notification notification = new Notification();
        notification.setUserId(toUserId);
        notification.setType(5); // 5-系统通知
        notification.setFromUserId(null);
        notification.setTargetId(null);
        notification.setTargetType(null);
        notification.setContent(content);
        notification.setIsRead(0);
        notification.setCreateTime(LocalDateTime.now());

        notificationMapper.insert(notification);

        // 通过WebSocket发送实时通知
        sendWebSocketNotification(toUserId, notification);
        clearUnreadCache(toUserId);
        clearListCache(toUserId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendAuditRejectNotification(Long toUserId, Integer targetType, Long targetId, String reason) {
        Notification notification = new Notification();
        notification.setUserId(toUserId);
        notification.setType(5); // 系统通知
        notification.setFromUserId(null);
        notification.setTargetId(targetId);
        notification.setTargetType(targetType);
        notification.setContent(reason == null ? "审核未通过" : reason);
        notification.setIsRead(0);
        notification.setCreateTime(LocalDateTime.now());

        notificationMapper.insert(notification);
        sendWebSocketNotification(toUserId, notification);
        clearUnreadCache(toUserId);
        clearListCache(toUserId);
    }

    @Override
    public List<NotificationVO> getUserNotifications(Long userId, Integer isRead, Integer pageNum, Integer pageSize) {
        int page = (pageNum == null || pageNum < 1) ? 1 : pageNum;
        int size = (pageSize == null || pageSize < 1) ? 50 : Math.min(pageSize, 200);
        int offset = (page - 1) * size;

        String key = CacheConstants.NOTIFY_LIST_KEY + userId +
                ":r:" + (isRead == null ? "all" : isRead) +
                ":p:" + page +
                ":s:" + size;

        @SuppressWarnings("unchecked")
        List<NotificationVO> cached = CommunityForumApplication.CacheHelper.getValue(redisTemplate, key, List.class);
        if (cached != null) {
            return cached.isEmpty() ? Collections.emptyList() : List.copyOf(cached);
        }

        List<NotificationVO> list = notificationMapper.selectByUserId(userId, isRead, offset, size);
        List<NotificationVO> toCache = (list == null || list.isEmpty()) ? Collections.emptyList() : list;
        CommunityForumApplication.CacheHelper.setValue(redisTemplate, key, toCache, CacheConstants.NOTIFY_LIST_TTL, 10);
        return toCache;
    }

    @Override
    public Long getUnreadCount(Long userId) {
        String key = com.haohao.common.CacheConstants.NOTIFY_UNREAD_KEY + userId;
        Long cached = CommunityForumApplication.CacheHelper.getValue(redisTemplate, key, Long.class);
        if (cached != null) {
            return cached;
        }
        Long count = notificationMapper.countUnread(userId);
        CommunityForumApplication.CacheHelper.setValue(redisTemplate, key, count, com.haohao.common.CacheConstants.UNREAD_TTL, 5);
        return count;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAsRead(Long id) {
        Long userId = notificationMapper.selectUserIdById(id);
        notificationMapper.markAsRead(id);
        clearUnreadCache(userId);
        clearListCache(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAllAsRead(Long userId) {
        notificationMapper.markAllAsRead(userId);
        clearUnreadCache(userId);
        clearListCache(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteNotification(Long id) {
        Long userId = notificationMapper.selectUserIdById(id);
        notificationMapper.deleteById(id);
        clearUnreadCache(userId);
        clearListCache(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteReadNotifications(Long userId) {
        notificationMapper.deleteRead(userId);
        clearUnreadCache(userId);
        clearListCache(userId);
    }

    @Override
    public PageVO<NotificationVO> getAdminNotificationPage(String keyword, Integer sendType, Integer pageNum, Integer pageSize) {
        int page = (pageNum == null || pageNum < 1) ? 1 : pageNum;
        int size = (pageSize == null || pageSize < 1) ? 10 : Math.min(pageSize, 200);
        int offset = (page - 1) * size;

        List<NotificationVO> list = notificationMapper.selectAdminList(keyword, sendType, offset, size);
        Long total = notificationMapper.countAdminList(keyword, sendType);
        return new PageVO<>(page, size, total == null ? 0L : total, list == null ? Collections.emptyList() : list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createAdminNotification(Long senderId, String content, Integer sendType, Long targetUserId) {
        if (sendType == null || (!sendType.equals(1) && !sendType.equals(2))) {
            throw new IllegalArgumentException("发送方式不合法");
        }
        String safeContent = content == null ? "" : content;

        if (sendType == 1) {
            // 广播（除超管），使用同一时间戳，便于在管理端列表中按广播批次聚合显示
            LocalDateTime now = LocalDateTime.now();
            List<SysUser> users = sysUserMapper.selectList(null, null, Constants.STATUS_NORMAL);
            if (users == null || users.isEmpty()) {
                return;
            }
            for (SysUser user : users) {
                if (user == null || user.getId() == null) {
                    continue;
                }
                if (isSuperAdmin(user.getId())) {
                    continue;
                }
                Notification notification = buildSystemNotification(user.getId(), senderId, safeContent, 0, now);
                notificationMapper.insert(notification);
                sendWebSocketNotification(user.getId(), notification);
                clearUnreadCache(user.getId());
                clearListCache(user.getId());
            }
        } else {
            // 单发
            if (targetUserId == null) {
                throw new IllegalArgumentException("单发模式必须选择用户");
            }
            Notification notification = buildSystemNotification(targetUserId, senderId, safeContent, 3, LocalDateTime.now());
            notificationMapper.insert(notification);
            sendWebSocketNotification(targetUserId, notification);
            clearUnreadCache(targetUserId);
            clearListCache(targetUserId);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAdminNotification(Long id, String content) {
        notificationMapper.updateContent(id, content);
        Long userId = notificationMapper.selectUserIdById(id);
        clearUnreadCache(userId);
        clearListCache(userId);
    }

    private Notification buildSystemNotification(Long toUserId, Long senderId, String content, Integer targetType, LocalDateTime createTime) {
        Notification notification = new Notification();
        notification.setUserId(toUserId);
        notification.setType(5); // 系统通知
        notification.setFromUserId(senderId);
        notification.setTargetId(null);
        notification.setTargetType(targetType); // 0 广播标记，3 单发标记
        notification.setContent(content);
        notification.setIsRead(0);
        notification.setCreateTime(createTime == null ? LocalDateTime.now() : createTime);
        return notification;
    }

    private boolean isSuperAdmin(Long userId) {
        List<String> roles = sysRoleMapper.selectRoleKeysByUserId(userId);
        if (roles == null || roles.isEmpty()) {
            return false;
        }
        return new HashSet<>(roles).contains(Constants.ROLE_ADMIN);
    }

    /**
     * 通过WebSocket发送实时通知
     */
    @SuppressWarnings({"DataFlowIssue", "ConstantConditions"})
    private void sendWebSocketNotification(Long userId, Notification notification) {
        try {
            // Spring convertAndSendToUser 使用 Principal#getName 作为 key，这里需要传入用户名
            var user = sysUserMapper.selectById(userId);
            if (user == null || user.getUsername() == null) {
                log.warn("发送通知失败，未找到用户或用户名为空, userId: {}", userId);
                return;
            }
            String username = user.getUsername();
            if (username == null) {
                log.warn("发送通知失败，用户名为空, userId: {}", userId);
                return;
            }
            Notification payload = java.util.Objects.requireNonNull(notification);
            messagingTemplate.convertAndSendToUser(username, "/queue/notifications", payload);
            log.info("WebSocket通知发送成功, userId: {}, username: {}, type: {}", userId, username, notification.getType());
        } catch (Exception e) {
            log.error("WebSocket通知发送失败", e);
        }
    }

    private void clearUnreadCache(Long userId) {
        if (userId == null) {
            return;
        }
        String key = com.haohao.common.CacheConstants.NOTIFY_UNREAD_KEY + userId;
        redisTemplate.delete(key);
    }

    private void clearListCache(Long userId) {
        if (userId == null) {
            return;
        }
        String pattern = CacheConstants.NOTIFY_LIST_KEY + userId + ":*";
        var keys = redisTemplate.keys(pattern);
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }
}
