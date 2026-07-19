// ==================== 文件路径：frontend/src/types/index.ts ====================

// ============================================================
//  类型定义 — 与后端实体/DTO一一对应
// ============================================================

/** 日程事件 */
export interface ScheduleEvent {
  id?: number
  userId: number
  title: string
  description?: string
  eventType?: string  // meeting | task | reminder | personal | work | ai_suggested
  eventDate: string   // ISO 日期 "2026-07-15"
  startTime?: string  // ISO 时间 "09:00:00"
  endTime?: string    // ISO 时间 "10:00:00"
  allDay?: boolean
  priority?: number   // 1-低 2-中 3-高 4-紧急
  location?: string
  completed?: boolean
  repeatRule?: string   // JSON 字符串
  tags?: string         // 逗号分隔
  aiAnalysis?: string
  aiSuggestedTime?: string
  aiGenerated?: boolean
  createTime?: string
  updateTime?: string
}

/** 日程查询参数 */
export interface EventQuery {
  userId?: number
  startDate?: string
  endDate?: string
  eventType?: string
  priority?: number
  keyword?: string
  uncompletedOnly?: boolean
  includeAiGenerated?: boolean
}

/** 日程统计 */
export interface EventStats {
  totalEvents: number
  completedEvents: number
  completionRate: number
  typeDistribution: Record<string, number>
  weeklyTrend: WeeklyTrend[]
  timeHeatmap: TimeHeatmap[]
  aiAdoptionRate: number
}

/** 每周趋势数据点 */
export interface WeeklyTrend {
  weekLabel: string
  eventCount: number
  completedCount: number
}

/** 时间段热力图数据点 */
export interface TimeHeatmap {
  dayOfWeek: string
  hourSlot: string
  intensity: number
}

/** AI 建议响应 */
export interface AiSuggestion {
  suggestedTitle: string
  suggestedDate: string
  suggestedStartTime: string
  suggestedEndTime: string
  reason: string
  hasConflict: boolean
  conflicts: ConflictInfo[]
  alternatives: AlternativeTime[]
  efficiencyScore?: number
}

/** 冲突事件信息 */
export interface ConflictInfo {
  eventId: number
  eventTitle: string
  conflictType: string  // TIME_OVERLAP | LOCATION_CONFLICT
}

/** 备选时间段 */
export interface AlternativeTime {
  date: string
  startTime: string
  endTime: string
  reason: string
}

/** AI 建议请求 */
export interface AiSuggestRequest {
  userIntent?: string
  preferredDate?: string
  preferredTimeSlots?: string[]
  eventType?: string
  duration?: number
  participantIds?: number[]
}

/** 后端统一响应 */
export interface ApiResponse<T = unknown> {
  code: number
  message: string
  data: T
  timestamp: string
}
