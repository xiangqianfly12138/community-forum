import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('../layout/AdminLayout.vue'),
    redirect: '/dashboard',
    meta: { requiresAuth: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/Dashboard.vue'),
        meta: { title: '数据统计' }
      },
      {
        path: 'sections',
        name: 'Sections',
        component: () => import('../views/Section/SectionList.vue'),
        meta: { title: '板块管理' }
      },
      {
        path: 'posts',
        name: 'Posts',
        component: () => import('../views/Post/PostList.vue'),
        meta: { title: '帖子管理' }
      },
      {
        path: 'comments',
        name: 'Comments',
        component: () => import('../views/Comment/CommentList.vue'),
        meta: { title: '评论管理' }
      },
      {
        path: 'audit/posts',
        name: 'AuditPosts',
        component: () => import('../views/Audit/PostAudit.vue'),
        meta: { title: '帖子审核' }
      },
      {
        path: 'audit/comments',
        name: 'AuditComments',
        component: () => import('../views/Audit/CommentAudit.vue'),
        meta: { title: '评论审核' }
      },
      {
        path: 'audit/sensitive',
        name: 'SensitiveWords',
        component: () => import('../views/Audit/SensitiveWords.vue'),
        meta: { title: '敏感词管理' }
      },
      {
        path: 'users',
        name: 'Users',
        component: () => import('../views/User/UserList.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'notices',
        name: 'Notices',
        component: () => import('../views/Notice/NoticeList.vue'),
        meta: { title: '公告管理' }
      },
      {
        path: 'notifications',
        name: 'Notifications',
        component: () => import('../views/Notice/NotificationManage.vue'),
        meta: { title: '通知管理' }
      },
      {
        path: 'notices/system',
        name: 'SystemNotices',
        component: () => import('../views/Notice/NoticeList.vue'),
        meta: { title: '系统公告' }
      },
      {
        path: 'notices/posts',
        name: 'PostNotices',
        component: () => import('../views/Notice/NoticeList.vue'),
        meta: { title: '帖子公告' }
      },
      {
        path: 'permission',
        name: 'Permission',
        component: () => import('../views/Permission/PermissionManage.vue'),
        meta: { title: '权限管理' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()

  try {
    if (userStore.token && !userStore.userInfo) {
      await userStore.loadUserInfo()
    }
  } catch (e) {
    // 如果拉取信息失败，强制退出
    userStore.logout()
    if (to.path !== '/login') {
      return next('/login')
    }
    return next()
  }

  if (to.meta.requiresAuth !== false && !userStore.token) {
    return next('/login')
  }

  if (to.path === '/login' && userStore.token) {
    return next('/')
  }

  const roles = userStore.userInfo?.roles || []
  const hasAdminAccess = roles.includes('ROLE_ADMIN') || roles.includes('ROLE_MODERATOR')

  if (to.meta.requiresAuth !== false && !hasAdminAccess) {
    ElMessage.error('无权限访问后台系统')
    userStore.logout()
    return next('/login')
  }

  return next()
})

export default router
