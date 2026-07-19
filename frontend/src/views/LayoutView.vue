

<template>
  <el-container class="layout-container">
    
    <el-aside width="220px" class="layout-aside">
      <div class="logo-area">
        <el-icon :size="28" color="#409EFF"><Calendar /></el-icon>
        <span class="logo-text">ScheduleCopilot</span>
      </div>
      <el-menu
        :default-active="route.path"
        :router="true"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
      >
        <el-menu-item index="/dashboard">
          <el-icon><DataLine /></el-icon><span>Dashboard</span>
        </el-menu-item>
        <el-menu-item index="/calendar">
          <el-icon><Calendar /></el-icon><span>Calendar</span>
        </el-menu-item>
        <el-menu-item index="/events">
          <el-icon><List /></el-icon><span>Events</span>
        </el-menu-item>
        <el-menu-item index="/ai-assistant">
          <el-icon><ChatDotRound /></el-icon><span>AI Assistant</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="layout-header">
        <div class="header-left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">Home</el-breadcrumb-item>
            <el-breadcrumb-item>{{ route.meta?.title as string }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <NotificationPopover />
          <el-dropdown trigger="click" @command="handleDropdownCommand">
            <span class="user-profile">
              <el-avatar :size="32" icon="UserFilled" />
              <span class="username">{{ userStore.userInfo?.username || 'User' }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">Profile</el-dropdown-item>
                <el-dropdown-item command="logout" divided>?/el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="layout-main">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useEventStore } from '@/stores/event'
import {
  Calendar,
  DataLine,
  List,
  ChatDotRound,
  UserFilled,
  ArrowDown,
} from '@element-plus/icons-vue'
import NotificationPopover from '@/components/NotificationPopover.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const eventStore = useEventStore()

function handleDropdownCommand(command: string) {
  if (command === 'logout') {
    userStore.logout()
    router.push('/login')
  } else if (command === 'profile') {
    router.push('/profile')
  }
}
</script>

<style scoped lang="scss">
.layout-container { height: 100vh; }

.layout-aside {
  background-color: #304156;
  display: flex;
  flex-direction: column;
  overflow-y: auto;

  .logo-area {
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 10px;
    border-bottom: 1px solid rgba(255, 255, 255, 0.1);
    .logo-text { font-size: 18px; color: #fff; font-weight: 600; letter-spacing: 1px; }
  }

  .el-menu { border-right: none; }
  .el-menu-item.is-active { background-color: rgba(64, 158, 255, 0.1) !important; }
}

.layout-header {
  height: 60px !important;
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  position: relative;
  z-index: 100;

  .header-left { display: flex; align-items: center; }
  .header-right {
    display: flex;
    align-items: center;
    gap: 20px;

    .user-profile {
      display: flex;
      align-items: center;
      gap: 8px;
      cursor: pointer;
      .username { font-size: 14px; color: #333; }
    }
  }
}

.layout-main {
  background-color: #f0f2f5;
  padding: 20px;
  overflow-y: auto;
}

.fade-enter-active, .fade-leave-active { transition: opacity 0.25s ease; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
</style>

