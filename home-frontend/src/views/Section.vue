<template>
  <div class="section-page">
    <div v-if="loading" class="loading-wrapper">
      <el-icon class="is-loading" :size="32"><Loading /></el-icon>
    </div>
    
    <template v-else>
      <!-- 板块信息 -->
      <div class="section-header" v-if="section">
        <h2>{{ section.sectionName }}</h2>
        <p>{{ section.description || '暂无描述' }}</p>
        <div class="section-stats">
          <span>{{ section.postCount || 0 }} 帖子</span>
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
            <el-avatar :size="40" :src="post.avatar">
              {{ post.nickname?.charAt(0) || '用' }}
            </el-avatar>
            <div class="post-meta">
              <div class="author">{{ post.nickname || '匿名用户' }}</div>
              <div class="time">{{ formatTime(post.createTime) }}</div>
            </div>
            <el-tag v-if="post.isTop" type="success" size="small">置顶</el-tag>
            <el-tag v-if="post.isEssence" type="warning" size="small">精华</el-tag>
          </div>
          <h3 class="post-title">{{ post.title }}</h3>
          <p class="post-excerpt">{{ post.summary || post.content }}</p>
          <div class="post-footer">
            <span><el-icon><View /></el-icon> {{ post.viewCount || 0 }}</span>
            <span><el-icon><ChatDotRound /></el-icon> {{ post.commentCount || 0 }}</span>
            <span><el-icon><Star /></el-icon> {{ post.likeCount || 0 }}</span>
          </div>
        </div>
        
        <el-empty v-if="posts.length === 0" description="该板块暂无帖子" />
        
        <!-- 分页 -->
        <div v-if="total > pageSize" class="pagination">
          <el-pagination
            :current-page="pageNum"
            :page-size="pageSize"
            :total="total"
            layout="prev, pager, next"
            @current-change="handlePageChange"
          />
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { getSectionDetail } from '../api/section'
import { getPostList } from '../api/post'
import { View, ChatDotRound, Star, Loading } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import relativeTime from 'dayjs/plugin/relativeTime'
import 'dayjs/locale/zh-cn'

dayjs.extend(relativeTime)
dayjs.locale('zh-cn')

const route = useRoute()

const section = ref(null)
const posts = ref([])
const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

const formatTime = (time) => {
  if (!time) return ''
  return dayjs(time).fromNow()
}

const loadSection = async () => {
  try {
    const { data } = await getSectionDetail(route.params.id)
    section.value = data
  } catch (error) {
    console.error('加载板块失败:', error)
  }
}

const loadPosts = async () => {
  loading.value = true
  try {
    const { data } = await getPostList({
      sectionId: route.params.id,
      pageNum: pageNum.value,
      pageSize: pageSize.value
    })
    posts.value = data.list || []
    total.value = data.total || 0
  } catch (error) {
    console.error('加载帖子失败:', error)
  } finally {
    loading.value = false
  }
}

const handlePageChange = (page) => {
  pageNum.value = page
  loadPosts()
}

watch(() => route.params.id, () => {
  pageNum.value = 1
  loadSection()
  loadPosts()
})

onMounted(() => {
  loadSection()
  loadPosts()
})
</script>

<style scoped>
.section-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.loading-wrapper {
  display: flex;
  justify-content: center;
  padding: 100px 0;
  color: #409eff;
}

.section-header {
  background: #fff;
  border-radius: 8px;
  padding: 30px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.section-header h2 {
  font-size: 24px;
  color: #333;
  margin-bottom: 10px;
}

.section-header p {
  color: #606266;
  margin-bottom: 15px;
}

.section-stats {
  color: #909399;
  font-size: 14px;
}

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
  display: flex;
  align-items: center;
  gap: 5px;
}

.pagination {
  display: flex;
  justify-content: center;
  padding: 20px 0;
}
</style>
