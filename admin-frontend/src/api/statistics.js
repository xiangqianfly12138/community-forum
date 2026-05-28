import request from '../utils/request'

export const getOverviewStatistics = () => {
  return request({
    url: '/admin/statistics/overview',
    method: 'get'
  })
}

export const getUserStatistics = () => {
  return request({
    url: '/admin/statistics/user',
    method: 'get'
  })
}

export const getUserTrend = (days = 30) => {
  return request({
    url: '/admin/statistics/user/trend',
    method: 'get',
    params: { days }
  })
}

export const getPostStatistics = () => {
  return request({
    url: '/admin/statistics/post',
    method: 'get'
  })
}

export const getPostTrend = (days = 30) => {
  return request({
    url: '/admin/statistics/post/trend',
    method: 'get',
    params: { days }
  })
}

export const getSectionStatistics = () => {
  return request({
    url: '/admin/statistics/section',
    method: 'get'
  })
}
