import request from '../utils/request'

export const getPostList = (params) => {
  return request({
    url: '/admin/posts',
    method: 'get',
    params
  })
}

export const getPostDetail = (postId) => {
  return request({
    url: `/post/${postId}`,
    method: 'get'
  })
}

export const auditPost = (postId, data) => {
  return request({
    url: `/admin/post/${postId}/audit`,
    method: 'put',
    params: data
  })
}

export const setTopStatus = (postId, isTop) => {
  return request({
    url: `/admin/post/${postId}/top`,
    method: 'put',
    params: { isTop }
  })
}

export const setEssenceStatus = (postId, isEssence) => {
  return request({
    url: `/admin/post/${postId}/essence`,
    method: 'put',
    params: { isEssence }
  })
}

export const deletePost = (postId) => {
  return request({
    url: `/post/${postId}`,
    method: 'delete'
  })
}
