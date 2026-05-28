<template>
  <div class="user-profile-page">
    <!-- 个人资料头部 -->
    <div class="profile-header">
      <div class="profile-content">
        <div class="profile-avatar">
          <el-avatar :key="profileUser.avatar || 'default'" :size="80" :src="resolveAvatar(profileUser.avatar)">
            {{ profileUser.nickname?.charAt(0) || '用' }}
          </el-avatar>
          <div 
            class="avatar-edit" 
            @click="openAvatarUpload" 
            title="修改头像"
            v-if="isCurrentUser"
          >
            <el-icon><Edit /></el-icon>
          </div>
        </div>
        
        <div class="profile-info">
          <div class="user-basic">
            <div class="user-header">
              <h2 class="username">
                {{ profileUser.nickname || '未知用户' }}
                <span 
                  v-if="profileUser.roles && profileUser.roles.includes('ROLE_ADMIN')" 
                  class="role-tag super-admin-tag"
                >
                  超级管理员
                </span>
                <span 
                  v-else-if="profileUser.roles && profileUser.roles.includes('ROLE_MODERATOR')" 
                  class="role-tag moderator-tag"
                >
                  版主
                </span>
              </h2>
              <!-- 角色标签：超级管理员 / 版主，普通用户不显示 -->
            </div>
            <div class="profile-content-row">
              <div class="user-stats">
                <div class="stat-item">
                  <div class="stat-number">{{ postPagination.total }}</div>
                  <div class="stat-label">帖子</div>
                </div>
                <div class="stat-item clickable" @click="handleOpenFollow('following')">
                  <div class="stat-number">{{ profileUser.followCount || 0 }}</div>
                  <div class="stat-label">关注</div>
                </div>
                <div class="stat-item clickable" @click="handleOpenFollow('followers')">
                  <div class="stat-number">{{ profileUser.followerCount || 0 }}</div>
                  <div class="stat-label">粉丝</div>
                </div>
                <div class="stat-item">
                  <div class="stat-number">{{ profileUser.likeCount || 0 }}</div>
                  <div class="stat-label">获赞</div>
                </div>
              </div>
              <div class="profile-actions" v-if="isCurrentUser">
                <el-button type="primary" @click="openEditDialog">
                  <el-icon><Edit /></el-icon>
                  编辑资料
                </el-button>
              <el-button @click="openChatWithUser">
                  <el-icon><ChatDotRound /></el-icon>
                  发送消息
                </el-button>
              </div>
              <div class="profile-actions" v-else>
                <el-button type="primary" @click="handleFollow" :loading="followLoading">
                  <el-icon><Plus /></el-icon>
                  {{ isFollowing ? '已关注' : '关注' }}
                </el-button>
              <el-button @click="openChatWithUser">
                  <el-icon><ChatDotRound /></el-icon>
                  发送消息
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 个人简介 -->
      <div class="user-bio" v-if="profileUser.signature || isCurrentUser">
        <div class="bio-title">个人简介</div>
        <div v-if="profileUser.signature">{{ profileUser.signature }}</div>
        <div v-else class="empty-bio">这个人很懒，什么都没留下</div>
      </div>
    </div>
    
    <!-- 内容标签页 + 内容区域 -->
    <div class="content-area">
      <el-tabs
        v-model="activeTab"
        type="card"
        class="content-tabs"
        @tab-change="handleTabChange"
        >
        <el-tab-pane label="我的帖子" name="posts" />
        <el-tab-pane label="我的收藏" name="collections" />
        <el-tab-pane v-if="isCurrentUser" label="我的评论" name="comments" />
      </el-tabs>

      <!-- 帖子列表 -->
      <div v-show="activeTab === 'posts'" v-loading="postsLoading">
        <div class="content-list">
          <div 
            class="content-item" 
            v-for="post in posts" 
            :key="post.id"
            @click="goToPost(post.id)"
          >
            <h3 class="content-title">{{ post.title }}</h3>
            <div class="content-meta">
              <span>发布于 {{ formatDate(post.createTime) }}</span>
              <span>浏览 {{ post.viewCount || 0 }}</span>
            </div>
            <div class="content-excerpt single-line" v-if="post.summary">
              {{ post.summary }}
            </div>
            <div class="content-tags" v-if="post.tags && post.tags.length > 0">
              <span class="tag" v-for="tag in post.tags.slice(0, 3)" :key="tag">{{ tag }}</span>
            </div>
            <div class="content-stats">
              <span class="stat-icon"><el-icon><Star /></el-icon> {{ post.likeCount || 0 }}</span>
              <span class="stat-icon"><el-icon><ChatDotRound /></el-icon> {{ post.commentCount || 0 }}</span>
              <span class="stat-icon"><el-icon><Star /></el-icon> {{ post.collectionCount || 0 }}</span>
            </div>
          </div>
          
          <el-empty v-if="!postsLoading && posts.length === 0" description="暂无帖子" />
        </div>
        
        <!-- 分页 -->
        <div class="pagination-wrapper" v-if="posts.length > 0">
          <el-pagination
            :current-page="postPagination.pageNum"
            :page-size="postPagination.pageSize"
            :total="postPagination.total"
            layout="prev, pager, next, jumper"
            @current-change="handlePostPageChange"
          />
        </div>
      </div>
      
      <!-- 收藏列表 -->
      <div v-show="activeTab === 'collections'" v-loading="collectionsLoading">
        <div class="post-list">
          <div 
            class="post-card"
            v-for="collection in collections" 
            :key="collection.id"
            @click="goToPost(collection.id)"
          >
            <div class="post-header">
              <router-link
                v-if="collection.userId"
                class="avatar-link"
                :to="profileLink(collection.userId)"
                @click.stop
              >
                <el-avatar :size="40" :src="resolveAvatar(collection.avatar)">
                  {{ collection.nickname?.charAt(0) || '用' }}
                </el-avatar>
              </router-link>
              <el-avatar
                v-else
                :size="40"
                :src="resolveAvatar(collection.avatar)"
              >
                {{ collection.nickname?.charAt(0) || '用' }}
              </el-avatar>
              <div class="post-meta">
                <router-link
                  v-if="collection.userId"
                  class="author-link"
                  :to="profileLink(collection.userId)"
                  @click.stop
                >
                  {{ collection.nickname || '匿名用户' }}
                </router-link>
                <div class="author" v-else>{{ collection.nickname || '匿名用户' }}</div>
                <div class="time">{{ formatDate(collection.publishTime || collection.createTime) }}</div>
            </div>
              <el-tag v-if="collection.isTop" type="success" size="small">置顶</el-tag>
              <el-tag v-if="collection.isEssence" type="warning" size="small">精华</el-tag>
            </div>
            <h3 class="post-title">{{ collection.title }}</h3>
            <p class="post-excerpt">{{ collection.summary || '暂无摘要，点击查看详情' }}</p>
            <div class="post-footer">
              <span><el-icon><View /></el-icon> {{ collection.viewCount || 0 }}</span>
              <span><el-icon><ChatDotRound /></el-icon> {{ collection.commentCount || 0 }}</span>
              <span><el-icon><Star /></el-icon> {{ collection.likeCount || 0 }}</span>
              <span><el-icon><Collection /></el-icon> {{ collection.collectCount || 0 }}</span>
            </div>
          </div>
          
          <el-empty v-if="!collectionsLoading && collections.length === 0" description="暂无收藏" />
        </div>
        
        <!-- 分页 -->
        <div class="pagination-wrapper" v-if="collections.length > 0">
          <el-pagination
            :current-page="collectionPagination.pageNum"
            :page-size="collectionPagination.pageSize"
            :total="collectionPagination.total"
            layout="prev, pager, next, jumper"
            @current-change="handleCollectionPageChange"
          />
        </div>
      </div>
      
      <!-- 评论列表 -->
      <div v-show="activeTab === 'comments'" v-loading="commentsLoading">
        <div class="content-list">
          <div 
            class="content-item" 
            v-for="comment in comments" 
            :key="comment.id"
          >
            <div class="comment-content">
              <p>{{ comment.content }}</p>
            </div>
            <div class="comment-meta">
              <span class="meta-item">
                回复帖子: 
                <el-link type="primary" @click.stop="goToComment(comment)">
                  {{ comment.postTitle || '无标题帖子' }}
                </el-link>
              </span>
              <span class="meta-item time">
                {{ formatDate(comment.createTime) }}
              </span>
            </div>
          </div>
          
          <el-empty v-if="!commentsLoading && comments.length === 0" description="暂无评论" />
        </div>
        
        <!-- 分页 -->
        <div class="pagination-wrapper" v-if="comments.length > 0">
          <el-pagination
            :current-page="commentPagination.pageNum"
            :page-size="commentPagination.pageSize"
            :total="commentPagination.total"
            layout="prev, pager, next, jumper"
            @current-change="handleCommentPageChange"
          />
        </div>
      </div>
    </div>
    
    <!-- 编辑资料弹窗 -->
    <el-dialog
      v-model="editMode"
      title="编辑个人资料"
      width="520px"
      destroy-on-close
    >
      <div class="edit-form">
      <div class="form-group">
        <label class="form-label"><el-icon><User /></el-icon> 昵称</label>
        <el-input 
          v-model="editForm.nickname" 
          placeholder="请输入昵称"
          maxlength="20"
          show-word-limit
        />
      </div>
      
      <div class="form-group">
        <label class="form-label"><el-icon><User /></el-icon> 头像</label>
        <div class="avatar-upload">
          <div class="upload-preview">
              <el-avatar :key="editForm.avatar || 'edit-default'" :size="50" :src="resolveAvatar(editForm.avatar)">
              {{ editForm.nickname?.charAt(0) || '用' }}
            </el-avatar>
          </div>
          <div>
            <el-button 
              type="primary" 
              size="small" 
              @click="openAvatarUpload"
            >
              点击上传新头像
            </el-button>
          </div>
        </div>
      </div>
        
        <div class="form-group">
          <label class="form-label"><el-icon><UserFilled /></el-icon> 性别</label>
          <el-radio-group v-model="editForm.gender">
            <el-radio :label="0">未知</el-radio>
            <el-radio :label="1">男</el-radio>
            <el-radio :label="2">女</el-radio>
          </el-radio-group>
        </div>
        
        <div class="form-group">
          <label class="form-label"><el-icon><Calendar /></el-icon> 出生日期</label>
          <el-date-picker
            v-model="editForm.birthday"
            type="date"
            placeholder="选择出生日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
      </div>
      
      <div class="form-group">
        <label class="form-label"><el-icon><Document /></el-icon> 个人简介</label>
        <el-input
          v-model="editForm.bio"
          type="textarea"
          :rows="3"
          placeholder="介绍一下自己..."
          maxlength="200"
          show-word-limit
        />
      </div>
      
      <div class="form-buttons">
        <el-button @click="cancelEdit">取消</el-button>
        <el-button 
          type="primary" 
          :loading="saving"
          @click="handleSaveProfile"
        >
          保存
        </el-button>
      </div>
    </div>
    </el-dialog>
    
    <!-- 隐藏的文件输入框 -->
    <input
      ref="fileInput"
      type="file"
      accept="image/*"
      style="display: none"
      @change="handleFileSelect"
    />

    <!-- 关注/粉丝抽屉（仅自己可见） -->
    <el-drawer
      v-model="followDrawerVisible"
      direction="rtl"
      size="360px"
      :with-header="true"
      :destroy-on-close="true"
    >
      <template #header>
        <div class="follow-drawer-header">
          <span>{{ followActiveTab === 'following' ? '我的关注' : '我的粉丝' }}</span>
        </div>
      </template>

      <div class="follow-drawer-content">
        <el-tabs v-model="followActiveTab" @tab-change="handleFollowTabChange">
          <el-tab-pane label="关注" name="following" />
          <el-tab-pane label="粉丝" name="followers" />
        </el-tabs>

        <div v-loading="followPage.loading" class="follow-list">
          <div
            v-for="item in followList"
            :key="item.id"
            class="follow-item"
            @click="goToUser(item.id)"
          >
            <el-avatar :size="42" :src="resolveAvatar(item.avatar)">
              {{ item.nickname?.charAt(0) || '用' }}
            </el-avatar>
            <div class="follow-info">
              <div class="follow-name">
                {{ item.nickname || '未命名用户' }}
              </div>
              <div class="follow-meta">
                {{ item.signature || '这个人很低调，什么都没写' }}
              </div>
            </div>
          </div>

          <el-empty v-if="!followPage.loading && followList.length === 0" description="暂无数据" />
        </div>

        <div class="pagination-wrapper" v-if="followList.length > 0">
          <el-pagination
            :current-page="followPage.pageNum"
            :page-size="followPage.pageSize"
            :total="followPage.total"
            layout="prev, pager, next"
            @current-change="handleFollowPageChange"
          />
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { getUserInfo, getUserProfile, updateUserProfile, getUserPosts, getUserCollections, getUserComments, followUser, unfollowUser, checkFollowStatus, uploadAvatar, getUserFollowings, getUserFollowers } from '../api/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Edit, Loading, ChatDotRound, Star, View, Document, User, CaretBottom, CaretTop, Plus, UserFilled, Calendar } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const userStore = useUserStore()
const route = useRoute()
const router = useRouter()

const apiBase = import.meta.env.VITE_API_BASE || window.location.origin
const resolveAvatar = (url) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  if (url.startsWith('/')) return apiBase + url
  return `${apiBase}/${url}`
}
const highlightCommentId = ref(null)

// 用户信息
const profileUser = ref({})
const isCurrentUser = ref(false)
// 用于保存打开编辑时的原始数据，避免修改中途覆盖导致差异检测失败
const originalProfile = ref({})

// 活动标签页
const activeTab = ref('posts')

// 编辑表单
const editForm = reactive({
  nickname: '',
  avatar: '',
  bio: '',
  gender: 0,
  birthday: null
})
const saving = ref(false)
const editMode = ref(false)

// 关注相关
const isFollowing = ref(false)
const followLoading = ref(false)
const followDrawerVisible = ref(false)
const followActiveTab = ref('following')
const followList = ref([])
const followPage = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  loading: false
})

// 获取关注状态
const loadFollowStatus = async (userId) => {
  if (!userId || !userStore.isLogin) {
    isFollowing.value = false
    return
  }
  try {
    const { data } = await checkFollowStatus(userId)
    isFollowing.value = !!data
  } catch (error) {
    // 后端异常时回退为未关注，避免阻塞页面
    isFollowing.value = false
    console.error('检查关注状态失败:', error)
  }
}

// 关注/取消关注
const handleFollow = async () => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  if (!profileUser.value.id) return

  followLoading.value = true
  try {
    if (isFollowing.value) {
      await unfollowUser(profileUser.value.id)
      isFollowing.value = false
      profileUser.value.followerCount = Math.max((profileUser.value.followerCount || 1) - 1, 0)
      ElMessage.success('已取消关注')
    } else {
      await followUser(profileUser.value.id)
      isFollowing.value = true
      profileUser.value.followerCount = (profileUser.value.followerCount || 0) + 1
      ElMessage.success('关注成功')
    }
  } catch (error) {
    console.error('更新关注状态失败:', error)
    ElMessage.error('操作失败，请稍后重试')
  } finally {
    followLoading.value = false
  }
}

// 打开关注/粉丝抽屉（仅本人可见）
const handleOpenFollow = (tab) => {
  if (!isCurrentUser.value) {
    ElMessage.info('只能查看自己的关注/粉丝列表')
    return
  }
  followActiveTab.value = tab
  followPage.pageNum = 1
  followDrawerVisible.value = true
  loadFollowList()
}

// 加载关注/粉丝列表
const loadFollowList = async () => {
  if (!profileUser.value.id) return
  followPage.loading = true
  try {
    const api = followActiveTab.value === 'following' ? getUserFollowings : getUserFollowers
    const { data } = await api(profileUser.value.id, {
      pageNum: followPage.pageNum,
      pageSize: followPage.pageSize
    })
    followList.value = data.list || []
    followPage.total = data.total || 0
  } catch (error) {
    console.error('加载关注/粉丝失败:', error)
    ElMessage.error('加载失败，请稍后重试')
  } finally {
    followPage.loading = false
  }
}

const handleFollowTabChange = (name) => {
  followActiveTab.value = name
  followPage.pageNum = 1
  loadFollowList()
}

const handleFollowPageChange = (pageNum) => {
  followPage.pageNum = pageNum
  loadFollowList()
}

// 文件上传相关
const fileInput = ref()

// 帖子数据
const posts = ref([])
const postsLoading = ref(false)
const postPagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

// 收藏数据
const collections = ref([])
const collectionsLoading = ref(false)
const collectionPagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

// 评论数据
const comments = ref([])
const commentsLoading = ref(false)
const commentPagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

// 格式化日期
const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

// 重置分页与数据
const resetData = () => {
  activeTab.value = 'posts'
  posts.value = []
  collections.value = []
  comments.value = []
  postPagination.pageNum = 1
  postPagination.total = 0
  collectionPagination.pageNum = 1
  collectionPagination.total = 0
  commentPagination.pageNum = 1
  commentPagination.total = 0
}

// 获取用户信息
const loadUserProfile = async () => {
  try {
    const userId = route.params.id || userStore.userInfo?.id
    if (!userId) {
      ElMessage.error('用户信息错误')
      router.push('/')
      return
    }

    const response = route.params.id ? await getUserProfile(userId) : await getUserInfo()
    profileUser.value = response?.data || {}

    isCurrentUser.value = profileUser.value.id === userStore.userInfo?.id

    if (!isCurrentUser.value && userStore.isLogin) {
      await loadFollowStatus(profileUser.value.id)
    } else {
      isFollowing.value = false
    }

    // 先加载当前标签对应的数据
    loadUserPosts(profileUser.value.id)
    if (activeTab.value === 'collections') {
      loadUserCollections(profileUser.value.id)
    }
    if (activeTab.value === 'comments' && isCurrentUser.value) {
      loadUserComments(profileUser.value.id)
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
    ElMessage.error(error?.message || '获取用户信息失败')
  }
}

// 加载用户帖子
const loadUserPosts = async (userId) => {
  postsLoading.value = true
  try {
    const params = {
      pageNum: postPagination.pageNum,
      pageSize: postPagination.pageSize
    }
    const { data } = await getUserPosts(userId, params)
    posts.value = data.list || []
    postPagination.total = data.total || 0
  } catch (error) {
    console.error('加载用户帖子失败:', error)
    ElMessage.error('加载用户帖子失败')
  } finally {
    postsLoading.value = false
  }
}

// 加载用户收藏
const loadUserCollections = async (userId) => {
  collectionsLoading.value = true
  try {
    const params = {
      pageNum: collectionPagination.pageNum,
      pageSize: collectionPagination.pageSize
    }
    const { data } = await getUserCollections(userId, params)
    collections.value = data.list || []
    collectionPagination.total = data.total || 0
  } catch (error) {
    console.error('加载用户收藏失败:', error)
    ElMessage.error('加载用户收藏失败')
  } finally {
    collectionsLoading.value = false
  }
}

// 加载用户评论
const loadUserComments = async (userId) => {
  commentsLoading.value = true
  try {
    const params = {
      pageNum: commentPagination.pageNum,
      pageSize: commentPagination.pageSize
    }
    const { data } = await getUserComments(userId, params)
    comments.value = data.list || []
    commentPagination.total = data.total || 0
  } catch (error) {
    console.error('加载用户评论失败:', error)
    ElMessage.error('加载用户评论失败')
  } finally {
    commentsLoading.value = false
  }
}

// 处理帖子分页变化
const handlePostPageChange = (pageNum) => {
  postPagination.pageNum = pageNum
  loadUserPosts(profileUser.value.id)
}

// 处理收藏分页变化
const handleCollectionPageChange = (pageNum) => {
  collectionPagination.pageNum = pageNum
  loadUserCollections(profileUser.value.id)
}

// 处理评论分页变化
const handleCommentPageChange = (pageNum) => {
  commentPagination.pageNum = pageNum
  loadUserComments(profileUser.value.id)
}

// 打开编辑对话框
const openEditDialog = () => {
  editForm.nickname = profileUser.value.nickname || ''
  editForm.avatar = profileUser.value.avatar || ''
  editForm.bio = profileUser.value.signature || ''
  editForm.gender = profileUser.value.gender !== undefined ? profileUser.value.gender : 0
  editForm.birthday = profileUser.value.birthday || null
  // 记录原始值用于差异判断
  originalProfile.value = {
    nickname: editForm.nickname,
    avatar: editForm.avatar,
    bio: editForm.bio,
    gender: editForm.gender,
    birthday: editForm.birthday
  }
  editMode.value = true
}

// 打开头像上传
const openAvatarUpload = () => {
  fileInput.value.click()
  }

// 打开聊天：跳转首页并带上 openChat 参数，FriendDrawer 监听后自动打开
const openChatWithUser = () => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录再私信')
    router.push('/login')
    return
  }
  const targetId = profileUser.value.id
  if (!targetId) return
  const path = '/'
  router.push({ path, query: { openChat: targetId, _t: Date.now() } })
}

// 处理文件选择
const handleFileSelect = async (event) => {
  const file = event.target.files[0]
  if (!file) return
  
  // 校验文件类型
  const isImage = ['image/jpeg', 'image/jpg', 'image/png', 'image/gif', 'image/webp'].includes(file.type)
  if (!isImage) {
    ElMessage.error('只能上传 JPG/PNG/GIF/WebP 格式的图片')
    event.target.value = ''
    return
  }
  
  // 校验文件大小（5MB）
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB')
    event.target.value = ''
    return
  }
  
  try {
    // 显示预览
  editForm.avatar = URL.createObjectURL(file)
    
    // 上传文件
    const { data } = await uploadAvatar(file)
    editForm.avatar = data

    // 先本地回显，避免等待网络
    profileUser.value.avatar = data
    if (isCurrentUser.value) {
      const merged = { ...userStore.userInfo, avatar: data }
      userStore.setUserInfo(merged)
    }

    // 将头像持久化到用户资料（昵称为后端必填，携带当前昵称）
    const nick = profileUser.value.nickname || userStore.userInfo?.nickname || ''
    try {
      await updateUserProfile({ avatar: data, nickname: nick })

      // 持久化成功，直接以当前前端状态为准，避免后端延迟覆盖
      if (isCurrentUser.value) {
        const merged = { ...userStore.userInfo, avatar: data }
        userStore.setUserInfo(merged)
        profileUser.value = { ...profileUser.value, avatar: data }
      } else {
        profileUser.value = { ...profileUser.value, avatar: data }
      }
      editForm.avatar = data
      originalProfile.value.avatar = data

      ElMessage.success('头像上传成功')
    } catch (e) {
      // 不阻断前端回显，但提示可重试
      ElMessage.warning('头像已上传，保存资料失败请稍后重试')
    }
  } catch (error) {
    console.error('上传头像失败:', error)
    ElMessage.error('上传头像失败')
    // 恢复原来的头像
    editForm.avatar = profileUser.value.avatar || ''
  } finally {
  event.target.value = '' // 清空input
  }
}

// 取消编辑
const cancelEdit = () => {
  editMode.value = false
  // 恢复表单数据
  editForm.nickname = profileUser.value.nickname || ''
  editForm.avatar = profileUser.value.avatar || ''
  editForm.bio = profileUser.value.signature || ''
  editForm.gender = profileUser.value.gender !== undefined ? profileUser.value.gender : 0
  editForm.birthday = profileUser.value.birthday || null
  originalProfile.value = {
    nickname: editForm.nickname,
    avatar: editForm.avatar,
    bio: editForm.bio,
    gender: editForm.gender,
    birthday: editForm.birthday
  }
}

// 保存用户资料
const handleSaveProfile = async () => {
  if (!editForm.nickname.trim()) {
    ElMessage.warning('昵称不能为空')
    return
  }
  
  saving.value = true
  try {
    const trimNickname = editForm.nickname.trim()
    // 对比打开弹窗时的原始数据，确保头像等即时回显后仍能识别为已修改
    const changed = {}
    if (trimNickname !== (originalProfile.value.nickname || '')) {
      changed.nickname = trimNickname
    }
    if ((editForm.avatar || '') !== (originalProfile.value.avatar || '')) {
      changed.avatar = editForm.avatar || ''
    }
    if ((editForm.bio || '') !== (originalProfile.value.bio || '')) {
      changed.bio = editForm.bio || ''
    }
    if (editForm.gender !== undefined && editForm.gender !== originalProfile.value.gender) {
      changed.gender = editForm.gender
    }
    const profileBirthday = originalProfile.value.birthday || null
    if ((editForm.birthday || null) !== profileBirthday) {
      changed.birthday = editForm.birthday || null
    }

    // 昵称为后端必填：只要有任意字段变更，附带当前昵称；若无变更则提示
    if (Object.keys(changed).length === 0) {
      ElMessage.info('没有需要保存的更改')
      return
    }

    const updateData = { ...changed }
    
    await updateUserProfile(updateData)
    
    // 更新本地用户信息
    if (updateData.nickname !== undefined) profileUser.value.nickname = trimNickname
    if (updateData.avatar !== undefined) profileUser.value.avatar = editForm.avatar || ''
    if (updateData.bio !== undefined) profileUser.value.signature = editForm.bio || ''
    if (updateData.gender !== undefined) profileUser.value.gender = editForm.gender
    if (updateData.birthday !== undefined) profileUser.value.birthday = editForm.birthday
    
    // 如果是当前用户，更新store并同步原始数据快照
    if (isCurrentUser.value) {
      userStore.setUserInfo({ ...profileUser.value })
      originalProfile.value = {
        nickname: profileUser.value.nickname || '',
        avatar: profileUser.value.avatar || '',
        bio: profileUser.value.signature || '',
        gender: profileUser.value.gender !== undefined ? profileUser.value.gender : 0,
        birthday: profileUser.value.birthday || null
      }
    }
    
    editMode.value = false
    ElMessage.success('资料更新成功')
  } catch (error) {
    console.error('更新资料失败:', error)
    ElMessage.error(error?.response?.data?.message || '更新资料失败')
  } finally {
    saving.value = false
  }
}



// 跳转到帖子详情
const goToPost = (postId) => {
  router.push(`/post/${postId}`)
}

// 跳转用户主页
const goToUser = (userId) => {
  if (!userId) return
  followDrawerVisible.value = false
  const target = userId === userStore.userInfo?.id ? '/profile' : `/user/${userId}`
  router.push(target)
}

const goToComment = (comment) => {
  if (!comment?.postId) return
  const parentId = comment.parentId && comment.parentId > 0 ? comment.parentId : comment.id
  router.push({
    path: `/post/${comment.postId}`,
    query: {
      highlightComment: comment.id,
      highlightParent: parentId,
      _n: comment.id,           // 确保同帖多次跳转也会触发刷新
      _from: 'profile'
    }
  })
}

// 个人主页链接
const profileLink = (userId) => {
  if (!userId) return '/'
  return userId === userStore.userInfo?.id ? '/profile' : `/user/${userId}`
}

// 监听标签页变化
const handleTabChange = (tabName) => {
  if (!profileUser.value.id) return
  
  switch (tabName) {
    case 'posts':
      if (posts.value.length === 0) {
        loadUserPosts(profileUser.value.id)
      }
      break
    case 'collections':
      if (collections.value.length === 0) {
        loadUserCollections(profileUser.value.id)
      }
      break
    case 'comments':
      if (isCurrentUser.value && comments.value.length === 0) {
        loadUserComments(profileUser.value.id)
      }
      break
  }
}

onMounted(() => {
  loadUserProfile()
})

// 路由变化时重新加载（含 /profile 与 /user/:id 互跳）
watch(() => route.fullPath, () => {
  resetData()
  loadUserProfile()
})
</script>

<style scoped>
.user-profile-page {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.profile-header {
  background: white;
  border-radius: 8px;
  padding: 30px;
  margin-bottom: 20px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.profile-content {
  display: flex;
  align-items: center;
  gap: 20px;
}

.profile-avatar {
  position: relative;
  flex-shrink: 0;
}

.profile-avatar .avatar-edit {
  position: absolute;
  bottom: 0;
  right: 0;
  background: var(--el-color-primary);
  color: white;
  border-radius: 50%;
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  font-size: 12px;
  transition: all 0.3s;
}

.profile-avatar .avatar-edit:hover {
  transform: scale(1.1);
}

.profile-info {
  flex: 1;
}

.username {
  margin: 0 0 10px 0;
  font-size: 22px;
  font-weight: bold;
  color: #333;
}

.role-tag {
  display: inline-block;
  margin-left: 8px;
  padding: 2px 8px;
  font-size: 12px;
  border-radius: 12px;
  line-height: 1.4;
}

.super-admin-tag {
  color: #f56c6c;
  background-color: rgba(245, 108, 108, 0.12);
  border: 1px solid rgba(245, 108, 108, 0.4);
}

.moderator-tag {
  color: #409eff;
  background-color: rgba(64, 158, 255, 0.12);
  border: 1px solid rgba(64, 158, 255, 0.4);
}

.user-header {
  margin-bottom: 12px;
}

.user-basic {
  flex: 1;
}

.profile-content-row {
  display: flex;
  align-items: center;
  gap: 20px;
}

.user-stats {
  display: flex;
  gap: 25px;
  flex: 1;
}

.profile-actions {
  display: flex;
  gap: 10px;
  margin: 0;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
  gap: 4px;
}

.stat-item:hover {
  opacity: 0.8;
}

.stat-item .el-icon {
  font-size: 16px;
  color: #409eff;
}

.stat-number {
  font-size: 18px;
  font-weight: bold;
  color: #333;
}

.stat-label {
  font-size: 13px;
  color: #909399;
}

.clickable {
  cursor: pointer;
}

.follow-drawer-content {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.follow-list {
  margin-top: 10px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.follow-item {
  display: flex;
  gap: 12px;
  align-items: center;
  padding: 10px 12px;
  border-radius: 8px;
  transition: background-color 0.2s;
  cursor: pointer;
  border: 1px solid #f0f2f5;
}

.follow-item:hover {
  background-color: #f5f7fa;
}

.follow-info {
  flex: 1;
  overflow: hidden;
}

.follow-name {
  font-weight: 600;
  color: #333;
  margin-bottom: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.follow-meta {
  color: #909399;
  font-size: 12px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.profile-actions {
  display: flex;
  gap: 10px;
  margin-top: 20px;
}

.btn {
  padding: 8px 16px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 13px;
  transition: all 0.3s;
  border: 1px solid #dcdfe6;
  background: white;
  white-space: nowrap;
}

.btn-primary {
  background-color: #409eff;
  color: white;
  border-color: #409eff;
}

.btn-primary:hover {
  background-color: #66b1ff;
  border-color: #66b1ff;
}

.btn-default:hover {
  background-color: #f5f7fa;
}

.user-bio {
  background: #f5f7fa;
  border-radius: 6px;
  padding: 12px 15px;
  font-size: 13px;
  line-height: 1.5;
  color: #606266;
  margin-top: 15px;
}

.bio-title {
  font-weight: bold;
  margin-bottom: 6px;
  color: #333;
  font-size: 14px;
}

.empty-bio {
  color: #999;
  font-style: italic;
}

/* 内容标签页 */
.content-tabs {
  margin-bottom: 16px;
}

/* 内容区域 */
.content-area {
  background: white;
  border-radius: 8px;
  padding: 25px 30px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
}

/* 帖子卡片列表（与首页一致） */
.post-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.post-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  cursor: pointer;
  transition: all 0.3s;
}

.post-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
  transform: translateY(-2px);
}

.post-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.post-meta {
  flex: 1;
}

.post-meta .author {
  font-weight: 500;
  color: #333;
  font-size: 14px;
}

.post-meta .author-link {
  font-weight: 500;
  color: #666;
  font-size: 14px;
  text-decoration: none;
  cursor: pointer;
}

.post-meta .author-link:hover {
  color: #333;
}

.post-header .avatar-link {
  display: inline-flex;
}

.post-meta .time {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}

.post-title {
  font-size: 18px;
  font-weight: 500;
  color: #333;
  margin-bottom: 10px;
  line-height: 1.4;
}

.post-excerpt {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  margin-bottom: 12px;
  display: block;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.post-footer {
  display: flex;
  align-items: center;
  gap: 20px;
  font-size: 13px;
  color: #909399;
}

.post-footer span {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

/* 内容列表 */
.content-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.content-item {
  padding: 15px;
  border: 1px solid #eee;
  border-radius: 6px;
  transition: box-shadow 0.3s;
  cursor: pointer;
}

.content-item:hover {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.content-title {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin-bottom: 8px;
  text-decoration: none;
}

.content-title:hover {
  color: #409eff;
}

.content-meta {
  display: flex;
  gap: 15px;
  font-size: 12px;
  color: #909399;
  margin-bottom: 10px;
}

.content-excerpt {
  color: #606266;
  line-height: 1.5;
  margin-bottom: 10px;
  font-size: 13px;
}

.content-tags {
  display: flex;
  gap: 8px;
  margin-bottom: 10px;
}

.tag {
  padding: 3px 8px;
  background-color: #f0f2f5;
  color: #606266;
  border-radius: 3px;
  font-size: 11px;
}

.content-stats {
  display: flex;
  gap: 15px;
  font-size: 12px;
  color: #909399;
}

.single-line {
  display: block;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.stat-icon {
  display: inline-flex;
  align-items: center;
  gap: 3px;
}

.stat-icon .el-icon {
  font-size: 12px;
  color: #909399;
}

.comment-content {
  margin-bottom: 10px;
  font-size: 14px;
  color: #333;
}

.comment-meta {
  display: flex;
  align-items: center;
  gap: 15px;
  font-size: 12px;
  color: #999;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 3px;
}

.meta-item.time {
  margin-left: auto;
}

/* 分页 */
.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 25px;
  gap: 8px;
}

.page-item {
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid #dcdfe6;
  border-radius: 3px;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 12px;
}

.page-item:hover, .page-item.active {
  background-color: #409eff;
  color: white;
  border-color: #409eff;
}

.avatar-preview {
  display: flex;
  align-items: center;
}

.edit-form {
  background: white;
  border-radius: 8px;
  padding: 25px 30px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  margin-bottom: 0;
}

.form-title {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 15px;
  color: #333;
}

.form-group {
  margin-bottom: 15px;
}

.form-label {
  display: block;
  margin-bottom: 6px;
  font-weight: 500;
  font-size: 13px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.form-label .el-icon {
  font-size: 14px;
  color: #409eff;
}

.avatar-upload {
  display: flex;
  align-items: center;
  gap: 12px;
}

.upload-preview {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background-color: #f0f2f5;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.upload-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.form-buttons {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
  margin-top: 10px;
}
</style>