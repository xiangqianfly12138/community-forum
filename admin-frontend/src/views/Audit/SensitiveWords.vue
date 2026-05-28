<template>
  <div class="sensitive-words">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>敏感词管理</span>
          <el-button v-if="isAdmin" type="primary" @click="handleAdd">添加敏感词</el-button>
        </div>
      </template>
      
      <!-- 筛选栏 -->
      <div class="filter-bar">
        <el-select v-model="filterStatus" placeholder="状态筛选" clearable style="width: 120px;" @change="loadSensitiveWords">
          <el-option label="全部" value="" />
          <el-option label="启用" :value="1" />
          <el-option label="禁用" :value="0" />
        </el-select>
      </div>
      
      <el-table :data="sensitiveWords" v-loading="loading" style="margin-top: 15px;">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="word" label="敏感词" width="200" />
        <el-table-column prop="category" label="分类" width="120">
          <template #default="{ row }">
            <el-tag>{{ getCategoryLabel(row.category) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="等级" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.level === 1">低</el-tag>
            <el-tag v-else-if="row.level === 2" type="warning">中</el-tag>
            <el-tag v-else type="danger">高</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              :disabled="!isAdmin"
              @change="handleStatusChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="150" fixed="right" v-if="isAdmin">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 添加/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑敏感词' : '添加敏感词'" width="500px">
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="80px">
        <el-form-item label="敏感词" prop="word">
          <el-input v-model="formData.word" placeholder="请输入敏感词" />
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="formData.category" placeholder="请选择分类" style="width: 100%;">
            <el-option label="政治敏感" value="politics" />
            <el-option label="色情低俗" value="porn" />
            <el-option label="广告垃圾" value="ad" />
            <el-option label="辨识讽刺" value="abuse" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="等级" prop="level">
          <el-radio-group v-model="formData.level">
            <el-radio :value="1">低</el-radio>
            <el-radio :value="2">中</el-radio>
            <el-radio :value="3">高</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="formData.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../utils/request'
import { useUserStore } from '../../stores/user'

const userStore = useUserStore()
const isAdmin = computed(() => userStore.userInfo?.roles?.includes('ROLE_ADMIN'))

const loading = ref(false)
const submitting = ref(false)
const sensitiveWords = ref([])
const filterStatus = ref('')
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const formData = reactive({
  id: null,
  word: '',
  category: 'other',
  level: 1,
  status: 1
})

const formRules = {
  word: [{ required: true, message: '请输入敏感词', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  level: [{ required: true, message: '请选择等级', trigger: 'change' }]
}

const categoryMap = {
  politics: '政治敏感',
  porn: '色情低俗',
  ad: '广告垃圾',
  abuse: '辨识讽刺',
  other: '其他'
}

const getCategoryLabel = (category) => {
  return categoryMap[category] || '其他'
}

const loadSensitiveWords = async () => {
  loading.value = true
  try {
    const params = filterStatus.value !== '' ? { status: filterStatus.value } : {}
    const { data } = await request.get('/admin/audit/sensitive-words', { params })
    sensitiveWords.value = data || []
  } catch (error) {
    console.error('加载敏感词列表失败')
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  formData.id = null
  formData.word = ''
  formData.category = 'other'
  formData.level = 1
  formData.status = 1
}

const handleAdd = () => {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  formData.id = row.id
  formData.word = row.word
  formData.category = row.category || 'other'
  formData.level = row.level || 1
  formData.status = row.status
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitting.value = true
  try {
    if (isEdit.value) {
      await request.put('/admin/audit/sensitive-word', formData)
      ElMessage.success('更新成功')
    } else {
      await request.post('/admin/audit/sensitive-word', formData)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadSensitiveWords()
  } catch (error) {
    ElMessage.error('操作失败')
  } finally {
    submitting.value = false
  }
}

const handleStatusChange = async (row) => {
  try {
    await request.put('/admin/audit/sensitive-word', {
      id: row.id,
      word: row.word,
      // 后端更新接口使用 SensitiveWordDTO，level 为必填字段，这里一并传递
      level: row.level,
      category: row.category,
      status: row.status
    })
    ElMessage.success('状态更新成功')
  } catch (error) {
    row.status = row.status === 1 ? 0 : 1 // 回滚状态
    ElMessage.error('操作失败')
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定删除此敏感词吗？', '删除确认', { type: 'warning' })
    await request.delete(`/admin/audit/sensitive-word/${row.id}`)
    ElMessage.success('删除成功')
    loadSensitiveWords()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  loadSensitiveWords()
})
</script>

<style scoped>
.sensitive-words {
  height: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.filter-bar {
  display: flex;
  gap: 10px;
}
</style>
