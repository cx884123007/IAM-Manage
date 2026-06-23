<template>
  <div class="dashboard">
    <!-- ===== 欢迎横幅 ===== -->
    <div class="welcome-banner">
      <div class="welcome-text">
        <h2>{{ greeting }}，{{ userStore.nickname || userStore.username }}</h2>
        <p>{{ today }} · 愿你今天工作愉快</p>
      </div>
      <div class="welcome-decoration">
        <div class="deco-circle d1"></div>
        <div class="deco-circle d2"></div>
        <div class="deco-circle d3"></div>
      </div>
    </div>

    <!-- ===== 统计卡片 ===== -->
    <div class="stat-grid">
      <div class="stat-card" v-for="item in statCards" :key="item.label">
        <div class="stat-bar" :style="{ background: item.color }"></div>
        <div class="stat-body">
          <div class="stat-info">
            <span class="stat-label">{{ item.label }}</span>
            <span class="stat-value">{{ item.value }}</span>
            <span class="stat-trend" :class="item.trendUp ? 'up' : 'down'">
              <el-icon :size="12"><component :is="item.trendUp ? 'CaretTop' : 'CaretBottom'" /></el-icon>
              {{ item.trend }}
            </span>
          </div>
          <div class="stat-icon-box" :style="{ background: item.bg }">
            <el-icon :size="24" :color="item.color"><component :is="item.icon" /></el-icon>
          </div>
        </div>
      </div>
    </div>

    <!-- ===== 快捷操作 ===== -->
    <div class="quick-actions">
      <router-link v-for="act in quickActions" :key="act.label" :to="act.to" class="quick-link">
        <div class="quick-item">
          <div class="quick-icon" :style="{ background: act.bg }">
            <el-icon :size="18" :color="act.color"><component :is="act.icon" /></el-icon>
          </div>
          <span>{{ act.label }}</span>
        </div>
      </router-link>
    </div>

    <!-- ===== 下方内容 ===== -->
    <div class="dashboard-grid">
      <!-- 最近登录日志 -->
      <div class="dash-card">
        <div class="dash-card-header">
          <span class="dash-card-title">最近登录日志</span>
          <router-link to="/logs/login" class="view-all">查看全部 →</router-link>
        </div>
        <el-table :data="loginLogs" stripe size="small" class="compact-table">
          <el-table-column prop="username" label="用户名" width="110" />
          <el-table-column prop="ip" label="IP地址" width="140" />
          <el-table-column prop="browser" label="浏览器" min-width="120" />
          <el-table-column prop="os" label="操作系统" width="100" />
          <el-table-column prop="status" label="状态" width="70" align="center">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
                {{ row.status === 1 ? '成功' : '失败' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="时间" width="160" />
        </el-table>
      </div>

      <!-- 右侧 -->
      <div class="dash-right">
        <!-- 系统信息 -->
        <div class="dash-card">
          <div class="dash-card-header">
            <span class="dash-card-title">系统信息</span>
          </div>
          <div class="sys-info-list">
            <div class="sys-info-item">
              <span class="sys-label">系统名称</span>
              <span class="sys-val">IAM Manage</span>
            </div>
            <div class="sys-info-item">
              <span class="sys-label">版本号</span>
              <span class="sys-val"><el-tag size="small" type="primary">v1.0.0</el-tag></span>
            </div>
            <div class="sys-info-item">
              <span class="sys-label">前端框架</span>
              <span class="sys-val">Vue 3 + Element Plus</span>
            </div>
            <div class="sys-info-item">
              <span class="sys-label">后端框架</span>
              <span class="sys-val">Spring Boot 3</span>
            </div>
          </div>
        </div>

        <!-- 帮助文档 -->
        <div class="dash-card" style="margin-top: 16px;">
          <div class="dash-card-header">
            <span class="dash-card-title">帮助文档</span>
          </div>
          <div class="help-links">
            <a class="help-item" href="#" @click.prevent>
              <el-icon :size="14"><Document /></el-icon> 快速入门指南
            </a>
            <a class="help-item" href="#" @click.prevent>
              <el-icon :size="14"><Document /></el-icon> 权限配置说明
            </a>
            <a class="help-item" href="#" @click.prevent>
              <el-icon :size="14"><Document /></el-icon> API 接口文档
            </a>
            <a class="help-item" href="#" @click.prevent>
              <el-icon :size="14"><Document /></el-icon> 常见问题 FAQ
            </a>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/store/user'
import { getUserList } from '@/api/user'
import { getRoleList } from '@/api/role'
import { getPermissionTree } from '@/api/permission'
import { getDeptTree } from '@/api/dept'
import { getLoginLogs } from '@/api/log'
import { User, UserFilled, Menu, OfficeBuilding } from '@element-plus/icons-vue'

const userStore = useUserStore()

// 问候语
const hour = new Date().getHours()
const greeting = computed(() => {
  if (hour < 6) return '夜深了'
  if (hour < 9) return '早上好'
  if (hour < 12) return '上午好'
  if (hour < 14) return '中午好'
  if (hour < 18) return '下午好'
  return '晚上好'
})

// 日期
const today = computed(() => {
  const d = new Date()
  return `${d.getFullYear()}年${d.getMonth() + 1}月${d.getDate()}日 星期${'日一二三四五六'[d.getDay()]}`
})

// 统计
const stats = ref({ userCount: 0, roleCount: 0, menuCount: 0, deptCount: 0 })
const loginLogs = ref([])

const statCards = computed(() => [
  { label: '用户总数', value: stats.value.userCount, trend: '较昨日 ↑12%', trendUp: true, color: '#165DFF', bg: '#E8F3FF', icon: 'User' },
  { label: '角色总数', value: stats.value.roleCount, trend: '较昨日 ↑5%', trendUp: true, color: '#00B42A', bg: '#E8FFEA', icon: 'UserFilled' },
  { label: '菜单总数', value: stats.value.menuCount, trend: '与昨日持平', trendUp: true, color: '#FF7D00', bg: '#FFF7E8', icon: 'Menu' },
  { label: '部门总数', value: stats.value.deptCount, trend: '与昨日持平', trendUp: true, color: '#F53F3F', bg: '#FFECE8', icon: 'OfficeBuilding' }
])

const quickActions = [
  { label: '新增用户', icon: 'User', color: '#165DFF', bg: '#E8F3FF', to: '/users' },
  { label: '新增角色', icon: 'UserFilled', color: '#00B42A', bg: '#E8FFEA', to: '/roles' },
  { label: '新增部门', icon: 'OfficeBuilding', color: '#FF7D00', bg: '#FFF7E8', to: '/depts' },
  { label: '菜单管理', icon: 'Menu', color: '#F53F3F', bg: '#FFECE8', to: '/permissions' },
  { label: '操作日志', icon: 'Tickets', color: '#14C9C9', bg: '#E8FFFB', to: '/logs/operation' },
  { label: '登录日志', icon: 'Notebook', color: '#7B61FF', bg: '#F3F0FF', to: '/logs/login' }
]

function countTree(tree) {
  let count = 0
  for (const node of tree) {
    count++
    if (node.children?.length > 0) count += countTree(node.children)
  }
  return count
}

onMounted(async () => {
  try {
    const [userRes, roleRes, permRes, deptRes, logRes] = await Promise.all([
      getUserList({ page: 1, pageSize: 1 }),
      getRoleList({ page: 1, pageSize: 1 }),
      getPermissionTree(),
      getDeptTree(),
      getLoginLogs({ page: 1, pageSize: 8 })
    ])
    stats.value.userCount = userRes.data.total || 0
    stats.value.roleCount = roleRes.data.total || 0
    stats.value.menuCount = countTree(permRes.data)
    stats.value.deptCount = countTree(deptRes.data)
    loginLogs.value = logRes.data.records || []
  } catch (e) { /* ignore */ }
})
</script>

<style scoped>
.dashboard { display: flex; flex-direction: column; gap: 16px; }

/* ===== 欢迎横幅 ===== */
.welcome-banner {
  background: linear-gradient(135deg, #165DFF 0%, #4080FF 100%);
  border-radius: var(--radius-lg);
  padding: 24px 32px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #fff;
  position: relative;
  overflow: hidden;
}
.welcome-text h2 { font-size: 20px; font-weight: 600; margin-bottom: 6px; }
.welcome-text p { font-size: 14px; opacity: 0.8; }
.welcome-decoration { position: absolute; right: 0; top: 0; bottom: 0; width: 200px; }
.deco-circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255,255,255,0.1);
}
.deco-circle.d1 { width: 140px; height: 140px; top: -30px; right: -30px; }
.deco-circle.d2 { width: 80px; height: 80px; bottom: -20px; right: 60px; }
.deco-circle.d3 { width: 50px; height: 50px; top: 50%; right: 80px; }

/* ===== 统计卡片 ===== */
.stat-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; }
.stat-card {
  background: var(--color-bg-white);
  border-radius: var(--radius-md);
  display: flex;
  overflow: hidden;
  box-shadow: var(--shadow-sm);
  transition: box-shadow var(--transition-fast);
}
.stat-card:hover { box-shadow: var(--shadow-md); }
.stat-bar { width: 4px; flex-shrink: 0; }
.stat-body { flex: 1; padding: 20px; display: flex; justify-content: space-between; align-items: center; }
.stat-info { display: flex; flex-direction: column; gap: 4px; }
.stat-label { font-size: 13px; color: var(--color-text-secondary); }
.stat-value { font-size: 28px; font-weight: 700; color: var(--color-text-primary); line-height: 1.2; }
.stat-trend { font-size: 11px; color: var(--color-text-placeholder); display: flex; align-items: center; gap: 2px; }
.stat-trend.up { color: var(--color-success); }
.stat-trend.down { color: var(--color-danger); }
.stat-icon-box {
  width: 48px; height: 48px; border-radius: var(--radius-lg);
  display: flex; align-items: center; justify-content: center;
}

/* ===== 快捷操作 ===== */
.quick-actions { display: flex; gap: 12px; }
.quick-link { text-decoration: none; flex: 1; }
.quick-item {
  background: var(--color-bg-white);
  border-radius: var(--radius-md);
  padding: 16px 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  box-shadow: var(--shadow-sm);
  transition: all var(--transition-fast);
  font-size: 13px;
  color: var(--color-text-regular);
}
.quick-item:hover { box-shadow: var(--shadow-md); transform: translateY(-2px); color: var(--color-primary); }
.quick-icon {
  width: 36px; height: 36px; border-radius: var(--radius-md);
  display: flex; align-items: center; justify-content: center;
}

/* ===== 下方布局 ===== */
.dashboard-grid { display: grid; grid-template-columns: 1.6fr 1fr; gap: 16px; }
.dash-card { background: var(--color-bg-white); border-radius: var(--radius-md); padding: 20px; box-shadow: var(--shadow-sm); }
.dash-card-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.dash-card-title { font-size: 16px; font-weight: 600; color: var(--color-text-primary); }
.view-all { font-size: 13px; color: var(--color-primary); cursor: pointer; }
.view-all:hover { color: var(--color-primary-hover); }
.compact-table :deep(.el-table__cell) { padding: 8px 0; }

/* 系统信息 */
.sys-info-list { display: flex; flex-direction: column; gap: 2px; }
.sys-info-item {
  display: flex; justify-content: space-between; align-items: center;
  padding: 10px 0; border-bottom: 1px solid var(--color-border-light);
  font-size: 13px;
}
.sys-info-item:last-child { border-bottom: none; }
.sys-label { color: var(--color-text-secondary); }
.sys-val { color: var(--color-text-primary); }

/* 帮助文档 */
.help-links { display: flex; flex-direction: column; gap: 2px; }
.help-item {
  display: flex; align-items: center; gap: 8px; padding: 10px 0;
  font-size: 13px; color: var(--color-text-regular);
  border-bottom: 1px solid var(--color-border-light);
  cursor: pointer; transition: color var(--transition-fast);
}
.help-item:last-child { border-bottom: none; }
.help-item:hover { color: var(--color-primary); }

/* ===== 响应式 ===== */
@media (max-width: 1199px) {
  .stat-grid { grid-template-columns: repeat(2, 1fr); }
  .dashboard-grid { grid-template-columns: 1fr; }
  .quick-actions { flex-wrap: wrap; }
  .quick-link { flex: 0 0 calc(33.333% - 8px); }
}
@media (max-width: 767px) {
  .stat-grid { grid-template-columns: 1fr; }
  .quick-link { flex: 0 0 calc(50% - 6px); }
  .welcome-banner { padding: 20px; }
  .welcome-text h2 { font-size: 17px; }
}
</style>
