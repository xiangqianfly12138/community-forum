<template>
  <div class="notice-page">
    <div class="toolbar">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索标题或内容"
        clearable
        class="search-input"
        @keyup.enter="loadList"
        @clear="handleClear"
      >
        <template #append>
          <el-button @click="loadList">搜索</el-button>
        </template>
      </el-input>

      <el-select v-model="searchSendType" placeholder="发送方式" clearable style="width: 140px" @change="handleFilter">
        <el-option label="广播" :value="1" />
        <el-option label="单发" :value="2" />
      </el-select>

      <el-button type="primary" @click="openCreate">发布通知</el-button>
    </div>

    <el-table :data="list" stripe style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column label="发送方式" min-width="200">
        <template #default="{ row }">
          <el-tag :type="row.sendType === 1 ? 'success' : 'info'">
            {{ row.sendType === 1 ? '广播（除超级管理员）' : '单发' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="目标用户" min-width="200">
        <template #default="{ row }">
          <span v-if="row.sendType === 1">全部（排除超管）</span>
          <span v-else>{{ row.targetNickname || row.targetUserId }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="content" label="内容" min-width="320" show-overflow-tooltip />
      <el-table-column label="创建时间" min-width="180">
        <template #default="{ row }">
          {{ formatTime(row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="140">
        <template #default="{ row }">
          <el-button size="small" type="primary" text @click="openEdit(row)">编辑</el-button>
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑通知' : '发布通知'" width="560px">
      <el-form label-width="90px">
        <el-form-item label="标题">
          <el-input v-model="form.title" placeholder="请输入标题" maxlength="80" show-word-limit />
        </el-form-item>
        <el-form-item label="内容">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="6"
            placeholder="请输入内容"
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="发送方式">
          <el-radio-group v-model="form.sendType">
            <el-radio :label="1">广播（除超级管理员）</el-radio>
            <el-radio :label="2">单发</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="form.sendType === 2" label="目标用户">
          <el-select
            v-model="form.targetUserId"
            filterable
            remote
            clearable
            reserve-keyword
            placeholder="搜索用户昵称/用户名"
            :remote-method="searchUser"
            :loading="userLoading"
            style="width: 100%"
            @visible-change="handleUserVisible"
          >
            <el-option
              v-for="u in userOptions"
              :key="u.id"
              :label="`${u.nickname || u.username || '用户'}（ID:${u.id}）`"
              :value="u.id"
            >
              <div class="user-option">
                <span class="name">{{ u.nickname || u.username || '用户' }}</span>
                <span class="role" v-if="u.roles?.includes('ROLE_SUPER_ADMIN')">超管</span>
              </div>
            </el-option>
          </el-select>
          <div class="tip">说明：单发仅通知选定用户；超管默认不接收广播。</div>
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
import { ref, reactive, onMounted } from 'vue'
import dayjs from 'dayjs'
import { ElMessage } from 'element-plus'
import { listNotifications, createNotification, updateNotification } from '../../api/notification'
import { getUserList } from '../../api/user'

const list = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchKeyword = ref('')
const searchSendType = ref()

const dialogVisible = ref(false)
const submitting = ref(false)
const isEdit = ref(false)
const form = reactive({
  id: null,
  title: '',
  content: '',
  sendType: 1, // 1 广播 2 单发
  targetUserId: null
})

const userOptions = ref([])
const userLoading = ref(false)

const formatTime = (time) => {
  if (!time) return ''
  return dayjs(time).format('YYYY-MM-DD HH:mm:ss')
}

const loadList = async () => {
  try {
    const { data } = await listNotifications({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      keyword: searchKeyword.value.trim() || undefined,
      sendType: searchSendType.value || undefined
    })
    list.value = data.list || []
    total.value = data.total || 0
  } catch (error) {
    ElMessage.error(error.response?.data?.msg || '加载失败')
  }
}

const handlePageChange = (p) => {
  pageNum.value = p
  loadList()
}

const handleClear = () => {
  pageNum.value = 1
  loadList()
}

const handleFilter = () => {
  pageNum.value = 1
  loadList()
}

const openCreate = () => {
  isEdit.value = false
  form.id = null
  form.title = ''
  form.content = ''
  form.sendType = 1
  form.targetUserId = null
  dialogVisible.value = true
}

const openEdit = (row) => {
  isEdit.value = true
  form.id = row.id
  const parsed = parseTitleContent(row.content)
  form.title = parsed.title
  form.content = parsed.body
  form.sendType = row.sendType || 1
  form.targetUserId = row.targetUserId || null
  dialogVisible.value = true
}

const submitForm = async () => {
  if (!form.title.trim()) {
    ElMessage.warning('请输入标题')
    return
  }
  if (!form.content.trim()) {
    ElMessage.warning('请输入内容')
    return
  }
  if (form.sendType === 2 && !form.targetUserId) {
    ElMessage.warning('请选择目标用户')
    return
  }
  submitting.value = true
  try {
    const payload = {
      title: form.title.trim(),
      content: form.content.trim(),
      sendType: form.sendType,
      targetUserId: form.sendType === 2 ? form.targetUserId : null
    }
    if (isEdit.value) {
      await updateNotification(form.id, payload)
      ElMessage.success('更新成功')
    } else {
      await createNotification(payload)
      ElMessage.success('发布成功')
    }
    dialogVisible.value = false
    loadList()
  } catch (error) {
    ElMessage.error(error.response?.data?.msg || '操作失败')
  } finally {
    submitting.value = false
  }
}

const searchUser = async (keyword) => {
  userLoading.value = true
  try {
    const params = { pageNum: 1, pageSize: 10 }
    if (keyword && keyword.trim()) {
      params.keyword = keyword.trim()
    }
    const { data } = await getUserList(params)
    const rows = data.list || []
    // 前端过滤掉超管，避免单发给超管
    userOptions.value = rows.filter(u => !(u.roles || []).includes('ROLE_SUPER_ADMIN'))
  } catch (error) {
    console.error('搜索用户失败', error)
  } finally {
    userLoading.value = false
  }
}

// 下拉框展开时，如果还没有加载过用户，则默认加载一页用户，方便直接选择
const handleUserVisible = (visible) => {
  if (visible && userOptions.value.length === 0) {
    searchUser('')
  }
}

// 将“标题：内容”拆分成标题和正文，避免编辑时丢失字段
const parseTitleContent = (content) => {
  if (!content) {
    return { title: '', body: '' }
  }
  const full = content.trim()
  const idx = full.indexOf('：')
  if (idx > 0) {
    return {
      title: full.slice(0, idx),
      body: full.slice(idx + 1)
    }
  }
  return { title: '', body: full }
}

onMounted(() => {
  loadList()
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

.tip {
  color: #909399;
  font-size: 12px;
  margin-top: 6px;
}

.user-option {
  display: flex;
  justify-content: space-between;
  width: 100%;
}

.user-option .role {
  color: #f56c6c;
  font-size: 12px;
}
</style>

