package com.haohao.service;

import com.haohao.entity.vo.NotificationVO;

import java.util.List;

/**
 * 通知服务接口
 *
 * @author haohao
 */
public interface NotificationService {

    /**
     * 发送点赞通知
     *
     * @param fromUserId 点赞用户ID
     * @param toUserId   接收用户ID
     * @param targetId   目标ID（帖子或评论）
     * @param targetType 目标类型：1-帖子 2-评论
     */
    void sendLikeNotification(Long fromUserId, Long toUserId, Long targetId, Integer targetType);

    /**
     * 发送评论通知
     *
     * @param fromUserId 评论用户ID
     * @param toUserId   接收用户ID
     * @param targetId   目标ID（帖子或评论）
     * @param targetType 目标类型：1-帖子 2-评论
     * @param content    评论内容
     */
    void sendCommentNotification(Long fromUserId, Long toUserId, Long targetId, Integer targetType, String content);

    /**
     * 发送收藏通知
     *
     * @param fromUserId 收藏用户ID
     * @param toUserId   接收用户ID
     * @param postId     帖子ID
     */
    void sendCollectNotification(Long fromUserId, Long toUserId, Long postId);

    /**
     * 发送系统通知
     *
     * @param toUserId 接收用户ID
     * @param content  通知内容
     */
    void sendSystemNotification(Long toUserId, String content);

    /**
     * 发送审核未通过系统通知
     *
     * @param toUserId    接收用户ID
     * @param targetType  目标类型：1-帖子 2-评论
     * @param targetId    目标ID
     * @param reason      未通过原因
     */
    void sendAuditRejectNotification(Long toUserId, Integer targetType, Long targetId, String reason);

    /**
     * 发送私信通知（占位，便于后续私信模块对接）
     *
     * @param fromUserId 发送方
     * @param toUserId   接收方
     * @param content    内容
     */
    default void sendPrivateMessageNotification(Long fromUserId, Long toUserId, String content) {
        // TODO: 私信模块接入时实现
    }

    /**
     * 管理端：分页查询系统通知
     */
    com.haohao.entity.vo.PageVO<NotificationVO> getAdminNotificationPage(String keyword, Integer sendType, Integer pageNum, Integer pageSize);

    /**
     * 管理端：创建系统通知（广播或单发）
     *
     * @param senderId    发送人
     * @param content     通知内容
     * @param sendType    发送方式：1-广播（除超管） 2-单发
     * @param targetUserId 单发目标用户ID（sendType=2必填）
     */
    void createAdminNotification(Long senderId, String content, Integer sendType, Long targetUserId);

    /**
     * 管理端：更新通知内容
     */
    void updateAdminNotification(Long id, String content);

    /**
     * 获取用户通知列表
     *
     * @param userId 用户ID
     * @param isRead 是否已读（可为空）
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 通知列表
     */
    List<NotificationVO> getUserNotifications(Long userId, Integer isRead, Integer pageNum, Integer pageSize);

    /**
     * 获取未读通知数量
     *
     * @param userId 用户ID
     * @return 未读数量
     */
    Long getUnreadCount(Long userId);

    /**
     * 标记为已读
     *
     * @param id 通知ID
     */
    void markAsRead(Long id);

    /**
     * 标记全部为已读
     *
     * @param userId 用户ID
     */
    void markAllAsRead(Long userId);

    /**
     * 删除通知
     *
     * @param id 通知ID
     */
    void deleteNotification(Long id);

    /**
     * 删除当前用户的所有已读通知
     *
     * @param userId 用户ID
     */
    void deleteReadNotifications(Long userId);
}
