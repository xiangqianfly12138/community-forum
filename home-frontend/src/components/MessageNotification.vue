<template>
  <div class="message-notification">
    <div
      class="notification-trigger"
      @click="openDrawer"
    >
      <el-tooltip content="消息中心" placement="bottom">
        <el-badge :value="unreadCount" :max="99" :hidden="unreadCount === 0">
          <el-icon size="20" class="notification-icon">
            <Bell />
          </el-icon>
        </el-badge>
      </el-tooltip>
          </div>

    <el-drawer
      v-model="drawerVisible"
      title="消息中心"
      direction="rtl"
      size="420px"
      class="message-drawer"
      :destroy-on-close="false"
    >
      <div class="drawer-header">
        <el-tabs v-model="activeTab" @tab-click="loadTabData">
          <el-tab-pane :label="`互动(${activityUnread})`" name="activity" />
          <el-tab-pane :label="`系统(${systemUnread})`" name="system" />
        </el-tabs>
        <div class="header-actions">
          <el-button size="small" type="text" @click="markAllAsRead" v-if="currentTabUnread > 0">全部已读</el-button>
          <el-button size="small" type="text" @click="deleteRead" v-if="currentTabHasRead">删除已读</el-button>
        </div>
              </div>

      <div v-loading="loading" class="drawer-content">
        <div v-if="activeTab === 'activity'" class="message-list">
                <div v-if="activityMessages.length === 0" class="empty-message">
                  <el-icon size="48"><Notification /></el-icon>
            <p>暂无互动消息</p>
                </div>
          <div
            v-for="msg in activityMessages"
            :key="msg.id"
            class="message-item"
            :class="{ unread: msg.isRead === 0 }"
            @click="handleActivityClick(msg)"
          >
            <el-avatar
              v-if="msg.fromUserAvatar"
              :size="36"
              :src="msg.fromUserAvatar"
              class="message-avatar"
            >
              {{ msg.fromUserNickname?.charAt(0) || '用' }}
            </el-avatar>
            <div v-else class="activity-icon">
              <el-icon><ChatDotRound /></el-icon>
            </div>
            <div class="message-content">
              <div class="message-info">
                <span class="activity-text">
                  <span class="sender-name">{{ msg.fromUserNickname || '有人' }}</span>
                  <!-- 顶级评论：评论了你的帖子；回复评论：回复了你 -->
                  <template v-if="msg.type === 3">
                    <span class="light-text"> 回复了你： </span>
                    <span>{{ msg.targetContent || stripPrefix(msg.content, '回复了你：') }}</span>
                  </template>
                  <template v-else-if="msg.type === 2">
                    <span class="light-text"> 评论了你的帖子： </span>
                    <span>{{ msg.targetContent || stripPrefix(msg.content, '评论了你的帖子：') }}</span>
                  </template>
                  <template v-else>
                    <!-- 点赞 / 收藏等直接展示内容 -->
                    <span class="light-text"> </span>
                    <span>{{ msg.content }}</span>
                  </template>
                </span>
                <span class="message-time">{{ formatTime(msg.createTime) }}</span>
              </div>
              <div class="message-text muted title-ellipsis" v-if="msg.targetPostTitle">帖子：{{ msg.targetPostTitle }}</div>
            </div>
            <span v-if="msg.isRead === 0" class="red-dot" />
          </div>
                  </div>

        <div v-else class="message-list">
                <div v-if="systemMessages.length === 0" class="empty-message">
                  <el-icon size="48"><InfoFilled /></el-icon>
            <p>暂无系统通知</p>
                </div>
                <div
                  v-for="msg in systemMessages"
                  :key="msg.id"
                  class="message-item"
                  :class="{ unread: msg.isRead === 0 }"
                  @click="openSystemModal(msg)"
                  @contextmenu.prevent="openContextMenu($event, msg)"
                >
          <el-avatar
            v-if="msg.fromUserAvatar"
            :size="36"
            :src="msg.fromUserAvatar"
            class="message-avatar"
          >
            {{ msg.fromUserNickname?.charAt(0) || '系' }}
          </el-avatar>
          <div v-else class="system-icon">
            <el-icon><InfoFilled /></el-icon>
          </div>
          <div class="message-content">
            <div class="message-info">
              <span class="activity-text">
                <span class="sender-name">{{ msg.fromUserNickname || '系统公告' }}</span>
                <span class="light-text"> 发布了系统公告： </span>
                <span>{{ msg.displayText }}</span>
              </span>
              <span class="message-time">{{ formatTime(msg.createTime) }}</span>
            </div>
            <div class="message-text muted title-ellipsis" v-if="msg.targetPostTitle">帖子：{{ msg.targetPostTitle }}</div>
          </div>
          <span v-if="msg.isRead === 0" class="red-dot" />
                </div>
                </div>
              </div>

      <div
        v-if="contextMenu.visible"
        class="context-menu"
        :style="{ left: contextMenu.x + 'px', top: contextMenu.y + 'px' }"
      >
        <div class="context-menu-item" @click="deleteSingle">删除</div>
      </div>
    </el-drawer>

    <el-dialog
      v-model="systemDialog.visible"
      title="系统通知"
      width="480px"
    >
      <div class="system-dialog-body">
        <div class="dialog-meta">
          <span class="sender">{{ systemDialog.sender }}</span>
          <span class="time">{{ systemDialog.time }}</span>
        </div>
        <div class="dialog-content">{{ systemDialog.content }}</div>
      </div>
      <template #footer>
        <el-button type="primary" @click="systemDialog.visible = false">我知道了</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import '../utils/global-shim'
import SockJS from 'sockjs-client'
import { Client as StompClient } from '@stomp/stompjs'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { ElMessage, ElNotification } from 'element-plus'
import { getNotifications, getUnreadNotificationCount, markNotificationRead, deleteNotification } from '../api/notification'
import { getFriends } from '../api/friend'
import {
  Bell,
  Notification,
  InfoFilled,
  Star,
  User,
  Collection
} from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import relativeTime from 'dayjs/plugin/relativeTime'
import 'dayjs/locale/zh-cn'

dayjs.extend(relativeTime)
dayjs.locale('zh-cn')

const router = useRouter()
const userStore = useUserStore()

// 消息数据
const activeTab = ref('activity')
const unreadCount = ref(0)
const drawerVisible = ref(false)
const loading = ref(false)

// 好友数据（互相关注）
const friends = ref([])

// 通知数据
const notifications = ref([])

const activityMessages = computed(() =>
  notifications.value.filter(n => [1, 2, 3, 4].includes(n.type || 0))
)
const systemMessages = computed(() =>
  notifications.value
    .filter(n => n.type === 5 || n.type === 0)
    .map(n => ({
      ...n,
      displayTitle: n.targetPostTitle ? `帖子《${n.targetPostTitle}》` : '系统通知',
      displayText: n.content || n.targetContent || '系统通知'
    }))
)

const activityUnread = computed(() => activityMessages.value.filter(m => (m.isRead ?? 0) === 0).length)
const systemUnread = computed(() => systemMessages.value.filter(m => (m.isRead ?? 0) === 0).length)
const currentTabMessages = computed(() => activeTab.value === 'activity' ? activityMessages.value : systemMessages.value)
const currentTabUnread = computed(() => currentTabMessages.value.filter(m => (m.isRead ?? 0) === 0).length)
const currentTabHasRead = computed(() => currentTabMessages.value.some(m => m.isRead === 1))

// 系统通知弹窗
const systemDialog = ref({
  visible: false,
  sender: '',
  time: '',
  content: ''
})

const syncUnreadLocal = () => {
  unreadCount.value = notifications.value.filter(n => (n.isRead ?? 0) === 0).length
}

// 去掉后端文案中的前缀，避免和前端前缀重复
const stripPrefix = (text, prefix) => {
  if (!text) return ''
  if (!prefix) return text
  return text.startsWith(prefix) ? text.slice(prefix.length) : text
}

const setReadByIds = (ids) => {
  const idSet = new Set(ids)
  notifications.value = notifications.value.map(n => idSet.has(n.id) ? { ...n, isRead: 1 } : n)
}

// WebSocket连接
let stompClient = null

// 格式化时间
const formatTime = (time) => {
  if (!time) return ''
  const date = dayjs(time)
  const now = dayjs()
  if (now.diff(date, 'day') < 1) {
    return date.fromNow()
  } else if (now.diff(date, 'day') < 7) {
    return date.format('M月D日')
  } else {
    return date.format('MM-DD')
  }
}

const openDrawer = async () => {
  drawerVisible.value = true
  await loadNotifications()
  }

const loadNotifications = async () => {
  if (!userStore.isLogin) return
  loading.value = true
  try {
    const [listRes, countRes, friendRes] = await Promise.all([
      getNotifications(),
      getUnreadNotificationCount(),
      getFriends()
    ])
    notifications.value = listRes.data || []
    unreadCount.value = countRes.data || 0
    friends.value = friendRes.data || []
    syncUnreadLocal()
  } catch (error) {
    console.error('加载通知失败', error)
  } finally {
    loading.value = false
  }
}

const loadTabData = async () => {
  // 这里目前同一个接口，无需区分
}

const markRead = async (msg) => {
  if (!msg || msg.isRead === 1) return
  // 先本地更新，保证红点即时变化
  setReadByIds([msg.id])
  syncUnreadLocal()
  try {
    await markNotificationRead(msg.id)
  } catch (error) {
    console.error('标记已读失败', error)
  }
}

const markAllAsRead = async () => {
  const unreadList = currentTabMessages.value.filter(m => (m.isRead ?? 0) === 0)
  if (!unreadList.length) {
    ElMessage.info('当前分类暂无未读')
    return
  }
  const ids = unreadList.map(msg => msg.id)
  // 先本地更新，保证红点即时消失
  setReadByIds(ids)
  syncUnreadLocal()
  try {
    await Promise.all(ids.map(id => markNotificationRead(id)))
    ElMessage.success('已标记当前分类全部为已读')
  } catch (error) {
    console.error('全部已读失败', error)
  }
}

const deleteRead = async () => {
  const readList = currentTabMessages.value.filter(m => m.isRead === 1)
  if (!readList.length) {
    ElMessage.info('当前分类暂无已读可删除')
    return
  }
  try {
    await Promise.all(readList.map(msg => deleteNotification(msg.id)))
    const readIds = new Set(readList.map(m => m.id))
    notifications.value = notifications.value.filter(n => !readIds.has(n.id))
    syncUnreadLocal()
    ElMessage.success('已删除当前分类的已读消息')
  } catch (error) {
    console.error('删除已读失败', error)
  }
}

// 右键菜单删除单条
const contextMenu = ref({ visible: false, x: 0, y: 0, msg: null })
const openContextMenu = (event, msg) => {
  contextMenu.value = {
    visible: true,
    x: event.clientX,
    y: event.clientY,
    msg
  }
  document.addEventListener('click', closeContextMenu, { once: true })
}
const closeContextMenu = () => {
  contextMenu.value.visible = false
}

const deleteSingle = async () => {
  if (!contextMenu.value.msg) return
  try {
    await markNotificationRead(contextMenu.value.msg.id) // 保底已读
    await deleteNotification(contextMenu.value.msg.id)
    notifications.value = notifications.value.filter(n => n.id !== contextMenu.value.msg.id)
    syncUnreadLocal()
    ElMessage.success('已删除该消息')
  } catch (error) {
    console.error('删除通知失败', error)
  } finally {
    closeContextMenu()
  }
}

const handleActivityClick = async (msg) => {
  await markRead(msg)
  const postId = msg.targetPostId || (msg.targetType === 1 ? msg.targetId : null)
  const commentId = msg.targetType === 2 ? msg.targetId : null
  const parentId = msg.targetType === 2
    ? (msg.targetParentId && msg.targetParentId > 0 ? msg.targetParentId : commentId)
    : null

  if (postId) {
    const target = {
      path: `/post/${postId}`,
      query: { _n: msg.id }
    }
    if (commentId) {
      target.query.highlightComment = commentId
      target.query.highlightParent = parentId
    }
    router.push(target).catch(() => {})
  }
}

const openSystemModal = async (msg) => {
  await markRead(msg)
  systemDialog.value = {
    visible: true,
    sender: msg.fromUserNickname || '系统公告',
    time: formatTime(msg.createTime),
    content: msg.content || msg.displayText || msg.targetContent || '系统通知'
  }
}

const loadUnread = async () => {
  try {
    const { data } = await getUnreadNotificationCount()
    unreadCount.value = data || 0
    // 以本地状态为准同步一次，避免请求延迟导致的红点残留
    syncUnreadLocal()
  } catch (error) {
    console.error('获取未读数量失败', error)
  }
}

// 初始化WebSocket连接
const initWebSocket = () => {
  if (!userStore.isLogin) return

  const token = localStorage.getItem('home_token')
  if (!token) return

  try {
    const apiBase = import.meta.env.VITE_API_BASE || 'http://localhost:8080'
    const wsUrl = `${apiBase}/api/ws?token=${token}`

    if (stompClient) {
      stompClient.deactivate()
      stompClient = null
    }

    stompClient = new StompClient({
      webSocketFactory: () => new SockJS(wsUrl),
      connectHeaders: {
        Authorization: `Bearer ${token}`
      },
      reconnectDelay: 5000,
      heartbeatIncoming: 20000,
      heartbeatOutgoing: 20000,
      debug: () => {}
    })

    stompClient.onConnect = () => {
      stompClient.subscribe('/user/queue/notifications', (msg) => {
        try {
          const notification = JSON.parse(msg.body)
          handleIncomingNotification(notification)
        } catch (e) {
          console.error('解析通知失败', e)
        }
      })
      // 初始拉取未读，避免连接建立前遗漏
      loadUnread()
    }

    stompClient.onStompError = (frame) => {
      console.error('STOMP错误', frame.headers['message'])
    }

    stompClient.onWebSocketError = (event) => {
      console.error('WebSocket错误', event)
    }

    stompClient.activate()
  } catch (error) {
    console.error('初始化WebSocket失败:', error)
  }
}

const handleIncomingNotification = (notification) => {
  // 统一保证未读标记
  const newNotification = { ...notification, isRead: notification.isRead ?? 0 }
  notifications.value.unshift(newNotification)
  // 未读数立即加一（本地乐观），随后再与后端同步
  unreadCount.value = (unreadCount.value || 0) + (newNotification.isRead === 0 ? 1 : 0)
  syncUnreadLocal()
  // 再从后端拉一次未读，确保与服务器一致
  loadUnread()

  // 弹出提示
  ElNotification({
    title: '新通知',
    message: newNotification.content || '你有一条新的通知',
    type: 'info',
    position: 'top-right',
    customClass: 'notification-center',
    duration: 4500,
    offset: 20
  })
}

// 组件挂载时初始化
onMounted(() => {
  loadNotifications()
  loadUnread()
  initWebSocket()
})

// 组件卸载时关闭WebSocket连接
onUnmounted(() => {
  if (stompClient) {
    stompClient.deactivate()
  }
})
</script>

<style scoped>
.message-notification {
  display: inline-block;
  margin-left: 0;
}

.notification-trigger {
  cursor: pointer;
  padding: 8px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.notification-trigger:hover {
  background-color: #f5f7fa;
}

.hover-menu {
  position: absolute;
  right: 0;
  margin-top: 4px;
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 6px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  z-index: 1100;
  min-width: 140px;
  padding: 8px 0;
}

.hover-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 16px;
  cursor: pointer;
  color: #303133;
}

.hover-item:hover {
  background-color: #f5f7fa;
}

.notification-icon {
  color: #606266;
}

.message-list {
  max-height: 80%;
  overflow-y: auto;
}

.empty-message {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  color: #909399;
}

.empty-message p {
  margin: 16px 0 0;
  font-size: 14px;
}

.message-item {
  display: flex;
  align-items: flex-start;
  padding: 12px 20px;
  cursor: pointer;
  border-bottom: 1px solid #f5f7fa;
  transition: background-color 0.3s;

}

.message-item:hover {
  background-color: #f5f7fa;
}

.context-menu {
  position: fixed;
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  z-index: 3000;
  min-width: 120px;
  padding: 4px 0;
}

.context-menu-item {
  padding: 8px 14px;
  font-size: 14px;
  color: #303133;
  cursor: pointer;
}

.context-menu-item:hover {
  background-color: #f5f7fa;
}

.message-item.unread {
  background-color: #f0f9ff;
}

.message-avatar {
  margin-right: 12px;
  flex-shrink: 0;
}

:global(.notification-center) {
  left: 50% !important;
  right: auto !important;
  transform: translateX(-50%);
}

.message-item:last-child {
  border-bottom: none;
}

.red-dot {
  width: 8px;
  height: 8px;
  background: #ff4d4f;
  border-radius: 50%;
  flex-shrink: 0;
  margin-left: 8px;
}

.message-item .el-avatar {
  margin-right: 12px;
  flex-shrink: 0;
}

.activity-icon,
.system-icon {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background-color: #409eff;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12px;
  flex-shrink: 0;
}

.message-content {
  flex: 1;
  min-width: 0;
}

.message-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
  gap: 8px;
}

.sender-name,
.activity-text,
.system-title {
  font-weight: 500;
  color: #303133;
  font-size: 14px;
}

.light-text {
  color: #909399;
  font-weight: 400;
}

.message-time {
  font-size: 12px;
  color: #909399;
  margin-left: 8px;
  flex-shrink: 0;
}

.message-text {
  font-size: 13px;
  color: #606266;
  line-height: 1.4;
  word-break: break-word;
  display: -webkit-box;
  line-clamp: 2;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.title-ellipsis {
  display: -webkit-box;
  line-clamp: 2;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.system-icon {
  background-color: #e6a23c;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .notification-dropdown {
    width: 350px;
  }
}

.message-drawer :deep(.el-drawer__body) {
  display: flex;
  flex-direction: column;
  padding: 0 0 20px 0;
}

.drawer-header {
  padding: 0 16px;
  border-bottom: 1px solid #ebeef5;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.drawer-content {
  flex: 1;
  min-height: 0;
  height: calc(100vh - 180px);
  max-height: none;
  overflow-y: auto;
  padding: 0 16px 12px;
}
</style>