
<template>
  <el-popover placement="bottom-end" :width="360" trigger="click" popper-class="notification-popover">
    <template #reference>
      <el-badge :value="store.unreadCount" :hidden="store.unreadCount === 0" class="notification-badge">
        <el-icon :size="20" class="header-icon"><Bell /></el-icon>
      </el-badge>
    </template>
    <div class="notification-panel">
      <div class="notif-header">
        <span class="notif-title"></span>
        <el-button text size="small" @click="store.markAllAsRead()" v-if="store.unreadCount > 0">
          
        </el-button>
      </div>
      <div class="notif-list" v-if="store.notifications.length > 0">
        <div
          v-for="item in store.notifications"
          :key="item.id"
          class="notif-item"
          :class="{ unread: !item.read }"
          @click="handleNotificationClick(item)"
        >
          <el-icon :size="18" :color="typeColor(item.type)" class="notif-icon">
            <AlarmClock v-if="item.type === 'schedule'" />
            <Bell v-if="item.type === 'reminder'" />
            <InfoFilled v-if="item.type === 'system'" />
          </el-icon>
          <div class="notif-body">
            <div class="notif-item-title">{{ item.title }}</div>
            <div class="notif-content">{{ item.content }}</div>
            <div class="notif-time">{{ item.time }}</div>
          </div>
          <el-button text size="small" class="notif-delete" @click.stop="store.deleteNotification(item.id)">
            <el-icon><Close /></el-icon>
          </el-button>
        </div>
      </div>
      <el-empty v-else description="" :image-size="60" />
    </div>
  </el-popover>
</template>

<script setup lang="ts">
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Bell, AlarmClock, InfoFilled, Close } from '@element-plus/icons-vue'
import { useNotificationStore, type NotificationItem } from '@/stores/notification'

const store = useNotificationStore()
const router = useRouter()

onMounted(() => {
  store.fetchNotifications()
})


function handleNotificationClick(item: NotificationItem) {
  store.markAsRead(item.id)
  if (item.link) {
    const query = item.linkId ? `?eventId=${item.linkId}` : ''
    router.push(item.link + query)
  }
}

function typeColor(type: string): string {
  switch (type) {
    case 'schedule': return '#409EFF'
    case 'reminder': return '#E6A23C'
    case 'system': return '#67C23A'
    default: return '#909399'
  }
}
</script>

<style scoped lang="scss">
.notification-badge {
  cursor: pointer;
  .header-icon {
    color: #606266;
    transition: color 0.2s;
    &:hover { color: #409eff; }
  }
}

.notification-panel {
  .notif-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding-bottom: 8px;
    border-bottom: 1px solid #f0f0f0;
    .notif-title { font-size: 14px; font-weight: 600; color: #303133; }
  }
  .notif-list {
    max-height: 360px;
    overflow-y: auto;
    margin: 0 -12px;
    .notif-item {
      display: flex;
      gap: 10px;
      padding: 10px 12px;
      cursor: pointer;
      transition: background 0.2s;
      position: relative;
      &.unread { background: #ecf5ff; }
      &:hover { background: #f5f7fa; }
      .notif-icon { margin-top: 2px; flex-shrink: 0; }
      .notif-body { flex: 1; min-width: 0; }
      .notif-item-title {
        font-size: 13px; font-weight: 600; color: #303133;
        margin-bottom: 2px;
      }
      .notif-content { font-size: 12px; color: #606266; line-height: 1.4; }
      .notif-time { font-size: 11px; color: #c0c4cc; margin-top: 4px; }
      .notif-delete {
        opacity: 0;
        transition: opacity 0.2s;
        flex-shrink: 0;
      }
      &:hover .notif-delete { opacity: 1; }
    }
  }
}
</style>

<style lang="scss">
.notification-popover {
  padding: 12px !important;
}
</style>

