<template>
  <div class="split-page">
    <!-- ===== 左侧组织树 ===== -->
    <div class="left-panel">
      <div class="tree-header">
        <span class="tree-title">组织架构</span>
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
              <el-icon :size="14" :color="typeIcon(data.type).color">
                <component :is="typeIcon(data.type).icon" />
              </el-icon>
              <span class="tree-label">{{ data.name }}</span>
            </span>
          </template>
        </el-tree>
      </el-scrollbar>
    </div>

    <!-- ===== 右侧详情 ===== -->
    <div class="right-panel">
      <template v-if="!selectedNode">
        <div class="empty-hint">
          <el-empty description="请在左侧选择组织节点" />
        </div>
      </template>
      <template v-else>
        <div class="detail-card">
          <div class="detail-header">
            <span class="detail-title">{{ selectedNode.name }}</span>
            <div class="detail-actions">
              <el-button type="primary" size="small" @click="openCreate(selectedNode.id)">
                <el-icon><Plus /></el-icon>新增子组织
              </el-button>
              <el-button size="small" @click="openEdit(selectedNode)">
                <el-icon><Edit /></el-icon>编辑
              </el-button>
              <el-button type="danger" size="small" @click="handleDelete(selectedNode)">
                <el-icon><Delete /></el-icon>删除
              </el-button>
            </div>
          </div>
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="组织类型">
              <el-tag size="small" :type="typeTagType(selectedNode.type)">{{ typeLabel(selectedNode.type) }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="排序">{{ selectedNode.sort }}</el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="selectedNode.status === 1 ? 'success' : 'danger'" size="small" effect="plain">
                {{ selectedNode.status === 1 ? '启用' : '禁用' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="上级组织">{{ parentName }}</el-descriptions-item>
          </el-descriptions>
        </div>
      </template>
    </div>

    <!-- ===== 组织编辑对话框 ===== -->
    <el-dialog v-model="deptDialogVisible" :title="isDeptEdit ? '编辑组织' : '新增组织'" width="500px" @close="resetDeptForm">
      <el-form ref="deptFormRef" :model="deptForm" :rules="deptRules" label-width="80px">
        <el-form-item label="上级组织">
          <el-tree-select v-model="deptForm.parentId" :data="treeData" :props="{ label: 'name', value: 'id', children: 'children' }" placeholder="选择上级" clearable check-strictly style="width:100%" />
        </el-form-item>
        <el-form-item label="名称" prop="name">
          <el-input v-model="deptForm.name" placeholder="请输入组织名称" />
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-select v-model="deptForm.type" placeholder="选择类型" style="width:100%">
            <el-option label="公司" value="company" />
            <el-option label="部门" value="department" />
            <el-option label="处室" value="office" />
            <el-option label="分组" value="group" />
          </el-select>
        </el-form-item>
        <el-form-item label="上级分组">
          <el-tree-select v-model="deptForm.groupParentId" :data="groupTreeData" :props="{ label: 'name', value: 'id', children: 'children' }" placeholder="选择分组(可选)" clearable check-strictly style="width:100%" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="deptForm.sort" :min="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="deptForm.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="deptDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleDeptSubmit" :loading="deptSubmitting">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { getDeptTree, createDept, updateDept, deleteDept, getDeptById } from '@/api/dept'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete } from '@element-plus/icons-vue'

const treeRef = ref(null)
const treeData = ref([])
const groupTreeData = ref([])
const treeFilter = ref('')
const treeView = ref('admin')
const selectedNode = ref(null)

const parentName = computed(() => {
  if (!selectedNode.value?.parentId) return '-'
  const find = (list, id) => { for (const n of list) { if (n.id === id) return n; const r = find(n.children||[], id); if (r) return r; } return null }
  const p = find(treeData.value, selectedNode.value.parentId)
  return p ? p.name : '-'
})

function fetchTree() {
  const params = treeView.value === 'admin' ? { view: 'admin' } : { view: 'group' }
  getDeptTree(params).then(res => { treeData.value = res.data; nextTickExpand() })
}
function handleViewSwitch() { fetchTree(); selectedNode.value = null }

function filterNode(value, data) { return data.name.includes(value) }
watch(treeFilter, v => treeRef.value?.filter(v))

function nextTickExpand() {
  import('vue').then(({ nextTick }) => nextTick(() => {
    if (treeData.value.length === 1) treeRef.value?.store.nodesMap[treeData.value[0].id]?.expand()
  }))
}

const typeMap = {
  company:    { label: '公司', icon: 'OfficeBuilding', color: '#165DFF' },
  department: { label: '部门', icon: 'Grid',          color: '#00B42A' },
  office:     { label: '处室', icon: 'Collection',    color: '#FF7D00' },
  group:      { label: '分组', icon: 'Folder',        color: '#86909C' }
}
function typeIcon(t)  { return typeMap[t] || typeMap.department }
function typeLabel(t) { return (typeMap[t] || typeMap.department).label }
function typeTagType(t) { return { company:'', department:'success', office:'warning', group:'info' }[t] || '' }

function handleNodeClick(node) { selectedNode.value = node }

// --- 组织对话框 ---
const deptDialogVisible = ref(false), isDeptEdit = ref(false), deptEditId = ref(null), deptSubmitting = ref(false)
const deptFormRef = ref(null)
const deptForm = reactive({ parentId: null, groupParentId: null, name: '', type: 'department', sort: 0, status: 1 })
const deptRules = { name: [{ required: true, message: '请输入组织名称', trigger: 'blur' }] }

function resetDeptForm() { Object.assign(deptForm, { parentId: null, groupParentId: null, name: '', type: 'department', sort: 0, status: 1 }); isDeptEdit.value = false; deptEditId.value = null }
function openCreate(parentId) { resetDeptForm(); deptForm.parentId = parentId; loadGroupTree(); deptDialogVisible.value = true }
function loadGroupTree() { getDeptTree({ view: 'group', type: 'group' }).then(res => { groupTreeData.value = res.data }) }
async function openEdit(node) {
  resetDeptForm(); isDeptEdit.value = true; deptEditId.value = node.id
  const res = await getDeptById(node.id); const d = res.data
  Object.assign(deptForm, {
    parentId: d.parentId === 0 ? null : d.parentId,
    groupParentId: d.groupParentId > 0 ? d.groupParentId : null,
    name: d.name, type: d.type || 'department', sort: d.sort, status: d.status
  })
  deptDialogVisible.value = true
}

async function handleDeptSubmit() {
  const valid = await deptFormRef.value.validate().catch(() => false)
  if (!valid) return
  deptSubmitting.value = true
  try {
    const data = { parentId: deptForm.parentId || 0, groupParentId: deptForm.groupParentId || 0, name: deptForm.name, type: deptForm.type, sort: deptForm.sort, status: deptForm.status }
    if (isDeptEdit.value) { await updateDept(deptEditId.value, data); ElMessage.success('更新成功') }
    else { await createDept(data); ElMessage.success('创建成功') }
    deptDialogVisible.value = false; fetchTree(); selectedNode.value = null
  } catch (e) { /* handled */ } finally { deptSubmitting.value = false }
}

async function handleDelete(node) {
  await ElMessageBox.confirm(`确定删除组织"${node.name}"？`, '确认', { type: 'warning' })
  try { await deleteDept(node.id); ElMessage.success('删除成功'); fetchTree(); selectedNode.value = null } catch (e) { /* handled */ }
}

onMounted(() => fetchTree())
</script>

<style scoped>
.split-page { display: flex; gap: 16px; height: calc(100vh - 56px - 40px - 32px - 36px); min-height: 500px; }

.left-panel {
  width: 300px; flex-shrink: 0; background: var(--color-bg-white);
  border-radius: var(--radius-md); box-shadow: var(--shadow-sm);
  display: flex; flex-direction: column; overflow: hidden;
}
.tree-header { display: flex; justify-content: space-between; align-items: center; padding: 12px 16px; border-bottom: 1px solid var(--color-border-light); }
.tree-title { font-size: 15px; font-weight: 600; color: var(--color-text-primary); }
.tree-toolbar { padding: 8px 12px; }
.tree-switch { padding: 0 12px 8px; }
.tree-body { flex: 1; padding: 0 8px; }
.tree-node { display: flex; align-items: center; gap: 6px; font-size: 13px; width: 100%; overflow: hidden; }
.tree-label { flex: 1; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.tree-body :deep(.el-tree-node__content) { height: 32px; }

.right-panel { flex: 1; overflow-y: auto; min-width: 0; }
.empty-hint { display: flex; align-items: center; justify-content: center; height: 100%; }
.detail-card { background: var(--color-bg-white); border-radius: var(--radius-md); padding: 16px; box-shadow: var(--shadow-sm); }
.detail-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.detail-title { font-size: 16px; font-weight: 600; color: var(--color-text-primary); }
.detail-actions { display: flex; gap: 8px; }
</style>
