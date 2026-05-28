<template>
  <div class="post-audit">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>帖子审核</span>
          <el-tag type="warning" size="large">待审核: {{ pendingCount }}</el-tag>
        </div>
      </template>
      
      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-input
          v-model="searchParams.keyword"
          placeholder="搜索帖子标题"
          style="width: 200px;"
          clearable
          @keyup.enter="handleSearch"
        />
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>
      
      <el-table :data="posts" v-loading="loading" style="margin-top: 15px;">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="sectionName" label="板块" width="100" />
        <el-table-column prop="nickname" label="作者" width="100" />
        <el-table-column label="审核状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.auditStatus === 0" type="warning">待审核</el-tag>
            <el-tag v-else-if="row.auditStatus === 1" type="success">已通过</el-tag>
            <el-tag v-else type="danger">已拒绝</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="发布时间" width="160" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleView(row)">查看</el-button>
            <el-button 
              v-if="row.auditStatus === 0" 
              link type="success" size="small" 
              @click="handleAudit(row, 1)"
            >通过</el-button>
            <el-button 
              v-if="row.auditStatus === 0" 
              link type="danger" size="small" 
              @click="handleAudit(row, 2)"
            >拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-model:current-page="searchParams.pageNum"
        v-model:page-size="searchParams.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        :prev-text="'上一页'"
        :next-text="'下一页'"
        @size-change="loadPosts"
        @current-change="loadPosts"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>
    
    <!-- 查看帖子详情对话框 -->
    <el-dialog v-model="viewDialogVisible" title="帖子详情" width="700px">
      <div v-if="currentPost" class="post-detail">
        <h3>{{ currentPost.title }}</h3>
        <div class="meta">
          <span>作者: {{ currentPost.nickname }}</span>
          <span>板块: {{ currentPost.sectionName }}</span>
          <span>时间: {{ currentPost.createTime }}</span>
        </div>
        <el-divider />
        <div class="content" v-html="currentPost.content"></div>
      </div>
      <template #footer>
        <el-button @click="viewDialogVisible = false">关闭</el-button>
        <el-button v-if="currentPost?.auditStatus === 0" type="success" @click="handleAudit(currentPost, 1); viewDialogVisible = false">通过</el-button>
        <el-button v-if="currentPost?.auditStatus === 0" type="danger" @click="handleAudit(currentPost, 2); viewDialogVisible = false">拒绝</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPostList, getPostDetail, auditPost } from '../../api/post'
import request from '../../utils/request'

const loading = ref(false)
const posts = ref([])
const total = ref(0)
const pendingCount = ref(0)
const viewDialogVisible = ref(false)
const currentPost = ref(null)

const searchParams = reactive({
  keyword: '',
  auditStatus: 0, // 只查询待审核的帖子
  pageNum: 1,
  pageSize: 10
})

// 获取待审核数量
const loadPendingCount = async () => {
  try {
    const { data } = await request.get('/admin/audit/pending-count')
    pendingCount.value = data.postCount || 0
  } catch (error) {
    console.error('获取待审核数量失败')
  }
}

const loadPosts = async () => {
  loading.value = true
  try {
    const { data } = await getPostList(searchParams)
    posts.value = data.list || []
    total.value = data.total || 0
  } catch (error) {
    console.error('加载帖子列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  searchParams.pageNum = 1
  loadPosts()
}

const handleReset = () => {
  searchParams.keyword = ''
  searchParams.pageNum = 1
  loadPosts()
}

const handleView = async (row) => {
  try {
    const { data } = await getPostDetail(row.id)
    currentPost.value = data
    viewDialogVisible.value = true
  } catch (error) {
    ElMessage.error('获取帖子详情失败')
  }
}

const handleAudit = async (row, status) => {
  const statusText = status === 1 ? '通过' : '拒绝'
  try {
    let remark = statusText
    if (status === 2) {
      const { value, action } = await ElMessageBox.prompt('请输入拒绝原因（将通知用户）', '审核拒绝', {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        inputType: 'textarea',
        inputPlaceholder: '如：含违规内容/广告等',
        inputValidator: (val) => {
          if (!val || !val.trim()) return '请输入原因'
          if (val.length > 200) return '原因长度不能超过200字'
          return true
        },
        inputErrorMessage: '请输入原因'
      })
      if (action === 'cancel') return
      remark = value.trim()
    } else {
      await ElMessageBox.confirm(`确定${statusText}此帖子吗？`, '审核确认', { type: 'warning' })
    }
    await auditPost(row.id, { auditStatus: status, auditRemark: remark })
    ElMessage.success(`已${statusText}`)
    loadPosts()
    loadPendingCount()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

onMounted(() => {
  loadPosts()
  loadPendingCount()
})
</script>

<style scoped>
.post-audit {
  height: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-bar {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.post-detail h3 {
  margin: 0 0 10px 0;
  color: #303133;
}

.post-detail .meta {
  color: #909399;
  font-size: 14px;
}

.post-detail .meta span {
  margin-right: 20px;
}

.post-detail .content {
  line-height: 1.8;
  color: #606266;
  max-height: 400px;
  overflow-y: auto;
  white-space: pre-wrap;
}

/* 审核对话框中图片也自适应显示 */
.post-detail :deep(img) {
  max-width: 100%;
  height: auto;
  display: block;
  margin: 8px 0;
}
</style>
