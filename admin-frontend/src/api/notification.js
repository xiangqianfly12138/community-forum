import request from '../utils/request'

// 管理端通知列表
export const listNotifications = (params) => {
  return request({
    url: '/admin/notifications',
    method: 'get',
    params
  })
}

// 创建通知（支持广播/单发）
export const createNotification = (data) => {
  return request({
    url: '/admin/notifications',
    method: 'post',
    data
  })
}

// 更新通知
export const updateNotification = (id, data) => {
  return request({
    url: `/admin/notifications/${id}`,
    method: 'put',
    data
  })
}

