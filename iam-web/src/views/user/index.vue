<template>
  <div class="list-page">
    <!-- ===== 搜索区域 ===== -->
    <div class="search-area">
      <el-form :model="queryForm" inline class="search-form">
        <el-form-item label="账号编号">
          <el-input v-model="queryForm.accountNo" placeholder="请输入账号编号" clearable style="width:160px" @clear="handleSearch" />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="queryForm.nickname" placeholder="请输入昵称" clearable style="width:160px" @clear="handleSearch" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryForm.status" placeholder="请选择" clearable style="width:110px">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="部门">
          <el-tree-select
            v-model="queryForm.deptId"
            :data="deptTree"
            :props="{ label: 'name', value: 'id', children: 'children' }"
            placeholder="选择部门" clearable check-strictly style="width:160px"
          />
        </el-form-item>
        <el-form-item class="search-actions">
          <el-button type="primary" @click="handleSearch"><el-icon><Search /></el-icon>搜索</el-button>
          <el-button @click="resetSearch"><el-icon><Refresh /></el-icon>重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- ===== 表格卡片 ===== -->
    <div class="table-area">
      <div class="table-toolbar">
        <span class="toolbar-title">用户列表</span>
        <div class="toolbar-actions">
          <el-tooltip content="刷新"><el-button link :icon="Refresh" @click="fetchData" /></el-tooltip>
          <el-button type="primary" @click="openGrant"><el-icon><Plus /></el-icon>授权后台登录</el-button>
        </div>
      </div>
      <el-table :data="tableData" stripe v-loading="loading" row-key="id" class="data-table">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="accountNo" label="账号编号" width="120" />
        <el-table-column prop="nickname" label="昵称" width="110" />
        <el-table-column label="后台权限" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.backendLogin ? 'success' : 'info'" size="small" effect="plain">
              {{ row.backendLogin ? '已授权' : '未授权' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="deptName" label="部门" width="110" />
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small" effect="plain">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openEdit(row)">编辑</el-button>
            <el-button type="warning" link size="small" @click="openResetPwd(row)">重置密码</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">撤销授权</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="table-pagination">
        <el-pagination
          v-model:current-page="queryForm.page"
          v-model:page-size="queryForm.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchData"
          @current-change="fetchData"
        />
      </div>
    </div>

    <!-- ===== 授权后台登录对话框 ===== -->
    <el-dialog v-model="grantDialogVisible" title="授权后台登录" width="480px" @close="resetGrantForm">
      <el-form ref="grantFormRef" :model="grantForm" :rules="grantRules" label-width="80px">
        <el-form-item label="业务账号" prop="bizAccountId">
          <el-select v-model="grantForm.bizAccountId" placeholder="选择要授权的业务账号" filterable style="width:100%">
            <el-option v-for="a in availableAccounts" :key="a.id" :label="`${a.accountNo} - ${a.name}`" :value="a.id">
              <span style="float:left">{{ a.accountNo }}</span>
              <span style="float:right;color:#909399;font-size:12px">{{ a.name }}</span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="grantForm.roleIds" multiple placeholder="请选择角色" style="width:100%">
            <el-option v-for="r in roleList" :key="r.id" :label="r.name" :value="r.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="grantDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleGrant" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>

    <!-- ===== 编辑对话框 ===== -->
    <el-dialog v-model="dialogVisible" :title="'编辑用户'" width="500px" @close="resetForm">
      <el-form ref="formRef" :model="form" label-width="80px">
        <el-form-item label="账号编号">
          <el-input v-model="form.accountNo" disabled />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender">
            <el-radio :value="0">未知</el-radio>
            <el-radio :value="1">男</el-radio>
            <el-radio :value="2">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="部门">
          <el-tree-select
            v-model="form.deptId"
            :data="deptTree"
            :props="{ label: 'name', value: 'id', children: 'children' }"
            placeholder="请选择部门" clearable check-strictly style="width:100%"
          />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.roleIds" multiple placeholder="请选择角色" style="width:100%">
            <el-option v-for="r in roleList" :key="r.id" :label="r.name" :value="r.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>

    <!-- ===== 重置密码对话框 ===== -->
    <el-dialog v-model="pwdDialogVisible" title="重置密码" width="420px">
      <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="80px">
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="请输入新密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pwdDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleResetPwd">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getUserList, createUser, updateUser, deleteUser, resetPassword, getAvailableAccounts } from '@/api/user'
import { getAllRoles } from '@/api/role'
import { getDeptTree } from '@/api/dept'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'

const queryForm = reactive({ accountNo: '', nickname: '', status: null, deptId: null, page: 1, pageSize: 10 })
const tableData = ref([])
const total = ref(0)
const loading = ref(false)
const deptTree = ref([])
const roleList = ref([])
const availableAccounts = ref([])

// 授权对话框
const grantDialogVisible = ref(false)
const grantFormRef = ref(null)
const grantForm = reactive({ bizAccountId: null, roleIds: [] })
const grantRules = { bizAccountId: [{ required: true, message: '请选择业务账号', trigger: 'change' }] }

// 编辑对话框
const dialogVisible = ref(false)
const editId = ref(null)
const submitting = ref(false)
const formRef = ref(null)
const form = reactive({ accountNo: '', nickname: '', email: '', phone: '', gender: 0, deptId: null, roleIds: [], status: 1 })

// 重置密码
const pwdDialogVisible = ref(false)
const pwdFormRef = ref(null)
const pwdForm = reactive({ userId: null, newPassword: '' })
const pwdRules = {
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 32, message: '密码长度为6-32个字符', trigger: 'blur' }
  ]
}

async function fetchData() {
  loading.value = true
  try {
    const res = await getUserList(queryForm)
    tableData.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}
function handleSearch() { queryForm.page = 1; fetchData() }
function resetSearch() {
  queryForm.accountNo = ''; queryForm.nickname = ''; queryForm.status = null; queryForm.deptId = null; queryForm.page = 1
  fetchData()
}

async function fetchOptions() {
  const [roles, depts] = await Promise.all([getAllRoles(), getDeptTree()])
  roleList.value = roles.data; deptTree.value = depts.data
}

// --- 授权后台登录 ---
function resetGrantForm() { grantForm.bizAccountId = null; grantForm.roleIds = [] }
async function openGrant() {
  resetGrantForm()
  const res = await getAvailableAccounts()
  availableAccounts.value = res.data || []
  if (availableAccounts.value.length === 0) {
    ElMessage.warning('没有可授权的业务账号，请先在账号管理中创建')
    return
  }
  grantDialogVisible.value = true
}
async function handleGrant() {
  const v = await grantFormRef.value.validate().catch(() => false)
  if (!v) return
  submitting.value = true
  try {
    await createUser({ bizAccountId: grantForm.bizAccountId, roleIds: grantForm.roleIds })
    ElMessage.success('授权成功')
    grantDialogVisible.value = false; fetchData()
  } catch (e) { /* handled */ } finally { submitting.value = false }
}

// --- 编辑 ---
function resetForm() {
  Object.assign(form, { accountNo: '', nickname: '', email: '', phone: '', gender: 0, deptId: null, roleIds: [], status: 1 })
  editId.value = null
}
function openEdit(row) {
  resetForm(); editId.value = row.id
  Object.assign(form, {
    accountNo: row.accountNo || row.username, nickname: row.nickname || '', email: row.email || '',
    phone: row.phone || '', gender: row.gender || 0, deptId: row.deptId,
    roleIds: row.roleIds || [], status: row.status
  })
  dialogVisible.value = true
}
async function handleSubmit() {
  submitting.value = true
  try {
    await updateUser(editId.value, { nickname: form.nickname, email: form.email, phone: form.phone, gender: form.gender, deptId: form.deptId, roleIds: form.roleIds, status: form.status })
    ElMessage.success('更新成功')
    dialogVisible.value = false; fetchData()
  } catch (e) { /* handled */ } finally { submitting.value = false }
}

// --- 撤销授权 ---
async function handleDelete(row) {
  await ElMessageBox.confirm(`确定撤销"${row.accountNo || row.username}"的后台登录权限吗？业务账号本身不会被删除。`, '撤销授权', { type: 'warning' })
  try { await deleteUser(row.id); ElMessage.success('已撤销后台权限'); fetchData() } catch (e) { /* handled */ }
}

// --- 重置密码 ---
function openResetPwd(row) { pwdForm.userId = row.id; pwdForm.newPassword = ''; pwdDialogVisible.value = true }
async function handleResetPwd() {
  const valid = await pwdFormRef.value.validate().catch(() => false)
  if (!valid) return
  try { await resetPassword(pwdForm.userId, { newPassword: pwdForm.newPassword }); ElMessage.success('密码重置成功'); pwdDialogVisible.value = false } catch (e) { /* handled */ }
}

onMounted(() => { fetchData(); fetchOptions() })
</script>

<style scoped>
.list-page { display: flex; flex-direction: column; gap: 16px; }
.search-area { background: var(--color-bg-white); border-radius: var(--radius-md); padding: var(--spacing-md) var(--spacing-md) 0; box-shadow: var(--shadow-sm); }
.search-form { display: flex; flex-wrap: wrap; }
.search-form :deep(.el-form-item) { margin-bottom: var(--spacing-md); }
.search-actions { margin-left: auto; }
.table-area { background: var(--color-bg-white); border-radius: var(--radius-md); padding: var(--spacing-md); box-shadow: var(--shadow-sm); }
.table-toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.toolbar-title { font-size: 16px; font-weight: 600; color: var(--color-text-primary); }
.toolbar-actions { display: flex; align-items: center; gap: 8px; }
.data-table { font-size: 13px; }
.data-table :deep(.el-table__cell) { padding: 10px 0; }
.table-pagination { display: flex; justify-content: flex-end; margin-top: 16px; }

@media (max-width: 767px) {
  .search-form :deep(.el-form-item) { width: 100%; }
  .search-form :deep(.el-input), .search-form :deep(.el-select), .search-form :deep(.el-tree-select) { width: 100% !important; }
}
</style>
