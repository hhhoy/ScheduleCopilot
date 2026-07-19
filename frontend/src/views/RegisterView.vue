

<template>
  <div class="register-container">
    <div class="register-card">
      <div class="register-header">
        <div class="register-logo">
          <el-icon :size="40" color="#409EFF"><Calendar /></el-icon>
        </div>
        <h2 class="register-title">Create Account</h2>
        <p class="register-subtitle">Join ScheduleCopilot</p>
      </div>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        class="register-form"
        @keyup.enter="handleRegister"
      >
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="? :prefix-icon="User" size="large" />
        </el-form-item>
        <el-form-item prop="email">
          <el-input v-model="form.email" placeholder="" :prefix-icon="Message" size="large" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="Password (min 6 chars)" :prefix-icon="Lock" show-password size="large" />
        </el-form-item>
        <el-form-item prop="confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" placeholder="Confirm Password" :prefix-icon="Lock" show-password size="large" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" :loading="loading" class="register-btn" @click="handleRegister">
            {{ loading ? 'Registering...' : '?? }}
          </el-button>
        </el-form-item>
      </el-form>

      <div class="login-link">
        <span>?/span>
        <router-link to="/login">Login now</router-link>
      </div>
    </div>

    <div class="register-footer">
      <p>&copy; 2026 ScheduleCopilot. All rights reserved.</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Message } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'
import { authApi } from '@/api/auth'

const router = useRouter()
const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive({
  username: '',
  email: '',
  password: '',
  confirmPassword: '',
})

const rules: FormRules = {
  username: [
    { required: true, message: '', trigger: 'blur' },
    { min: 3, max: 20, message: ' 3-20 ?, trigger: 'blur' },
  ],
  email: [
    { required: true, message: '?, trigger: 'blur' },
    { type: 'email', message: '?, trigger: 'blur' },
  ],
  password: [
    { required: true, message: '?, trigger: 'blur' },
    { min: 6, max: 20, message: '?6-20 ?, trigger: 'blur' },
  ],
  confirmPassword: [
    { required: true, message: '?, trigger: 'blur' },
    {
      validator: (_rule: any, value: string, callback: any) => {
        if (value !== form.password) {
          callback(new Error('?))
        } else {
          callback()
        }
      },
      trigger: 'blur',
    },
  ],
}

async function handleRegister() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await authApi.register({
      username: form.username,
      email: form.email,
      password: form.password,
    })
    ElMessage.success('')
    router.push('/login')
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || error.message || '')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped lang="scss">
.register-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  position: relative;
}

.register-card {
  width: 420px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
  padding: 40px;
  animation: cardIn 0.5s ease;
}

.register-header {
  text-align: center;
  margin-bottom: 28px;
  .register-logo { margin-bottom: 16px; }
  .register-title { font-size: 24px; font-weight: 600; color: #303133; margin-bottom: 8px; }
  .register-subtitle { font-size: 14px; color: #909399; }
}

.register-form .register-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
  letter-spacing: 2px;
  border-radius: 8px;
}

.login-link {
  text-align: center;
  margin-top: 16px;
  span { font-size: 13px; color: #909399; }
  a { font-size: 13px; color: #409EFF; text-decoration: none; }
  a:hover { text-decoration: underline; }
}

.register-footer {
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

