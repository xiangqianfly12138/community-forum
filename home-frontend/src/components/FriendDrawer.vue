<template>
  <div class="friend-entry">
    <div class="friend-trigger" @click="openDrawer">
      <el-tooltip content="好友" placement="bottom">
        <div class="friend-badge">
          <el-icon size="20" class="friend-icon">
            <User />
          </el-icon>
          <el-badge
            v-if="totalUnread > 0"
            :value="totalUnread"
            :max="99"
            class="friend-total-badge"
          />
        </div>
      </el-tooltip>
    </div>

    <el-drawer
      v-model="drawerVisible"
      title="好友"
      direction="rtl"
      size="720px"
      class="friend-drawer"
      :destroy-on-close="false"
    >
      <div class="friend-drawer-body" v-loading="loading">
        <div class="friend-list">
          <div
            v-for="friend in friends"
            :key="friend.id"
            :class="['friend-item', { active: activeFriend && activeFriend.id === friend.id }]"
            @click="selectFriend(friend)"
          >
            <el-avatar :size="32" :src="resolveAvatar(friend.avatar)">
              {{ friend.nickname?.charAt(0) || '友' }}
            </el-avatar>
            <div class="friend-info">
              <div class="friend-name">
                <span class="name-text">{{ friend.nickname || friend.username }}</span>
                <el-tag
                  v-if="friend.isMutual !== false"
                  size="small"
                  type="success"
                  effect="light"
                  class="friend-tag"
                >
                  好友
                </el-tag>
              </div>
              <div class="friend-signature" v-if="friend.signature">
                {{ friend.signature }}
              </div>
            </div>
            <el-badge
              v-if="unreadMap[friend.id] > 0"
              :value="unreadMap[friend.id]"
              :max="99"
              class="friend-item-badge"
            />
          </div>

          <div v-if="!loading && friends.length === 0" class="friend-empty">
            <p>还没有互相关注的好友</p>
            <p class="hint">去多多关注别人吧～</p>
          </div>
        </div>

        <div class="chat-panel" v-if="activeFriend">
          <div class="chat-header">
            <div class="chat-user">
              <el-avatar :size="32" :src="resolveAvatar(activeFriend.avatar)">
                {{ activeFriend.nickname?.charAt(0) || '友' }}
              </el-avatar>
              <span class="chat-username">{{ activeFriend.nickname || activeFriend.username }}</span>
            </div>
          </div>
          <div class="chat-messages" ref="chatBoxRef">
            <div class="load-more" v-if="messagePaging[activeFriend.id]?.hasMore">
              <el-button
                size="small"
                :loading="messagePaging[activeFriend.id]?.loading"
                @click="loadMoreMessages"
                type="primary"
                text
              >
                加载更多
              </el-button>
            </div>
            <div
              v-for="item in displayItems"
              :key="item.id"
            >
              <div v-if="item.type === 'date'" class="date-divider">
                <span>{{ item.label }}</span>
              </div>
              <div
                v-else
                :class="['chat-message', item.fromSelf ? 'self' : 'other']"
                @contextmenu.prevent="handleContextMenu($event, item)"
              >
                <div v-if="item.isRecalled" class="recalled-message">
                  <el-icon><Warning /></el-icon>
                  <span>消息已撤回</span>
                </div>
                <div v-else class="bubble">
                  <div v-if="item.quotedMessage" class="quoted-message">
                    <div class="quoted-content">
                      <span class="quoted-author">{{ item.quotedMessage.fromSelf ? '我' : activeFriend?.nickname }}：</span>
                      <span class="quoted-text">{{ item.quotedMessage.content }}</span>
                    </div>
                  </div>
                  <div>{{ item.content }}</div>
                </div>
                <div class="time">{{ item.time }}</div>
              </div>
            </div>

            <div v-if="displayItems.length === 0" class="chat-empty">
              暂无聊天记录，发一条消息试试～
            </div>
          </div>
          <div class="chat-input">
            <div v-if="quotedMessage" class="quote-preview">
              <div class="quote-preview-content">
                <span class="quote-preview-author">{{ quotedMessage.fromSelf ? '我' : activeFriend?.nickname }}：</span>
                <span class="quote-preview-text">{{ quotedMessage.content }}</span>
                <el-icon class="quote-close" @click="quotedMessage = null"><Close /></el-icon>
              </div>
            </div>
            <div class="chat-input-row">
              <el-input
                v-model="inputText"
                type="textarea"
                :rows="2"
                :placeholder="quotedMessage ? '输入回复内容，回车发送' : '输入消息，回车发送'"
                @keyup.enter.exact.prevent="sendMessage"
              />
              <el-button type="primary" size="small" @click="sendMessage">发送</el-button>
            </div>
          </div>
        </div>

        <div v-else class="chat-panel chat-panel-empty">
          <p>选择左侧的好友开始聊天</p>
        </div>
      </div>
    </el-drawer>

    <!-- 右键菜单 -->
    <div
      v-if="contextMenuVisible"
      class="context-menu"
      :style="{ left: contextMenuX + 'px', top: contextMenuY + 'px' }"
      @click.stop
      ref="contextMenuRef"
    >
      <div v-if="contextMenuItem?.fromSelf" class="menu-item" @click="handleRecall">
        <el-icon><RefreshLeft /></el-icon>
        <span>撤回</span>
      </div>
      <div class="menu-item" @click="handleQuote">
        <el-icon><ChatLineRound /></el-icon>
        <span>引用</span>
      </div>
      <!-- 删除/多选功能已取消 -->
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick, onUnmounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import '../utils/global-shim'
import { ElMessage, ElMessageBox, ElNotification, ElAvatar } from 'element-plus'
import { User, Warning, Close, RefreshLeft, ChatLineRound } from '@element-plus/icons-vue'
import { getFriends } from '../api/friend'
import { sendMessage as sendMessageApi, listMessages, listSessions, markRead, getUnreadStats, recallMessage as recallMessageApi } from '../api/privateMessage'
import { useUserStore } from '../stores/user'
import dayjs from 'dayjs'
import SockJS from 'sockjs-client'
import { Client as StompClient } from '@stomp/stompjs'
import { h } from 'vue'

// 兼容 Vite 环境下 sockjs-client 需要的 global 对象
if (typeof window !== 'undefined' && typeof window.global === 'undefined') {
  window.global = window
}

const drawerVisible = ref(false)
const userStore = useUserStore()
const route = useRoute()
const router = useRouter()
const friends = ref([])
const loading = ref(false)
const activeFriend = ref(null)
const inputText = ref('')
const chatBoxRef = ref()

// 聊天记录
const chats = ref({})
const messagePaging = ref({}) // { [friendId]: { pageNum, pageSize, hasMore, loading } }

// 右键菜单
const contextMenuVisible = ref(false)
const contextMenuX = ref(0)
const contextMenuY = ref(0)
const contextMenuItem = ref(null)
const contextMenuRef = ref(null)
let suppressOutsideClose = false

// 引用消息
const quotedMessage = ref(null)

// 会话列表（后端按最近消息返回）
const sessions = ref([])
// 未读统计
const unreadMap = ref({})

// STOMP 客户端
let stompClient = null

// 头像地址解析：支持相对路径自动补前缀
const apiBase = import.meta.env.VITE_API_BASE || window.location.origin
const resolveAvatar = (url) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  if (url.startsWith('/')) return apiBase + url
  return `${apiBase}/${url}`
}

const totalUnread = computed(() => {
  return Object.values(unreadMap.value || {}).reduce((sum, val) => sum + (Number(val) || 0), 0)
})

const currentMessages = computed(() => {
  if (!activeFriend.value) return []
  return chats.value[activeFriend.value.id] || []
})

// 将消息和日期分隔符合并到一个扁平列表中
const displayItems = computed(() => {
  const items = []
  currentMessages.value.forEach(msg => {
    if (msg.showDateDivider && msg.dateLabel) {
      items.push({
        type: 'date',
        id: `date-${msg.id}`,
        label: msg.dateLabel
      })
    }
    items.push({
      type: 'message',
      ...msg
    })
  })
  return items
})

const openDrawer = async () => {
  drawerVisible.value = true
  await Promise.all([loadFriends(), loadSessions(), loadUnread()])
}

const loadFriends = async () => {
  loading.value = true
  try {
    const { data } = await getFriends()
    friends.value = data || []
  } catch (error) {
    console.error('加载好友失败:', error)
    ElMessage.error('加载好友失败')
  } finally {
    loading.value = false
  }
}

const loadSessions = async () => {
  try {
    const { data } = await listSessions()
    sessions.value = data || []
  } catch (error) {
    console.error('加载会话失败:', error)
  }
}

const loadUnread = async () => {
  try {
    const { data } = await getUnreadStats()
    // 合并已有未读，避免后端暂时缺数据时把本地统计清零
    const map = { ...(unreadMap.value || {}) }
    ;(data || []).forEach(item => {
      map[item.friendId] = item.unreadCount
    })
    unreadMap.value = map
  } catch (error) {
    console.error('加载未读统计失败', error)
  }
}

const selectFriend = async (friend) => {
  activeFriend.value = friend
  await loadChat(friend.id)
  // 标记已读后，前端同步清零该好友的未读计数，避免接口延迟导致小红点残留
  unreadMap.value = { ...(unreadMap.value || {}), [friend.id]: 0 }
  await loadUnread()
  await nextTick()
  scrollToBottom()
}

// 监听路由参数 openChat（用于从个人主页跳转打开私聊）
watch(() => route.query.openChat, async (val) => {
  if (val) {
    await openChatFromRoute()
    // 清理参数，避免重复触发
    router.replace({ query: { ...route.query, openChat: undefined } })
  }
}, { immediate: true })

// 监听路由参数 openChat，自动打开并选中好友
const openChatFromRoute = async () => {
  const openChatId = route.query.openChat
  if (!openChatId || !userStore.isLogin) return
  // 确保好友列表已加载
  if (!friends.value.length) {
    await loadFriends()
  }
  const fid = Number(openChatId)
  const target = friends.value.find(f => Number(f.id) === fid)
  if (target) {
    drawerVisible.value = true
    await selectFriend(target)
  } else {
    ElMessage.warning('该用户不是互相关注，无法私信')
  }
}

// 判断是否是今天（使用本地日期）
const isToday = (createTime) => {
  if (!createTime) return false
  const msgTime = dayjs(createTime)
  const now = dayjs()
  // 比较本地日期字符串，确保使用本地时区
  const msgDate = msgTime.format('YYYY-MM-DD')
  const todayDate = now.format('YYYY-MM-DD')
  return msgDate === todayDate
}

// 判断是否是昨天（使用本地日期）
const isYesterday = (createTime) => {
  if (!createTime) return false
  const msgTime = dayjs(createTime)
  const yesterday = dayjs().subtract(1, 'day')
  // 比较本地日期字符串，确保使用本地时区
  const msgDate = msgTime.format('YYYY-MM-DD')
  const yesterdayDate = yesterday.format('YYYY-MM-DD')
  return msgDate === yesterdayDate
}

// 格式化消息时间
const formatMessageTime = (createTime) => {
  if (!createTime) return ''
  const msgTime = dayjs(createTime)
  const now = dayjs()
  
  // 今天：只显示时间
  if (isToday(createTime)) {
    return msgTime.format('HH:mm')
  }
  
  // 昨天：显示日期和时间
  if (isYesterday(createTime)) {
    return msgTime.format('MM-DD HH:mm')
  }
  
  // 大于一年，显示完整日期和时间
  const diffYears = now.diff(msgTime, 'year')
  if (diffYears >= 1) {
    return msgTime.format('YYYY-MM-DD HH:mm')
  }
  
  // 其他情况，显示月日和时间
  return msgTime.format('MM-DD HH:mm')
}

// 判断两条消息是否在同一天
const isSameDay = (time1, time2) => {
  if (!time1 || !time2) return false
  return dayjs(time1).format('YYYY-MM-DD') === dayjs(time2).format('YYYY-MM-DD')
}

const getPaging = (friendId) => {
  if (!messagePaging.value[friendId]) {
    messagePaging.value[friendId] = { pageNum: 1, pageSize: 20, hasMore: false, loading: false }
  }
  return messagePaging.value[friendId]
}

const transformMessages = (list, existingMap) => {
  const reversedList = list.slice().reverse()
  const messageMap = existingMap ? new Map(existingMap) : new Map()
  reversedList.forEach(msg => {
    messageMap.set(msg.id, msg)
  })

  const result = reversedList.map((msg, index) => {
    const createTime = msg.createTime
    const prevMsg = index > 0 ? reversedList[index - 1] : null
    const showDateDivider = !prevMsg || !isSameDay(createTime, prevMsg.createTime)

    let content = msg.content
    let quotedMessage = null
    const quoteMatch = content.match(/^\[QUOTE:(\d+)\](.*)$/)
    if (quoteMatch) {
      const quotedMsgId = parseInt(quoteMatch[1])
      const quotedMsg = messageMap.get(quotedMsgId)
      if (quotedMsg) {
        quotedMessage = {
          id: quotedMsg.id,
          content: quotedMsg.isRecalled === 1 ? '消息已撤回' : quotedMsg.content,
          fromSelf: quotedMsg.fromUserId === userStore.userInfo?.id
        }
        content = quoteMatch[2]
      }
    }

    return {
      id: msg.id,
      fromSelf: msg.fromUserId === userStore.userInfo?.id,
      content: content,
      createTime: createTime,
      isRecalled: msg.isRecalled === 1,
      isDeleted: msg.isDeleted === 1,
      time: formatMessageTime(createTime),
      showDateDivider,
      dateLabel: showDateDivider ? getDateLabel(createTime) : null,
      quotedMessage: quotedMessage
    }
  })

  return { result, messageMap }
}

const loadChat = async (friendId) => {
  const paging = getPaging(friendId)
  paging.pageNum = 1
  await fetchMessages(friendId, true)
}

const fetchMessages = async (friendId, reset = false) => {
  const paging = getPaging(friendId)
  if (paging.loading) return
  paging.loading = true
  try {
    const { data } = await listMessages(friendId, { pageNum: paging.pageNum, pageSize: paging.pageSize })
    const list = data.list || []

    const hasMore = data.hasNextPage !== undefined
      ? data.hasNextPage
      : (data.total !== undefined ? paging.pageNum * paging.pageSize < data.total : list.length === paging.pageSize)
    paging.hasMore = hasMore

    const existing = chats.value[friendId] || []
    const existingMap = new Map()
    existing.forEach(m => {
      existingMap.set(m.id, {
        id: m.id,
        content: m.content,
        isRecalled: m.isRecalled ? 1 : 0,
        fromUserId: m.fromSelf ? userStore.userInfo?.id : -1,
        createTime: m.createTime
      })
    })

    const { result } = transformMessages(list, existingMap)

    if (reset || paging.pageNum === 1) {
      chats.value[friendId] = result
    } else {
      chats.value[friendId] = [...result, ...existing]
    }

    if (reset) {
      await markRead(friendId)
      await loadUnread()
    }

    await nextTick()
    if (reset || paging.pageNum === 1) {
      scrollToBottom()
    }
  } catch (error) {
    console.error('加载聊天记录失败:', error)
  } finally {
    paging.loading = false
  }
}

const loadMoreMessages = async () => {
  if (!activeFriend.value) return
  const paging = getPaging(activeFriend.value.id)
  if (!paging.hasMore || paging.loading) return
  paging.pageNum += 1
  await fetchMessages(activeFriend.value.id, false)
}

// 处理实时消息
const handleRealtimeMessage = (msg) => {
  if (!msg) return
  const selfId = userStore.userInfo?.id
  const friendId = msg.fromUserId === selfId ? msg.toUserId : msg.fromUserId
  if (!friendId) return

  const message = {
    id: msg.id || Date.now(),
    fromSelf: msg.fromUserId === selfId,
    content: msg.content,
    createTime: msg.createTime || new Date().toISOString(),
    isRecalled: msg.isRecalled === 1,
    isDeleted: msg.isDeleted === 1,
    time: formatMessageTime(msg.createTime || new Date()),
    showDateDivider: false,
    dateLabel: null,
    quotedMessage: null
  }

  // 如果当前正在和该好友聊天，直接追加并滚动
  if (activeFriend.value && activeFriend.value.id === friendId) {
    if (!chats.value[friendId]) chats.value[friendId] = []
    chats.value[friendId].push(message)
    nextTick(() => scrollToBottom())
    // 标记已读 & 刷新未读
    markRead(friendId)
    loadUnread()
  } else {
    // 未打开该会话，累加未读
    const curr = unreadMap.value || {}
    const nextCount = (curr[friendId] || 0) + 1
    unreadMap.value = { ...curr, [friendId]: nextCount }
  }

  // 弹出通知
  const friend = friends.value.find(f => f.id === friendId)
  ElNotification({
    title: '新私信',
    duration: 4000,
    customClass: 'pm-notification-center',
    message: h('div', { class: 'pm-notify' }, [
      h(ElAvatar, { size: 36, src: resolveAvatar(friend?.avatar) }, () => friend?.nickname?.charAt(0) || '友'),
      h('div', { class: 'pm-notify-body' }, [
        h('div', { class: 'pm-notify-name' }, friend?.nickname || friend?.username || '好友'),
        h('div', { class: 'pm-notify-text' }, msg.content)
      ])
    ]),
    onClick: async () => {
      ElNotification.closeAll()
      await openDrawer()
      const target = friends.value.find(f => f.id === friendId)
      if (target) {
        await selectFriend(target)
      }
    }
  })
}

const initStomp = () => {
  if (!userStore.isLogin) return
  const token = localStorage.getItem('home_token')
  if (!token) return

  // 统一使用后端 API 基础地址（支持生产/开发代理）
  // 默认直连后端，避免本地代理 ws 不生效
  const apiBase = import.meta.env.VITE_API_BASE || 'http://localhost:8080'
  // 将 token 带到握手 query，确保握手阶段建立 Principal
  const wsUrl = `${apiBase}/api/ws?token=${token}`

  stompClient = new StompClient({
    webSocketFactory: () => new SockJS(wsUrl),
    connectHeaders: {
      Authorization: `Bearer ${token}`
    },
    reconnectDelay: 5000,
    onConnect: () => {
      stompClient.subscribe('/user/queue/privateMessage', (frame) => {
        try {
          const body = JSON.parse(frame.body)
          handleRealtimeMessage(body)
        } catch (e) {
          console.error('解析私信实时消息失败', e)
        }
      })
    },
    onStompError: (frame) => {
      console.error('STOMP错误', frame.headers['message'])
    },
    onWebSocketError: (event) => {
      console.error('WebSocket错误', event)
    },
    onWebSocketClose: (event) => {
      console.warn('WebSocket关闭', event)
    }
  })

  stompClient.activate()
}

// 获取日期标签文本
const getDateLabel = (createTime) => {
  if (!createTime) return ''
  const msgTime = dayjs(createTime)
  const now = dayjs()
  
  // 今天
  if (isToday(createTime)) {
    return '今天'
  }
  
  // 昨天
  if (isYesterday(createTime)) {
    return '昨天'
  }
  
  // 一周内，显示周几
  const diffDays = now.diff(msgTime, 'day')
  if (diffDays < 7) {
    const weekdays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
    return weekdays[msgTime.day()]
  }
  
  // 一年内，显示月日
  if (diffDays < 365) {
    return msgTime.format('MM月DD日')
  }
  
  // 超过一年，显示年月日
  return msgTime.format('YYYY年MM月DD日')
}

const scrollToBottom = () => {
  const box = chatBoxRef.value
  if (box) {
    box.scrollTop = box.scrollHeight
  }
}

const sendMessage = async () => {
  if (!activeFriend.value) {
    ElMessage.warning('请先选择一个好友')
    return
  }
  if (!inputText.value.trim()) {
    return
  }
  const friendId = activeFriend.value.id
  let content = inputText.value.trim()
  
  // 如果有引用消息，添加引用标记
  if (quotedMessage.value) {
    content = `[QUOTE:${quotedMessage.value.id}]${content}`
  }
  
  // 本地乐观更新，立即显示
  const now = new Date().toISOString()
  const list = chats.value[friendId] || []
  const prev = list[list.length - 1]
  const showDateDivider = !prev || !isSameDay(now, prev.createTime)
  const optimistic = {
    id: `tmp-${Date.now()}`,
    fromSelf: true,
    content,
    createTime: now,
    isRecalled: false,
    isDeleted: false,
    time: formatMessageTime(now),
    showDateDivider,
    dateLabel: showDateDivider ? getDateLabel(now) : null,
    quotedMessage: quotedMessage.value
      ? {
          id: quotedMessage.value.id,
          content: quotedMessage.value.content,
          fromSelf: quotedMessage.value.fromSelf
        }
      : null
  }
  chats.value[friendId] = [...list, optimistic]
  nextTick(() => scrollToBottom())

  try {
    await sendMessageApi(friendId, content)
    inputText.value = ''
    quotedMessage.value = null
    // 重新加载，获取真实ID与服务端时间
    await loadChat(friendId)
    await nextTick()
    scrollToBottom()
  } catch (error) {
    // 失败则回滚临时消息
    chats.value[friendId] = list
    console.error('发送消息失败', error)
    ElMessage.error('发送失败')
  }
}

// 右键菜单处理
const handleContextMenu = (event, item) => {
  if (item.type === 'date') return
  event.preventDefault()
  event.stopPropagation()
  suppressOutsideClose = true
  contextMenuX.value = event.clientX
  contextMenuY.value = event.clientY
  contextMenuItem.value = item
  contextMenuVisible.value = true
  nextTick(() => {
    const menuEl = contextMenuRef.value
    if (!menuEl) return
    const rect = menuEl.getBoundingClientRect()
    const vw = window.innerWidth
    const vh = window.innerHeight
    const padding = 8
    let x = contextMenuX.value
    let y = contextMenuY.value
    if (x + rect.width + padding > vw) x = Math.max(padding, vw - rect.width - padding)
    if (y + rect.height + padding > vh) y = Math.max(padding, vh - rect.height - padding)
    contextMenuX.value = x
    contextMenuY.value = y
  })
}

// 启用多选模式
const enableMultiSelect = (item) => {
  // 多选功能已取消
}

// 关闭右键菜单
const closeContextMenu = () => {
  contextMenuVisible.value = false
  contextMenuItem.value = null
}

// 删除消息
const handleDelete = async () => {
  if (!contextMenuItem.value || !contextMenuItem.value.id) {
    closeContextMenu()
    return
  }
  
  try {
    await ElMessageBox.confirm('确定要删除这条消息吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deleteMessageApi(contextMenuItem.value.id)
    ElMessage.success('删除成功')
    closeContextMenu()
    
    // 重新加载聊天记录
    if (activeFriend.value) {
      await loadChat(activeFriend.value.id)
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除消息失败', error)
      ElMessage.error('删除失败')
    }
    closeContextMenu()
  }
}

// 撤回消息
const handleRecall = async () => {
  if (!contextMenuItem.value) return
  
  // 检查是否超过2分钟
  const msgTime = dayjs(contextMenuItem.value.createTime)
  const now = dayjs()
  const diffMinutes = now.diff(msgTime, 'minute')
  
  if (diffMinutes > 2) {
    ElMessage.warning('消息发送超过2分钟，无法撤回')
    closeContextMenu()
    return
  }
  
  try {
    await recallMessageApi(contextMenuItem.value.id)
    ElMessage.success('撤回成功')
    closeContextMenu()
    
    // 重新加载聊天记录
    if (activeFriend.value) {
      await loadChat(activeFriend.value.id)
    }
  } catch (error) {
    console.error('撤回消息失败', error)
    ElMessage.error(error.response?.data?.message || '撤回失败')
    closeContextMenu()
  }
}

// 切换消息选中状态（多选）
const toggleSelectMessage = (item) => {
  // 多选功能已取消
}

// 多选功能已取消

// 引用消息
const handleQuote = () => {
  if (!contextMenuItem.value) return
  
  quotedMessage.value = {
    id: contextMenuItem.value.id,
    content: contextMenuItem.value.content,
    fromSelf: contextMenuItem.value.fromSelf
  }
  closeContextMenu()
  
  // 聚焦到输入框
  nextTick(() => {
    const input = document.querySelector('.chat-input textarea')
    if (input) {
      input.focus()
    }
  })
}

defineExpose({
  openDrawer
})

// 点击外部关闭右键菜单
const handleClickOutside = (event) => {
  if (suppressOutsideClose) {
    suppressOutsideClose = false
    return
  }
  if (contextMenuVisible.value && !event.target.closest('.context-menu')) {
    closeContextMenu()
  }
}

onMounted(() => {
  // 组件挂载时加载未读统计，以便在按钮上显示未读数
  loadUnread()
  // 监听点击事件，关闭右键菜单
  document.addEventListener('mousedown', handleClickOutside, true)
  document.addEventListener('click', handleClickOutside, true)
  initStomp()
})

onUnmounted(() => {
  // 移除事件监听
  document.removeEventListener('mousedown', handleClickOutside, true)
  document.removeEventListener('click', handleClickOutside, true)
  if (stompClient) {
    stompClient.deactivate()
    stompClient = null
  }
})

// 登录状态变更时重新建立或断开 WS
watch(
  () => userStore.isLogin,
  (isLogin) => {
    if (isLogin) {
      initStomp()
    } else if (stompClient) {
      stompClient.deactivate()
      stompClient = null
    }
  }
)
</script>

<style scoped>
.friend-trigger {
  cursor: pointer;
  padding: 8px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.friend-trigger:hover {
  background-color: #f5f7fa;
}

.friend-icon {
  color: #606266;
}

.friend-badge {
  position: relative;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.friend-total-badge {
  position: absolute;
  top: -8px;
  right: -8px;
}

.friend-item-badge {
  flex-shrink: 0;
}

:global(.pm-notification-center) {
  left: 50% !important;
  transform: translateX(-50%) !important;
  right: auto !important;
}

:global(.pm-notify) {
  display: flex;
  align-items: center;
  gap: 10px;
}

:global(.pm-notify-body) {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

:global(.pm-notify-name) {
  font-weight: 600;
  color: #303133;
}

:global(.pm-notify-text) {
  color: #606266;
  font-size: 14px;
}

.friend-drawer :deep(.el-drawer__body) {
  padding: 0 0 16px 0;
}

.friend-drawer-body {
  display: flex;
  height: calc(100vh - 120px);
}

.friend-list {
  width: 42%;
  border-right: 1px solid #ebeef5;
  padding: 14px 12px 14px 16px;
  overflow-y: auto;
}

.friend-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 8px;
  border-radius: 8px;
  cursor: pointer;
  transition: background-color 0.2s;
}

.friend-item:hover {
  background-color: #f5f7fa;
}

.friend-item.active {
  background-color: #ecf5ff;
}

.friend-info {
  flex: 1;
  min-width: 0;
}

.friend-name {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.friend-name .friend-tag {
  margin-left: auto;
}

.friend-signature {
  font-size: 12px;
  color: #909399;
  margin-top: 3px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.friend-empty {
  margin-top: 40px;
  font-size: 13px;
  color: #909399;
}

.friend-empty .hint {
  margin-top: 4px;
}

.chat-panel {
  width: 58%;
  display: flex;
  flex-direction: column;
  padding: 14px 18px 14px 14px;
}

.chat-panel-empty {
  align-items: center;
  justify-content: center;
  color: #909399;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 8px;
  border-bottom: 1px solid #ebeef5;
}

.chat-user {
  display: flex;
  align-items: center;
  gap: 8px;
}

.chat-username {
  font-size: 14px;
  font-weight: 500;
}

.chat-messages {
  flex: 1;
  margin-top: 10px;
  padding-right: 6px;
  overflow-y: auto;
}

.date-divider {
  display: flex;
  justify-content: center;
  align-items: center;
  margin: 16px 0 12px 0;
}

.date-divider span {
  font-size: 12px;
  color: #909399;
  background-color: #f5f7fa;
  padding: 4px 12px;
  border-radius: 12px;
}

.chat-message {
  display: flex;
  flex-direction: column;
  margin-bottom: 8px;
}

.chat-message.with-select {
  flex-direction: row;
  gap: 8px;
  align-items: flex-start;
}

.chat-message.with-select.self {
  align-items: flex-end;
}

.chat-message.self {
  align-items: flex-end;
}

.chat-message.other {
  align-items: flex-start;
}

.bubble {
  max-width: 80%;
  padding: 8px 12px;
  border-radius: 6px;
  font-size: 13px;
  line-height: 1.5;
}

.chat-message.self .bubble {
  background-color: #409eff;
  color: #fff;
}

.chat-message.other .bubble {
  background-color: #f5f7fa;
  color: #303133;
}

.time {
  margin-top: 2px;
  font-size: 11px;
  color: #c0c4cc;
}

.select-box {
  margin-top: 4px;
}

.multi-select-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 12px;
  background: #f5f7fa;
  border-radius: 8px;
  margin: 8px 10px 0 10px;
}

.multi-select-info {
  font-size: 13px;
  color: #606266;
}

.chat-empty {
  margin-top: 40px;
  text-align: center;
  font-size: 13px;
  color: #909399;
}

.chat-input {
  margin-top: 8px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.chat-input-row {
  display: flex;
  gap: 8px;
  align-items: flex-end;
}

.quote-preview {
  background-color: #f5f7fa;
  border-left: 3px solid #409eff;
  padding: 8px 12px;
  border-radius: 4px;
  position: relative;
}

.quote-preview-content {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
}

.quote-preview-author {
  color: #409eff;
  font-weight: 500;
}

.quote-preview-text {
  color: #606266;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.quote-close {
  cursor: pointer;
  color: #909399;
  font-size: 14px;
}

.quote-close:hover {
  color: #606266;
}

.recalled-message {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  color: #909399;
  font-size: 13px;
  padding: 0;
  margin: 0;
  background: none;
  border: none;
  box-shadow: none;
}

.quoted-message {
  background-color: #f5f7fa;
  border-left: 3px solid #409eff;
  padding: 6px 10px;
  margin-bottom: 6px;
  border-radius: 4px;
}

.quoted-content {
  font-size: 12px;
}

.quoted-author {
  color: #409eff;
  font-weight: 500;
}

.quoted-text {
  color: #606266;
}

.context-menu {
  position: fixed;
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  z-index: 3000;
  min-width: 120px;
  padding: 4px 0;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  cursor: pointer;
  font-size: 14px;
  color: #606266;
  transition: background-color 0.2s;
}

.menu-item:hover {
  background-color: #f5f7fa;
}

.menu-item.danger {
  color: #f56c6c;
}

.menu-item.danger:hover {
  background-color: #fef0f0;
}

.menu-item .el-icon {
  font-size: 16px;
}
</style>


