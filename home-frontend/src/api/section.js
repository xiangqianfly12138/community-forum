import request from '../utils/request'

// 获取板块列表
export const getSectionList = (status) => {
  return request({
    url: '/sections',
    method: 'get',
    params: { status }
  })
}

// 获取板块详情
export const getSectionDetail = (id) => {
  return request({
    url: `/section/${id}`,
    method: 'get'
  })
}

// 获取板块树形结构
export const getSectionTree = () => {
  return request({
    url: '/sections/tree',
    method: 'get'
  })
}
