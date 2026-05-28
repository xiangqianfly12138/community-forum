import request from '../utils/request'

export const getMenuList = () => {
  return request({
    url: '/user/menus',
    method: 'get'
  })
}
