<template>
  <div class="list-page">
    <!-- 搜索区域 -->
    <div class="search-area">
      <el-form :model="queryForm" inline class="search-form">
        <el-form-item label="用户名">
          <el-input v-model="queryForm.username" placeholder="用户名" clearable style="width:150px" />
        </el-form-item>
        <el-form-item label="操作模块">
          <el-select v-model="queryForm.module" placeholder="选择模块" clearable style="width:130px">
            <el-option label="用户管理" value="用户管理" />
            <el-option label="角色管理" value="角色管理" />
            <el-option label="权限管理" value="权限管理" />
            <el-option label="部门管理" value="部门管理" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryForm.status" placeholder="选择" clearable style="width:90px">
            <el-option label="成功" :value="1" />
            <el-option label="失败" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="时间">
          <el-date-picker v-model="dateRange" type="datetimerange" range-separator="至" start-placeholder="开始" end-placeholder="结束" value-format="YYYY-MM-DD HH:mm:ss" style="width:340px" />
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
        <span class="toolbar-title">操作日志</span>
        <div class="toolbar-actions">
          <el-tooltip content="刷新"><el-button link :icon="Refresh" @click="fetchData" /></el-tooltip>
        </div>
      </div>
      <el-table :data="tableData" stripe v-loading="loading" class="data-table">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="username" label="操作用户" width="110" />
        <el-table-column prop="module" label="操作模块" width="100" />
        <el-table-column prop="action" label="操作类型" width="100" />
        <el-table-column prop="method" label="方法" min-width="190" show-overflow-tooltip />
        <el-table-column prop="requestUri" label="请求URI" width="170" show-overflow-tooltip />
        <el-table-column prop="ip" label="IP地址" width="130" />
        <el-table-column prop="duration" label="耗时" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.duration > 1000 ? 'warning' : 'success'" size="small" effect="plain">{{ row.duration }}ms</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="70" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small" effect="plain">{{ row.status === 1 ? '成功' : '失败' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="操作时间" width="170" />
        <el-table-column label="操作" width="70" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="showDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="table-pagination">
        <el-pagination v-model:current-page="queryForm.page" v-model:page-size="queryForm.pageSize" :page-sizes="[10,20,50]" :total="total" layout="total, sizes, prev, pager, next, jumper" @size-change="fetchData" @current-change="fetchData" />
      </div>
    </div>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="操作日志详情" width="620px">
      <el-descriptions :column="2" border v-if="detail">
        <el-descriptions-item label="操作用户">{{ detail.username }}</el-descriptions-item>
        <el-descriptions-item label="操作模块">{{ detail.module }}</el-descriptions-item>
        <el-descriptions-item label="操作类型">{{ detail.action }}</el-descriptions-item>
        <el-descriptions-item label="IP地址">{{ detail.ip }}</el-descriptions-item>
        <el-descriptions-item label="请求URI" :span="2">{{ detail.requestUri }}</el-descriptions-item>
        <el-descriptions-item label="请求方法">{{ detail.method }}</el-descriptions-item>
        <el-descriptions-item label="耗时">{{ detail.duration }}ms</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="detail.status === 1 ? 'success' : 'danger'" size="small">{{ detail.status === 1 ? '成功' : '失败' }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="操作时间" :span="2">{{ detail.createTime }}</el-descriptions-item>
        <el-descriptions-item v-if="detail.errorMsg" label="错误信息" :span="2"><span style="color:#f56c6c">{{ detail.errorMsg }}</span></el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getOperationLogs, getOperationLogDetail } from '@/api/log'
import { Search, Refresh } from '@element-plus/icons-vue'

const loading = ref(false), tableData = ref([]), total = ref(0), dateRange = ref([])
const queryForm = reactive({ username: '', module: '', status: null, startTime: '', endTime: '', page: 1, pageSize: 10 })
const detailVisible = ref(false), detail = ref(null)

async function fetchData() {
  loading.value = true
  try {
    if (dateRange.value?.length === 2) { queryForm.startTime = dateRange.value[0]; queryForm.endTime = dateRange.value[1] }
    else { queryForm.startTime = ''; queryForm.endTime = '' }
    const res = await getOperationLogs(queryForm)
    tableData.value = res.data.records; total.value = res.data.total
  } finally { loading.value = false }
}
function handleSearch() { queryForm.page = 1; fetchData() }
function resetSearch() { queryForm.username = ''; queryForm.module = ''; queryForm.status = null; dateRange.value = []; queryForm.page = 1; fetchData() }
async function showDetail(row) { const res = await getOperationLogDetail(row.id); detail.value = res.data; detailVisible.value = true }

onMounted(() => { fetchData() })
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
  .search-form :deep(.el-input), .search-form :deep(.el-select), .search-form :deep(.el-date-picker) { width: 100% !important; }
}
</style>
