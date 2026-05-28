import request from '../utils/request'

// 获取评论列表
export const getCommentList = (params) => {
  return request({
    url: '/admin/comments',
    method: 'get',
    params
  })
}

// 审核评论
export const auditComment = (data) => {
  return request({
    url: '/admin/audit/comment',
    method: 'put',
    data
  })
}

// 删除评论
export const deleteComment = (id) => {
  return request({
    url: `/admin/comment/${id}`,
    method: 'delete'
  })
}
