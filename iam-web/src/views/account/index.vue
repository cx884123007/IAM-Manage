<template>
  <div class="split-page">
    <!-- ===== 左侧组织树 ===== -->
    <div class="left-panel">
      <div class="tree-header">
        <span class="tree-title">组织筛选</span>
        <el-tooltip content="刷新"><el-button link :icon="Refresh" @click="fetchTree" /></el-tooltip>
      </div>
      <div class="tree-toolbar">
        <el-input v-model="treeFilter" placeholder="搜索组织" clearable size="small" :prefix-icon="Search" />
      </div>
      <div class="tree-switch">
        <el-radio-group v-model="treeView" size="small" @change="handleViewSwitch">
          <el-radio-button value="admin">行政视图</el-radio-button>
          <el-radio-button value="group">分组视图</el-radio-button>
        </el-radio-group>
      </div>
      <el-scrollbar class="tree-body">
        <div class="tree-all-node" :class="{ active: selectedDeptId === null }" @click="selectAll">
          <el-icon :size="14" color="#165DFF"><List /></el-icon>
          <span>全部账号</span>
          <el-tag size="small" effect="plain" round>{{ totalAll }}</el-tag>
        </div>
        <el-tree
          ref="treeRef"
          :data="treeData"
          :props="{ label: 'name', children: 'children' }"
          node-key="id"
          :filter-node-method="filterNode"
          :default-expand-all="false"
          highlight-current
          @node-click="handleNodeClick"
        >
          <template #default="{ data }">
            <span class="tree-node">
              <el-icon :size="14"><OfficeBuilding /></el-icon>
              <span class="tree-label">{{ data.name }}</span>
              <el-tag v-if="data.accountCount > 0" size="small" effect="plain" round>{{ data.accountCount }}</el-tag>
            </span>
          </template>
        </el-tree>
      </el-scrollbar>
    </div>

    <!-- ===== 右侧表格 ===== -->
    <div class="right-panel">
      <!-- 搜索 -->
      <div class="search-area">
        <el-form :model="queryForm" inline class="search-form">
          <el-form-item label="姓名"><el-input v-model="queryForm.name" placeholder="姓名" clearable style="width:130px" @clear="handleSearch" /></el-form-item>
          <el-form-item label="编号"><el-input v-model="queryForm.accountNo" placeholder="编号" clearable style="width:130px" @clear="handleSearch" /></el-form-item>
          <el-form-item label="状态">
            <el-select v-model="queryForm.status" placeholder="选择" clearable style="width:100px">
              <el-option label="启用" :value="1" /><el-option label="禁用" :value="0" />
            </el-select>
          </el-form-item>
          <el-form-item class="search-actions">
            <el-button type="primary" @click="handleSearch"><el-icon><Search /></el-icon>搜索</el-button>
            <el-button @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 表格 -->
      <div class="table-area">
        <div class="table-toolbar">
          <span class="toolbar-title">
            {{ selectedDeptId ? (selectedDeptName + ' - ') : '' }}账号列表
          </span>
          <div class="toolbar-actions">
            <el-tooltip content="刷新"><el-button link :icon="Refresh" @click="fetchData" /></el-tooltip>
            <el-button type="primary" size="small" @click="openCreate"><el-icon><Plus /></el-icon>新增账号</el-button>
          </div>
        </div>
        <el-table :data="tableData" stripe v-loading="loading" row-key="id" class="data-table">
          <el-table-column prop="id" label="ID" width="60" />
          <el-table-column prop="name" label="姓名" width="100" />
          <el-table-column prop="accountNo" label="账号编号" width="130" />
          <el-table-column label="后台权限" width="80" align="center">
            <template #default="{ row }">
              <el-tag :type="row.backendLogin ? 'success' : 'info'" size="small" effect="plain">{{ row.backendLogin ? '已授权' : '未授权' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="phone" label="手机号" width="120" />
          <el-table-column prop="email" label="邮箱" min-width="170" show-overflow-tooltip />
          <el-table-column prop="deptName" label="所属组织" width="120" show-overflow-tooltip />
          <el-table-column prop="status" label="状态" width="70" align="center">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small" effect="plain">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="description" label="备注" min-width="120" show-overflow-tooltip />
          <el-table-column prop="createTime" label="创建时间" width="160" />
          <el-table-column label="操作" width="140" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link size="small" @click="openEdit(row)">编辑</el-button>
              <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div class="table-pagination">
          <el-pagination v-model:current-page="queryForm.page" v-model:page-size="queryForm.pageSize" :page-sizes="[10,20,50]" :total="total" layout="total, sizes, prev, pager, next, jumper" @size-change="fetchData" @current-change="fetchData" />
        </div>
      </div>
    </div>

    <!-- 编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑账号' : '新增账号'" width="520px" @close="resetForm">
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="80px">
        <el-form-item label="姓名" prop="name"><el-input v-model="form.name" placeholder="请输入姓名" /></el-form-item>
        <el-form-item label="编号" prop="accountNo"><el-input v-model="form.accountNo" placeholder="请输入账号编号" /></el-form-item>
        <el-form-item :label="isEdit ? '密码(留空不变)' : '密码'">
          <el-input v-model="form.password" type="password" show-password :placeholder="isEdit ? '留空则不修改密码' : '请输入密码'" />
        </el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.phone" placeholder="请输入手机号" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" placeholder="请输入邮箱" /></el-form-item>
        <el-form-item label="组织">
          <el-tree-select v-model="form.deptId" :data="treeData" :props="{ label: 'name', value: 'id', children: 'children' }" placeholder="选择组织" clearable check-strictly style="width:100%" />
        </el-form-item>
        <el-form-item label="备注"><el-input v-model="form.description" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="后台登录" v-if="isEdit">
          <el-switch v-model="form.backendLogin" :active-value="1" :inactive-value="0" />
          <span style="margin-left:10px;font-size:12px;color:#909399">关闭将同时删除关联的后台用户</span>
        </el-form-item>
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
import { ref, reactive, watch, onMounted } from 'vue'
import { getAccountList, createAccount, updateAccount, deleteAccount } from '@/api/account'
import { getDeptTree } from '@/api/dept'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, List } from '@element-plus/icons-vue'

const queryForm = reactive({ name: '', accountNo: '', status: null, deptId: null, page: 1, pageSize: 10 })
const tableData = ref([]), total = ref(0), totalAll = ref(0), loading = ref(false)

// 树
const treeRef = ref(null), treeData = ref([]), treeFilter = ref(''), treeView = ref('admin')
const selectedDeptId = ref(null), selectedDeptName = ref('')

function fetchTree() {
  getDeptTree({ view: treeView.value }).then(res => { treeData.value = res.data; totalAll.value = treeData.value[0]?.accountCount || 0 })
}
function handleViewSwitch() { fetchTree(); selectedDeptId.value = null; selectedDeptName.value = ''; queryForm.deptId = null; fetchData() }
function filterNode(value, data) { return data.name.includes(value) }
watch(treeFilter, v => treeRef.value?.filter(v))

function handleNodeClick(node) {
  selectedDeptId.value = node.id; selectedDeptName.value = node.name
  queryForm.deptId = node.id; queryForm.page = 1
  fetchData()
}
function selectAll() {
  selectedDeptId.value = null; selectedDeptName.value = ''
  queryForm.deptId = null; queryForm.page = 1
  fetchData()
}

function fetchData() {
  loading.value = true
  getAccountList(queryForm).then(res => {
    tableData.value = res.data.records; total.value = res.data.total
  }).finally(() => loading.value = false)
}
function handleSearch() { queryForm.page = 1; fetchData() }
function resetSearch() {
  queryForm.name = ''; queryForm.accountNo = ''; queryForm.status = null; queryForm.page = 1; queryForm.deptId = selectedDeptId.value
  fetchData()
}

// 对话框
const dialogVisible = ref(false), isEdit = ref(false), editId = ref(null), submitting = ref(false)
const formRef = ref(null)
const form = reactive({ name: '', accountNo: '', password: '', phone: '', email: '', deptId: null, description: '', backendLogin: 0, status: 1 })
const formRules = { name: [{ required: true, message: '请输入姓名', trigger: 'blur' }], accountNo: [{ required: true, message: '请输入编号', trigger: 'blur' }] }

function resetForm() {
  Object.assign(form, { name: '', accountNo: '', password: '', phone: '', email: '', deptId: selectedDeptId.value, description: '', backendLogin: 0, status: 1 })
  isEdit.value = false; editId.value = null
}
function openCreate() { resetForm(); dialogVisible.value = true }
function openEdit(row) {
  resetForm(); isEdit.value = true; editId.value = row.id
  form.name = row.name; form.accountNo = row.accountNo; form.password = ''; form.phone = row.phone || ''; form.email = row.email || ''
  form.deptId = row.deptId; form.description = row.description || ''; form.backendLogin = row.backendLogin || 0; form.status = row.status
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return; submitting.value = true
  try {
    const data = { name: form.name, accountNo: form.accountNo, phone: form.phone, email: form.email, deptId: form.deptId, description: form.description, status: form.status }
    if (form.password) data.password = form.password
    if (isEdit.value) data.backendLogin = form.backendLogin
    if (isEdit.value) { await updateAccount(editId.value, data); ElMessage.success('更新成功') }
    else { await createAccount(data); ElMessage.success('创建成功') }
    dialogVisible.value = false; fetchData(); fetchTree()
  } catch (e) { /* handled */ } finally { submitting.value = false }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除"${row.name}"？`, '确认', { type: 'warning' })
  try { await deleteAccount(row.id); ElMessage.success('删除成功'); fetchData(); fetchTree() } catch (e) { /* handled */ }
}

onMounted(() => { fetchTree(); fetchData() })
</script>

<style scoped>
.split-page { display: flex; gap: 16px; height: calc(100vh - 56px - 40px - 32px - 36px); min-height: 500px; }
.left-panel {
  width: 280px; flex-shrink: 0; background: var(--color-bg-white);
  border-radius: var(--radius-md); box-shadow: var(--shadow-sm);
  display: flex; flex-direction: column; overflow: hidden;
}
.tree-header { display: flex; justify-content: space-between; align-items: center; padding: 12px 16px; border-bottom: 1px solid var(--color-border-light); }
.tree-title { font-size: 15px; font-weight: 600; color: var(--color-text-primary); }
.tree-toolbar { padding: 8px 12px; }
.tree-switch { padding: 0 12px 8px; }
.tree-body { flex: 1; padding: 0 8px; }
.tree-all-node {
  display: flex; align-items: center; gap: 8px; padding: 6px 10px; margin: 4px 0; border-radius: var(--radius-sm);
  cursor: pointer; font-size: 13px; color: var(--color-text-regular);
}
.tree-all-node:hover { background: var(--color-bg-hover); }
.tree-all-node.active { background: var(--color-primary-bg); color: var(--color-primary); font-weight: 600; }
.tree-node { display: flex; align-items: center; gap: 6px; font-size: 13px; width: 100%; overflow: hidden; }
.tree-label { flex: 1; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.tree-body :deep(.el-tree-node__content) { height: 30px; }

.right-panel { flex: 1; overflow-y: auto; min-width: 0; display: flex; flex-direction: column; gap: 12px; }
.search-area { background: var(--color-bg-white); border-radius: var(--radius-md); padding: 12px 16px 0; box-shadow: var(--shadow-sm); }
.search-form { display: flex; flex-wrap: wrap; }
.search-form :deep(.el-form-item) { margin-bottom: 12px; }
.search-actions { margin-left: auto; }
.table-area { background: var(--color-bg-white); border-radius: var(--radius-md); padding: 16px; box-shadow: var(--shadow-sm); }
.table-toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.toolbar-title { font-size: 15px; font-weight: 600; color: var(--color-text-primary); }
.toolbar-actions { display: flex; align-items: center; gap: 8px; }
.data-table { font-size: 13px; }
.data-table :deep(.el-table__cell) { padding: 9px 0; }
.table-pagination { display: flex; justify-content: flex-end; margin-top: 12px; }

@media (max-width: 767px) {
  .split-page { flex-direction: column; height: auto; }
  .left-panel { width: 100%; max-height: 300px; }
}
</style>
