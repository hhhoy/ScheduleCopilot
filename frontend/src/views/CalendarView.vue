

<template>
  <div class="calendar-container">
    <el-row :gutter="20">
      
      <el-col :xs="24" :sm="24" :md="18">
        <el-card class="calendar-card" shadow="hover">
          <!--  -->
          <div class="calendar-toolbar">
            <el-button-group>
              <el-button @click="prevMonth" :icon="ArrowLeft" />
              <el-button @click="goToday">Today</el-button>
              <el-button @click="nextMonth" :icon="ArrowRight" />
            </el-button-group>
            <span class="toolbar-title">{{ dayjs(selectedDate).format('YYYY ?MM ?) }}</span>
            <el-button type="primary" :icon="Plus" @click="router.push('/events')">
              New Event
            </el-button>
          </div>

          <!--  -->
          <el-calendar v-model="selectedDate">
            <template #dateCell="{ data }">
              <div class="calendar-cell" @click="handleDateClick(data.date)">
                <span class="cell-day">{{ data.day }}</span>
                <!--  -->
                <div
                  v-if="data.type !== 'prev-month' && data.type !== 'next-month'"
                  class="cell-events"
                >
                  <el-tag
                    v-for="(event, idx) in getEventsForDate(formatDate(data.date)).slice(0, 2)"
                    :key="event.id"
                    :type="getTagType(event.eventType)"
                    size="small"
                    class="event-tag"
                  >
                    {{ event.title.substring(0, 6) }}
                  </el-tag>
                  <span
                    v-if="getEventsForDate(formatDate(data.date)).length > 2"
                    class="event-more"
                  >
                    +{{ getEventsForDate(formatDate(data.date)).length - 2 }}
                  </span>
                </div>
              </div>
            </template>
          </el-calendar>
        </el-card>
      </el-col>

      
      <el-col :xs="24" :sm="24" :md="6">
        <el-card class="sidebar-card" shadow="hover">
          <template #header>
            <div class="sidebar-header">
              <span class="sidebar-date">{{ dayjs(selectedDate).format('MM ?DD ?dddd') }}</span>
            </div>
          </template>

          <el-timeline v-if="selectedDateEvents.length > 0">
            <el-timeline-item
              v-for="event in selectedDateEvents"
              :key="event.id"
              :type="getTagType(event.eventType)"
              :timestamp="event.startTime ? event.startTime.substring(0, 5) : 'All day'"
            >
              <div class="sidebar-event">
                <strong>{{ event.title }}</strong>
                <p v-if="event.description" class="event-desc">{{ event.description }}</p>
                <el-tag :type="getTagType(event.eventType)" size="small">
                  {{ eventTypeName(event.eventType) }}
                </el-tag>
              </div>
            </el-timeline-item>
          </el-timeline>
          <el-empty v-else description="No events for this day" :image-size="80" />
        </el-card>
      </el-col>
    </el-row>

    
    <el-dialog
      v-model="dialogVisible"
      :title="dialogDate + ' Details'"
      width="500px"
      destroy-on-close
    >
      <el-timeline v-if="dialogEvents.length > 0">
        <el-timeline-item
          v-for="event in dialogEvents"
          :key="event.id"
          :type="getTagType(event.eventType)"
          :timestamp="event.startTime ? event.startTime.substring(0, 5) : 'All day'"
        >
          <div class="dialog-event-item">
            <strong>{{ event.title }}</strong>
            <p v-if="event.description" class="event-desc">{{ event.description }}</p>
            <div class="dialog-event-meta">
              <el-tag :type="getTagType(event.eventType)" size="small">
                {{ eventTypeName(event.eventType) }}
              </el-tag>
              <el-tag
                v-if="event.priority"
                :type="priorityMap[event.priority]?.type"
                size="small"
              >
                {{ priorityMap[event.priority]?.label }}
              </el-tag>
            </div>
          </div>
        </el-timeline-item>
      </el-timeline>
      <el-empty v-else description="No events for this day" :image-size="80" />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import dayjs from 'dayjs'
import 'dayjs/locale/zh-cn'
import { ArrowLeft, ArrowRight, Plus } from '@element-plus/icons-vue'
import { useEventStore } from '@/stores/event'
import type { ScheduleEvent } from '@/types'

dayjs.locale('zh-cn')

const router = useRouter()
const route = useRoute()
const eventStore = useEventStore()


const selectedDate = ref(new Date())
const dialogVisible = ref(false)
const dialogDate = ref('')


function formatDate(date: Date | string): string {
  return dayjs(date).format('YYYY-MM-DD')
}

function getEventsForDate(dateStr: string): ScheduleEvent[] {
  return eventStore.events.filter((e) => e.eventDate === dateStr)
}

function getTagType(eventType?: string): string {
  const map: Record<string, string> = {
    meeting: 'primary',
    task: 'success',
    personal: 'warning',
    work: 'danger',
    reminder: 'info',
    ai_suggested: '',
  }
  return map[eventType || ''] || 'info'
}

function eventTypeName(eventType?: string): string {
  const map: Record<string, string> = {
    meeting: '',
    task: '',
    personal: '',
    work: '',
    reminder: '',
    ai_suggested: 'AI',
  }
  return map[eventType || ''] || eventType || ''
}

const priorityMap: Record<number, { label: string; type: string }> = {
  1: { label: '?, type: 'info' },
  2: { label: '?, type: 'warning' },
  3: { label: '?, type: 'danger' },
  4: { label: '?, type: 'danger' },
}


const selectedDateEvents = computed(() => {
  return getEventsForDate(formatDate(selectedDate.value))
})

const dialogEvents = computed(() => {
  return getEventsForDate(dialogDate.value)
})


function handleDateClick(date: Date) {
  selectedDate.value = date
  dialogDate.value = formatDate(date)
  dialogVisible.value = true
}

function prevMonth() {
  selectedDate.value = dayjs(selectedDate.value).subtract(1, 'month').toDate()
}

function nextMonth() {
  selectedDate.value = dayjs(selectedDate.value).add(1, 'month').toDate()
}

function goToday() {
  selectedDate.value = new Date()
}

/**  */
function fetchMonthEvents() {
  const start = dayjs(selectedDate.value).startOf('month').format('YYYY-MM-DD')
  const end = dayjs(selectedDate.value).endOf('month').format('YYYY-MM-DD')
  eventStore.fetchEvents({ startDate: start, endDate: end })
}


// ?watch(
  () => dayjs(selectedDate.value).format('YYYY-MM'),
  () => fetchMonthEvents(),
  { immediate: true },
)

watch(
  () => eventStore.events.length,
  (newLen) => {
    const eventId = route.query.eventId as string
    if (eventId && newLen > 0) {
      const target = eventStore.events.find(e => e.id === Number(eventId))
      if (target) {
        selectedDate.value = dayjs(target.eventDate).toDate()
        nextTick(() => {
          dialogDate.value = target.eventDate
          dialogVisible.value = true
        })
      }
    }
  }
)
</script>

<style scoped lang="scss">
.calendar-container {
  min-height: calc(100vh - 140px);
}

/* =====  ===== */
.calendar-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;

  .toolbar-title {
    font-size: 18px;
    font-weight: 600;
    color: #303133;
  }
}

/* =====  ===== */
.calendar-card {
  border-radius: 12px;

  :deep(.el-calendar) {
    border: none;

    .el-calendar__header {
      display: none; /*  header?*/
    }

    .el-calendar__body {
      padding: 0;
    }

    .el-calendar-table td {
      vertical-align: top;
    }

    .el-calendar-table td.is-today {
      .calendar-cell .cell-day {
        background: #409eff;
        color: #fff;
        border-radius: 50%;
        width: 26px;
        height: 26px;
        display: inline-flex;
        align-items: center;
        justify-content: center;
      }
    }

    .el-calendar-table tr td:first-child {
      border-left: none;
    }

    .el-calendar-table tr td {
      border-right: none;
      border-bottom: 1px solid #f0f0f0;
    }
  }
}

.calendar-cell {
  min-height: 72px;
  cursor: pointer;
  padding: 4px 6px;

  .cell-day {
    font-size: 14px;
    font-weight: 500;
    color: #606266;
    display: inline-block;
  }

  .cell-events {
    display: flex;
    flex-direction: column;
    gap: 2px;
    margin-top: 4px;

    .event-tag {
      max-width: 100%;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
      font-size: 11px;
      height: 20px;
      line-height: 18px;
      border: none;
    }

    .event-more {
      font-size: 11px;
      color: #909399;
      padding-left: 4px;
    }
  }
}

/* =====  ===== */
.sidebar-card {
  border-radius: 12px;

  :deep(.el-card__header) {
    padding: 14px 16px;
    border-bottom: 1px solid #f0f0f0;
  }

  :deep(.el-card__body) {
    padding: 16px;
    max-height: 580px;
    overflow-y: auto;
  }
}

.sidebar-header {
  .sidebar-date {
    font-size: 14px;
    font-weight: 600;
    color: #303133;
  }
}

.sidebar-event {
  strong {
    font-size: 14px;
    color: #303133;
  }

  .event-desc {
    font-size: 12px;
    color: #909399;
    margin-top: 2px;
    margin-bottom: 4px;
  }
}

/* =====  ===== */
.dialog-event-item {
  .event-desc {
    font-size: 13px;
    color: #909399;
    margin: 4px 0;
  }

  .dialog-event-meta {
    display: flex;
    gap: 6px;
    margin-top: 6px;
  }
}

/* ===== ?===== */
@media screen and (max-width: 768px) {
  .calendar-toolbar {
    flex-wrap: wrap;
    gap: 8px;

    .toolbar-title {
      order: -1;
      width: 100%;
      text-align: center;
    }
  }

  .calendar-cell {
    min-height: 56px;
    padding: 2px 4px;

    .event-tag {
      font-size: 9px;
      height: 16px;
      line-height: 14px;
    }
  }
}
</style>
