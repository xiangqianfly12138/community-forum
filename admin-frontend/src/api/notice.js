import request from '../utils/request'

export const createNotice = (data) => {
  return request({
    url: '/admin/notice',
    method: 'post',
    data
  })
}

export const listNotices = (params) => {
  return request({
    url: '/admin/notice',
    method: 'get',
    params
  })
}

export const updateNotice = (id, data) => {
  return request({
    url: `/admin/notice/${id}`,
    method: 'put',
    data
  })
}

export const deleteNotice = (id) => {
  return request({
    url: `/admin/notice/${id}`,
    method: 'delete'
  })
}

