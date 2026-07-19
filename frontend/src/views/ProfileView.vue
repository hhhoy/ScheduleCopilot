

<template>
  <div class="profile-container">
    <el-card class="profile-card" shadow="hover">
      <template #header>
        <div class="profile-header">
          <el-icon :size="24" color="#409EFF"><UserFilled /></el-icon>
          <span class="profile-title">Profile</span>
        </div>
      </template>

      
      <template v-if="!isEditing">
        <el-row :gutter="24">
          <el-col :span="8" class="avatar-col">
            <div class="avatar-section">
              <el-avatar :size="100" :src="avatarUrl || undefined" icon="UserFilled" class="profile-avatar" />
              <div class="user-name">{{ userStore.userInfo?.username || 'User' }}</div>
              <div class="user-role">?/div>
            </div>
          </el-col>
          <el-col :span="16">
            <el-descriptions :column="1" border size="large">
              <el-descriptions-item label="User?>{{ userStore.userInfo?.username || '-' }}</el-descriptions-item>
              <el-descriptions-item label="Email">{{ userStore.userInfo?.email || '-' }}</el-descriptions-item>
              <el-descriptions-item label="?>{{ profileData.phone || '-' }}</el-descriptions-item>
              <el-descriptions-item label="?><el-tag type="success" size="small">Online</el-tag></el-descriptions-item>
              <el-descriptions-item label="UserID">{{ userStore.userInfo?.id || '-' }}</el-descriptions-item>
            </el-descriptions>
            <div class="action-section">
              <el-button type="primary" :icon="Edit" @click="startEdit">Edit Profile</el-button>
              <el-button :icon="SwitchButton" @click="handleLogout">?/el-button>
            </div>
          </el-col>
        </el-row>
      </template>

      
      <template v-else>
        <el-form ref="formRef" :model="editForm" :rules="rules" label-width="100px" label-position="left">
          <el-row :gutter="24">
            <el-col :span="8" class="avatar-col">
              <div class="avatar-section">
                <el-upload :show-file-list="false" :before-upload="handleAvatarChange" accept="image/*">
                  <el-avatar :size="100" :src="avatarUrl || undefined" icon="UserFilled" class="profile-avatar edit-avatar" />
                </el-upload>
                <div class="avatar-hint"></div>
              </div>
            </el-col>
            <el-col :span="16">
              <el-form-item label="User? prop="username">
                <el-input v-model="editForm.username" placeholder="" />
              </el-form-item>
              <el-form-item label="Email" prop="email">
                <el-input v-model="editForm.email" placeholder="? />
              </el-form-item>
              <el-form-item label="? prop="phone">
                <el-input v-model="editForm.phone" placeholder="" maxlength="11" />
              </el-form-item>

              <el-divider>Change Password</el-divider>

              <el-form-item label="? prop="oldPassword">
                <el-input v-model="editForm.oldPassword" type="password" placeholder="? show-password />
              </el-form-item>
              <el-form-item label="? prop="newPassword">
                <el-input v-model="editForm.newPassword" type="password" placeholder="6" show-password />
              </el-form-item>
              <el-form-item label="Confirm Password" prop="confirmPassword">
                <el-input v-model="editForm.confirmPassword" type="password" placeholder="? show-password />
              </el-form-item>

              <div class="action-section">
                <el-button type="primary" :loading="saving" @click="handleSave">Save Changes</el-button>
                <el-button @click="cancelEdit">Cancel</el-button>
              </div>
            </el-col>
          </el-row>
        </el-form>
      </template>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { UserFilled, Edit, SwitchButton } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import type { FormInstance, FormRules } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref<FormInstance>()
const isEditing = ref(false)
const saving = ref(false)
const avatarUrl = ref('')

//  store ?const profileData = reactive({
  phone: '13800000001',
})

// 
const editForm = reactive({
  username: '',
  email: '',
  phone: '',
  oldPassword: '',
  newPassword: '',
  confirmPassword: '',
})

const rules: FormRules = {
  username: [
    { required: true, message: '', trigger: 'blur' },
    { min: 2, max: 20, message: 'User 2-20 ?, trigger: 'blur' },
  ],
  email: [
    { required: true, message: '?, trigger: 'blur' },
    { type: 'email', message: 'Email', trigger: 'blur' },
  ],
  phone: [
    { pattern: /^1\d{10}$/, message: '?, trigger: 'blur' },
  ],
  newPassword: [
    { min: 6, message: ' 6 ?, trigger: 'blur' },
  ],
  confirmPassword: [
    {
      validator: (_rule: any, value: string, callback: any) => {
        if (editForm.newPassword && value !== editForm.newPassword) {
          callback(new Error('?))
        } else {
          callback()
        }
      },
      trigger: 'blur',
    },
  ],
}

function startEdit() {
  editForm.username = userStore.userInfo?.username || ''
  editForm.email = userStore.userInfo?.email || ''
  editForm.phone = profileData.phone
  editForm.oldPassword = ''
  editForm.newPassword = ''
  editForm.confirmPassword = ''
  isEditing.value = true
}

function cancelEdit() {
  isEditing.value = false
  formRef.value?.resetFields()
}

async function handleSave() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  saving.value = true
  try {
    // ?store?API?    userStore.setUserInfo({
      id: userStore.userInfo?.id || 1,
      username: editForm.username,
      email: editForm.email,
      avatar: avatarUrl.value || undefined,
    })
    profileData.phone = editForm.phone
    isEditing.value = false
    ElMessage.success('')
  } catch {
    ElMessage.error('')
  } finally {
    saving.value = false
  }
}

function handleAvatarChange(file: File): boolean {
  const reader = new FileReader()
  reader.onload = () => {
    avatarUrl.value = reader.result as string
  }
  reader.readAsDataURL(file)
  ElMessage.success('?)
  return false
}

function handleLogout() {
  userStore.logout()
  router.push('/login')
  ElMessage.success('?)
}
</script>

<style scoped lang="scss">
.profile-container {
  min-height: calc(100vh - 140px);
  display: flex;
  justify-content: center;
  padding-top: 40px;
}

.profile-card {
  width: 100%;
  max-width: 700px;
  border-radius: 12px;
  :deep(.el-card__header) { padding: 14px 20px; border-bottom-color: #f0f0f0; }
}

.profile-header {
  display: flex;
  align-items: center;
  gap: 10px;
}

.profile-title { font-size: 16px; font-weight: 600; color: #303133; }
.avatar-col { display: flex; justify-content: center; }

.avatar-section {
  text-align: center;
  padding: 20px 0;
  .profile-avatar { background: linear-gradient(135deg, #667eea, #764ba2) !important; margin-bottom: 12px; }
  .edit-avatar { cursor: pointer; transition: opacity 0.2s; }
  .edit-avatar:hover { opacity: 0.8; }
  .user-name { font-size: 18px; font-weight: 600; color: #303133; margin-bottom: 4px; }
  .user-role { font-size: 13px; color: #909399; }
  .avatar-hint { font-size: 12px; color: #909399; margin-top: 4px; cursor: pointer; }
}

.action-section { margin-top: 20px; display: flex; gap: 12px; }

:deep(.el-divider__text) { font-size: 13px; color: #909399; }
</style>

