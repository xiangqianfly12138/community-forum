import request from '../utils/request'

// 获取互相关注的好友列表
export const getFriends = () => {
  return request({
    url: '/user/friends',
    method: 'get'
  })
}


