import { createRouter, createWebHistory } from 'vue-router'
import HomeLayout from '../layout/HomeLayout.vue'

const routes = [
  {
    path: '/',
    component: HomeLayout,
    children: [
      {
        path: '',
        name: 'Home',
        component: () => import('../views/Home.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'post/:id',
        name: 'PostDetail',
        component: () => import('../views/PostDetail.vue'),
        meta: { title: '帖子详情' }
      },
      {
        path: 'post/create',
        name: 'CreatePost',
        component: () => import('../views/CreatePost.vue'),
        meta: { title: '发布帖子', requireAuth: true }
      },
      {
        path: 'post/edit/:id',
        name: 'EditPost',
        component: () => import('../views/CreatePost.vue'),
        meta: { title: '编辑帖子', requireAuth: true }
      },
      {
        path: 'user/:id',
        name: 'UserProfile',
        component: () => import('../views/UserProfile.vue'),
        meta: { title: '用户主页' }
      },
      {
        path: 'profile',
        name: 'MyProfile',
        component: () => import('../views/UserProfile.vue'),
        meta: { title: '个人主页', requireAuth: true }
      },
      {
        path: 'my',
        name: 'MyCenter',
        component: () => import('../views/MyCenter.vue'),
        meta: { title: '个人中心', requireAuth: true }
      },
      {
        path: 'section/:id',
        name: 'Section',
        component: () => import('../views/Section.vue'),
        meta: { title: '板块' }
      }
    ]
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue'),
    meta: { title: '注册' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  document.title = `${to.meta.title || '社区论坛'} - 社区论坛`
  
  if (to.meta.requireAuth) {
    const token = localStorage.getItem('home_token')
    if (!token) {
      next({ path: '/login', query: { redirect: to.fullPath } })
      return
    }
  }
  next()
})

export default router