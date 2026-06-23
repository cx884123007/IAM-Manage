<template>
  <div class="list-page">
    <div class="table-area">
      <div class="table-toolbar">
        <span class="toolbar-title">Scope映射配置</span>
        <div class="toolbar-actions">
          <el-tooltip content="刷新"><el-button link :icon="Refresh" @click="fetchData" /></el-tooltip>
          <el-button type="primary" size="small" @click="openCreate"><el-icon><Plus /></el-icon>新增映射</el-button>
        </div>
      </div>
      <el-table :data="tableData" stripe v-loading="loading" class="data-table">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="scopeCode" label="Scope编码" width="120" />
        <el-table-column prop="displayName" label="显示名称" width="110" />
        <el-table-column label="返回字段" min-width="240">
          <template #default="{ row }">
            <el-tag v-for="f in parseFields(row.fieldMapping)" :key="f" size="small" style="margin:2px">{{ f }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" width="160" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="70" align="center">
          <template #default="{ row }"><el-tag :type="row.status===1?'success':'danger'" size="small" effect="plain">{{ row.status===1?'启用':'禁用' }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openEdit(row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit?'编辑Scope映射':'新增Scope映射'" width="560px" @close="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="Scope编码" prop="scopeCode">
          <el-input v-model="form.scopeCode" placeholder="如 openid, profile" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="显示名称" prop="displayName">
          <el-input v-model="form.displayName" placeholder="如 OpenID, 个人资料" />
        </el-form-item>
        <el-form-item label="返回字段" prop="fieldList">
          <el-checkbox-group v-model="form.fieldList">
            <el-checkbox v-for="f in AVAILABLE_FIELDS" :key="f.value" :value="f.value" :label="f.label" />
          </el-checkbox-group>
          <div style="font-size:11px;color:#909399;margin-top:4px">至少选择一个字段</div>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="2" placeholder="可选，简要说明" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible=false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getScopeMappingList, createScopeMapping, updateScopeMapping, deleteScopeMapping, getScopeMappingById } from '@/api/integration'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Plus } from '@element-plus/icons-vue'

const AVAILABLE_FIELDS = [
  { value: 'id',          label: 'id (账号ID)' },
  { value: 'accountNo',   label: 'accountNo (账号编码)' },
  { value: 'name',        label: 'name (姓名)' },
  { value: 'phone',       label: 'phone (手机号)' },
  { value: 'email',       label: 'email (邮箱)' },
  { value: 'deptId',      label: 'deptId (部门ID)' },
  { value: 'deptName',    label: 'deptName (部门名称)' },
  { value: 'status',      label: 'status (状态)' },
  { value: 'description', label: 'description (描述)' }
]

const tableData = ref([]), loading = ref(false)

function parseFields(json) {
  try { return JSON.parse(json) } catch (e) { return [] }
}

function fetchData() {
  loading.value = true
  getScopeMappingList().then(r => { tableData.value = r.data || [] }).finally(() => loading.value = false)
}

const dialogVisible = ref(false), isEdit = ref(false), editId = ref(null), submitting = ref(false)
const formRef = ref(null)
const form = reactive({ scopeCode: '', displayName: '', fieldList: [], description: '', status: 1 })
const rules = {
  scopeCode: [{ required: true, message: '请输入Scope编码', trigger: 'blur' }, { pattern: /^[a-z_]+$/, message: '仅支持小写字母和下划线', trigger: 'blur' }],
  displayName: [{ required: true, message: '请输入显示名称' }],
  fieldList: [{ type: 'array', required: true, min: 1, message: '至少选择一个字段', trigger: 'change' }]
}

function resetForm() {
  Object.assign(form, { scopeCode: '', displayName: '', fieldList: [], description: '', status: 1 })
  isEdit.value = false; editId.value = null
}
function openCreate() { resetForm(); dialogVisible.value = true }
async function openEdit(row) {
  resetForm(); isEdit.value = true; editId.value = row.id
  const r = await getScopeMappingById(row.id); const d = r.data
  form.scopeCode = d.scopeCode; form.displayName = d.displayName
  form.fieldList = parseFields(d.fieldMapping || '[]')
  form.description = d.description || ''; form.status = d.status
  dialogVisible.value = true
}
async function handleSubmit() {
  const v = await formRef.value.validate().catch(() => false); if (!v) return; submitting.value = true
  try {
    const data = { scopeCode: form.scopeCode, displayName: form.displayName, fieldMapping: JSON.stringify(form.fieldList), description: form.description, status: form.status }
    if (isEdit.value) { await updateScopeMapping(editId.value, data); ElMessage.success('更新成功') }
    else { await createScopeMapping(data); ElMessage.success('创建成功') }
    dialogVisible.value = false; fetchData()
  } catch (e) {} finally { submitting.value = false }
}
async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除"${row.scopeCode}"映射？`, '确认', { type: 'warning' })
  try { await deleteScopeMapping(row.id); ElMessage.success('删除成功'); fetchData() } catch (e) {}
}

onMounted(() => fetchData())
</script>

<style scoped>
.list-page { display:flex; flex-direction:column; gap:16px; }
.table-area { background:var(--color-bg-white); border-radius:var(--radius-md); padding:16px; box-shadow:var(--shadow-sm); }
.table-toolbar { display:flex; justify-content:space-between; align-items:center; margin-bottom:12px; }
.toolbar-title { font-size:16px; font-weight:600; } .toolbar-actions { display:flex; align-items:center; gap:8px; }
.data-table { font-size:13px; } .data-table :deep(.el-table__cell) { padding:10px 0; }
</style>
