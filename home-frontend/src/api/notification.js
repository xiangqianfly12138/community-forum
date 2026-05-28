import request from '../utils/request'

// 获取通知列表（可选 isRead: 0 未读 1 已读）
export const getNotifications = (params) => {
  return request({
    url: '/notification/list',
    method: 'get',
    params
  })
}

// 获取未读通知数量
export const getUnreadNotificationCount = () => {
  return request({
    url: '/notification/unread-count',
    method: 'get'
  })
}

// 标记单条已读
export const markNotificationRead = (id) => {
  return request({
    url: `/notification/${id}/read`,
    method: 'put'
  })
}

// 标记全部已读
export const markAllNotificationRead = () => {
  return request({
    url: '/notification/read-all',
    method: 'put'
  })
}

// 删除通知
export const deleteNotification = (id) => {
  return request({
    url: `/notification/${id}`,
    method: 'delete'
  })
}

// 删除所有已读通知
export const deleteReadNotifications = () => {
  return request({
    url: '/notification/read',
    method: 'delete'
  })
}

