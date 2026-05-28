<template>
  <div class="notice-page">
    <div class="toolbar">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索标题或内容"
        clearable
        class="search-input"
        @keyup.enter="loadNotices"
        @clear="handleClear"
      >
        <template #append>
          <el-button @click="loadNotices">搜索</el-button>
        </template>
      </el-input>
      <el-button type="primary" @click="openCreate">发布公告</el-button>
    </div>

    <el-table :data="notices" stripe style="width: 100%">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="title" label="标题" min-width="200" />
      <el-table-column prop="type" label="类型" width="100">
        <template #default="{ row }">
          <el-tag :type="row.type === 1 ? 'info' : 'primary'">
            {{ row.type === 1 ? '系统公告' : '帖子公告' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="120">
        <template #default="{ row }">
          <el-switch
            v-model="row.status"
            :active-value="1"
            :inactive-value="0"
            active-text="启用"
            inactive-text="停用"
            inline-prompt
            @change="handleStatusChange(row)"
          />
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" min-width="160" />
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button size="small" type="primary" text @click="openEdit(row)">编辑</el-button>
          <el-button size="small" type="danger" text @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination">
      <el-pagination
        :current-page="pageNum"
        :page-size="pageSize"
        :total="total"
        layout="prev, pager, next, jumper"
        @current-change="handlePageChange"
      />
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑公告' : '发布公告'" width="520px">
      <el-form label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="form.title" placeholder="请输入公告标题" maxlength="80" show-word-limit />
        </el-form-item>
        <el-form-item label="内容">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="6"
            placeholder="请输入公告内容"
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch
            v-model="form.status"
            :active-value="1"
            :inactive-value="0"
            active-text="启用"
            inactive-text="停用"
          />
        </el-form-item>
        <el-form-item label="类型">
          <el-radio-group v-model="form.type">
            <el-radio :label="1">系统公告</el-radio>
            <el-radio :label="2">帖子公告</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listNotices, createNotice, updateNotice, deleteNotice } from '../../api/notice'

const route = useRoute()
const notices = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchKeyword = ref('')

const dialogVisible = ref(false)
const submitting = ref(false)
const isEdit = ref(false)
const form = reactive({
  id: null,
  title: '',
  content: '',
  status: 1,
  type: 1
})
const routeType = computed(() => {
  const p = route.path || ''
  if (p.endsWith('/system')) return 1
  if (p.endsWith('/posts')) return 2
  return null
})

const loadNotices = async () => {
  try {
    const { data } = await listNotices({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      keyword: searchKeyword.value.trim() || undefined,
      type: routeType.value || undefined
    })
    notices.value = data.list || []
    total.value = data.total || 0
  } catch (error) {
    ElMessage.error('加载公告失败')
  }
}

const handlePageChange = (p) => {
  pageNum.value = p
  loadNotices()
}

const handleClear = () => {
  pageNum.value = 1
  loadNotices()
}

const openCreate = () => {
  isEdit.value = false
  form.id = null
  form.title = ''
  form.content = ''
  form.status = 1
  form.type = routeType.value || 1
  dialogVisible.value = true
}

const openEdit = (row) => {
  isEdit.value = true
  form.id = row.id
  form.title = row.title
  form.content = row.content
  form.status = row.status
  form.type = row.type || routeType.value || 1
  dialogVisible.value = true
}

const submitForm = async () => {
  if (!form.title.trim()) {
    ElMessage.warning('请输入公告标题')
    return
  }
  if (!form.content.trim()) {
    ElMessage.warning('请输入公告内容')
    return
  }
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateNotice(form.id, {
        title: form.title.trim(),
        content: form.content.trim(),
        status: form.status,
        type: form.type
      })
      ElMessage.success('更新成功')
    } else {
      await createNotice({
        title: form.title.trim(),
        content: form.content.trim(),
        status: form.status,
        type: form.type
      })
      ElMessage.success('发布成功')
    }
    dialogVisible.value = false
    loadNotices()
  } catch (error) {
    ElMessage.error(error.response?.data?.msg || '操作失败')
  } finally {
    submitting.value = false
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确认删除公告「${row.title}」吗？`, '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      await deleteNotice(row.id)
      ElMessage.success('删除成功')
      loadNotices()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

const handleStatusChange = async (row) => {
  const newStatus = row.status
  try {
    await updateNotice(row.id, {
      title: row.title,
      content: row.content,
      status: newStatus,
      type: row.type
    })
    ElMessage.success(newStatus === 1 ? '已启用' : '已停用')
  } catch (error) {
    row.status = newStatus === 1 ? 0 : 1
    ElMessage.error(error.response?.data?.msg || '状态更新失败')
  }
}

onMounted(() => {
  loadNotices()
})

watch(() => route.path, () => {
  pageNum.value = 1
  loadNotices()
})
</script>

<style scoped>
.notice-page {
  background: #fff;
  padding: 16px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.search-input {
  width: 320px;
}

.pagination {
  margin-top: 12px;
  display: flex;
  justify-content: flex-end;
}
</style>

