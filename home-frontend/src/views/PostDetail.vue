<template>
  <div class="post-detail-page">
    <div v-if="loading" class="loading-wrapper">
      <el-icon class="is-loading" :size="32"><Loading /></el-icon>
    </div>
    
    <template v-else-if="post">
      <!-- 帖子内容 -->
      <div class="post-content-card" ref="postContentRef">
        <div class="post-header">
          <router-link
            v-if="post.userId"
            class="avatar-link"
            :to="profileLink(post.userId)"
            @click.stop
          >
            <el-avatar :size="48" :src="resolveAvatar(post.avatar)">
              {{ post.nickname?.charAt(0) || '用' }}
            </el-avatar>
          </router-link>
          <el-avatar v-else :size="48" :src="resolveAvatar(post.avatar)">
            {{ post.nickname?.charAt(0) || '用' }}
          </el-avatar>
          <div class="post-meta">
            <router-link
              v-if="post.userId"
              class="author-name"
              :to="profileLink(post.userId)"
              @click.stop
            >
              {{ post.nickname || '匿名用户' }}
            </router-link>
            <div v-else class="author-name">{{ post.nickname || '匿名用户' }}</div>
            <div class="post-info">
              <span>{{ post.sectionName }}</span>
              <span>{{ formatTime(post.createTime) }}</span>
              <span>{{ post.viewCount }} 阅读</span>
            </div>
          </div>
          <div class="post-badges">
            <el-tag v-if="post.isTop" type="success" size="small">置顶</el-tag>
            <el-tag v-if="post.isEssence" type="warning" size="small">精华</el-tag>
          </div>
        </div>
        
        <h1 class="post-title">{{ post.title }}</h1>
        <img v-if="post.coverImage" class="post-cover-detail" :src="post.coverImage" alt="封面" />
        <div class="post-body" v-html="post.content"></div>
        
        <div class="post-actions">
          <div class="left-actions">
            <div class="action-item" :class="{ active: post.liked }" @click="handleLike">
              <el-icon :size="20"><HeartIcon /></el-icon>
              <span>{{ post.liked ? '已点赞' : '点赞' }} {{ post.likeCount }}</span>
            </div>
            <div class="action-item" :class="{ active: post.collected }" @click="handleCollect">
              <el-icon :size="20"><StarFilled /></el-icon>
              <span>{{ post.collected ? '已收藏' : '收藏' }} {{ post.collectCount }}</span>
            </div>
            <div class="action-item" @click="scrollToComments">
              <el-icon :size="20"><ChatDotRound /></el-icon>
              <span>评论 {{ post.commentCount }}</span>
            </div>
          </div>
          <div
            v-if="userStore.isLogin && userStore.userInfo?.id === post.userId"
            class="owner-actions"
          >
            <el-button size="small" type="primary" text @click="goEdit">编辑</el-button>
            <el-button size="small" type="danger" text @click="confirmDelete">删除</el-button>
          </div>
        </div>
      </div>
      
      <!-- 评论区 -->
      <div class="comments-section">
        <h3>评论 ({{ comments.length }})</h3>
        
        <!-- 发表评论 -->
        <div v-if="userStore.isLogin" class="comment-input">
          <el-avatar :size="40" :src="resolveAvatar(userStore.userInfo?.avatar)">
            {{ userStore.userInfo?.nickname?.charAt(0) || '用' }}
          </el-avatar>
          <div class="input-wrapper">
            <el-input
              v-model="commentContent"
              type="textarea"
              :rows="3"
              placeholder="说点什么..."
              resize="none"
            />
            <el-button type="primary" :loading="submitting" @click="submitComment">
              发表评论
            </el-button>
          </div>
        </div>
        <div v-else class="login-tip">
          <router-link to="/login">登录</router-link> 后参与评论
        </div>
        
        <!-- 评论列表 -->
        <div class="comment-list">
          <div v-for="comment in comments" :key="comment.id" class="comment-item" :id="`comment-${comment.id}`">
            <router-link
              v-if="comment.userId"
              class="avatar-link"
              :to="profileLink(comment.userId)"
              @click.stop
            >
              <el-avatar :size="40" :src="resolveAvatar(comment.avatar)">
                {{ comment.nickname?.charAt(0) || '用' }}
              </el-avatar>
            </router-link>
            <el-avatar v-else :size="40" :src="resolveAvatar(comment.avatar)">
              {{ comment.nickname?.charAt(0) || '用' }}
            </el-avatar>
            <div class="comment-content">
              <div class="comment-header">
                <router-link
                  v-if="comment.userId"
                  class="user-name"
                  :to="profileLink(comment.userId)"
                  @click.stop
                >
                  {{ comment.nickname }}
                </router-link>
                <span v-else class="user-name">{{ comment.nickname }}</span>
                <span v-if="comment.replyNickname" class="reply-to">
                  回复 <span class="reply-name">{{ comment.replyNickname }}</span>
                </span>
                <span class="comment-time">{{ formatTime(comment.createTime) }}</span>
                <span v-if="comment.ipLocation" class="ip-location">{{ comment.ipLocation }}</span>
                <span v-if="userStore.isLogin && userStore.userInfo.id === comment.userId" 
                      class="delete-comment" @click="handleDeleteComment(comment)">
                  删除
                </span>
              </div>
              <div class="comment-text">{{ comment.content }}</div>
              <div class="comment-actions">
                <span
                  class="comment-like"
                  :class="{ liked: comment.liked }"
                  @click="handleLikeComment(comment)"
                >
                  <el-icon><HeartIcon /></el-icon> {{ comment.likeCount }}
                </span>
                <span @click="replyTo(comment)">
                  <el-icon><ChatDotRound /></el-icon> 回复
                </span>
              </div>
              
              <!-- 子评论区域 -->
              <div v-if="comment.replyCount > 0" class="sub-comments-container">
                <!-- 展开按钮 -->
                <div v-if="!comment.showReplies" class="sub-comments-toggle" @click="toggleReplies(comment)">
                  <el-icon><ArrowDown /></el-icon>
                  展开 {{ comment.replyCount }} 条回复
                </div>
                
                <!-- 子评论列表 -->
                <div v-show="comment.showReplies" class="sub-comments-list">
                  <div
                    v-for="sub in comment.replies"
                    :key="sub.id"
                    class="sub-comment-item"
                    :id="`comment-${sub.id}`"
                  >
                    <router-link
                      v-if="sub.userId"
                      class="avatar-link"
                      :to="profileLink(sub.userId)"
                      @click.stop
                    >
                      <el-avatar :size="32" :src="resolveAvatar(sub.avatar)">
                        {{ sub.nickname?.charAt(0) || '用' }}
                      </el-avatar>
                    </router-link>
                    <el-avatar v-else :size="32" :src="resolveAvatar(sub.avatar)">
                      {{ sub.nickname?.charAt(0) || '用' }}
                    </el-avatar>
                    <div class="sub-comment-content">
                      <div class="comment-header">
                        <router-link
                          v-if="sub.userId"
                          class="user-name"
                          :to="profileLink(sub.userId)"
                          @click.stop
                        >
                          {{ sub.nickname }}
                        </router-link>
                        <span v-else class="user-name">{{ sub.nickname }}</span>
                        <span v-if="sub.replyNickname" class="reply-to">
                          回复 <span class="reply-name">{{ sub.replyNickname }}</span>
                        </span>
                        <span class="comment-time">{{ formatTime(sub.createTime) }}</span>
                        <span v-if="sub.ipLocation" class="ip-location">{{ sub.ipLocation }}</span>
                        <span v-if="userStore.isLogin && userStore.userInfo.id === sub.userId" 
                              class="delete-comment" @click="handleDeleteComment(sub)">
                          删除
                        </span>
                      </div>
                      <div class="comment-text">{{ sub.content }}</div>
                  <div class="comment-actions">
                    <span
                      class="comment-like"
                      :class="{ liked: sub.liked }"
                      @click="handleLikeComment(sub)"
                    >
                      <el-icon><HeartIcon /></el-icon> {{ sub.likeCount }}
                    </span>
                    <span @click="replyTo(sub)">
                      <el-icon><ChatDotRound /></el-icon> 回复
                    </span>
                  </div>
                    </div>
                  </div>
                  
                  <!-- 加载更多子评论 -->
                  <div v-if="comment.replyPage.total > comment.replies.length" class="load-more-replies">
                    <el-button 
                      type="text" 
                      @click="loadMoreReplies(comment)"
                      :loading="comment.replyPage.loading"
                    >
                      加载更多回复
                    </el-button>
                  </div>
                  
                  <!-- 收起评论按钮 -->
                  <div class="sub-comments-toggle-bottom" @click="toggleReplies(comment)">
                    <el-icon><ArrowUp /></el-icon>
                    收起评论
                  </div>
                </div>
              </div>
            </div>
          </div>
          
          <el-empty v-if="comments.length === 0 && !commentPage.loading" description="暂无评论，快来抢沙发吧~" />
          
          <!-- 评论分页 -->
          <el-pagination
            v-if="commentPage.total > commentPage.pageSize"
            :current-page="commentPage.pageNum"
            :page-size="commentPage.pageSize"
            :total="commentPage.total"
            layout="prev, pager, next"
            @current-change="handleCommentPageChange"
            class="comment-pagination"
          />
        </div>
      </div>
    </template>
    
    <el-empty v-else description="帖子不存在或已被删除" />
    
    <!-- 回复弹窗 -->
    <el-dialog v-model="replyDialogVisible" title="回复评论" width="500px">
      <div class="reply-info">
        回复 <span class="reply-name">{{ replyTarget?.nickname }}</span>：{{ replyTarget?.content }}
      </div>
      <el-input
        v-model="replyContent"
        type="textarea"
        :rows="4"
        placeholder="输入回复内容..."
      />
      <template #footer>
        <el-button @click="replyDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitReply">回复</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { getPostDetail } from '../api/post'
import { deletePost } from '../api/post'
import { getPostComments, getChildComments, createComment, deleteComment, likePost, collectPost, likeComment } from '../api/comment'
import { ElMessage, ElMessageBox } from 'element-plus'
import { StarFilled, ChatDotRound, Loading, ArrowDown, ArrowUp } from '@element-plus/icons-vue'
import HeartIcon from '../components/icons/HeartIcon.vue'
import dayjs from 'dayjs'
import relativeTime from 'dayjs/plugin/relativeTime'
import 'dayjs/locale/zh-cn'

dayjs.extend(relativeTime)
dayjs.locale('zh-cn')

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const highlightCommentId = ref(route.query.highlightComment ? Number(route.query.highlightComment) : null)
const highlightParentId = ref(route.query.highlightParent ? Number(route.query.highlightParent) : null)

const post = ref(null)
const comments = ref([])
const commentPage = ref({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  loading: false
})
const triedExpandAllComments = ref(false)
const loading = ref(false)
const submitting = ref(false)
const commentContent = ref('')
const replyDialogVisible = ref(false)
const replyTarget = ref(null)
const replyContent = ref('')
const postContentRef = ref(null)

const formatTime = (time) => {
  if (!time) return ''
  return dayjs(time).fromNow()
}

// 解析头像URL
const apiBase = import.meta.env.VITE_API_BASE || window.location.origin
const resolveAvatar = (url) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  if (url.startsWith('/')) return apiBase + url
  return `${apiBase}/${url}`
}

// 生成个人主页路由
const profileLink = (userId) => {
  if (!userId) return '/'
  return userId === userStore.userInfo?.id ? '/profile' : `/user/${userId}`
}

// 加载帖子详情
const loadPost = async () => {
  loading.value = true
  try {
    const { data } = await getPostDetail(route.params.id)
    post.value = data
    
    // 在下一个tick调整高度
    setTimeout(() => {
      adjustPostContentHeight()
    }, 0)
  } catch (error) {
    console.error('加载帖子失败:', error)
  } finally {
    loading.value = false
  }
}

// 加载评论列表（分页）
const initCommentsState = (list) => {
  list.forEach(comment => {
    comment.showReplies = false
    comment.replyPage = {
      pageNum: 1,
      pageSize: 5,
      total: comment.replyCount || 0,
      loading: false
    }
    comment.replies = []
  })
}

const loadComments = async () => {
  commentPage.value.loading = true
  try {
    const targetTopId = highlightParentId.value || highlightCommentId.value
    let pageNumToFetch = commentPage.value.pageNum
    const pageSize = commentPage.value.pageSize
    let fetched = null

    // 先拉第一页以拿到 total
    const first = await getPostComments(route.params.id, { pageNum: 1, pageSize })
    fetched = first.data
    let total = fetched?.total || 0

    const tryUse = (data, pn) => {
      comments.value = data.list || []
      commentPage.value.pageNum = pn
      commentPage.value.total = data.total || 0
      initCommentsState(comments.value)
    }

    tryUse(fetched, 1)

    // 如果需要高亮且不在当前页，按页循环精准定位
    if (targetTopId && total > pageSize) {
      const inCurrent = comments.value.some(c => c.id === targetTopId)
      if (!inCurrent) {
        const totalPages = Math.ceil(total / pageSize)
        let found = false
        for (let pn = 2; pn <= totalPages; pn++) {
          const { data } = await getPostComments(route.params.id, { pageNum: pn, pageSize })
          const hit = (data.list || []).some(c => c.id === targetTopId)
          if (hit) {
            tryUse(data, pn)
            found = true
            break
          }
        }
        if (!found) {
          // 若没找到，仍保持第一页数据
        }
      }
    }

    await nextTick()
    await scrollToHighlight()
  } catch (error) {
    console.error('加载评论失败:', error)
  } finally {
    commentPage.value.loading = false
  }
}

// 加载子评论（分页）
const loadChildrenComments = async (comment) => {
  if (!comment.showReplies) {
    comment.showReplies = true
  }
  
  comment.replyPage.loading = true
  try {
    const params = {
      pageNum: comment.replyPage.pageNum,
      pageSize: comment.replyPage.pageSize
    }
    const { data } = await getChildComments(comment.id, params)
    comment.replies = data.list || []
    comment.replyPage.total = data.total || 0
  } catch (error) {
    console.error('加载子评论失败:', error)
  } finally {
    comment.replyPage.loading = false
  }
}

// 切换子评论显示状态
const toggleReplies = async (comment) => {
  comment.showReplies = !comment.showReplies
  if (comment.showReplies && comment.replies.length === 0) {
    await loadChildrenComments(comment)
  }
}

// 高亮并滚动到指定评论
const scrollToHighlight = async () => {
  if (!highlightCommentId.value) return

  // 先尝试顶层评论
  const topEl = document.getElementById(`comment-${highlightCommentId.value}`)
  if (topEl) {
    topEl.classList.add('highlight-comment')
    topEl.scrollIntoView({ behavior: 'smooth', block: 'center' })
    return
  }

  // 如果是子评论，尝试展开父评论
  if (highlightParentId.value) {
    const parent = comments.value.find(c => c.id === highlightParentId.value)
    if (parent) {
      if (!parent.showReplies || parent.replies.length === 0) {
        parent.showReplies = true
        await loadChildrenComments(parent)
      }
      await nextTick()
      const childEl = document.getElementById(`comment-${highlightCommentId.value}`)
      if (childEl) {
        childEl.classList.add('highlight-comment')
        childEl.scrollIntoView({ behavior: 'smooth', block: 'center' })
      }
    }
  }
}

// 加载更多子评论
const loadMoreReplies = async (comment) => {
  comment.replyPage.pageNum++
  await loadChildrenComments(comment)
}

// 点赞帖子
const handleLike = async () => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  try {
    const { data: liked } = await likePost(post.value.id)
    post.value.liked = liked
    post.value.likeCount += liked ? 1 : -1
    ElMessage.success(liked ? '点赞成功' : '已取消点赞')
  } catch (error) {
    console.error('点赞失败:', error)
  }
}

// 收藏帖子
const handleCollect = async () => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  try {
    const { data: collected } = await collectPost(post.value.id)
    post.value.collected = collected
    post.value.collectCount += collected ? 1 : -1
    ElMessage.success(collected ? '收藏成功' : '已取消收藏')
  } catch (error) {
    console.error('收藏失败:', error)
  }
}

// 点赞评论
const handleLikeComment = async (comment) => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    return
  }
  try {
    const { data: liked } = await likeComment(comment.id)
    comment.liked = liked
    if (liked) {
      comment.likeCount = (comment.likeCount || 0) + 1
    } else {
      comment.likeCount = Math.max((comment.likeCount || 1) - 1, 0)
    }
  } catch (error) {
    console.error('点赞评论失败:', error)
  }
}

// 发表评论
const submitComment = async () => {
  if (!commentContent.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  submitting.value = true
  try {
    await createComment({
      postId: post.value.id,
      content: commentContent.value.trim()
    })
    ElMessage.success('评论成功')
    commentContent.value = ''
    loadComments()
    post.value.commentCount++
  } catch (error) {
    console.error('评论失败:', error)
  } finally {
    submitting.value = false
  }
}

// 打开回复弹窗
const replyTo = (comment) => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    return
  }
  replyTarget.value = comment
  replyContent.value = ''
  replyDialogVisible.value = true
}

// 提交回复
const submitReply = async () => {
  if (!replyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  submitting.value = true
  try {
    // 仅保留两级结构：子评论的 parentId 仍指向顶级评论，replyUserId 指向被回复人
    const topParentId = replyTarget.value.parentId && replyTarget.value.parentId > 0
      ? replyTarget.value.parentId
      : replyTarget.value.id

    await createComment({
      postId: post.value.id,
      parentId: topParentId,
      replyUserId: replyTarget.value.userId,
      content: replyContent.value.trim()
    })
    ElMessage.success('回复成功')
    replyDialogVisible.value = false

    // 尽量就地刷新当前父评论的子列表，避免整页刷新导致折叠
    const parent = comments.value.find(c => c.id === topParentId)
    if (parent) {
      parent.replyCount = (parent.replyCount || 0) + 1
      parent.replyPage.pageNum = 1 // 重置到第一页
      await loadChildrenComments(parent)
      parent.showReplies = true
    } else {
      // 若当前列表不包含（例如不在当前页），退回全量刷新
      loadComments()
    }

    post.value.commentCount++
  } catch (error) {
    console.error('回复失败:', error)
  } finally {
    submitting.value = false
  }
}

// 删除评论
const handleDeleteComment = async (comment) => {
  try {
    await ElMessageBox.confirm('确定要删除这条评论吗？', '删除确认', {
      type: 'warning'
    })
    
    await deleteComment(comment.id)
    ElMessage.success('删除成功')
    
    // 重新加载评论列表
    loadComments()
    
    // 如果是子评论，也需要更新父评论的回复数
    if (comment.parentId > 0) {
      // 找到父评论并更新回复数
      const parentComment = comments.value.find(c => c.id === comment.parentId)
      if (parentComment) {
        parentComment.replyCount = Math.max(0, (parentComment.replyCount || 0) - 1)
      }
    } else {
      // 如果是顶级评论，更新帖子的评论数
      if (post.value) {
        post.value.commentCount = Math.max(0, (post.value.commentCount || 0) - 1)
      }
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除评论失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

const resetCommentsState = () => {
  commentPage.value = {
    pageNum: 1,
    pageSize: 10,
    total: 0,
    loading: false
  }
  triedExpandAllComments.value = false
  comments.value = []
}

const syncRouteHighlight = () => {
  highlightCommentId.value = route.query.highlightComment ? Number(route.query.highlightComment) : null
  highlightParentId.value = route.query.highlightParent ? Number(route.query.highlightParent) : null
}

const reloadPostAndComments = () => {
  syncRouteHighlight()
  resetCommentsState()
  loadPost()
  loadComments()
}

// 调整帖子内容区域高度
const adjustPostContentHeight = () => {
  if (postContentRef.value) {
    const content = postContentRef.value.querySelector('.post-body')
    if (content) {
      // 移除固定的min-height，让内容自然撑开
      content.style.minHeight = 'auto'
    }
  }
}

// 监听窗口大小变化
const handleResize = () => {
  adjustPostContentHeight()
}

onMounted(() => {
  reloadPostAndComments()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
})

watch(
  () => route.fullPath,
  () => {
    reloadPostAndComments()
  }
)

// 分页组件
const handleCommentPageChange = (val) => {
  commentPage.value.pageNum = val
  loadComments()
}

const scrollToComments = () => {
  const commentsSection = document.querySelector('.comments-section')
  if (commentsSection) {
    commentsSection.scrollIntoView({ behavior: 'smooth' })
  }
}

// 编辑 / 删除（仅作者可见）
const goEdit = () => {
  if (!post.value) return
  router.push({ name: 'EditPost', params: { id: post.value.id } })
}

const confirmDelete = () => {
  if (!post.value) return
  ElMessageBox.confirm('确定要删除这篇帖子吗？删除后不可恢复。', '提示', {
    type: 'warning',
    confirmButtonText: '删除',
    cancelButtonText: '取消'
  })
    .then(async () => {
      try {
        await deletePost(post.value.id)
        ElMessage.success('删除成功')
        router.push('/')
      } catch (error) {
        console.error('删除帖子失败', error)
        ElMessage.error(error?.response?.data?.msg || '删除失败')
      }
    })
    .catch(() => {})
}

</script>

<style scoped>
.post-detail-page {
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

/* 帖子内容卡片 */
.post-content-card {
  background: #fff;
  border-radius: 8px;
  padding: 30px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.post-header {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 20px;
}

.post-meta {
  flex: 1;
}

.author-name {
  font-weight: 500;
  font-size: 16px;
  color: #666;
  text-decoration: none;
}

.author-name:hover {
  color: #333;
}

.post-info {
  font-size: 13px;
  color: #909399;
  margin-top: 5px;
  display: flex;
  gap: 15px;
}

.post-badges {
  display: flex;
  gap: 8px;
}

.post-title {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin-bottom: 20px;
  line-height: 1.4;
}

.post-cover-detail {
  width: 100%;
  max-height: 360px;
  object-fit: cover;
  border-radius: 10px;
  border: 1px solid #ebeef5;
  margin-bottom: 16px;
}

.post-body {
  font-size: 16px;
  line-height: 1.8;
  color: #333;
  min-height: 300px;
  transition: min-height 0.3s ease;
  /* 兼容早期用纯文本+换行保存的帖子，按用户输入的换行展示 */
  white-space: pre-wrap;
}

/* 约束正文中的图片尺寸，避免撑破内容区域（v-html 内容需要用 :deep 才能生效） */
:deep(.post-body img) {
  max-width: 100%;
  max-height: 480px;
  height: auto;
  display: block;
  margin: 12px 0;
  border-radius: 8px;
  object-fit: contain;
}

.post-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  column-gap: 32px;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
}

.left-actions {
  display: flex;
  align-items: center;
  gap: 24px;
}

.owner-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.action-item {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: #909399;
  transition: all 0.3s;
}

.action-item:hover {
  color: #409eff;
}

.action-item.active {
  color: #409eff;
}

.post-actions :deep(.el-icon) svg {
  display: block;
  fill: currentColor;
}

/* 评论区 */
.comments-section {
  background: #fff;
  border-radius: 8px;
  padding: 30px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.comments-section h3 {
  font-size: 18px;
  margin-bottom: 20px;
}

.comment-input {
  display: flex;
  gap: 15px;
  margin-bottom: 30px;
}

.input-wrapper {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 10px;
  align-items: flex-end;
}

.input-wrapper :deep(.el-textarea) {
  width: 100%;
}

.login-tip {
  text-align: center;
  padding: 20px;
  color: #909399;
  background: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 30px;
}

.login-tip a {
  color: #409eff;
}

/* 评论列表 */
.comment-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.comment-item {
  display: flex;
  gap: 15px;
}

.comment-item.highlight-comment,
.sub-comment-item.highlight-comment {
  border-radius: 6px;
  animation: comment-highlight-fade 2.5s ease-out forwards;
}

@keyframes comment-highlight-fade {
  0% {
    background-color: #fff3bf;     /* 更饱和的高亮黄 */
    border-color: #f5a623;
    box-shadow: 0 0 0 2px rgba(245, 166, 35, 0.25);
  }
  60% {
    background-color: #fff3bf;
    border-color: #f5a623;
    box-shadow: 0 0 0 2px rgba(245, 166, 35, 0.2);
  }
  100% {
    background-color: transparent;
    border-color: transparent;
    box-shadow: none;
  }
}

.comment-content {
  flex: 1;
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}

.user-name {
  font-weight: 500;
  color: #666;
  cursor: pointer;
  transition: color 0.3s;
  text-decoration: none;
}

.user-name:hover {
  color: #333;
}

.reply-to {
  color: #909399;
  font-size: 13px;
}

.reply-name {
  color: #409eff;
}

.comment-time {
  color: #909399;
  font-size: 12px;
}

.comment-text {
  font-size: 14px;
  line-height: 1.6;
  color: #333;
}

.ip-location {
  color: #909399;
  font-size: 12px;
}

.comment-actions {
  display: flex;
  gap: 20px;
  margin-top: 10px;
  font-size: 13px;
  color: #909399;
}

.comment-like {
  cursor: pointer;
  transition: color 0.2s;
}

.comment-like.liked {
  color: #409eff;
}

.comment-like.liked .el-icon {
  color: #409eff;
}

.comment-actions span {
  display: flex;
  align-items: center;
  gap: 5px;
  cursor: pointer;
}

.comment-actions span:hover {
  color: #409eff;
}

/* 子评论 */
.sub-comments-container {
  margin-top: 15px;
  padding-left: 20px;
  border-left: 2px solid #f0f0f0;
}

.sub-comments-toggle {
  display: flex;
  align-items: center;
  gap: 5px;
  cursor: pointer;
  color: #409eff;
  font-size: 13px;
}

.sub-comments-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.sub-comment-item {
  display: flex;
  gap: 10px;
  padding: 10px 0;
}

.sub-comment-content {
  flex: 1;
}

.load-more-replies {
  text-align: center;
}

/* 回复弹窗 */
.reply-info {
  background: #f5f7fa;
  padding: 15px;
  border-radius: 8px;
  margin-bottom: 15px;
  font-size: 14px;
  color: #606266;
}

.reply-info .reply-name {
  color: #409eff;
}

.comment-pagination {
  margin-top: 20px;
  justify-content: center;
}

.delete-comment {
  color: #909399;
  font-size: 12px;
  cursor: pointer;
  margin-left: auto;
}

.delete-comment:hover {
  color: #f56c6c;
}

/* 底部收起评论按钮 */
.sub-comments-toggle-bottom {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 15px;
  color: #909399;
  font-size: 14px;
  cursor: pointer;
  border-top: 1px solid #eee;
  margin-top: 10px;
}

.sub-comments-toggle-bottom:hover {
  color: #409eff;
  background-color: #f5f7fa;
}

</style>