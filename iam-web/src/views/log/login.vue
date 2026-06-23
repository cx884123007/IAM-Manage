<template>
  <div class="list-page">
    <div class="search-area">
      <el-form :model="queryForm" inline class="search-form">
        <el-form-item label="用户名">
          <el-input v-model="queryForm.username" placeholder="用户名" clearable style="width:150px" />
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

    <div class="table-area">
      <div class="table-toolbar">
        <span class="toolbar-title">登录日志</span>
        <div class="toolbar-actions">
          <el-tooltip content="刷新"><el-button link :icon="Refresh" @click="fetchData" /></el-tooltip>
        </div>
      </div>
      <el-table :data="tableData" stripe v-loading="loading" class="data-table">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="username" label="用户名" width="110" />
        <el-table-column prop="ip" label="IP地址" width="140" />
        <el-table-column prop="location" label="登录地点" width="120" />
        <el-table-column prop="browser" label="浏览器" width="90" />
        <el-table-column prop="os" label="操作系统" width="90" />
        <el-table-column prop="status" label="状态" width="70" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small" effect="plain">{{ row.status === 1 ? '成功' : '失败' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="message" label="消息" min-width="170" show-overflow-tooltip />
        <el-table-column prop="createTime" label="登录时间" width="170" />
      </el-table>
      <div class="table-pagination">
        <el-pagination v-model:current-page="queryForm.page" v-model:page-size="queryForm.pageSize" :page-sizes="[10,20,50]" :total="total" layout="total, sizes, prev, pager, next, jumper" @size-change="fetchData" @current-change="fetchData" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getLoginLogs } from '@/api/log'
import { Search, Refresh } from '@element-plus/icons-vue'

const loading = ref(false), tableData = ref([]), total = ref(0), dateRange = ref([])
const queryForm = reactive({ username: '', status: null, startTime: '', endTime: '', page: 1, pageSize: 10 })

async function fetchData() {
  loading.value = true
  try {
    if (dateRange.value?.length === 2) { queryForm.startTime = dateRange.value[0]; queryForm.endTime = dateRange.value[1] }
    else { queryForm.startTime = ''; queryForm.endTime = '' }
    const res = await getLoginLogs(queryForm)
    tableData.value = res.data.records; total.value = res.data.total
  } finally { loading.value = false }
}
function handleSearch() { queryForm.page = 1; fetchData() }
function resetSearch() { queryForm.username = ''; queryForm.status = null; dateRange.value = []; queryForm.page = 1; fetchData() }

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
