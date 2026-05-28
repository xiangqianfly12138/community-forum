<template>
  <div class="home-layout">
    <!-- 顶部导航栏 -->
    <header class="header">
      <div class="header-content">
        <!-- Header 左侧 -->
        <div class="header-left">
          <div class="logo" @click="$router.push('/')">
            <el-icon><Platform /></el-icon>
            <span>社区论坛</span>
          </div>
        </div>
        
        <!-- Header 中间 -->
        <div class="header-center">
          <div class="search-bar">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索帖子、用户..."
              clearable
              @clear="handleClearSearch"
              @keyup.enter="handleSearch"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
          </div>
        </div>
        
        <!-- Header 右侧 -->
        <div class="header-right">
          <el-button type="primary" @click="handleCreatePost">
            <el-icon><Edit /></el-icon>
            发帖
          </el-button>
          
          <FriendDrawer v-if="userStore.isLogin" ref="friendRef" />

          <MessageNotification v-if="userStore.isLogin" ref="messageRef" />
          
          <template v-if="userStore.isLogin">
            <el-dropdown @command="handleCommand" placement="bottom-end" class="user-dropdown">
              <div class="user-info-header">
                <el-avatar :size="32" :src="resolveAvatar(userStore.userInfo?.avatar)">
                  {{ userStore.userInfo?.nickname?.charAt(0) || '用' }}
                </el-avatar>
                <span class="user-nickname">{{ userStore.userInfo?.nickname || '用户' }}</span>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">
                    <el-icon><User /></el-icon>个人主页
                  </el-dropdown-item>
                  <el-dropdown-item command="logout" divided>
                    <el-icon><SwitchButton /></el-icon>退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button size="small" @click="$router.push('/login')">登录</el-button>
            <el-button size="small" type="primary" plain @click="$router.push('/register')">注册</el-button>
          </template>
        </div>
      </div>
    </header>

    <!-- 主内容区 -->
    <div class="main-container">
      <!-- 左侧导航（固定） -->
      <aside class="sidebar">
        <div class="sidebar-fixed">
          <h3>导航</h3>
          <ul class="nav-menu">
            <li :class="{ active: currentNav === 'home' }" @click="navigateTo('home')">
              <el-icon><House /></el-icon>首页
            </li>
            <li :class="{ active: currentNav === 'hot' }" @click="navigateTo('hot')">
              <el-icon><TrendCharts /></el-icon>热门
            </li>
            <li :class="{ active: currentNav === 'latest' }" @click="navigateTo('latest')">
              <el-icon><Timer /></el-icon>最新
            </li>
            <li :class="{ active: currentNav === 'essence' }" @click="navigateTo('essence')">
              <el-icon><Star /></el-icon>精华
            </li>
            <li v-if="userStore.isLogin" :class="{ active: currentNav === 'following' }" @click="navigateTo('following')">
              <el-icon><UserFilled /></el-icon>关注
            </li>
            <li v-if="userStore.isLogin" :class="{ active: currentNav === 'my' }" @click="navigateTo('my')">
              <el-icon><User /></el-icon>我的
            </li>
          </ul>
        </div>
      </aside>

      <!-- 中间内容 -->
      <main class="content">
        <router-view />
      </main>

      <!-- 右侧栏（固定不滚动） -->
      <aside class="right-sidebar">
        <!-- 热门排行 -->
        <div class="widget">
          <h3><el-icon><TrendCharts /></el-icon> 热门排行</h3>
          <ul class="hot-list">
            <li v-for="(post, index) in hotPosts" :key="post.id" @click="$router.push(`/post/${post.id}`)">
              <span class="hot-number" :class="{ top3: index < 3 }">{{ index + 1 }}</span>
              <span class="hot-title">{{ post.title }}</span>
            </li>
            <li v-if="hotPosts.length === 0" class="empty-tip">暂无热门帖子</li>
          </ul>
        </div>
      </aside>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../stores/user'
import { getPostList } from '../api/post'
import { ElMessage } from 'element-plus'
import MessageNotification from '../components/MessageNotification.vue'
import FriendDrawer from '../components/FriendDrawer.vue'
import { 
  Search, Edit, User, SwitchButton, House, TrendCharts, 
  Timer, Star, Platform, Bell, UserFilled
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const messageRef = ref(null)
const friendRef = ref(null)

const apiBase = import.meta.env.VITE_API_BASE || window.location.origin
const resolveAvatar = (url) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  if (url.startsWith('/')) return apiBase + url
  return `${apiBase}/${url}`
}

const searchKeyword = ref('')
const hotPosts = ref([])

const currentNav = computed(() => {
  const path = route.path
  const selfProfilePath = userStore.userInfo?.id ? `/user/${userStore.userInfo.id}` : '/profile'
  if (path === '/my' || path === '/profile' || path === selfProfilePath) return 'my'
  if (route.query.following === '1') return 'following'
  if (route.query.sort === 'hot') return 'hot'
  if (route.query.sort === 'latest') return 'latest'
  if (route.query.isEssence === '1') return 'essence'
  return 'home'
})

const navigateTo = (nav) => {
  if (nav === 'home') {
    router.push('/')
  } else if (nav === 'hot') {
    router.push('/?sort=hot')
  } else if (nav === 'latest') {
    router.push('/?sort=latest')
  } else if (nav === 'essence') {
    router.push('/?isEssence=1')
  } else if (nav === 'following') {
    if (!userStore.isLogin) {
      ElMessage.warning('请先登录')
      router.push('/login')
      return
    }
    router.push('/?following=1')
  } else if (nav === 'my') {
    if (!userStore.isLogin) {
      ElMessage.warning('请先登录')
      router.push('/login')
      return
    }
    const selfProfilePath = userStore.userInfo?.id ? `/user/${userStore.userInfo.id}` : '/profile'
    router.push(selfProfilePath)
  }
}

const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push({ path: '/', query: { keyword: searchKeyword.value.trim() } })
  } else {
    // 搜索框为空时，清除keyword参数，显示全部数据
    router.push('/')
  }
}

// 清空搜索框时恢复显示全部数据
const handleClearSearch = () => {
  searchKeyword.value = ''
  router.push('/')
}

const handleCreatePost = () => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  router.push('/post/create')
}

const handleCommand = (command) => {
  if (command === 'logout') {
    userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/')
  } else if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'messages') {
    messageRef.value?.openDrawer?.()
  }
}

// 加载热门帖子
const loadHotPosts = async () => {
  try {
    const { data } = await getPostList({ pageNum: 1, pageSize: 5, sort: 'hot' })
    hotPosts.value = data.list || []
  } catch (error) {
    console.error('加载热门帖子失败:', error)
  }
}

onMounted(() => {
  loadHotPosts()
  // 如果已登录但没有用户信息，加载用户信息
  if (userStore.token && !userStore.userInfo) {
    userStore.loadUserInfo()
  }
})
</script>

<style scoped>
.home-layout {
  min-height: 100vh;
}

/* 顶部导航栏 */
.header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
}

.header-content {
  width: 100%;
  max-width: 83%;
  margin: 0 auto;
  height: 60px;
  display: grid;
  grid-template-columns: 1fr minmax(0, 45%) 1fr;
  align-items: center;
  justify-items: center;
  column-gap: 20px;
  padding: 0 24px;
}

/* Header 左侧 */
.header-left {
  display: flex;
  align-items: center;
  gap: 20px;
  flex-shrink: 0;
  justify-self: start;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 20px;
  font-weight: bold;
  color: #409eff;
  white-space: nowrap;
  cursor: pointer;
}

.user-dropdown {
  cursor: pointer;
}

.user-dropdown:focus,
.user-dropdown:focus-visible,
.user-dropdown:focus-within,
.user-info-header:focus,
.user-info-header:focus-visible {
  outline: none;
  box-shadow: none;
}

.user-info-header {
  display: flex;
  align-items: center;
  gap: 8px;
}

.user-nickname {
  font-size: 14px;
  color: #333;
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.auth-buttons {
  display: flex;
  gap: 8px;
}

/* Header 中间 */
.header-center {
  width: 100%;
  max-width: 100%;
  display: flex;
  justify-content: center;
  padding: 0;
  justify-self: center;
}

.search-bar {
  width: 100%;
  max-width: 100%;
  display: flex;
  gap: 10px;
}

.search-bar :deep(.el-input) {
  flex: 1;
}

/* Header 右侧 */
.header-right {
  display: flex;
  align-items: center;
  gap: 18px;
  flex-shrink: 0;
  justify-self: end;
}

/* 主内容区 */
.main-container {
  width: 100%;
  max-width: 83%;
  margin: 0 auto;
  display: grid;
  grid-template-columns: 220px minmax(0, 1fr) 260px;
  gap: 24px;
  min-height: calc(100vh - 100px);
  padding: 80px 24px 24px;
}

/* 左侧导航 */
.sidebar {
  grid-column: 1;
}

.sidebar-fixed {
  position: sticky;
  top: 80px; /* header高度 + 间距 */
}

.sidebar h3 {
  font-size: 14px;
  color: #909399;
  margin-bottom: 15px;
  padding-left: 15px;
}

.nav-menu li {
  padding: 12px 15px;
  margin-bottom: 5px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
}

.nav-menu li:hover {
  background: #ecf5ff;
  color: #409eff;
}

.nav-menu li.active {
  background: #409eff;
  color: white;
}

/* 中间内容 */
.content {
  grid-column: 2;
  min-width: 0;
}

/* 右侧栏 */
.right-sidebar {
  grid-column: 3;
  position: sticky;
  top: 80px; /* 与左侧导航保持一致，避开头部 */
  align-self: flex-start;
}

.widget {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  margin-bottom: 20px;
}

.widget h3 {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 15px;
  display: flex;
  align-items: center;
  gap: 8px;
  color: #333;
}

.hot-list li {
  display: flex;
  align-items: center;
  padding: 10px 0;
  cursor: pointer;
  border-bottom: 1px solid #eee;
}

.hot-list li:last-child {
  border-bottom: none;
}

.hot-list li:hover {
  opacity: 0.8;
}

.hot-number {
  width: 20px;
  height: 20px;
  background: #f0f2f5;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  color: #909399;
  margin-right: 10px;
  flex-shrink: 0;
}

.hot-number.top3 {
  background: #409eff;
  color: white;
}

.hot-title {
  flex: 1;
  font-size: 14px;
  color: #606266;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.empty-tip {
  text-align: center;
  color: #909399;
  font-size: 14px;
  padding: 20px 0;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .main-container {
    grid-template-columns: 160px 1fr 240px;
    max-width: 95%;
  }
  
  .right-sidebar {
    width: 240px;
  }
}

@media (max-width: 992px) {
  .header-center {
    padding: 0 20px;
  }
  
  .search-bar {
    max-width: 400px;
  }
  
  .main-container {
    grid-template-columns: 1fr;
    padding: 80px 20px 20px;
  }
  
  .sidebar {
    display: none;
  }
  
  .right-sidebar {
    display: none;
  }
}

@media (max-width: 768px) {
  .header-content {
    padding: 0 10px;
  }
  
  .header-center {
    padding: 0 10px;
  }
  
  .search-bar {
    max-width: 300px;
  }
  
  .user-nickname {
    display: none;
  }
  
  .main-container {
    padding-right: 20px;
  }
  
  .right-sidebar {
    display: none;
  }
}
</style>