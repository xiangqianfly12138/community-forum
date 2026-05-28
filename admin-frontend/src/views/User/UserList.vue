<template>
  <div class="user-list">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>用户管理</span>
        </div>
      </template>
      
      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-input
          v-model="searchParams.keyword"
          placeholder="搜索用户名/昵称"
          style="width: 200px;"
          clearable
          @keyup.enter="handleSearch"
        />
        <el-select v-model="searchParams.status" placeholder="用户状态" clearable style="width: 120px;">
          <el-option label="正常" :value="1" />
          <el-option label="禁用" :value="0" />
        </el-select>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>
      
      <el-table :data="users" v-loading="loading" style="margin-top: 15px;">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="用户" min-width="180">
          <template #default="{ row }">
            <div class="user-info">
              <el-avatar :size="40" :src="resolveAvatar(row.avatar)">
                {{ row.nickname?.charAt(0) || row.username?.charAt(0) }}
              </el-avatar>
              <div class="user-detail">
                <div class="nickname">{{ row.nickname }}</div>
                <div class="username">@{{ row.username }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="email" label="邮箱" width="180" show-overflow-tooltip />
        <el-table-column prop="phone" label="手机号" width="120" />
        <el-table-column label="角色" width="120">
          <template #default="{ row }">
            <el-tag v-for="role in row.roles" :key="role" :type="getRoleType(role)" size="small" style="margin-right: 4px;">
              {{ getRoleLabel(role) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              @change="handleStatusChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" width="160" />
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button 
              link type="primary" size="small" 
              @click="handleEdit(row)"
            >编辑</el-button>
            <el-button 
              link type="warning" size="small" 
              @click="handleResetPassword(row)"
            >重置密码</el-button>
            <el-button 
              link type="danger" size="small" 
              @click="handleDelete(row)"
            >删除</el-button>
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
        @size-change="loadUsers"
        @current-change="loadUsers"
        style="margin-top: 20px; justify-content: flex-end;"
            />
    </el-card>

    <!-- 编辑用户弹窗 -->
    <el-dialog v-model="editDialogVisible" title="编辑用户信息" width="500px">
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="头像">
          <div class="avatar-upload">
            <el-avatar :size="80" :src="editForm.avatar">
              {{ editForm.nickname?.charAt(0) }}
            </el-avatar>
            <el-upload
              class="avatar-uploader"
              :show-file-list="false"
              :before-upload="beforeAvatarUpload"
              :http-request="handleAvatarUpload"
            >
              <el-button type="primary" size="small">更换头像</el-button>
            </el-upload>
          </div>
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="editForm.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="用户名">
          <el-input v-model="editForm.username" disabled />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="editForm.email" disabled />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmitEdit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getUserList, updateUserStatus, deleteUser, resetUserPassword, updateUserProfile, uploadAvatar } from '../../api/user'
const API_BASE = (import.meta.env.VITE_API_BASE || 'http://localhost:8080').replace(/\/+$/, '')
const resolveAvatar = (url) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  if (url.startsWith('/')) return `${API_BASE}${url}`
  return `${API_BASE}/${url}`
}

const loading = ref(false)
const users = ref([])
const total = ref(0)
const editDialogVisible = ref(false)
const submitLoading = ref(false)
const editForm = reactive({
  id: null,
  nickname: '',
  avatar: '',
  username: '',
  email: ''
})

const searchParams = reactive({
  keyword: '',
  status: null,
  pageNum: 1,
  pageSize: 10
})

const roleMap = {
  ROLE_ADMIN: { label: '管理员', type: 'danger' },
  ROLE_MODERATOR: { label: '版主', type: 'warning' },
  ROLE_USER: { label: '普通用户', type: 'info' }
}

const getRoleLabel = (role) => roleMap[role]?.label || role
const getRoleType = (role) => roleMap[role]?.type || 'info'

const loadUsers = async () => {
  loading.value = true
  try {
    const { data } = await getUserList(searchParams)
    users.value = data.list || []
    total.value = data.total || 0
  } catch (error) {
    console.error('加载用户列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  searchParams.pageNum = 1
  loadUsers()
}

const handleReset = () => {
  searchParams.keyword = ''
  searchParams.status = null
  searchParams.pageNum = 1
  loadUsers()
}

const handleStatusChange = async (row) => {
  try {
    await updateUserStatus(row.id, row.status)
    ElMessage.success(row.status === 1 ? '已启用' : '已禁用')
  } catch (error) {
    row.status = row.status === 1 ? 0 : 1 // 回滚状态
    ElMessage.error('操作失败')
  }
}

const handleResetPassword = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定重置用户 "${row.nickname}" 的密码吗？重置后密码为 123456`,
      '重置密码确认',
      { type: 'warning' }
    )
    await resetUserPassword(row.id)
    ElMessage.success('密码已重置为 123456')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定删除用户 "${row.nickname}" 吗？此操作不可恢复！`,
      '删除确认',
      { type: 'warning' }
    )
    await deleteUser(row.id)
    ElMessage.success('删除成功')
    loadUsers()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

// 编辑用户
const handleEdit = (row) => {
  editForm.id = row.id
  editForm.nickname = row.nickname
  editForm.avatar = row.avatar || ''
  editForm.username = row.username
  editForm.email = row.email
  editDialogVisible.value = true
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
    // 本地预览
    editForm.avatar = URL.createObjectURL(file)
    const { data } = await uploadAvatar(file)
    editForm.avatar = data
    // 同步更新当前列表行的头像（若存在）
    const idx = users.value.findIndex(u => u.id === editForm.id)
    if (idx >= 0) {
      users.value[idx].avatar = data
    }
    ElMessage.success('头像上传成功')
  } catch (error) {
    ElMessage.error('头像上传失败')
  }
}

// 提交编辑
const handleSubmitEdit = async () => {
  submitLoading.value = true
  try {
    await updateUserProfile(editForm.id, {
      nickname: editForm.nickname,
      avatar: editForm.avatar
    })
    ElMessage.success('更新成功')
    editDialogVisible.value = false
    loadUsers()
  } catch (error) {
    ElMessage.error('更新失败')
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  loadUsers()
})
</script>

<style scoped>
.user-list {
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

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-detail {
  display: flex;
  flex-direction: column;
}

.user-detail .nickname {
  font-weight: 500;
  color: #303133;
}

.user-detail .username {
  font-size: 12px;
  color: #909399;
}

.avatar-upload {
  display: flex;
  align-items: center;
  gap: 20px;
}

.avatar-uploader {
  display: inline-block;
}
</style>
