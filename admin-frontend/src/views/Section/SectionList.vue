<template>
  <div class="section-list">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>板块管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon> 新增板块
          </el-button>
        </div>
      </template>
      
      <el-table :data="sectionList" v-loading="loading" row-key="id">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="sectionName" label="板块名称" min-width="150">
          <template #default="{ row }">
            <span v-if="row.icon" style="margin-right: 8px;">{{ row.icon }}</span>
            {{ row.sectionName }}
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="postCount" label="帖子数" width="100" align="center" />
        <el-table-column prop="sort" label="排序" width="80" align="center" />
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
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑板块' : '新增板块'"
      width="500px"
      @closed="resetForm"
    >
      <el-form ref="formRef" :model="formData" :rules="rules" label-width="80px">
        <el-form-item label="板块名称" prop="sectionName">
          <el-input v-model="formData.sectionName" placeholder="请输入板块名称" />
        </el-form-item>
        <el-form-item label="板块描述" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="3"
            placeholder="请输入板块描述"
          />
        </el-form-item>
        <el-form-item label="板块图标" prop="icon">
          <el-input v-model="formData.icon" placeholder="请输入图标（如 emoji 或图标名）" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="formData.sort" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getSectionList, createSection, updateSection, deleteSection } from '../../api/section'

const loading = ref(false)
const sectionList = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)
const formRef = ref(null)

const formData = reactive({
  id: null,
  sectionName: '',
  description: '',
  icon: '',
  sort: 0,
  status: 1
})

const rules = {
  sectionName: [{ required: true, message: '请输入板块名称', trigger: 'blur' }]
}

// 加载板块列表
const loadSections = async () => {
  loading.value = true
  try {
    const { data } = await getSectionList()
    sectionList.value = data || []
  } catch (error) {
    console.error('加载板块列表失败', error)
  } finally {
    loading.value = false
  }
}

// 新增板块
const handleAdd = () => {
  isEdit.value = false
  dialogVisible.value = true
}

// 编辑板块
const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(formData, {
    id: row.id,
    sectionName: row.sectionName,
    description: row.description,
    icon: row.icon,
    sort: row.sort,
    status: row.status
  })
  dialogVisible.value = true
}

// 提交表单
const handleSubmit = async () => {
  await formRef.value.validate()
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateSection(formData)
      ElMessage.success('更新成功')
    } else {
      await createSection(formData)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadSections()
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
  } finally {
    submitLoading.value = false
  }
}

// 删除板块
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除板块「${row.sectionName}」吗？`,
      '删除确认',
      { type: 'warning' }
    )
    await deleteSection(row.id)
    ElMessage.success('删除成功')
    loadSections()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除失败')
    }
  }
}

// 状态切换
const handleStatusChange = async (row) => {
  try {
    await updateSection({
      id: row.id,
      sectionName: row.sectionName,
      status: row.status
    })
    ElMessage.success('状态更新成功')
  } catch (error) {
    row.status = row.status === 1 ? 0 : 1 // 回滚状态
    ElMessage.error('状态更新失败')
  }
}

// 重置表单
const resetForm = () => {
  Object.assign(formData, {
    id: null,
    sectionName: '',
    description: '',
    icon: '',
    sort: 0,
    status: 1
  })
  formRef.value?.resetFields()
}

onMounted(() => {
  loadSections()
})
</script>

<style scoped>
.section-list {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
