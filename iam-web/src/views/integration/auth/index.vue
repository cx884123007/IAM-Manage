<template>
  <div class="list-page">
    <div class="table-area">
      <div class="table-toolbar">
        <span class="toolbar-title">OAuth2.0 认证配置</span>
        <div class="toolbar-actions">
          <el-tooltip content="刷新"><el-button link :icon="Refresh" @click="fetchData" /></el-tooltip>
          <el-button type="primary" size="small" @click="openCreate"><el-icon><Plus /></el-icon>新增配置</el-button>
        </div>
      </div>
      <el-table :data="tableData" stripe v-loading="loading" class="data-table">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="integrationName" label="接入系统" width="130" />
        <el-table-column prop="clientId" label="Client ID" width="180" show-overflow-tooltip />
        <el-table-column prop="grantType" label="授权模式" width="140" align="center">
          <template #default="{ row }"><el-tag size="small">{{ row.grantType === 'client_credentials' ? '客户端凭证' : '授权码' }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="authUrl" label="授权端点" min-width="180" show-overflow-tooltip />
        <el-table-column prop="tokenUrl" label="Token端点" min-width="180" show-overflow-tooltip />
        <el-table-column prop="scope" label="Scope" width="120" show-overflow-tooltip />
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

    <el-dialog v-model="dialogVisible" :title="isEdit?'编辑OAuth配置':'新增OAuth配置'" width="560px" @close="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
        <el-form-item label="接入系统" prop="integrationId">
          <el-select v-model="form.integrationId" placeholder="选择系统" style="width:100%" :disabled="isEdit">
            <el-option v-for="s in systems" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="Client ID" prop="clientId"><el-input v-model="form.clientId" placeholder="OAuth2.0 Client ID" /></el-form-item>
        <el-form-item label="Client Secret" prop="clientSecret">
          <el-input v-model="form.clientSecret" type="password" show-password placeholder="OAuth2.0 Client Secret">
            <template #append><el-button @click="generateSecret">生成</el-button></template>
          </el-input>
          <el-button v-if="form.clientSecret" link type="primary" size="small" @click="copySecret" style="margin-top:4px"><el-icon><DocumentCopy /></el-icon>复制</el-button>
        </el-form-item>
        <el-form-item label="授权端点"><el-input v-model="form.authUrl" placeholder="https://provider.com/oauth/authorize" /></el-form-item>
        <el-form-item label="Token端点"><el-input v-model="form.tokenUrl" placeholder="https://provider.com/oauth/token" /></el-form-item>
        <el-form-item label="回调地址"><el-input v-model="form.redirectUri" placeholder="https://iam.example.com/callback" /></el-form-item>
        <el-form-item label="Scope"><el-input v-model="form.scope" placeholder="read write" /></el-form-item>
        <el-form-item label="授权模式">
          <el-select v-model="form.grantType" style="width:100%">
            <el-option label="授权码模式 (authorization_code)" value="authorization_code" />
            <el-option label="客户端凭证 (client_credentials)" value="client_credentials" />
          </el-select>
        </el-form-item>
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
import { getOauthConfigList, createOauthConfig, updateOauthConfig, deleteOauthConfig, getOauthConfigById } from '@/api/integration'
import { getIntegrationList } from '@/api/integration'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Plus, DocumentCopy } from '@element-plus/icons-vue'

const tableData = ref([]), loading = ref(false), systems = ref([])

function fetchData() { loading.value = true; getOauthConfigList().then(r => { tableData.value = r.data }).finally(() => loading.value = false) }

const dialogVisible = ref(false), isEdit = ref(false), editId = ref(null), submitting = ref(false)
const formRef = ref(null)
const form = reactive({ integrationId: null, clientId: '', clientSecret: '', authUrl: '', tokenUrl: '', redirectUri: '', scope: '', grantType: 'authorization_code', status: 1 })
const rules = { integrationId: [{ required: true }], clientId: [{ required: true, message: '请输入Client ID' }], clientSecret: [{ required: true, message: '请输入Client Secret' }] }

function resetForm() { Object.assign(form, { integrationId: null, clientId: '', clientSecret: '', authUrl: '', tokenUrl: '', redirectUri: '', scope: '', grantType: 'authorization_code', status: 1 }); isEdit.value = false; editId.value = null }
function generateSecret() {
  const chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789'
  let r = ''
  for (let i = 0; i < 32; i++) r += chars.charAt(Math.floor(Math.random() * chars.length))
  form.clientSecret = r
}
function copySecret() { navigator.clipboard.writeText(form.clientSecret); ElMessage.success('Secret 已复制') }
function openCreate() { resetForm(); dialogVisible.value = true }
async function openEdit(row) { resetForm(); isEdit.value = true; editId.value = row.id; const r = await getOauthConfigById(row.id); const d = r.data; form.integrationId = d.integrationId; form.clientId = d.clientId; form.clientSecret = d.clientSecret||''; form.authUrl = d.authUrl||''; form.tokenUrl = d.tokenUrl||''; form.redirectUri = d.redirectUri||''; form.scope = d.scope||''; form.grantType = d.grantType; form.status = d.status; dialogVisible.value = true }
async function handleSubmit() { const v = await formRef.value.validate().catch(()=>false); if(!v) return; submitting.value = true; try { const d = { ...form }; if(isEdit.value) { await updateOauthConfig(editId.value, d); ElMessage.success('更新成功') } else { await createOauthConfig(d); ElMessage.success('创建成功') } dialogVisible.value = false; fetchData() } catch(e){} finally { submitting.value = false } }
async function handleDelete(row) { await ElMessageBox.confirm(`确定删除"${row.integrationName}"的OAuth配置？`, '确认', { type: 'warning' }); try { await deleteOauthConfig(row.id); ElMessage.success('删除成功'); fetchData() } catch(e){} }

onMounted(async () => { fetchData(); getIntegrationList({ page:1, pageSize:100 }).then(r => { systems.value = r.data.records.filter(s => s.status===1) }) })
</script>

<style scoped>
.list-page { display:flex; flex-direction:column; gap:16px; }
.table-area { background:var(--color-bg-white); border-radius:var(--radius-md); padding:16px; box-shadow:var(--shadow-sm); }
.table-toolbar { display:flex; justify-content:space-between; align-items:center; margin-bottom:12px; }
.toolbar-title { font-size:16px; font-weight:600; } .toolbar-actions { display:flex; align-items:center; gap:8px; }
.data-table { font-size:13px; } .data-table :deep(.el-table__cell) { padding:10px 0; }
</style>
