<template>
  <div class="list-page">
    <div class="table-area">
      <div class="table-toolbar">
        <span class="toolbar-title">同步规则（每系统仅一条）</span>
        <div class="toolbar-actions">
          <el-tooltip content="刷新"><el-button link :icon="Refresh" @click="fetchData" /></el-tooltip>
          <el-button type="primary" size="small" @click="openCreate"><el-icon><Plus /></el-icon>新增规则</el-button>
        </div>
      </div>
      <el-table :data="tableData" stripe v-loading="loading" class="data-table">
        <el-table-column prop="integrationName" label="接入系统" width="140" />
        <el-table-column prop="name" label="规则名称" width="140" />
        <el-table-column prop="dataObject" label="数据对象" width="110" align="center">
          <template #default="{ row }"><el-tag size="small" effect="plain">{{ dataObjectLabel(row.dataObject) }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="syncType" label="同步方式" width="90" align="center">
          <template #default="{ row }">{{ row.syncType==='push'?'推送':'拉取' }}</template>
        </el-table-column>
        <el-table-column prop="pullEnabled" label="拉取模式" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.pullEnabled? 'success' : 'info'" size="small" effect="plain">{{ row.pullEnabled ? '已开启' : '未开启' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="apiKey" label="API Key" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">{{ row.apiKey || '—' }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="70" align="center">
          <template #default="{ row }"><el-tag :type="row.status===1?'success':'danger'" size="small" effect="plain">{{ row.status===1?'启用':'禁用' }}</el-tag></template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openEdit(row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit?'编辑规则':'新增规则'" width="650px" @close="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="接入系统" prop="integrationId">
          <el-select v-model="form.integrationId" placeholder="选择系统" style="width:100%" :disabled="isEdit">
            <el-option v-for="s in availableSystems" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="规则名称" prop="name"><el-input v-model="form.name" placeholder="名称" /></el-form-item></el-col>
          <el-col :span="12">
            <el-form-item label="数据对象" prop="dataObject">
              <el-select v-model="form.dataObject" style="width:100%"><el-option label="账号数据" value="biz_account" /><el-option label="组织机构" value="sys_dept" /></el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="同步方式">
          <el-radio-group v-model="form.syncType"><el-radio value="push">推送模式</el-radio><el-radio value="pull">拉取模式</el-radio></el-radio-group>
        </el-form-item>
        <el-form-item v-if="form.syncType==='push'" label="接收地址" prop="pushUrl">
          <el-input v-model="form.pushUrl" placeholder="https://hr.example.com/api/data/receive" />
          <div style="font-size:11px;color:#909399;margin-top:2px">IAM 将向该地址 POST 推送增量数据</div>
        </el-form-item>
        <el-form-item label="拉取模式">
          <el-switch v-model="form.pullEnabled" :active-value="1" :inactive-value="0" active-text="开启" inactive-text="关闭" />
          <span style="margin-left:12px; font-size:12px; color:#909399">开启后自动生成API Key供下游拉取调用</span>
        </el-form-item>
        <el-form-item v-if="form.pullEnabled" label="API Key">
          <el-input v-model="form.apiKey" readonly>
            <template #append><el-button @click="copyApiKey" :icon="DocumentCopy" /></template>
          </el-input>
          <div style="font-size:11px; color:#909399; margin-top:4px">
            调用方式: GET /api/v1/integration/pull?system={编码}&timestamp=2026-01-01 00:00:00 &nbsp; Header: X-Api-Key
          </div>
        </el-form-item>
        <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item>

        <el-form-item label="同步条件">
          <div class="condition-builder">
            <div v-for="(c, i) in form.conditions" :key="i" class="cond-row">
              <el-select v-model="c.field" placeholder="字段" style="width:140px" size="small">
                <el-option v-for="f in fieldOptions" :key="f.value" :label="f.label" :value="f.value" />
              </el-select>
              <el-select v-model="c.operator" placeholder="条件" style="width:100px" size="small">
                <el-option label="等于" value="eq" /><el-option label="不等于" value="ne" />
                <el-option label="包含" value="like" /><el-option label="大于" value="gt" />
                <el-option label="小于" value="lt" /><el-option label="在...中" value="in" />
              </el-select>
              <el-input v-model="c.value" placeholder="值" style="width:160px" size="small" />
              <el-select v-model="c.logicOp" placeholder="逻辑" style="width:80px" size="small" v-if="i<form.conditions.length-1">
                <el-option label="AND" value="AND" /><el-option label="OR" value="OR" />
              </el-select>
              <span v-else style="width:80px;text-align:center;color:#909399;font-size:12px">—</span>
              <el-button link type="danger" size="small" @click="removeCondition(i)"><el-icon><Delete /></el-icon></el-button>
            </div>
            <el-button size="small" @click="addCondition" style="margin-top:8px"><el-icon><Plus /></el-icon>添加条件</el-button>
          </div>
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
import { ref, reactive, computed, onMounted } from 'vue'
import { getSyncRuleList, createSyncRule, updateSyncRule, deleteSyncRule, getSyncRuleById } from '@/api/integration'
import { getIntegrationList } from '@/api/integration'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Delete, DocumentCopy } from '@element-plus/icons-vue'

const tableData = ref([]), loading = ref(false), allSystems = ref([])

const availableSystems = computed(() => {
  const usedIds = isEdit.value ? [] : tableData.value.map(r => r.integrationId)
  return allSystems.value.filter(s => s.status===1 && !usedIds.includes(s.id))
})

const fieldOptions = [
  { label: '状态(status)', value: 'status' }, { label: '部门ID(dept_id)', value: 'dept_id' },
  { label: '邮箱(email)', value: 'email' }, { label: '手机号(phone)', value: 'phone' }
]
function dataObjectLabel(v) { return { biz_account: '账号数据', sys_dept: '组织机构' }[v] || v }

function fetchData() { loading.value = true; getSyncRuleList({ page:1, pageSize:100 }).then(r => { tableData.value = r.data.records }).finally(() => loading.value = false) }

const dialogVisible = ref(false), isEdit = ref(false), editId = ref(null), submitting = ref(false)
const formRef = ref(null)
const form = reactive({ integrationId: null, name: '', dataObject: 'biz_account', syncType: 'push', pushUrl: '', pullEnabled: 0, apiKey: '', conditions: [], status: 1 })
const rules = { integrationId: [{ required: true, message: '请选择系统' }], name: [{ required: true }], dataObject: [{ required: true }] }

function addCondition() { form.conditions.push({ field: '', operator: 'eq', value: '', logicOp: 'AND' }) }
function removeCondition(i) { form.conditions.splice(i, 1) }
function copyApiKey() { if(form.apiKey) { navigator.clipboard.writeText(form.apiKey); ElMessage.success('已复制') } }

function resetForm() { Object.assign(form, { integrationId: null, name: '', dataObject: 'biz_account', syncType: 'push', pushUrl: '', pullEnabled: 0, apiKey: '', conditions: [], status: 1 }); isEdit.value = false; editId.value = null }
function openCreate() { resetForm(); addCondition(); dialogVisible.value = true }
async function openEdit(row) {
  resetForm(); isEdit.value = true; editId.value = row.id
  const r = await getSyncRuleById(row.id); const d = r.data
  form.integrationId = d.integrationId; form.name = d.name; form.dataObject = d.dataObject||'biz_account'
  form.syncType = d.syncType||'push'; form.pushUrl = d.pushUrl||''; form.pullEnabled = d.pullEnabled||0; form.apiKey = d.apiKey||''
  form.status = d.status
  form.conditions = (d.conditions && d.conditions.length>0) ? d.conditions.map(c=>({...c})) : []
  if(form.conditions.length===0) addCondition()
  dialogVisible.value = true
}
async function handleSubmit() {
  const v = await formRef.value.validate().catch(()=>false); if(!v) return; submitting.value = true
  try {
    const conds = form.conditions.filter(c=>c.field).map((c,i)=>({...c, logicOp: i<form.conditions.filter(x=>x.field).length-1 ? (c.logicOp||'AND') : null}))
    const data = { integrationId: form.integrationId, name: form.name, dataObject: form.dataObject, syncType: form.syncType, pushUrl: form.pushUrl, pullEnabled: form.pullEnabled, conditions: conds, status: form.status }
    if(isEdit.value) { await updateSyncRule(editId.value, data); ElMessage.success('更新成功') }
    else { await createSyncRule(data); ElMessage.success('创建成功') }
    dialogVisible.value = false; fetchData()
  } catch(e){} finally { submitting.value = false }
}
async function handleDelete(row) { await ElMessageBox.confirm(`确定删除"${row.name}"？`,'确认',{type:'warning'}); try{await deleteSyncRule(row.id);ElMessage.success('删除成功');fetchData()}catch(e){} }

onMounted(async () => { fetchData(); getIntegrationList({page:1,pageSize:100}).then(r=>{allSystems.value=r.data.records}) })
</script>

<style scoped>
.list-page { display:flex; flex-direction:column; gap:16px; }
.table-area { background:var(--color-bg-white); border-radius:var(--radius-md); padding:16px; box-shadow:var(--shadow-sm); }
.table-toolbar { display:flex; justify-content:space-between; align-items:center; margin-bottom:12px; }
.toolbar-title { font-size:16px; font-weight:600; } .toolbar-actions { display:flex; align-items:center; gap:8px; }
.data-table { font-size:13px; } .data-table :deep(.el-table__cell) { padding:10px 0; }
.condition-builder { width:100%; border:1px solid var(--color-border); border-radius:var(--radius-sm); padding:12px; background:var(--color-fill-1); }
.cond-row { display:flex; align-items:center; gap:8px; margin-bottom:6px; }
</style>
