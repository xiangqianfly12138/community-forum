import request from '../utils/request'

// 获取所有板块列表（管理员）
export const getSectionList = (status) => {
  return request({
    url: '/admin/sections',
    method: 'get',
    params: { status }
  })
}

// 获取板块树形结构
export const getSectionTree = () => {
  return request({
    url: '/sections/tree',
    method: 'get'
  })
}

// 获取板块详情
export const getSectionById = (id) => {
  return request({
    url: `/section/${id}`,
    method: 'get'
  })
}

// 创建板块
export const createSection = (data) => {
  return request({
    url: '/admin/section',
    method: 'post',
    data
  })
}

// 更新板块
export const updateSection = (data) => {
  return request({
    url: '/admin/section',
    method: 'put',
    data
  })
}

// 删除板块
export const deleteSection = (id) => {
  return request({
    url: `/admin/section/${id}`,
    method: 'delete'
  })
}
