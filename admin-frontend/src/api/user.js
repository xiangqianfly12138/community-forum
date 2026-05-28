import request from '../utils/request'

// 登录
export const login = (data) => {
  return request({
    url: '/auth/login',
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

// 登出
export const logout = () => {
  return request({
    url: '/user/logout',
    method: 'post'
  })
}

// 更新当前用户信息
export const updateUserInfo = (data) => {
  return request({
    url: '/user/info',
    method: 'put',
    data
  })
}

// ==================== 管理员接口 ====================

// 获取用户列表
export const getUserList = (params) => {
  return request({
    url: '/admin/users',
    method: 'get',
    params
  })
}

// 更新用户状态
export const updateUserStatus = (userId, status) => {
  return request({
    url: `/admin/user/${userId}/status`,
    method: 'put',
    params: { status }
  })
}

// 删除用户
export const deleteUser = (userId) => {
  return request({
    url: `/admin/user/${userId}`,
    method: 'delete'
  })
}

// 重置用户密码
export const resetUserPassword = (userId) => {
  return request({
    url: `/admin/user/${userId}/reset-password`,
    method: 'put'
  })
}

// 更新用户信息（头像、昵称）
export const updateUserProfile = (userId, data) => {
  return request({
    url: `/admin/user/${userId}/profile`,
    method: 'put',
    params: data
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
