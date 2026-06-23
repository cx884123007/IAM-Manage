<template>
  <div class="list-page">
    <div class="table-area">
      <div class="table-toolbar">
        <span class="toolbar-title">角色列表</span>
        <div class="toolbar-actions">
          <el-tooltip content="刷新"><el-button link :icon="Refresh" @click="fetchData" /></el-tooltip>
          <el-button type="primary" @click="openCreate"><el-icon><Plus /></el-icon>新增角色</el-button>
        </div>
      </div>
      <el-table :data="tableData" stripe v-loading="loading" row-key="id" class="data-table">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="name" label="角色名称" width="140" />
        <el-table-column prop="code" label="角色编码" width="140" />
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="sort" label="排序" width="80" align="center" />
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small" effect="plain">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openEdit(row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="table-pagination">
        <el-pagination v-model:current-page="page" v-model:page-size="pageSize" :page-sizes="[10,20,50]" :total="total" layout="total, sizes, prev, pager, next, jumper" @size-change="fetchData" @current-change="fetchData" />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑角色' : '新增角色'" width="560px" @close="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="角色名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色编码" prop="code">
          <el-input v-model="form.code" placeholder="请输入角色编码" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="2" placeholder="请输入角色描述" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="权限分配">
          <div class="perm-tree-box">
            <el-tree ref="permTreeRef" :data="permTree" :props="{ label: 'name', children: 'children' }" node-key="id" show-checkbox default-expand-all />
          </div>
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
import { ref, reactive, onMounted } from 'vue'
import { getRoleList, createRole, updateRole, deleteRole, getRoleById } from '@/api/role'
import { getPermissionTree } from '@/api/permission'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Plus } from '@element-plus/icons-vue'

const loading = ref(false), tableData = ref([]), total = ref(0), page = ref(1), pageSize = ref(10)
const dialogVisible = ref(false), isEdit = ref(false), editId = ref(null), submitting = ref(false)
const formRef = ref(null), permTreeRef = ref(null), permTree = ref([])
const form = reactive({ name: '', code: '', description: '', sort: 0, status: 1 })
const rules = { name: [{ required: true, message: '请输入角色名称', trigger: 'blur' }], code: [{ required: true, message: '请输入角色编码', trigger: 'blur' }] }

async function fetchData() {
  loading.value = true
  try { const res = await getRoleList({ page: page.value, pageSize: pageSize.value }); tableData.value = res.data.records; total.value = res.data.total } finally { loading.value = false }
}
async function fetchPerms() { const res = await getPermissionTree(); permTree.value = res.data }

function resetForm() { form.name = ''; form.code = ''; form.description = ''; form.sort = 0; form.status = 1; isEdit.value = false; editId.value = null; permTreeRef.value?.setCheckedKeys([]) }
function openCreate() { resetForm(); dialogVisible.value = true }
async function openEdit(row) {
  resetForm(); isEdit.value = true; editId.value = row.id
  const res = await getRoleById(row.id); const data = res.data
  form.name = data.name; form.code = data.code; form.description = data.description || ''; form.sort = data.sort || 0; form.status = data.status
  await fetchPerms(); permTreeRef.value?.setCheckedKeys(data.permissionIds || [])
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  const checkedKeys = permTreeRef.value?.getCheckedKeys() || []
  const halfKeys = permTreeRef.value?.getHalfCheckedKeys() || []
  const permissionIds = [...checkedKeys, ...halfKeys]
  try {
    if (isEdit.value) { await updateRole(editId.value, { name: form.name, code: form.code, description: form.description, sort: form.sort, status: form.status, permissionIds }); ElMessage.success('更新成功') }
    else { await createRole({ name: form.name, code: form.code, description: form.description, sort: form.sort, status: form.status, permissionIds }); ElMessage.success('创建成功') }
    dialogVisible.value = false; fetchData()
  } catch (e) { /* handled */ } finally { submitting.value = false }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确定要删除角色 "${row.name}" 吗？`, '确认删除', { type: 'warning' })
  try { await deleteRole(row.id); ElMessage.success('删除成功'); fetchData() } catch (e) { /* handled */ }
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
.table-pagination { display: flex; justify-content: flex-end; margin-top: 16px; }
.perm-tree-box { max-height: 260px; overflow-y: auto; border: 1px solid var(--color-border); border-radius: var(--radius-sm); padding: 8px; width: 100%; }
</style>
