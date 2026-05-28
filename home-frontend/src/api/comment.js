import request from '../utils/request'

// 发表评论
export const createComment = (data) => {
  return request({
    url: '/comment',
    method: 'post',
    data
  })
}

// 删除评论
export const deleteComment = (commentId) => {
  return request({
    url: `/comment/${commentId}`,
    method: 'delete'
  })
}

// 获取帖子评论列表(分页)
export const getPostComments = (postId, params) => {
  return request({
    url: `/post/${postId}/comments`,
    method: 'get',
    params
  })
}

// 获取子评论列表(分页)
export const getChildComments = (commentId, params) => {
  return request({
    url: `/comment/${commentId}/replies`,
    method: 'get',
    params
  })
}

// 获取我的评论列表
export const getMyComments = () => {
  return request({
    url: '/user/comments',
    method: 'get'
  })
}

// 点赞/取消点赞帖子
export const likePost = (postId) => {
  return request({
    url: `/post/${postId}/like`,
    method: 'post'
  })
}

// 点赞/取消点赞评论
export const likeComment = (commentId) => {
  return request({
    url: `/comment/${commentId}/like`,
    method: 'post'
  })
}

// 收藏/取消收藏帖子
export const collectPost = (postId) => {
  return request({
    url: `/post/${postId}/collect`,
    method: 'post'
  })
}

// 获取我的收藏列表
export const getMyCollects = () => {
  return request({
    url: '/user/collects',
    method: 'get'
  })
}
