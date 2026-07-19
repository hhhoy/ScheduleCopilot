// ==================== 文件路径：frontend/src/api/event.ts ====================

import request from '@/utils/request'
import type { AiSuggestRequest, AiSuggestion, EventQuery, EventStats, ScheduleEvent } from '@/types'

// ============================================================
//  日程事件 API
// ============================================================
export const eventApi = {
  /** 动态条件查询日程列表 */
  getEvents: (params: EventQuery) =>
    request.get<any, ScheduleEvent[]>('/events', { params }),

  /** 根据 ID 获取单个日程 */
  getEventById: (id: number) =>
    request.get<any, ScheduleEvent>(`/events/${id}`),

  /** 创建新日程 */
  createEvent: (data: Partial<ScheduleEvent>) =>
    request.post<any, ScheduleEvent>('/events', data),

  /** 更新日程 */
  updateEvent: (id: number, data: Partial<ScheduleEvent>) =>
    request.put<any, ScheduleEvent>(`/events/${id}`, data),

  /** 删除日程（逻辑删除） */
  deleteEvent: (id: number) =>
    request.delete<any, null>(`/events/${id}`),

  /** 批量标记完成 */
  batchComplete: (ids: number[]) =>
    request.post<any, null>('/events/batch/complete', ids),

  /** 获取日程统计数据 */
  getStats: (userId: number, startDate: string, endDate: string) =>
    request.get<any, EventStats>('/events/stats', {
      params: { userId, startDate, endDate },
    }),
}

// ============================================================
//  AI 分析 API
// ============================================================
export const aiApi = {
  /** AI 日程建议（完整版） */
  getSuggestion: (userId: number, data: AiSuggestRequest) =>
    request.post<any, AiSuggestion>(`/ai/suggest?userId=${userId}`, data),

  /** AI 日程建议（快速版 — 仅一句话） */
  quickSuggest: (userId: number, text: string) =>
    request.post<any, AiSuggestion>(
      `/ai/suggest/quick?userId=${userId}&text=${encodeURIComponent(text)}`,
    ),
}
