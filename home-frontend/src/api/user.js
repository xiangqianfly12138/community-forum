import request from '../utils/request'

// 登录
export const login = (data) => {
  return request({
    url: '/auth/login',
    method: 'post',
    data
  })
}

// 注册
export const register = (data) => {
  return request({
    url: '/auth/register',
    method: 'post',
    data
  })
}

// 获取当前用户信息
export const getUserInfo = () => {
  return request({
    url: '/user/info',
    method: 'get'
  })
}

// 获取指定用户信息
export const getUserProfile = (userId) => {
  return request({
    url: `/user/profile/${userId}`,
    method: 'get'
  })
}

// 更新用户资料
export const updateUserProfile = (data) => {
  return request({
    url: '/user/profile',
    method: 'put',
    data
  })
}

// 获取用户帖子列表
export const getUserPosts = (userId, params) => {
  return request({
    url: `/user/profile/${userId}/posts`,
    method: 'get',
    params
  })
}

// 获取用户收藏列表
export const getUserCollections = (userId, params) => {
  return request({
    url: `/user/profile/${userId}/collections`,
    method: 'get',
    params
  })
}

// 获取用户评论列表
export const getUserComments = (userId, params) => {
  return request({
    url: `/user/profile/${userId}/comments`,
    method: 'get',
    params
  })
}

// 获取用户关注列表（仅本人可查）
export const getUserFollowings = (userId, params) => {
  return request({
    url: `/user/profile/${userId}/followings`,
    method: 'get',
    params
  })
}

// 获取用户粉丝列表（仅本人可查）
export const getUserFollowers = (userId, params) => {
  return request({
    url: `/user/profile/${userId}/followers`,
    method: 'get',
    params
  })
}

// 发送消息
export const sendMessage = (data) => {
  return request({
    url: '/user/message',
    method: 'post',
    data
  })
}

// 关注用户
export const followUser = (userId) => {
  return request({
    url: `/user/follow/${userId}`,
    method: 'post'
  })
}

// 取消关注用户
export const unfollowUser = (userId) => {
  return request({
    url: `/user/follow/${userId}`,
    method: 'delete'
  })
}

// 检查关注状态
export const checkFollowStatus = (userId) => {
  return request({
    url: `/user/follow/${userId}/status`,
    method: 'get'
  })
}

// 上传头像
export const uploadAvatar = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/file/upload/avatar',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}