<template>
  <div class="app-shell">
    <!-- ===== 侧边栏 ===== -->
    <aside class="app-sidebar" :class="{ collapsed: isCollapsed }">
      <!-- Logo 区域 -->
      <div class="sidebar-logo" @click="router.push('/')">
        <div class="logo-icon">
          <span>I</span>
        </div>
        <transition name="fade">
          <span v-show="!isCollapsed" class="logo-text">IAM Manage</span>
        </transition>
      </div>

      <!-- 菜单 -->
      <el-scrollbar class="sidebar-menu-wrap">
        <el-menu
          :default-active="activeMenu"
          :collapse="isCollapsed"
          :collapse-transition="false"
          :unique-opened="true"
          router
          class="sidebar-menu"
          background-color="transparent"
        >
          <template v-for="menu in menuList" :key="menu.id">
            <!-- 叶子菜单 -->
            <el-menu-item v-if="!menu.children || menu.children.length === 0" :index="menu.path">
              <el-icon><component :is="menu.icon" /></el-icon>
              <template #title>
                <span class="menu-title">{{ menu.name }}</span>
              </template>
            </el-menu-item>
            <!-- 有子菜单 -->
            <el-sub-menu v-else :index="String(menu.id)">
              <template #title>
                <el-icon><component :is="menu.icon" /></el-icon>
                <span class="menu-title">{{ menu.name }}</span>
              </template>
              <el-menu-item
                v-for="child in menu.children"
                :key="child.id"
                :index="child.path"
              >
                <span class="menu-title">{{ child.name }}</span>
              </el-menu-item>
            </el-sub-menu>
          </template>
        </el-menu>
      </el-scrollbar>

      <!-- 折叠按钮 -->
      <div class="sidebar-collapse-btn" @click="toggleSidebar">
        <el-icon :size="16"><Fold v-if="!isCollapsed" /><Expand v-else /></el-icon>
      </div>
    </aside>

    <!-- ===== 主体区域 ===== -->
    <div class="app-main-wrap">
      <!-- Header -->
      <header class="app-header">
        <div class="header-left">
          <!-- 面包屑 -->
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">
              <el-icon><HomeFilled /></el-icon>
            </el-breadcrumb-item>
            <el-breadcrumb-item v-if="currentTitle">{{ currentTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="header-right">
          <!-- 全局搜索图标 -->
          <div class="header-icon-btn" title="搜索">
            <el-icon :size="18"><Search /></el-icon>
          </div>

          <!-- 全屏切换 -->
          <div class="header-icon-btn" title="全屏" @click="toggleFullscreen">
            <el-icon :size="18"><FullScreen /></el-icon>
          </div>

          <!-- 通知 -->
          <el-badge :value="3" :max="99" class="header-icon-badge">
            <div class="header-icon-btn" title="通知">
              <el-icon :size="18"><Bell /></el-icon>
            </div>
          </el-badge>

          <!-- 用户 -->
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="header-user">
              <el-avatar :size="32" :icon="UserFilled" />
              <span class="user-name">{{ userStore.nickname || userStore.username }}</span>
              <el-icon :size="12"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item command="password">
                  <el-icon><Lock /></el-icon>修改密码
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <!-- 页签导航 -->
      <div class="tags-view">
        <el-scrollbar>
          <div class="tags-wrap">
            <div
              v-for="tag in visitedViews"
              :key="tag.path"
              class="tags-item"
              :class="{ active: route.path === tag.path }"
              @click="router.push(tag.path)"
            >
              <span>{{ tag.title }}</span>
              <el-icon
                v-if="visitedViews.length > 1"
                :size="12"
                class="tags-close"
                @click.stop="closeTag(tag)"
              ><Close /></el-icon>
            </div>
          </div>
        </el-scrollbar>
        <div class="tags-actions">
          <el-dropdown trigger="click" @command="closeTagByCmd">
            <div class="header-icon-btn">
              <el-icon :size="14"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="current">关闭当前</el-dropdown-item>
                <el-dropdown-item command="others">关闭其他</el-dropdown-item>
                <el-dropdown-item command="all">关闭全部</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>

      <!-- 内容区 -->
      <main class="app-main">
        <router-view v-slot="{ Component }">
          <transition name="page-fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>

      <!-- 页脚 -->
      <footer class="app-footer">
        Copyright &copy; {{ new Date().getFullYear() }} IAM Manage. All rights reserved.
      </footer>
    </div>

    <!-- ===== 个人中心对话框 ===== -->
    <el-dialog v-model="profileVisible" title="个人中心" width="480px">
      <el-form :model="profileForm" label-width="80px">
        <el-form-item label="用户名">
          <el-input v-model="profileForm.username" disabled />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="profileForm.nickname" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="profileForm.email" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="profileForm.phone" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="profileVisible = false">取消</el-button>
        <el-button type="primary" @click="saveProfile">保存</el-button>
      </template>
    </el-dialog>

    <!-- ===== 修改密码对话框 ===== -->
    <el-dialog v-model="passwordVisible" title="修改密码" width="450px">
      <el-form ref="passwordFormRef" :model="passwordForm" label-width="100px">
        <el-form-item label="旧密码" prop="oldPassword"
          :rules="[{ required: true, message: '请输入旧密码' }]">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword"
          :rules="[{ required: true, message: '请输入新密码' }, { min: 6, max: 32, message: '密码长度为6-32个字符' }]">
          <el-input v-model="passwordForm.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword"
          :rules="[{ required: true, message: '请确认新密码' }, { validator: validateConfirmPassword, trigger: 'blur' }]">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passwordVisible = false">取消</el-button>
        <el-button type="primary" @click="savePassword">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { useAppStore } from '@/store/app'
import { updateProfile, changePassword } from '@/api/user'
import { UserFilled } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const appStore = useAppStore()

const isCollapsed = computed(() => appStore.sidebarCollapsed)
const activeMenu = computed(() => route.path)
const currentTitle = computed(() => route.meta?.title || '')
const menuList = computed(() => userStore.menus)

// --- 页签导航 ---
const visitedViews = ref([])

function addView() {
  if (!route.meta?.title) return
  const exist = visitedViews.value.find(v => v.path === route.path)
  if (!exist) {
    visitedViews.value.push({ path: route.path, title: route.meta.title })
  }
}

watch(() => route.path, addView, { immediate: true })

function closeTag(view) {
  const idx = visitedViews.value.findIndex(v => v.path === view.path)
  if (idx === -1) return
  visitedViews.value.splice(idx, 1)
  // 如果关闭的是当前页，跳转到最后一个
  if (route.path === view.path) {
    const last = visitedViews.value[idx - 1] || visitedViews.value[0]
    if (last) router.push(last.path)
  }
}

function closeTagByCmd(cmd) {
  switch (cmd) {
    case 'current':
      closeTag({ path: route.path })
      break
    case 'others':
      visitedViews.value = visitedViews.value.filter(v => v.path === route.path)
      break
    case 'all':
      visitedViews.value = visitedViews.value.filter(v => v.path === '/dashboard')
      router.push('/dashboard')
      break
  }
}

// --- 全屏 ---
function toggleFullscreen() {
  if (document.fullscreenElement) {
    document.exitFullscreen()
  } else {
    document.documentElement.requestFullscreen()
  }
}

// --- 侧边栏 ---
function toggleSidebar() {
  appStore.toggleSidebar()
}

// --- 用户操作 ---
function handleCommand(cmd) {
  switch (cmd) {
    case 'profile': openProfile(); break
    case 'password': openPassword(); break
    case 'logout': handleLogout(); break
  }
}

// --- 个人中心 ---
const profileVisible = ref(false)
const profileForm = reactive({ username: '', nickname: '', email: '', phone: '' })

function openProfile() {
  profileForm.username = userStore.username
  profileForm.nickname = userStore.nickname || ''
  profileForm.email = userStore.email || ''
  profileForm.phone = userStore.phone || ''
  profileVisible.value = true
}

async function saveProfile() {
  try {
    await updateProfile(profileForm)
    ElMessage.success('更新成功')
    profileVisible.value = false
    await userStore.fetchUserInfo()
  } catch (e) { /* handled */ }
}

// --- 修改密码 ---
const passwordVisible = ref(false)
const passwordFormRef = ref(null)
const passwordForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })

function openPassword() {
  passwordForm.oldPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
  passwordVisible.value = true
}

function validateConfirmPassword(rule, value, callback) {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

async function savePassword() {
  const valid = await passwordFormRef.value?.validate().catch(() => false)
  if (!valid) return
  try {
    await changePassword({ oldPassword: passwordForm.oldPassword, newPassword: passwordForm.newPassword })
    ElMessage.success('密码修改成功，请重新登录')
    passwordVisible.value = false
    await userStore.logout()
    router.push('/login')
  } catch (e) { /* handled */ }
}

// --- 退出 ---
async function handleLogout() {
  await userStore.logout()
  router.push('/login')
}

// --- 初始化 ---
onMounted(async () => {
  if (userStore.token && !userStore.username) {
    await userStore.fetchUserInfo()
  }
})
</script>

<style scoped>
/* ==================== 整体壳 ==================== */
.app-shell {
  display: flex;
  height: 100vh;
  overflow: hidden;
}

/* ==================== 侧边栏 ==================== */
.app-sidebar {
  width: var(--sidebar-width);
  background: var(--color-bg-white);
  border-right: 1px solid var(--color-border);
  display: flex;
  flex-direction: column;
  transition: width var(--transition-normal);
  flex-shrink: 0;
  z-index: 100;
}
.app-sidebar.collapsed {
  width: var(--sidebar-collapsed-width);
}

/* Logo */
.sidebar-logo {
  height: 64px;
  display: flex;
  align-items: center;
  padding: 0 var(--spacing-md);
  cursor: pointer;
  border-bottom: 1px solid var(--color-border-light);
  gap: var(--spacing-sm);
  flex-shrink: 0;
  overflow: hidden;
}
.logo-icon {
  width: 32px;
  height: 32px;
  border-radius: var(--radius-md);
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-light));
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.logo-icon span {
  color: #fff;
  font-size: 16px;
  font-weight: 700;
}
.logo-text {
  font-size: var(--font-size-md);
  font-weight: 700;
  color: var(--color-text-primary);
  white-space: nowrap;
}

/* 菜单区域 */
.sidebar-menu-wrap {
  flex: 1;
  overflow: hidden;
}
.sidebar-menu {
  border-right: none !important;
}
.sidebar-menu .el-menu-item,
.sidebar-menu :deep(.el-sub-menu__title) {
  height: 44px;
  line-height: 44px;
  margin: 2px 8px;
  border-radius: var(--radius-md);
  color: var(--color-text-regular);
  font-size: var(--font-size-base);
}
.sidebar-menu .el-menu-item.is-active {
  background: var(--color-primary-bg) !important;
  color: var(--color-primary) !important;
  font-weight: 600;
}
.sidebar-menu .el-menu-item.is-active::before {
  display: none;
}
.sidebar-menu .el-sub-menu .el-menu-item {
  padding-left: 52px !important;
}
.menu-title {
  font-size: var(--font-size-base);
}

/* 折叠按钮 */
.sidebar-collapse-btn {
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  color: var(--color-text-secondary);
  border-top: 1px solid var(--color-border-light);
  transition: color var(--transition-fast);
}
.sidebar-collapse-btn:hover {
  color: var(--color-primary);
  background: var(--color-bg-hover);
}

/* ==================== 主体 ==================== */
.app-main-wrap {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  min-width: 0;
}

/* ==================== Header ==================== */
.app-header {
  height: 64px;
  background: var(--color-bg-white);
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px var(--spacing-lg);
  flex-shrink: 0;
}
.header-left {
  display: flex;
  align-items: center;
}
.header-right {
  display: flex;
  align-items: center;
  gap: 4px;
}

/* Header 图标按钮 */
.header-icon-btn {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--radius-sm);
  cursor: pointer;
  color: var(--color-text-secondary);
  transition: all var(--transition-fast);
}
.header-icon-btn:hover {
  background: var(--color-bg-hover);
  color: var(--color-text-primary);
}
.header-icon-badge {
  line-height: 1;
}

/* 用户区域 */
.header-user {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  cursor: pointer;
  padding: 4px 8px 4px 4px;
  border-radius: var(--radius-md);
  transition: background var(--transition-fast);
  margin-left: 4px;
}
.header-user:hover {
  background: var(--color-bg-hover);
}
.user-name {
  font-size: var(--font-size-base);
  color: var(--color-text-primary);
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* ==================== 页签导航 ==================== */
.tags-view {
  min-height: var(--tags-height);
  background: var(--color-bg-white);
  box-shadow: 0 1px 2px rgba(0,0,0,0.04);
  display: flex;
  align-items: center;
  flex-shrink: 0;
  padding: 6px var(--spacing-sm);
}
.tags-view :deep(.el-scrollbar__view) {
  display: flex;
  align-items: center;
}
.tags-wrap {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 0 4px;
}
.tags-item {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 5px 10px;
  border-radius: var(--radius-sm);
  font-size: var(--font-size-xs);
  color: var(--color-text-secondary);
  cursor: pointer;
  white-space: nowrap;
  border: 1px solid transparent;
  transition: all var(--transition-fast);
  user-select: none;
}
.tags-item:hover {
  color: var(--color-text-primary);
  background: var(--color-bg-hover);
}
.tags-item.active {
  color: var(--color-primary);
  background: var(--color-primary-bg);
  border-color: var(--color-primary-lighter);
}
.tags-close {
  border-radius: 50%;
  padding: 1px;
  transition: all var(--transition-fast);
}
.tags-close:hover {
  background: var(--color-fill-3);
  color: var(--color-text-primary);
}
.tags-actions {
  flex-shrink: 0;
  margin-left: auto;
}

/* ==================== 内容区 ==================== */
.app-main {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  padding: var(--spacing-md);
  background: var(--color-bg-page);
}

/* ==================== 页脚 ==================== */
.app-footer {
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: var(--font-size-xs);
  color: var(--color-text-placeholder);
  flex-shrink: 0;
  background: var(--color-bg-white);
  border-top: 1px solid var(--color-border-light);
}

/* ==================== 过渡动画 ==================== */
.page-fade-enter-active,
.page-fade-leave-active {
  transition: opacity 0.2s ease, transform 0.2s ease;
}
.page-fade-enter-from {
  opacity: 0;
  transform: translateY(8px);
}
.page-fade-leave-to {
  opacity: 0;
  transform: translateY(-8px);
}
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* ==================== 响应式 ==================== */
@media (max-width: 767px) {
  .app-sidebar:not(.collapsed) {
    width: var(--sidebar-collapsed-width);
  }
  .header-right .header-icon-btn {
    display: none;
  }
  .header-right .header-icon-badge {
    display: none;
  }
  .app-header {
    padding: 0 var(--spacing-md);
  }
  .app-main {
    padding: var(--spacing-sm);
  }
  .user-name {
    display: none;
  }
}
</style>
