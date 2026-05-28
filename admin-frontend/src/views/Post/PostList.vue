<!--eslint-disable vue/no-unused-vars-->
<template>
  <div class="post-list">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>帖子管理</span>
        </div>
      </template>
      
      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-input
          v-model="searchParams.keyword"
          placeholder="搜索标题/内容"
          style="width: 200px;"
          clearable
          @keyup.enter="handleSearch"
        />
        <el-select v-model="searchParams.sectionId" placeholder="选择板块" clearable style="width: 150px;">
          <el-option
            v-for="section in sectionList"
            :key="section.id"
            :label="section.sectionName"
            :value="section.id"
          />
        </el-select>
        <el-select v-model="searchParams.auditStatus" placeholder="审核状态" clearable style="width: 120px;">
          <el-option label="待审核" :value="0" />
          <el-option label="已通过" :value="1" />
          <el-option label="未通过" :value="2" />
        </el-select>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>
      
      <el-table :data="posts" v-loading="loading" style="margin-top: 15px;">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <el-tag v-if="row.isTop === 1" type="danger" size="small" style="margin-right: 5px;">置顶</el-tag>
            <el-tag v-if="row.isEssence === 1" type="warning" size="small" style="margin-right: 5px;">精华</el-tag>
            {{ row.title }}
          </template>
        </el-table-column>
        <el-table-column prop="username" label="作者" width="100" />
        <el-table-column prop="sectionName" label="板块" width="100" />
        <el-table-column prop="viewCount" label="浏览" width="70" align="center" />
        <el-table-column prop="commentCount" label="评论" width="70" align="center" />
        <el-table-column prop="likeCount" label="点赞" width="70" align="center" />
        <el-table-column label="审核状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.auditStatus === 0" type="warning">待审核</el-tag>
            <el-tag v-else-if="row.auditStatus === 1" type="success">已通过</el-tag>
            <el-tag v-else type="danger">未通过</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="发布时间" width="160" />
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button link type="primary" size="small" @click="handleView(row)">查看</el-button>
              <el-dropdown @command="(cmd) => handleMore(cmd, row)">
                <el-button link type="primary" size="small">
                  更多<el-icon class="el-icon--right"><ArrowDown /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item v-if="row.auditStatus !== 1" command="pass">
                      {{ row.auditStatus === 2 ? '改为通过' : '审核通过' }}
                    </el-dropdown-item>
                    <el-dropdown-item v-if="row.auditStatus !== 2" command="reject">
                      {{ row.auditStatus === 1 ? '改为不通过' : '审核拒绝' }}
                    </el-dropdown-item>
                    <el-dropdown-item
                      :divided="row.auditStatus !== 1"
                      command="top"
                      :disabled="row.auditStatus !== 1"
                    >
                      {{ row.isTop === 1 ? '取消置顶' : '置顶' }}
                    </el-dropdown-item>
                    <el-dropdown-item
                      command="essence"
                      :disabled="row.auditStatus !== 1"
                    >
                      {{ row.isEssence === 1 ? '取消精华' : '设为精华' }}
                    </el-dropdown-item>
                    <el-dropdown-item command="delete" divided>删除</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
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

    <!-- 查看帖子详情 -->
    <el-dialog v-model="viewDialogVisible" title="帖子详情" width="700px">
      <div v-if="currentPost" class="post-detail">
        <h2>{{ currentPost.title }}</h2>
        <div class="post-meta">
          <span>作者：{{ currentPost.username }}</span>
          <span>板块：{{ currentPost.sectionName }}</span>
          <span>发布时间：{{ currentPost.createTime }}</span>
        </div>
        <el-divider />
        <div class="post-content" v-html="currentPost.content"></div>
        <el-divider />
        <div class="post-stats">
          <span>浏览：{{ currentPost.viewCount }}</span>
          <span>评论：{{ currentPost.commentCount }}</span>
          <span>点赞：{{ currentPost.likeCount }}</span>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ArrowDown } from '@element-plus/icons-vue'
import { getPostList, getPostDetail, auditPost, setTopStatus, setEssenceStatus, deletePost } from '../../api/post'
import { getSectionList } from '../../api/section'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const posts = ref([])
const total = ref(0)
const sectionList = ref([])
const viewDialogVisible = ref(false)
const currentPost = ref(null)

const searchParams = reactive({
  keyword: '',
  sectionId: null,
  auditStatus: null,
  pageNum: 1,
  pageSize: 10
})

// 加载板块列表
const loadSections = async () => {
  try {
    const { data } = await getSectionList()
    sectionList.value = data || []
  } catch (error) {
    console.error('加载板块列表失败')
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
  searchParams.sectionId = null
  searchParams.auditStatus = null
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
    }
    await ElMessageBox.confirm(`确定${statusText}此帖子吗？`, '审核确认', { type: 'warning' })
    await auditPost(row.id, { auditStatus: status, auditRemark: remark })
    ElMessage.success(`已${statusText}`)
    loadPosts()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const handleMore = async (command, row) => {
  switch (command) {
    case 'pass':
      await handleAudit(row, 1)
      break
    case 'reject':
      await handleAudit(row, 2)
      break
    case 'top':
      await handleSetTop(row)
      break
    case 'essence':
      await handleSetEssence(row)
      break
    case 'delete':
      await handleDelete(row)
      break
  }
}

const handleSetTop = async (row) => {
  if (row.auditStatus !== 1) {
    ElMessage.warning('仅已通过的帖子可置顶')
    return
  }
  const isTop = row.isTop === 1 ? 0 : 1
  try {
    await setTopStatus(row.id, isTop)
    ElMessage.success(isTop ? '已置顶' : '已取消置顶')
    loadPosts()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleSetEssence = async (row) => {
  if (row.auditStatus !== 1) {
    ElMessage.warning('仅已通过的帖子可设为精华')
    return
  }
  const isEssence = row.isEssence === 1 ? 0 : 1
  try {
    await setEssenceStatus(row.id, isEssence)
    ElMessage.success(isEssence ? '已设为精华' : '已取消精华')
    loadPosts()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定删除此帖子吗？', '删除确认', { type: 'warning' })
    await deletePost(row.id)
    ElMessage.success('删除成功')
    loadPosts()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  loadSections()
  loadPosts()
})
</script>

<style scoped>
.post-list {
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

.post-detail h2 {
  margin: 0 0 15px 0;
  font-size: 20px;
}

.post-meta {
  display: flex;
  gap: 20px;
  color: #999;
  font-size: 14px;
}

.post-content {
  line-height: 1.8;
  color: #333;
  white-space: pre-wrap;
}

/* 管理端查看帖子时的图片自适应，按用户排版展示 */
.post-detail :deep(img) {
  max-width: 100%;
  height: auto;
  display: block;
  margin: 8px 0;
}

.post-stats {
  display: flex;
  gap: 20px;
  color: #666;
}

.action-buttons {
  display: flex;
  align-items: center;
  gap: 8px;
}
</style>
