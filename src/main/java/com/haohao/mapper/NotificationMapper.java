package com.haohao.mapper;

import com.haohao.entity.po.Notification;
import com.haohao.entity.vo.NotificationVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 通知Mapper接口
 *
 * @author haohao
 */
@Mapper
public interface NotificationMapper {

    /**
     * 插入通知
     */
    int insert(Notification notification);

    /**
     * 根据用户ID查询通知列表
     */
    List<NotificationVO> selectByUserId(@Param("userId") Long userId,
                                       @Param("isRead") Integer isRead,
                                       @Param("offset") Integer offset,
                                       @Param("pageSize") Integer pageSize);

    /**
     * 查询未读通知数量
     */
    Long countUnread(@Param("userId") Long userId);

    /**
     * 标记为已读
     */
    int markAsRead(@Param("id") Long id);

    /**
     * 标记全部为已读
     */
    int markAllAsRead(@Param("userId") Long userId);

    /**
     * 删除通知
     */
    int deleteById(@Param("id") Long id);

    /**
     * 删除当前用户所有已读通知
     */
    int deleteRead(@Param("userId") Long userId);

    /**
     * 查询通知所属用户
     */
    Long selectUserIdById(@Param("id") Long id);

    /**
     * 管理端查询通知列表（系统通知）
     */
    List<NotificationVO> selectAdminList(@Param("keyword") String keyword,
                                         @Param("sendType") Integer sendType,
                                         @Param("offset") Integer offset,
                                         @Param("pageSize") Integer pageSize);

    /**
     * 管理端查询通知总数
     */
    Long countAdminList(@Param("keyword") String keyword,
                        @Param("sendType") Integer sendType);

    /**
     * 管理端更新通知内容
     */
    int updateContent(@Param("id") Long id,
                      @Param("content") String content);
}
