<template>
  <div class="list-page">
    <div class="search-area">
      <el-form :model="queryForm" inline class="search-form">
        <el-form-item label="系统名称"><el-input v-model="queryForm.name" placeholder="名称" clearable style="width:160px" @clear="handleSearch" /></el-form-item>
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
    <div class="table-area">
      <div class="table-toolbar">
        <span class="toolbar-title">接入系统</span>
        <div class="toolbar-actions">
          <el-tooltip content="刷新"><el-button link :icon="Refresh" @click="fetchData" /></el-tooltip>
          <el-button type="primary" size="small" @click="openCreate"><el-icon><Plus /></el-icon>新增系统</el-button>
        </div>
      </div>
      <el-table :data="tableData" stripe v-loading="loading" class="data-table">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="name" label="系统名称" width="130" />
        <el-table-column prop="code" label="系统编码" width="130" />
        <el-table-column prop="baseUrl" label="系统URL" min-width="180" show-overflow-tooltip />
        <el-table-column prop="hasSync" label="数据同步" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.hasSync ? 'success' : 'info'" size="small" effect="plain">{{ row.hasSync ? '已启用' : '未启用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="hasAuth" label="OAuth认证" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.hasAuth ? 'success' : 'info'" size="small" effect="plain">{{ row.hasAuth ? '已启用' : '未启用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="70" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status===1?'success':'danger'" size="small" effect="plain">{{ row.status===1?'启用':'禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="140" fixed="right">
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

    <el-dialog v-model="dialogVisible" :title="isEdit?'编辑系统':'新增系统'" width="520px" @close="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="系统名称" prop="name"><el-input v-model="form.name" placeholder="请输入系统名称" /></el-form-item>
        <el-form-item label="系统编码" prop="code"><el-input v-model="form.code" placeholder="请输入唯一编码" /></el-form-item>
        <el-form-item label="系统URL"><el-input v-model="form.baseUrl" placeholder="https://example.com" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="数据同步"><el-switch v-model="form.hasSync" :active-value="1" :inactive-value="0" /></el-form-item>
        <el-form-item label="OAuth认证"><el-switch v-model="form.hasAuth" :active-value="1" :inactive-value="0" /></el-form-item>
        <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item>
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
import { getIntegrationList, createIntegration, updateIntegration, deleteIntegration, getIntegrationById } from '@/api/integration'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'

const queryForm = reactive({ name: '', status: null }), page = ref(1), pageSize = ref(10)
const tableData = ref([]), total = ref(0), loading = ref(false)

function fetchData() { loading.value = true; getIntegrationList({ page: page.value, pageSize: pageSize.value, ...queryForm }).then(r => { tableData.value = r.data.records; total.value = r.data.total }).finally(() => loading.value = false) }
function handleSearch() { page.value = 1; fetchData() }
function resetSearch() { queryForm.name = ''; queryForm.status = null; page.value = 1; fetchData() }

const dialogVisible = ref(false), isEdit = ref(false), editId = ref(null), submitting = ref(false)
const formRef = ref(null)
const form = reactive({ name: '', code: '', baseUrl: '', description: '', hasSync: 0, hasAuth: 0, status: 1 })
const rules = { name: [{ required: true, message: '请输入名称' }], code: [{ required: true, message: '请输入编码' }] }

function resetForm() { Object.assign(form, { name: '', code: '', baseUrl: '', description: '', hasSync: 0, hasAuth: 0, status: 1 }); isEdit.value = false; editId.value = null }
function openCreate() { resetForm(); dialogVisible.value = true }
async function openEdit(row) { resetForm(); isEdit.value = true; editId.value = row.id; const r = await getIntegrationById(row.id); const d = r.data; form.name = d.name; form.code = d.code; form.baseUrl = d.baseUrl||''; form.description = d.description||''; form.hasSync = d.hasSync; form.hasAuth = d.hasAuth; form.status = d.status; dialogVisible.value = true }
async function handleSubmit() { const v = await formRef.value.validate().catch(()=>false); if(!v) return; submitting.value = true; try { const d = { name:form.name, code:form.code, baseUrl:form.baseUrl, description:form.description, hasSync:form.hasSync, hasAuth:form.hasAuth, status:form.status }; if(isEdit.value) { await updateIntegration(editId.value, d); ElMessage.success('更新成功') } else { await createIntegration(d); ElMessage.success('创建成功') } dialogVisible.value = false; fetchData() } catch(e){} finally { submitting.value = false } }
async function handleDelete(row) { await ElMessageBox.confirm(`确定删除"${row.name}"？`, '确认', { type: 'warning' }); try { await deleteIntegration(row.id); ElMessage.success('删除成功'); fetchData() } catch(e){} }

onMounted(() => fetchData())
</script>

<style scoped>
.list-page { display:flex; flex-direction:column; gap:16px; }
.search-area { background:var(--color-bg-white); border-radius:var(--radius-md); padding:12px 16px 0; box-shadow:var(--shadow-sm); }
.search-form { display:flex; flex-wrap:wrap; } .search-form :deep(.el-form-item) { margin-bottom:12px; } .search-actions { margin-left:auto; }
.table-area { background:var(--color-bg-white); border-radius:var(--radius-md); padding:16px; box-shadow:var(--shadow-sm); }
.table-toolbar { display:flex; justify-content:space-between; align-items:center; margin-bottom:12px; }
.toolbar-title { font-size:16px; font-weight:600; } .toolbar-actions { display:flex; align-items:center; gap:8px; }
.data-table { font-size:13px; } .data-table :deep(.el-table__cell) { padding:10px 0; }
.table-pagination { display:flex; justify-content:flex-end; margin-top:16px; }
</style>
