// ==================== 文件路径：frontend/src/stores/event.ts ====================

import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import dayjs from 'dayjs'
import type { EventQuery, ScheduleEvent } from '@/types'
import { eventApi } from '@/api/event'

/**
 * 日程 Store（Composition API 风格）
 *
 * 管理日程列表的增删改查和过滤状态，
 * 操作后端后同步更新本地 events 数组保持 UI 即时响应。
 */
export const useEventStore = defineStore('event', () => {
  // ==================== State ====================

  /** 日程事件列表 */
  const events = ref<ScheduleEvent[]>([])

  /** 加载状态 */
  const loading = ref(false)

  /** 当前选中的日程 */
  const currentEvent = ref<ScheduleEvent | null>(null)

  // ==================== Getters ====================

  /** 今天的日程（按开始时间排序） */
  const todayEvents = computed(() => {
    const today = dayjs().format('YYYY-MM-DD')
    return events.value
      .filter((e) => e.eventDate === today)
      .sort((a, b) => {
        if (!a.startTime) return 1
        if (!b.startTime) return -1
        return a.startTime.localeCompare(b.startTime)
      })
  })

  /** 即将到来的日程（未完成的最近 5 条，按日期升序） */
  const upcomingEvents = computed(() => {
    const today = dayjs().format('YYYY-MM-DD')
    return events.value
      .filter((e) => !e.completed && e.eventDate >= today)
      .sort((a, b) => {
        // 先按日期排序
        const dateCmp = a.eventDate.localeCompare(b.eventDate)
        if (dateCmp !== 0) return dateCmp
        // 同一天按开始时间排序
        if (!a.startTime) return 1
        if (!b.startTime) return -1
        return a.startTime.localeCompare(b.startTime)
      })
      .slice(0, 5)
  })

  // ==================== Actions ====================

  /**
   * 获取日程列表（设置 loading 状态）
   */
  async function fetchEvents(params: EventQuery) {
    loading.value = true
    try {
      const res = await eventApi.getEvents(params)
      events.value = res
    } catch (error) {
      console.error('获取日程列表失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 创建日程（成功后追加到列表头部）
   */
  async function createEvent(data: Partial<ScheduleEvent>) {
    const newEvent = await eventApi.createEvent(data)
    events.value.unshift(newEvent)
    return newEvent
  }

  /**
   * 更新日程（成功后同步更新列表中的对应项）
   */
  async function updateEvent(id: number, data: Partial<ScheduleEvent>) {
    const updated = await eventApi.updateEvent(id, data)
    const index = events.value.findIndex((e) => e.id === id)
    if (index !== -1) {
      events.value[index] = { ...events.value[index], ...updated }
    }
    // 同步更新当前选中事件
    if (currentEvent.value?.id === id) {
      currentEvent.value = { ...currentEvent.value, ...updated }
    }
    return updated
  }

  /**
   * 删除日程（成功后从列表中移除）
   */
  async function deleteEvent(id: number) {
    await eventApi.deleteEvent(id)
    events.value = events.value.filter((e) => e.id !== id)
    if (currentEvent.value?.id === id) {
      currentEvent.value = null
    }
  }

  return {
    // state
    events,
    loading,
    currentEvent,
    // getters
    todayEvents,
    upcomingEvents,
    // actions
    fetchEvents,
    createEvent,
    updateEvent,
    deleteEvent,
  }
})
