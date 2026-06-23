<template>
  <div class="login-shell">
    <!-- 左侧品牌区 -->
    <div class="login-banner">
      <div class="banner-content">
        <div class="banner-logo">
          <div class="banner-logo-icon">I</div>
          <h1>IAM Manage</h1>
        </div>
        <p class="banner-desc">企业级身份与访问管理系统</p>
        <ul class="banner-features">
          <li>
            <span class="dot"></span>
            <span>基于 RBAC 的精细化权限控制</span>
          </li>
          <li>
            <span class="dot"></span>
            <span>JWT 双令牌安全认证机制</span>
          </li>
          <li>
            <span class="dot"></span>
            <span>完整的操作审计与登录日志</span>
          </li>
          <li>
            <span class="dot"></span>
            <span>动态菜单与按钮级权限管控</span>
          </li>
        </ul>
      </div>
      <!-- 装饰圆 -->
      <div class="banner-circle c1"></div>
      <div class="banner-circle c2"></div>
      <div class="banner-circle c3"></div>
    </div>

    <!-- 右侧表单区 -->
    <div class="login-form-panel">
      <div class="form-card">
        <div class="form-header">
          <h2>欢迎登录</h2>
          <p>请输入您的账号信息</p>
        </div>

        <el-form
          ref="loginFormRef"
          :model="loginForm"
          :rules="rules"
          class="login-form"
          size="large"
          @keyup.enter="handleLogin"
        >
          <el-form-item prop="accountNo">
            <el-input
              v-model="loginForm.accountNo"
              placeholder="账号"
              :prefix-icon="User"
            />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="密码"
              :prefix-icon="Lock"
              show-password
            />
          </el-form-item>

          <div class="form-extra">
            <el-checkbox v-model="rememberMe">记住密码</el-checkbox>
            <a class="forgot-link">忘记密码？</a>
          </div>

          <el-form-item>
            <el-button
              type="primary"
              :loading="loading"
              class="login-btn"
              size="large"
              @click="handleLogin"
            >
              {{ loading ? '登录中...' : '登 录' }}
            </el-button>
          </el-form-item>
        </el-form>

        <div class="form-footer">
          <span>还没有账号？</span>
          <a class="register-link">立即注册</a>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { User, Lock } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const loginFormRef = ref(null)
const loading = ref(false)
const rememberMe = ref(false)

const loginForm = reactive({
  accountNo: 'admin',
  password: 'admin123'
})

const rules = {
  accountNo: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  const valid = await loginFormRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await userStore.login(loginForm)
    ElMessage.success('登录成功')
    router.push('/')
  } catch (e) {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
/* ==================== 整体 ==================== */
.login-shell {
  display: flex;
  height: 100vh;
  overflow: hidden;
}

/* ==================== 左侧品牌区 ==================== */
.login-banner {
  flex: 0 0 55%;
  background: linear-gradient(135deg, #165DFF 0%, #4080FF 40%, #94BFFF 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}
.banner-content {
  position: relative;
  z-index: 2;
  color: #fff;
  max-width: 460px;
  padding: 40px;
}
.banner-logo {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 12px;
}
.banner-logo-icon {
  width: 52px;
  height: 52px;
  border-radius: 14px;
  background: rgba(255,255,255,0.2);
  backdrop-filter: blur(10px);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26px;
  font-weight: 800;
  color: #fff;
}
.banner-logo h1 {
  font-size: 32px;
  font-weight: 700;
}
.banner-desc {
  font-size: 16px;
  opacity: 0.85;
  margin-bottom: 36px;
  line-height: 1.6;
}
.banner-features {
  list-style: none;
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.banner-features li {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 15px;
}
.dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: rgba(255,255,255,0.7);
  flex-shrink: 0;
}

/* 装饰圆 */
.banner-circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255,255,255,0.06);
}
.banner-circle.c1 {
  width: 400px;
  height: 400px;
  top: -120px;
  right: -80px;
}
.banner-circle.c2 {
  width: 260px;
  height: 260px;
  bottom: -60px;
  right: 120px;
}
.banner-circle.c3 {
  width: 160px;
  height: 160px;
  top: 50%;
  left: -40px;
}

/* ==================== 右侧表单区 ==================== */
.login-form-panel {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--color-bg-white);
  padding: 40px;
}
.form-card {
  width: 100%;
  max-width: 400px;
}
.form-header {
  margin-bottom: 36px;
}
.form-header h2 {
  font-size: 26px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin-bottom: 8px;
}
.form-header p {
  font-size: var(--font-size-base);
  color: var(--color-text-secondary);
}

/* 表单内部 */
.form-extra {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 18px;
  font-size: var(--font-size-sm);
}
.forgot-link {
  color: var(--color-primary);
  cursor: pointer;
}
.forgot-link:hover {
  color: var(--color-primary-hover);
}
.login-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
  letter-spacing: 4px;
}
.login-form .el-input__wrapper {
  box-shadow: 0 0 0 1px var(--color-border) inset;
}
.login-form .el-input__wrapper:hover {
  box-shadow: 0 0 0 1px var(--color-text-placeholder) inset;
}
.login-form .el-input.is-focus .el-input__wrapper {
  box-shadow: 0 0 0 1px var(--color-primary) inset;
}

/* 底部 */
.form-footer {
  text-align: center;
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
  margin-top: 24px;
}
.register-link {
  color: var(--color-primary);
  cursor: pointer;
  margin-left: 4px;
}
.register-link:hover {
  color: var(--color-primary-hover);
}

/* ==================== 响应式 ==================== */
@media (max-width: 767px) {
  .login-banner {
    display: none;
  }
  .login-form-panel {
    flex: 1 0 100%;
    padding: 24px;
  }
  .form-card {
    max-width: 100%;
  }
}
</style>
