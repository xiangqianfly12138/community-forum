<template>
  <div class="home-page">
    <!-- 板块导航 -->
    <div class="sections" v-if="route.query.following !== '1'">
      <h3>热门板块</h3>
      <div class="section-tags">
        <div 
          class="section-tag" 
          :class="{ active: !currentSection }"
          @click="selectSection(null)"
        >
          全部
        </div>
        <div 
          v-for="section in sections" 
          :key="section.id"
          class="section-tag"
          :class="{ active: currentSection === section.id }"
          @click="selectSection(section.id)"
        >
          {{ section.sectionName }}
        </div>
      </div>
    </div>

    <!-- 帖子列表 -->
    <div class="post-list">
      <div 
        v-for="post in posts" 
        :key="post.id" 
        class="post-card"
        @click="$router.push(`/post/${post.id}`)"
      >
        <div class="post-header">
          <router-link
            v-if="post.userId"
            class="avatar-link"
            :to="profileLink(post.userId)"
            @click.stop
          >
            <el-avatar :size="40" :src="post.avatar">
              {{ post.nickname?.charAt(0) || '用' }}
            </el-avatar>
          </router-link>
          <el-avatar
            v-else
            :size="40"
            :src="post.avatar"
          >
            {{ post.nickname?.charAt(0) || '用' }}
          </el-avatar>
          <div class="post-meta">
            <router-link
              v-if="post.userId"
              class="author-link"
              :to="profileLink(post.userId)"
              @click.stop
            >
              {{ post.nickname || '匿名用户' }}
            </router-link>
            <div class="author" v-else>{{ post.nickname || '匿名用户' }}</div>
            <div class="time">{{ formatTime(post.createTime) }}</div>
          </div>
          <el-tag v-if="post.isTop" type="success" size="small">置顶</el-tag>
          <el-tag v-if="post.isEssence" type="warning" size="small">精华</el-tag>
        </div>
        <h3 class="post-title">{{ post.title }}</h3>
        <div class="post-brief">
          <p class="post-excerpt">{{ post.summary || post.content }}</p>
          <img
            v-if="post.coverImage"
            class="post-cover"
            :src="post.coverImage"
            alt="封面"
            @click.stop="$router.push(`/post/${post.id}`)"
          />
        </div>
        <div class="post-footer">
          <span><el-icon><View /></el-icon> {{ post.viewCount || 0 }}</span>
          <span><el-icon><ChatDotRound /></el-icon> {{ post.commentCount || 0 }}</span>
          <span 
            class="action-btn" 
            :class="{ active: post.liked }" 
            @click.stop="handleLike(post)"
          >
            <el-icon><HeartIcon /></el-icon> {{ post.likeCount || 0 }}
          </span>
          <span 
            class="action-btn" 
            :class="{ active: post.collected }" 
            @click.stop="handleCollect(post)"
          >
            <el-icon><StarFilled /></el-icon> {{ post.collectCount || 0 }}
          </span>
        </div>
      </div>

      <!-- 空状态 -->
      <el-empty v-if="posts.length === 0 && !loading" description="暂无帖子" />
      
      <!-- 加载状态 -->
      <div v-if="loading" class="loading-wrapper">
        <el-icon class="is-loading" :size="24"><Loading /></el-icon>
        <span>加载中...</span>
      </div>

      <!-- 分页 -->
      <div v-if="total > pageSize" class="pagination">
        <el-pagination
          :current-page="pageNum"
          :page-size="pageSize"
          :total="total"
          layout="prev, pager, next"
          @current-change="handlePageChange"
        />      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { getPostList, likePost, collectPost, getFollowingPosts } from '../api/post'
import { getSectionList } from '../api/section'
import { useUserStore } from '../stores/user'
import { View, ChatDotRound, StarFilled, Loading } from '@element-plus/icons-vue'
import HeartIcon from '../components/icons/HeartIcon.vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import relativeTime from 'dayjs/plugin/relativeTime'
import 'dayjs/locale/zh-cn'

dayjs.extend(relativeTime)
dayjs.locale('zh-cn')

const route = useRoute()
const userStore = useUserStore()

const sections = ref([])
const posts = ref([])
const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const currentSection = ref(null)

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
    return date.format('YYYY-MM-DD')
  }
}

// 选择板块
const selectSection = (sectionId) => {
  currentSection.value = sectionId
  pageNum.value = 1
  loadPosts()
}

// 加载板块列表
const loadSections = async () => {
  try {
    const { data } = await getSectionList(1) // 只获取启用的板块
    sections.value = data || []
  } catch (error) {
    console.error('加载板块失败:', error)
  }
}

// 加载帖子列表
const loadPosts = async () => {
  loading.value = true
  try {
    // 关注用户的帖子
    if (route.query.following === '1') {
      if (!userStore.isLogin) {
        ElMessage.warning('请先登录')
        posts.value = []
        total.value = 0
        return
      }
      const params = {
        pageNum: pageNum.value,
        pageSize: pageSize.value
      }
      const { data } = await getFollowingPosts(params)
      posts.value = data.list || []
      total.value = data.total || 0
      return
    }
    
    // 普通帖子列表
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value
    }
    
    // 板块筛选
    if (currentSection.value) {
      params.sectionId = currentSection.value
    }
    
    // 关键词搜索
    if (route.query.keyword) {
      params.keyword = route.query.keyword
    }
    
    // 排序
    if (route.query.sort === 'hot') {
      params.orderBy = 'viewCount'
      params.orderDir = 'desc'
    } else if (route.query.sort === 'latest') {
      params.orderBy = 'createTime'
      params.orderDir = 'desc'
    }
    
    // 精华筛选
    if (route.query.isEssence === '1') {
      params.isEssence = 1
    }
    
    const { data } = await getPostList(params)
    posts.value = data.list || []
    total.value = data.total || 0
  } catch (error) {
    console.error('加载帖子失败:', error)
  } finally {
    loading.value = false
  }
}

// 点赞帖子
const handleLike = async (post) => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    return
  }
  try {
    const { data: liked } = await likePost(post.id)
    post.liked = liked
    post.likeCount = liked ? (post.likeCount || 0) + 1 : Math.max((post.likeCount || 1) - 1, 0)
    ElMessage.success(liked ? '点赞成功' : '已取消点赞')
  } catch (error) {
    console.error('点赞失败:', error)
  }
}

// 收藏帖子
const handleCollect = async (post) => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    return
  }
  try {
    const { data: collected } = await collectPost(post.id)
    post.collected = collected
    post.collectCount = collected ? (post.collectCount || 0) + 1 : Math.max((post.collectCount || 1) - 1, 0)
    ElMessage.success(collected ? '收藏成功' : '已取消收藏')
  } catch (error) {
    console.error('收藏失败:', error)
  }
}

// 监听路由变化
watch(() => route.query, () => {
  pageNum.value = 1
  loadPosts()
}, { deep: true })

// 个人主页链接
const profileLink = (userId) => {
  if (!userId) return '/'
  return userId === userStore.userInfo?.id ? '/profile' : `/user/${userId}`
}

// 分页变更
const handlePageChange = (page) => {
  pageNum.value = page
  loadPosts()
}

onMounted(() => {
  loadSections()
  loadPosts()
})
</script>

<style scoped>
.home-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 板块导航 */
.sections {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.sections h3 {
  font-size: 14px;
  color: #909399;
  margin-bottom: 15px;
}

.section-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.section-tag {
  padding: 8px 16px;
  background: #f5f7fa;
  border-radius: 20px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;
}

.section-tag:hover {
  background: #ecf5ff;
  color: #409eff;
}

.section-tag.active {
  background: #409eff;
  color: #fff;
}

/* 帖子列表 */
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

.post-brief {
  display: flex;
  gap: 12px;
  align-items: flex-start;
}

.post-excerpt {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  margin-bottom: 12px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  flex: 1;
}

.post-cover {
  width: 160px;
  height: 110px;
  object-fit: cover;
  border-radius: 8px;
  border: 1px solid #ebeef5;
  flex-shrink: 0;
}

.post-footer {
  display: flex;
  align-items: center;
  gap: 20px;
  font-size: 13px;
  color: #999990;
}

.post-footer span {
  display: flex;
  align-items: center;
  gap: 5px;
}

.post-footer .action-btn {
  cursor: pointer;
  transition: all 0.3s;
  color: #909399;
}

.post-footer .el-icon svg {
  display: block;
  fill: currentColor;
}

.post-footer .action-btn:hover {
  color: #409eff;
}

.post-footer .action-btn.active {
  color: #409eff;
}

/* 加载状态 */
.loading-wrapper {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 40px;
  color: #909399;
}

/* 分页 */
.pagination {
  display: flex;
  justify-content: center;
  padding: 20px 0;
}
</style>

