import request from '../utils/request'

// 会话列表
export const listSessions = () => {
  return request({
    url: '/message/sessions',
    method: 'get'
  })
}

// 获取与好友的消息列表
export const listMessages = (friendId, params) => {
  return request({
    url: '/message/list',
    method: 'get',
    params: { friendId, ...(params || {}) }
  })
}

// 发送私信
export const sendMessage = (toUserId, content) => {
  return request({
    url: '/message/send',
    method: 'post',
    params: { toUserId, content }
  })
}

// 标记已读
export const markRead = (friendId) => {
  return request({
    url: '/message/read',
    method: 'put',
    params: { friendId }
  })
}

// 未读统计（按好友分组）
export const getUnreadStats = () => {
  return request({
    url: '/message/unread-stats',
    method: 'get'
  })
}

// 删除消息
export const deleteMessage = (messageId) => {
  return request({
    url: '/message/delete',
    method: 'delete',
    params: { messageId }
  })
}

// 撤回消息
export const recallMessage = (messageId) => {
  return request({
    url: '/message/recall',
    method: 'put',
    params: { messageId }
  })
}

