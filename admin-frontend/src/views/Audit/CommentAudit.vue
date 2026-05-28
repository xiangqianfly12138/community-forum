<template>
  <div class="comment-audit">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>评论审核</span>
          <el-tag type="warning" size="large">待审核: {{ pendingCount }}</el-tag>
        </div>
      </template>
      
      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-input
          v-model="searchParams.keyword"
          placeholder="搜索评论内容"
          style="width: 200px;"
          clearable
          @keyup.enter="handleSearch"
        />
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>
      
      <el-table :data="comments" v-loading="loading" style="margin-top: 15px;">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="content" label="评论内容" min-width="250" show-overflow-tooltip />
        <el-table-column prop="nickname" label="评论用户" width="100" />
        <el-table-column prop="postTitle" label="所属帖子" width="180" show-overflow-tooltip />
        <el-table-column label="审核状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.auditStatus === 0" type="warning">待审核</el-tag>
            <el-tag v-else-if="row.auditStatus === 1" type="success">已通过</el-tag>
            <el-tag v-else type="danger">已拒绝</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="评论时间" width="160" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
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
            <el-button 
              v-if="row.auditStatus !== 0" 
              link type="info" size="small" 
              disabled
            >已审核</el-button>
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
        @size-change="loadComments"
        @current-change="loadComments"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCommentList, auditComment } from '../../api/comment'
import request from '../../utils/request'

const loading = ref(false)
const comments = ref([])
const total = ref(0)
const pendingCount = ref(0)

const searchParams = reactive({
  keyword: '',
  auditStatus: 0, // 只查询待审核的评论
  pageNum: 1,
  pageSize: 10
})

// 获取待审核数量
const loadPendingCount = async () => {
  try {
    const { data } = await request.get('/admin/audit/pending-count')
    pendingCount.value = data.commentCount || 0
  } catch (error) {
    console.error('获取待审核数量失败')
  }
}

const loadComments = async () => {
  loading.value = true
  try {
    const { data } = await getCommentList(searchParams)
    comments.value = data.list || []
    total.value = data.total || 0
  } catch (error) {
    console.error('加载评论列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  searchParams.pageNum = 1
  loadComments()
}

const handleReset = () => {
  searchParams.keyword = ''
  searchParams.pageNum = 1
  loadComments()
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
      await ElMessageBox.confirm(`确定${statusText}此评论吗？`, '审核确认', { type: 'warning' })
    }
    await auditComment({ commentId: row.id, auditStatus: status, auditRemark: remark })
    ElMessage.success(`已${statusText}`)
    loadComments()
    loadPendingCount()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

onMounted(() => {
  loadComments()
  loadPendingCount()
})
</script>

<style scoped>
.comment-audit {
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
</style>
