

<template>
  <div class="login-container">
    <div class="login-card">
      <div class="login-header">
        <div class="login-logo">
          <el-icon :size="40" color="#409EFF"><Calendar /></el-icon>
        </div>
        <h2 class="login-title">ScheduleCopilot</h2>
        <p class="login-subtitle">?/p>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" class="login-form" @keyup.enter="handleLogin">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="? :prefix-icon="User" size="large" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="Password" :prefix-icon="Lock" show-password size="large" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" :loading="loading" class="login-btn" @click="handleLogin">
            {{ loading ? 'Logging in...' : '?? }}
          </el-button>
        </el-form-item>
      </el-form>

      <div class="login-tips">
        <p>dmin / 123456</p>
      </div>

      <div class="register-link">
        <span>Don't have an account?</span>
        <router-link to="/register">Register now</router-link>
      </div>
    </div>

    <div class="login-footer">
      <p>&copy; 2026 ScheduleCopilot. All rights reserved.</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Calendar } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { authApi } from '@/api/auth'
import type { FormInstance, FormRules } from 'element-plus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive({ username: '', password: '' })

const rules: FormRules = {
  username: [{ required: true, message: '', trigger: 'blur' }],
  password: [{ required: true, message: '?, trigger: 'blur' }],
}

async function handleLogin() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    const res = await authApi.login({ username: form.username, password: form.password })
    userStore.setToken(res.token)
    userStore.setUserInfo({ id: res.userId, username: res.username, email: res.email, avatar: '' })
    const redirect = (route.query.redirect as string) || '/'
    router.push(redirect)
    ElMessage.success('')
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || error.message || '')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped lang="scss">
.login-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  position: relative;
}

.login-card {
  width: 400px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
  padding: 40px;
  animation: cardIn 0.5s ease;
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
  .login-logo { margin-bottom: 16px; }
  .login-title { font-size: 24px; font-weight: 600; color: #303133; margin-bottom: 8px; }
  .login-subtitle { font-size: 14px; color: #909399; }
}

.login-form .login-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
  letter-spacing: 2px;
  border-radius: 8px;
}

.login-tips {
  text-align: center;
  margin-top: 16px;
  p { font-size: 12px; color: #c0c4cc; }
}

.register-link {
  text-align: center;
  margin-top: 12px;
  span { font-size: 13px; color: #909399; }
  a { font-size: 13px; color: #409EFF; text-decoration: none; }
  a:hover { text-decoration: underline; }
}

.login-footer {
  position: absolute;
  bottom: 20px;
  left: 0;
  right: 0;
  text-align: center;
  p { font-size: 12px; color: rgba(255, 255, 255, 0.6); }
}

@keyframes cardIn {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>


