import request from '../utils/request'

// 获取帖子列表
export const getPostList = (params) => {
  return request({
    url: '/posts',
    method: 'get',
    params
  })
}

// 获取帖子详情
export const getPostDetail = (id) => {
  return request({
    url: `/post/${id}`,
    method: 'get'
  })
}

// 创建帖子
export const createPost = (data) => {
  return request({
    url: '/post',
    method: 'post',
    data
  })
}

// 更新帖子
export const updatePost = (data) => {
  return request({
    url: '/post',
    method: 'put',
    data
  })
}

// 删除帖子
export const deletePost = (id) => {
  return request({
    url: `/post/${id}`,
    method: 'delete'
  })
}

// 获取我的帖子列表
export const getMyPosts = (status) => {
  return request({
    url: '/user/posts',
    method: 'get',
    params: { status }
  })
}

// 获取用户帖子列表
export const getUserPosts = (userId) => {
  return request({
    url: `/user/${userId}/posts`,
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

// 检查是否已点赞帖子
export const hasLikedPost = (postId) => {
  return request({
    url: `/post/${postId}/liked`,
    method: 'get'
  })
}

// 收藏/取消收藏帖子
export const collectPost = (postId) => {
  return request({
    url: `/post/${postId}/collect`,
    method: 'post'
  })
}

// 检查是否已收藏帖子
export const hasCollectedPost = (postId) => {
  return request({
    url: `/post/${postId}/collected`,
    method: 'get'
  })
}

// 获取我的收藏列表
export const getMyCollects = () => {
  return request({
    url: '/user/collects',
    method: 'get'
  })
}

// 获取关注用户的帖子列表
export const getFollowingPosts = (params) => {
  return request({
    url: '/posts/following',
    method: 'get',
    params
  })
}

// 上传帖子图片
export const uploadPostImage = (file) => {
  const form = new FormData()
  form.append('file', file)
  return request({
    url: '/file/upload/post',
    method: 'post',
    data: form,
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}