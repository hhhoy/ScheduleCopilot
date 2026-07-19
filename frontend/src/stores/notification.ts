import { defineStore } from 'pinia'
import { notificationApi } from '@/api/notification'
import { computed, ref } from 'vue'

export interface NotificationItem {
  id: number
  type: 'schedule' | 'reminder' | 'system' | 'ai_suggested'
  title: string
  content: string
  time: string
  read: boolean
  link?: string
  linkId?: number
  linkType?: string
}

export const useNotificationStore = defineStore('notification', () => {
  const notifications = ref<NotificationItem[]>([])

  const unreadCount = computed(() => notifications.value.filter((n) => !n.read).length)

  async function fetchNotifications() {
    try {
      const res = await notificationApi.getNotifications()
      notifications.value = res
    } catch (error) {
      console.error(':', error)
      notifications.value = [
        { id: -1, type: 'schedule', title: 'Meeting Reminder', content: 'Team meeting at 15:00', time: 'just now', read: false, link: '/calendar', linkType: 'schedule' },
        { id: -2, type: 'reminder', title: 'Overdue Task', content: 'Report is 2 days overdue', time: '1 hour ago', read: false, link: '/calendar', linkType: 'reminder' },
        { id: -3, type: 'schedule', title: 'Schedule Conflict', content: 'Meeting time overlaps', time: 'yesterday', read: true, link: '/events', linkType: 'schedule' },
        { id: -4, type: 'ai_suggested', title: 'AI Suggestion', content: '2 free slots recommended', time: 'yesterday', read: true, link: '/ai-assistant', linkType: 'ai_suggested' },
      ]
    }
  }
  function markAsRead(id: number) {
    const item = notifications.value.find((n) => n.id === id)
    if (item) item.read = true
  }

  function markAllAsRead() {
    notifications.value.forEach((n) => { n.read = true })
  }

  function deleteNotification(id: number) {
    notifications.value = notifications.value.filter((n) => n.id !== id)
  }

  return {
    notifications,
    unreadCount,
    fetchNotifications,
    markAsRead,
    markAllAsRead,
    deleteNotification,
  }
})