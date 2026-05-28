<template>
  <div class="my-center-page">
    <!-- 用户信息卡片 -->
    <div class="user-profile-card">
      <div class="profile-left">
        <el-upload
          class="avatar-uploader"
          :show-file-list="false"
          :before-upload="beforeAvatarUpload"
          :http-request="handleAvatarUpload"
        >
          <el-avatar :size="80" :src="userStore.userInfo?.avatar">
            {{ userStore.userInfo?.nickname?.charAt(0) || '用' }}
          </el-avatar>
          <div class="avatar-mask">
            <el-icon><Camera /></el-icon>
          </div>
        </el-upload>
        <div class="user-meta">
          <div class="nickname">
            {{ userStore.userInfo?.nickname || '用户' }}
            <el-button link type="primary" @click="editNickname">
              <el-icon><Edit /></el-icon>
            </el-button>
          </div>
          <div class="username">@{{ userStore.userInfo?.username }}</div>
          <div class="signature">{{ userStore.userInfo?.signature || '这个人很懒，什么都没写~' }}</div>
        </div>
      </div>
      <div class="profile-stats">
        <div class="stat-item">
          <div class="stat-label">帖子</div>
          <div class="stat-value">{{ stats.postCount || 0 }}</div>
        </div>
        <div class="stat-item">
          <div class="stat-label">收藏</div>
          <div class="stat-value">{{ stats.collectCount || 0 }}</div>
        </div>
        <div class="stat-item">
          <div class="stat-label">获赞</div>
          <div class="stat-value">{{ stats.likeCount || 0 }}</div>
        </div>
      </div>
    </div>
    
    <!-- 标签页 -->
    <div class="content-tabs">
      <el-tabs v-model="activeTab" @tab-click="handleTabChange">
        <el-tab-pane label="我的帖子" name="posts">
          <div class="post-list">
            <div v-for="post in myPosts" :key="post.id" class="post-item" @click="$router.push(`/post/${post.id}`)">
              <div class="post-info">
                <h4>{{ post.title }}</h4>
                <div class="post-meta">
                  <span>{{ post.sectionName }}</span>
                  <span>{{ formatTime(post.createTime) }}</span>
                  <el-tag v-if="post.auditStatus === 0" type="warning" size="small">待审核</el-tag>
                  <el-tag v-else-if="post.auditStatus === 2" type="danger" size="small">未通过</el-tag>
                </div>
                <p class="post-summary single-line" v-if="post.summary">{{ post.summary }}</p>
              </div>
              <div class="post-stats">
                <span><el-icon><View /></el-icon> {{ post.viewCount }}</span>
                <span><el-icon><ChatDotRound /></el-icon> {{ post.commentCount }}</span>
                <span><el-icon><Star /></el-icon> {{ post.likeCount }}</span>
              </div>
            </div>
            <el-empty v-if="myPosts.length === 0" description="暂无帖子" />
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="我的收藏" name="collects">
          <div class="post-list">
            <div v-for="post in myCollects" :key="post.id" class="post-item" @click="$router.push(`/post/${post.id}`)">
              <div class="post-info">
                <h4>{{ post.title }}</h4>
                <div class="post-meta">
                  <span>{{ post.nickname }}</span>
                  <span>{{ post.sectionName }}</span>
                </div>
                <p class="post-summary single-line" v-if="post.summary">{{ post.summary }}</p>
              </div>
              <div class="post-stats">
                <span><el-icon><View /></el-icon> {{ post.viewCount }}</span>
                <span><el-icon><Star /></el-icon> {{ post.likeCount }}</span>
              </div>
            </div>
            <el-empty v-if="myCollects.length === 0" description="暂无收藏" />
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="我的评论" name="comments">
          <div class="comment-list">
            <div v-for="comment in myComments" :key="comment.id" class="comment-item">
              <div class="comment-content">{{ comment.content }}</div>
              <div class="comment-meta">
                <span>评论于 
                  <router-link :to="{ path: `/post/${comment.postId}`, query: { highlightComment: comment.id, highlightParent: comment.parentId } }">
                    {{ comment.postTitle || '无标题帖子' }}
                  </router-link>
                </span>
                <span>{{ formatTime(comment.createTime) }}</span>
              </div>
            </div>
            <el-empty v-if="myComments.length === 0" description="暂无评论" />
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
    
    <!-- 编辑昵称弹窗 -->
    <el-dialog v-model="nicknameDialogVisible" title="编辑昵称" width="400px">
      <el-input v-model="newNickname" placeholder="请输入新昵称" maxlength="20" show-word-limit />
      <template #footer>
        <el-button @click="nicknameDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveNickname">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { getMyPosts } from '../api/post'
import { getMyCollects, getMyComments } from '../api/comment'
import { updateUserInfo, uploadAvatar } from '../api/user'
import { ElMessage } from 'element-plus'
import { View, ChatDotRound, Star, Camera, Edit } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import relativeTime from 'dayjs/plugin/relativeTime'
import 'dayjs/locale/zh-cn'

dayjs.extend(relativeTime)
dayjs.locale('zh-cn')

const userStore = useUserStore()
const router = useRouter()

const activeTab = ref('posts')
const myPosts = ref([])
const myCollects = ref([])
const myComments = ref([])
const nicknameDialogVisible = ref(false)
const newNickname = ref('')
const saving = ref(false)

const stats = reactive({
  postCount: 0,
  collectCount: 0,
  likeCount: 0
})

const formatTime = (time) => {
  if (!time) return ''
  return dayjs(time).format('YYYY-MM-DD HH:mm')
}

// 加载我的帖子
const loadMyPosts = async () => {
  try {
    const { data } = await getMyPosts()
    myPosts.value = data || []
    stats.postCount = myPosts.value.length
  } catch (error) {
    console.error('加载我的帖子失败:', error)
  }
}

// 加载我的收藏
const loadMyCollects = async () => {
  try {
    const { data } = await getMyCollects()
    myCollects.value = data || []
    stats.collectCount = myCollects.value.length
  } catch (error) {
    console.error('加载我的收藏失败:', error)
  }
}

// 加载我的评论
const loadMyComments = async () => {
  try {
    const { data } = await getMyComments()
    myComments.value = data || []
  } catch (error) {
    console.error('加载我的评论失败:', error)
  }
}

// 切换标签页
const handleTabChange = (tab) => {
  if (tab.paneName === 'posts' && myPosts.value.length === 0) {
    loadMyPosts()
  } else if (tab.paneName === 'collects' && myCollects.value.length === 0) {
    loadMyCollects()
  } else if (tab.paneName === 'comments' && myComments.value.length === 0) {
    loadMyComments()
  }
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
    const { data: avatarUrl } = await uploadAvatar(file)
    await updateUserInfo({ avatar: avatarUrl })
    userStore.updateUserInfoLocal({ avatar: avatarUrl })
    ElMessage.success('头像更新成功')
  } catch (error) {
    ElMessage.error('头像上传失败')
  }
}

// 编辑昵称
const editNickname = () => {
  newNickname.value = userStore.userInfo?.nickname || ''
  nicknameDialogVisible.value = true
}

// 保存昵称
const saveNickname = async () => {
  if (!newNickname.value.trim()) {
    ElMessage.warning('请输入昵称')
    return
  }
  saving.value = true
  try {
    await updateUserInfo({ nickname: newNickname.value.trim() })
    userStore.updateUserInfoLocal({ nickname: newNickname.value.trim() })
    ElMessage.success('昵称更新成功')
    nicknameDialogVisible.value = false
  } catch (error) {
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  loadMyPosts()
  loadMyCollects()
})
</script>

<style scoped>
.my-center-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 用户信息卡片 */
.user-profile-card {
  background: #fff;
  border-radius: 8px;
  padding: 30px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.profile-left {
  display: flex;
  align-items: center;
  gap: 20px;
}

.avatar-uploader {
  position: relative;
  cursor: pointer;
}

.avatar-uploader :deep(.el-avatar) {
  border: 3px solid #f0f0f0;
}

.avatar-mask {
  position: absolute;
  top: 0;
  left: 0;
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 24px;
  opacity: 0;
  transition: opacity 0.3s;
}

.avatar-uploader:hover .avatar-mask {
  opacity: 1;
}

.user-meta .nickname {
  font-size: 20px;
  font-weight: 600;
  color: #333;
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-meta .username {
  font-size: 14px;
  color: #909399;
  margin-top: 5px;
}

.user-meta .signature {
  font-size: 13px;
  color: #606266;
  margin-top: 10px;
}

.profile-stats {
  display: flex;
  gap: 40px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.stat-label {
  font-size: 14px;
  color: #666;
}

.stat-value {
  font-size: 18px;
  font-weight: 600;
  color: #409eff;
}

/* 内容标签页 */
.content-tabs {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

/* 帖子列表 */
.post-list {
  display: flex;
  flex-direction: column;
}

.post-item {
  padding: 15px 0;
  border-bottom: 1px solid #f0f0f0;
  display: flex;
  justify-content: space-between;
  align-items: center;
  cursor: pointer;
  transition: background 0.3s;
}

.post-item:hover {
  background: #f9f9f9;
  margin: 0 -20px;
  padding: 15px 20px;
}

.post-item:last-child {
  border-bottom: none;
}

.post-info h4 {
  font-size: 16px;
  color: #333;
  margin-bottom: 8px;
}

.post-meta {
  font-size: 13px;
  color: #909399;
  display: flex;
  gap: 15px;
  align-items: center;
}

.post-summary {
  font-size: 13px;
  color: #606266;
  margin-top: 6px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.post-stats {
  display: flex;
  gap: 20px;
  font-size: 13px;
  color: #909399;
}

.post-stats span {
  display: flex;
  align-items: center;
  gap: 5px;
}

/* 评论列表 */
.comment-list {
  display: flex;
  flex-direction: column;
}

.comment-item {
  padding: 15px 0;
  border-bottom: 1px solid #f0f0f0;
}

.comment-item:last-child {
  border-bottom: none;
}

.comment-content {
  font-size: 14px;
  color: #333;
  line-height: 1.6;
  margin-bottom: 10px;
  display: -webkit-box;
  line-clamp: 1;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
  word-break: break-all;
}

.comment-meta {
  font-size: 13px;
  color: #909399;
  display: flex;
  gap: 15px;
}

.comment-meta a {
  color: #409eff;
}
</style>
