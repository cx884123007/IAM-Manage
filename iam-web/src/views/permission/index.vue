<template>
  <div class="list-page">
    <div class="table-area">
      <div class="table-toolbar">
        <span class="toolbar-title">菜单权限管理</span>
        <div class="toolbar-actions">
          <el-tooltip content="刷新"><el-button link :icon="Refresh" @click="fetchData" /></el-tooltip>
          <el-button type="primary" @click="openCreate(0)"><el-icon><Plus /></el-icon>新增顶级菜单</el-button>
        </div>
      </div>
      <el-table :data="treeData" stripe v-loading="loading" row-key="id" default-expand-all class="data-table">
        <el-table-column prop="name" label="名称" min-width="200" />
        <el-table-column prop="type" label="类型" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.type === 'menu' ? 'primary' : 'info'" size="small" effect="plain">{{ row.type === 'menu' ? '菜单' : '按钮' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="path" label="路由路径" width="150" show-overflow-tooltip />
        <el-table-column prop="component" label="组件路径" width="150" show-overflow-tooltip />
        <el-table-column prop="icon" label="图标" width="90" />
        <el-table-column prop="permissionCode" label="权限编码" width="170" show-overflow-tooltip />
        <el-table-column prop="sort" label="排序" width="70" align="center" />
        <el-table-column prop="visible" label="可见" width="70" align="center">
          <template #default="{ row }">
            <el-tag :type="row.visible === 1 ? 'success' : 'info'" size="small" effect="plain">{{ row.visible === 1 ? '显示' : '隐藏' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="70" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small" effect="plain">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.type === 'menu'" type="primary" link size="small" @click="openCreate(row.id)">添加子菜单</el-button>
            <el-button type="primary" link size="small" @click="openEdit(row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="560px" @close="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="上级菜单">
          <el-tree-select v-model="form.parentId" :data="[{ id: 0, name: '顶级菜单', children: treeData }]" :props="{ label: 'name', value: 'id', children: 'children' }" placeholder="选择上级（留空为顶级）" clearable check-strictly style="width:100%" />
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio value="menu">菜单</el-radio>
            <el-radio value="button">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入名称" />
        </el-form-item>
        <template v-if="form.type === 'menu'">
          <el-form-item label="路由路径"><el-input v-model="form.path" placeholder="如 /users" /></el-form-item>
          <el-form-item label="组件路径"><el-input v-model="form.component" placeholder="如 user/index" /></el-form-item>
          <el-form-item label="图标"><el-input v-model="form.icon" placeholder="Element Plus 图标名称" /></el-form-item>
        </template>
        <el-form-item label="权限编码">
          <el-input v-model="form.permissionCode" placeholder="如 system:user:list" />
        </el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
        <el-form-item label="可见"><el-switch v-model="form.visible" :active-value="1" :inactive-value="0" /></el-form-item>
        <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { getPermissionTree, createPermission, updatePermission, deletePermission, getPermissionById } from '@/api/permission'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Plus } from '@element-plus/icons-vue'

const loading = ref(false), treeData = ref([])
const dialogVisible = ref(false), isEdit = ref(false), editId = ref(null), submitting = ref(false)
const formRef = ref(null)
const dialogTitle = computed(() => isEdit.value ? '编辑权限' : '新增权限')
const form = reactive({ parentId: null, type: 'menu', name: '', path: '', component: '', icon: '', permissionCode: '', sort: 0, visible: 1, status: 1 })
const rules = { type: [{ required: true, message: '请选择类型', trigger: 'change' }], name: [{ required: true, message: '请输入名称', trigger: 'blur' }] }

async function fetchData() {
  loading.value = true
  try { const res = await getPermissionTree(); treeData.value = res.data } finally { loading.value = false }
}

function resetForm() { Object.assign(form, { parentId: null, type: 'menu', name: '', path: '', component: '', icon: '', permissionCode: '', sort: 0, visible: 1, status: 1 }); isEdit.value = false; editId.value = null }
function openCreate(parentId) { resetForm(); form.parentId = parentId || null; dialogVisible.value = true }
async function openEdit(row) {
  resetForm(); isEdit.value = true; editId.value = row.id
  const res = await getPermissionById(row.id); const data = res.data
  form.parentId = data.parentId === 0 ? null : data.parentId; form.type = data.type; form.name = data.name
  form.path = data.path || ''; form.component = data.component || ''; form.icon = data.icon || ''
  form.permissionCode = data.permissionCode || ''; form.sort = data.sort; form.visible = data.visible; form.status = data.status
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  const data = { parentId: form.parentId || 0, type: form.type, name: form.name, path: form.path || '', component: form.component || '', icon: form.icon || '', permissionCode: form.permissionCode || '', sort: form.sort, visible: form.visible, status: form.status }
  try {
    if (isEdit.value) { await updatePermission(editId.value, data); ElMessage.success('更新成功') }
    else { await createPermission(data); ElMessage.success('创建成功') }
    dialogVisible.value = false; fetchData()
  } catch (e) { /* handled */ } finally { submitting.value = false }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确定要删除权限 "${row.name}" 吗？子权限也会被一并删除。`, '确认删除', { type: 'warning' })
  try { await deletePermission(row.id); ElMessage.success('删除成功'); fetchData() } catch (e) { /* handled */ }
}

onMounted(() => { fetchData() })
</script>

<style scoped>
.list-page { display: flex; flex-direction: column; gap: 16px; }
.table-area { background: var(--color-bg-white); border-radius: var(--radius-md); padding: var(--spacing-md); box-shadow: var(--shadow-sm); }
.table-toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.toolbar-title { font-size: 16px; font-weight: 600; color: var(--color-text-primary); }
.toolbar-actions { display: flex; align-items: center; gap: 8px; }
.data-table { font-size: 13px; }
.data-table :deep(.el-table__cell) { padding: 10px 0; }
</style>
