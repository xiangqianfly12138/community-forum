<template>
  <div class="page">
    <el-card class="card">
      <template #header>
        <div class="card-header">
          <span>权限管理</span>
          <div class="actions">
            <el-button type="primary" :loading="saving" @click="handleSave" :disabled="!currentRoleId">保存</el-button>
          </div>
        </div>
      </template>

      <el-form label-width="90px" class="form">
        <el-form-item label="角色">
          <el-select v-model="currentRoleId" placeholder="请选择角色" @change="loadRoleMenus" :loading="loadingRoles">
            <el-option v-for="role in roles" :key="role.id" :label="role.roleName" :value="role.id" />
          </el-select>
        </el-form-item>
      </el-form>

      <el-alert type="info" show-icon :closable="false" style="margin-bottom: 12px">
        说明：仅超级管理员可配置。修改后版主/普通用户仅能看到被授权的菜单。
      </el-alert>

      <el-skeleton :loading="loadingMenus" animated>
        <template #template>
          <el-skeleton-item variant="rect" style="height: 280px" />
        </template>
        <template #default>
          <el-tree
            ref="treeRef"
            :data="menuTree"
            node-key="id"
            show-checkbox
            default-expand-all
            :props="treeProps"
            :default-checked-keys="checkedMenuIds"
            style="border: 1px solid #ebeef5; border-radius: 6px; padding: 12px"
          >
            <template #default="{ data }">
              <span>{{ data.menuName }}</span>
              <el-tag v-if="data.menuType === 'B'" size="small" type="info" style="margin-left: 8px">按钮</el-tag>
            </template>
          </el-tree>
        </template>
      </el-skeleton>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getRoles, getMenus, getRoleMenuIds, updateRoleMenus } from '../../api/permission'

const roles = ref([])
const menus = ref([])
const currentRoleId = ref(null)
const checkedMenuIds = ref([])
const loadingRoles = ref(false)
const loadingMenus = ref(false)
const saving = ref(false)
const treeRef = ref(null)

const treeProps = {
  children: 'children',
  label: 'menuName'
}

const buildTree = (list, parentId = 0) => {
  const res = []
  list
    .filter(item => item.parentId === parentId)
    .sort((a, b) => (a.sort || 0) - (b.sort || 0))
    .forEach(item => {
      const node = { ...item }
      const children = buildTree(list, item.id)
      if (children.length) {
        node.children = children
      }
      res.push(node)
    })
  return res
}

const menuTree = computed(() => buildTree(menus.value))

const loadMenus = async () => {
  loadingMenus.value = true
  try {
    const { data } = await getMenus()
    menus.value = data || []
  } finally {
    loadingMenus.value = false
  }
}

const loadRoles = async () => {
  loadingRoles.value = true
  try {
    const { data } = await getRoles()
    roles.value = data || []
    if (roles.value.length && !currentRoleId.value) {
      currentRoleId.value = roles.value[0].id
    }
  } finally {
    loadingRoles.value = false
  }
}

const loadRoleMenus = async () => {
  if (!currentRoleId.value) return
  loadingMenus.value = true
  try {
    const { data } = await getRoleMenuIds(currentRoleId.value)
    checkedMenuIds.value = data || []
    // 同步到树
    if (treeRef.value) {
      treeRef.value.setCheckedKeys(checkedMenuIds.value)
    }
  } finally {
    loadingMenus.value = false
  }
}

const handleSave = async () => {
  if (!currentRoleId.value) {
    ElMessage.warning('请先选择角色')
    return
  }
  const keys = treeRef.value?.getCheckedKeys(false) || []
  saving.value = true
  try {
    await updateRoleMenus(currentRoleId.value, { menuIds: keys })
    checkedMenuIds.value = keys
    ElMessage.success('保存成功')
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  await Promise.all([loadMenus(), loadRoles()])
  await loadRoleMenus()
})
</script>

<style scoped>
.page {
  padding: 12px;
}
.card {
  border-radius: 10px;
}
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.actions {
  display: flex;
  gap: 10px;
}
.form {
  margin-bottom: 8px;
}
</style>

