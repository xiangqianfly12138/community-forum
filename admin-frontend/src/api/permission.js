import request from '../utils/request'

export const getRoles = () => {
  return request({
    url: '/admin/permission/roles',
    method: 'get'
  })
}

export const getMenus = () => {
  return request({
    url: '/admin/permission/menus',
    method: 'get'
  })
}

export const getRoleMenuIds = (roleId) => {
  return request({
    url: `/admin/permission/roles/${roleId}/menus`,
    method: 'get'
  })
}

export const updateRoleMenus = (roleId, data) => {
  return request({
    url: `/admin/permission/roles/${roleId}/menus`,
    method: 'put',
    data
  })
}

