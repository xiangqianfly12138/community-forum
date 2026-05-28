<template>
  <div class="admin-layout">
    <!-- 侧边栏 -->
    <aside class="sidebar">
      <div class="sidebar-header">
        <el-icon :size="24"><Platform /></el-icon>
        <span class="title">社区论坛后台管理</span>
      </div>
      
      <el-menu
        :default-active="activeMenu"
        class="sidebar-menu"
        background-color="#001529"
        text-color="#ffffff"
        active-text-color="#409eff"
        @select="handleMenuSelect"
      >
        <template v-for="menu in menuList">
          <!-- 有子菜单 -->
          <el-sub-menu v-if="menu.children && menu.children.length > 0" :key="'sub-' + menu.id" :index="menu.path">
            <template #title>
              <el-icon><component :is="getIcon(menu.icon)" /></el-icon>
              <span>{{ menu.menuName }}</span>
            </template>
            <el-menu-item 
              v-for="child in menu.children" 
              :key="child.id" 
              :index="child.path"
            >
              {{ child.menuName }}
            </el-menu-item>
          </el-sub-menu>
          <!-- 无子菜单 -->
          <el-menu-item v-else :key="'item-' + menu.id" :index="menu.path">
            <el-icon><component :is="getIcon(menu.icon)" /></el-icon>
            <span>{{ menu.menuName }}</span>
          </el-menu-item>
        </template>
      </el-menu>
    </aside>

    <!-- 主内容区 -->
    <div class="main-content">
      <!-- 顶部栏 -->
      <header class="top-bar">
        <div class="breadcrumb">
          <span>{{ currentTitle }}</span>
        </div>
        <div class="top-actions">
        <el-button type="primary" size="small" @click="openNoticeDialog">发布公告</el-button>
          <div class="user-info">
          <span>{{ userStore.userInfo?.nickname || '管理员' }}</span>
          <el-dropdown @command="handleCommand" placement="bottom-end">
            <el-avatar :size="36" :src="resolveAvatar(userStore.userInfo?.avatar)">
              {{ userStore.userInfo?.nickname?.charAt(0) || '管' }}
            </el-avatar>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人信息
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          </div>
        </div>
      </header>

      <!-- 内容区域 -->
      <main class="content-area">
        <router-view />
      </main>
    </div>

    <!-- 个人信息编辑弹窗 -->
    <el-dialog v-model="profileDialogVisible" title="个人信息" width="450px">
      <el-form :model="profileForm" label-width="80px">
        <el-form-item label="头像">
          <div class="avatar-upload">
            <el-avatar :size="80" :src="resolveAvatar(profileForm.avatar)">
              {{ profileForm.nickname?.charAt(0) }}
            </el-avatar>
            <el-upload
              class="avatar-uploader"
              :show-file-list="false"
              :before-upload="beforeAvatarUpload"
              :http-request="handleAvatarUpload"
            >
              <el-button type="primary" size="small">更换头像</el-button>
            </el-upload>
          </div>
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="profileForm.nickname" placeholder="请输入昵称" maxlength="20" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="profileDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saveLoading" @click="handleSaveProfile">保存</el-button>
      </template>
    </el-dialog>

    <!-- 公告发布弹窗 -->
    <el-dialog v-model="noticeDialogVisible" title="发布公告" width="520px">
      <el-form label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="noticeForm.title" placeholder="请输入公告标题" maxlength="80" show-word-limit />
        </el-form-item>
        <el-form-item label="内容">
          <el-input
            v-model="noticeForm.content"
            type="textarea"
            :rows="6"
            placeholder="请输入公告内容"
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="类型">
          <el-radio-group v-model="noticeForm.type">
            <el-radio :label="1">系统公告</el-radio>
            <el-radio :label="2">帖子公告</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="noticeDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="noticeSubmitting" @click="submitNotice">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { getMenuList } from '../api/menu'
import { updateUserInfo, uploadAvatar } from '../api/user'
import { createNotice } from '../api/notice'
import { ElMessage } from 'element-plus'
import { 
  DataAnalysis, ChatDotSquare, View, User, Document, 
  Setting, Edit, Message, List, Warning, Tickets, SwitchButton 
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const menuList = ref([])
const profileDialogVisible = ref(false)
const saveLoading = ref(false)
const profileForm = reactive({
  nickname: '',
  avatar: ''
})
const noticeDialogVisible = ref(false)
const noticeSubmitting = ref(false)
const noticeForm = reactive({
  title: '',
  content: '',
  type: 1
})
const API_BASE = (import.meta.env.VITE_API_BASE || 'http://localhost:8080').replace(/\/+$/, '')
const resolveAvatar = (url) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  if (url.startsWith('/')) return `${API_BASE}${url}`
  return `${API_BASE}/${url}`
}

// 图标映射
const iconMap = {
  'setting': Setting,
  'user': User,
  'peoples': User,
  'documentation': Document,
  'component': Tickets,
  'edit': Edit,
  'message': Message,
  'eye-open': View,
  'form': Document,
  'warning': Warning,
  'list': List,
  'chart': DataAnalysis,
  'log': Document,
  'logininfor': Document,
  'tree-table': List
}

const getIcon = (iconName) => {
  return iconMap[iconName] || Document
}

// 加载菜单
const loadMenus = async () => {
  try {
    const { data } = await getMenuList()
    // 如果后端返回的菜单为空，使用默认菜单
    if (data && data.length > 0) {
      menuList.value = data
    } else {
      menuList.value = getDefaultMenus()
    }
  } catch (error) {
    console.error('加载菜单失败', error)
    // 加载失败时使用默认菜单
    menuList.value = getDefaultMenus()
  }
}

// 默认菜单
const getDefaultMenus = () => {
  const isAdmin = userStore.userInfo?.roles?.includes('ROLE_ADMIN')
  
  const menus = [
    { id: 1, menuName: '数据统计', path: '/dashboard', icon: 'chart' },
    ...(isAdmin ? [{ id: 5, menuName: '权限管理', path: '/permission', icon: 'setting' }] : []),
    { 
      id: 10, menuName: '论坛管理', path: '/forum', icon: 'documentation',
      children: [
        { id: 11, menuName: '板块管理', path: '/sections' },
        { id: 12, menuName: '帖子管理', path: '/posts' },
        { id: 13, menuName: '评论管理', path: '/comments' }
      ]
    },
    { 
      id: 15, menuName: '公告管理', path: '/notices', icon: 'message',
      children: [
        { id: 151, menuName: '系统公告', path: '/notices/system' },
        { id: 152, menuName: '帖子公告', path: '/notices/posts' }
      ]
    },
    { id: 160, menuName: '通知管理', path: '/notifications', icon: 'message' },
    { 
      id: 20, menuName: '内容审核', path: '/audit', icon: 'eye-open',
      children: [
        { id: 21, menuName: '帖子审核', path: '/audit/posts' },
        { id: 22, menuName: '评论审核', path: '/audit/comments' },
        { id: 23, menuName: '敏感词管理', path: '/audit/sensitive' }
      ]
    }
  ]
  
  // 用户管理仅管理员可见
  if (isAdmin) {
    menus.push({ id: 2, menuName: '用户管理', path: '/users', icon: 'user' })
  }
  
  return menus
}

onMounted(() => {
  loadMenus()
  // 加载用户信息（确保头像和昵称回显）
  if (!userStore.userInfo) {
    userStore.loadUserInfo()
  }
})

const activeMenu = computed(() => route.path)
const currentTitle = computed(() => route.meta.title || '控制台')

const handleMenuSelect = (index) => {
  router.push(index)
}

const handleCommand = (command) => {
  if (command === 'logout') {
    userStore.logout()
    router.push('/login')
  } else if (command === 'profile') {
    openProfileDialog()
  }
}

const openNoticeDialog = () => {
  noticeForm.title = ''
  noticeForm.content = ''
  noticeForm.type = 1
  noticeDialogVisible.value = true
}

const submitNotice = async () => {
  if (!noticeForm.title.trim()) {
    ElMessage.warning('请输入公告标题')
    return
  }
  if (!noticeForm.content.trim()) {
    ElMessage.warning('请输入公告内容')
    return
  }
  noticeSubmitting.value = true
  try {
    await createNotice({
      title: noticeForm.title.trim(),
      content: noticeForm.content.trim(),
      type: noticeForm.type
    })
    ElMessage.success('公告发布成功')
    noticeDialogVisible.value = false
  } catch (error) {
    ElMessage.error(error.response?.data?.msg || '发布失败')
  } finally {
    noticeSubmitting.value = false
  }
}

// 打开个人信息弹窗
const openProfileDialog = () => {
  const userInfo = userStore.userInfo || {}
  profileForm.nickname = userInfo.nickname || ''
  profileForm.avatar = userInfo.avatar || ''
  profileDialogVisible.value = true
}

// 头像上传前校验
const beforeAvatarUpload = (file) => {
  const isImage = ['image/jpeg', 'image/png', 'image/gif', 'image/webp'].includes(file.type)
  const isLt5M = file.size / 1024 / 1024 < 5
  
  if (!isImage) {
    ElMessage.error('只能上传 JPG/PNG/GIF/WebP 格式的图片')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB')
    return false
  }
  return true
}

// 上传头像
const handleAvatarUpload = async ({ file }) => {
  try {
    // 先本地预览
    profileForm.avatar = URL.createObjectURL(file)
    const { data } = await uploadAvatar(file)
    profileForm.avatar = data
    // 立即刷新头部头像
    if (userStore.userInfo) {
      userStore.userInfo.avatar = data
    }
    // 同步拉取最新用户信息，确保后续页面一致
    await userStore.loadUserInfo()
    ElMessage.success('头像上传成功')
  } catch (error) {
    ElMessage.error('头像上传失败')
  }
}

// 保存个人信息
const handleSaveProfile = async () => {
  saveLoading.value = true
  try {
    // 只发送有值的字段（支持二选一修改）
    const updateData = {}
    if (profileForm.nickname && profileForm.nickname.trim()) {
      updateData.nickname = profileForm.nickname.trim()
    }
    if (profileForm.avatar) {
      updateData.avatar = profileForm.avatar
    }
    
    await updateUserInfo(updateData)
    
    // 重新加载用户信息以刷新右上角头像
    await userStore.loadUserInfo()
    
    ElMessage.success('保存成功')
    profileDialogVisible.value = false
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error(error.response?.data?.msg || '保存失败')
  } finally {
    saveLoading.value = false
  }
}
</script>

<style scoped>
.admin-layout {
  display: flex;
  height: 100vh;
  overflow: hidden;
}

.sidebar {
  width: 250px;
  background: #001529;
  color: #fff;
  display: flex;
  flex-direction: column;
}

.sidebar-header {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  font-size: 20px;
  font-weight: bold;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.sidebar-menu {
  flex: 1;
  border-right: none;
  background: #001529;
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.top-bar {
  height: 60px;
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 30px 0 20px;
}

.top-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.breadcrumb {
  font-size: 16px;
  color: #333;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.user-info .el-avatar {
  cursor: pointer;
}

/* 下拉菜单往左对齐 */
:deep(.el-dropdown__popper) {
  margin-right: 10px;
}

.content-area {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background: #f0f2f5;
}

.avatar-upload {
  display: flex;
  align-items: center;
  gap: 20px;
}

.avatar-uploader {
  display: inline-block;
}
</style>
