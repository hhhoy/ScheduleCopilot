<!-- ==================== 文件路径：frontend/src/views/EventsView.vue ==================== -->

<template>
  <div class="events-container">
    <!-- ===== 搜索区域 ===== -->
    <el-card class="search-card" shadow="hover">
      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="关键词">
          <el-input
            v-model="searchForm.keyword"
            placeholder="搜索标题/描述"
            :prefix-icon="Search"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="searchForm.eventType" placeholder="全部" clearable style="width: 120px">
            <el-option v-for="opt in typeOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="优先级">
          <el-select v-model="searchForm.priority" placeholder="全部" clearable style="width: 100px">
            <el-option label="低" :value="1" />
            <el-option label="中" :value="2" />
            <el-option label="高" :value="3" />
            <el-option label="紧急" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期范围">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 240px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
        <el-form-item>
          <el-button type="success" :icon="Plus" @click="openAddDialog">新增日程</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- ===== 批量操作栏 ===== -->
    <div v-if="selectedIds.length > 0" class="batch-bar">
      <span>已选择 {{ selectedIds.length }} 项</span>
      <el-button type="primary" size="small" :icon="Check" @click="handleBatchComplete">
        批量完成
      </el-button>
      <el-button @click="selectedIds = []">取消选择</el-button>
    </div>

    <!-- ===== 日程表格 ===== -->
    <el-card class="table-card" shadow="hover">
      <el-table
        :data="displayData" @sort-change="handleSortChange" @filter-change="onFilterChange"
        style="width: 100%"
        @selection-change="handleSelectionChange"
        v-loading="eventStore.loading"
        border
        stripe
      >
        <el-table-column type="selection" width="50" />
        <el-table-column label="标题" min-width="180">
          <template #default="{ row }">
            <span class="event-title">{{ row.title }}</span>
          </template>
        </el-table-column>
        <el-table-column label="类型" width="90">
          <template #default="{ row }">
            <el-tag :type="getTagType(row.eventType)" size="small" effect="plain">
              {{ eventTypeName(row.eventType) }}
            </el-tag>
          </template>
        </el-table-column>
          <el-table-column label="日期时间" min-width="170" sortable="custom" prop="eventDate">
          <template #default="{ row }">
            <div class="date-cell">
              <span>{{ row.eventDate }}</span>
              <span v-if="!row.allDay && row.startTime" class="time-slot">
                {{ row.startTime.substring(0, 5) }}{{ row.endTime ? ' - ' + row.endTime.substring(0, 5) : '' }}
              </span>
              <span v-else class="time-slot all-day">全天</span>
            </div>
          </template>
        </el-table-column>
          <el-table-column label="优先级" width="80" align="center" sortable="custom" prop="priority">
          <template #default="{ row }">
            <el-tag :type="priorityMap[row.priority || 2]?.type" size="small">
              {{ priorityMap[row.priority || 2]?.label }}
            </el-tag>
          </template>
        </el-table-column>
          <el-table-column label="状态" width="100" align="center" column-key="status" :filters="filters">
          <template #default="{ row }">
            <el-switch
              :model-value="row.completed"
              @change="handleToggleComplete(row)"
              active-color="#67C23A"
              inline-prompt
              :active-icon="Check"
              :inactive-icon="Close"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" :icon="Edit" size="small" circle @click="openEditDialog(row)" />
            <el-button type="danger" :icon="Delete" size="small" circle @click="handleDelete(row)" />
            <el-button
              v-if="!row.completed"
              type="success"
              :icon="Check"
              size="small"
              circle
              @click="handleQuickComplete(row)"
            />
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next"
          background
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- ===== 新建/编辑抽屉 ===== -->
    <el-drawer
      v-model="drawerVisible"
      :title="isEdit ? '编辑日程' : '新增日程'"
      size="45%"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="formModel"
        :rules="rules"
        label-width="90px"
        label-position="top"
      >
        <el-form-item label="标题" prop="title">
          <el-input v-model="formModel.title" placeholder="请输入日程标题" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input
            v-model="formModel.description"
            type="textarea"
            :rows="3"
            placeholder="日程描述（可选）"
          />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="类型" prop="eventType">
              <el-radio-group v-model="formModel.eventType">
                <el-radio-button value="meeting">会议</el-radio-button>
                <el-radio-button value="task">任务</el-radio-button>
                <el-radio-button value="personal">个人</el-radio-button>
                <el-radio-button value="work">工作</el-radio-button>
                <el-radio-button value="reminder">提醒</el-radio-button>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="日期" prop="eventDate">
              <el-date-picker
                v-model="formModel.eventDate"
                type="date"
                placeholder="选择日期"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="开始时间">
              <el-time-picker
                v-model="formModel.startTime"
                placeholder="选择时间"
                value-format="HH:mm:ss"
                :disabled="formModel.allDay"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束时间">
              <el-time-picker
                v-model="formModel.endTime"
                placeholder="选择时间"
                value-format="HH:mm:ss"
                :disabled="formModel.allDay"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="全天">
              <el-switch v-model="formModel.allDay" />
            </el-form-item>
          </el-col>
          <el-col :span="16">
            <el-form-item label="优先级">
              <el-slider
                v-model="formModel.priority"
                :min="1"
                :max="4"
                :step="1"
                show-stops
                :marks="priorityMarks"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="地点">
          <el-input v-model="formModel.location" placeholder="会议地点（可选）" />
        </el-form-item>
        <el-form-item label="标签">
          <el-select
            v-model="formModel.tags"
            multiple
            allow-create
            filterable
            default-first-option
            placeholder="输入标签后回车创建"
            style="width: 100%"
          >
            <el-option v-for="tag in tagOptions" :key="tag" :label="tag" :value="tag" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="drawer-footer">
          <el-button @click="drawerVisible = false">取消</el-button>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
        </div>
      </template>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search,
  Plus,
  Check,
  Close,
  Edit,
  Delete,
} from '@element-plus/icons-vue'
import { useEventStore } from '@/stores/event'
import { useUserStore } from '@/stores/user'
import { eventApi } from '@/api/event'
import type { ScheduleEvent } from '@/types'
import type { FormInstance, FormRules } from 'element-plus'

// ==================== Store ====================

const eventStore = useEventStore()
const userStore = useUserStore()

// ==================== 搜索 ====================

const searchForm = reactive({
  keyword: '',
  eventType: '',
  priority: undefined as number | undefined,
  dateRange: [] as string[],
})

function handleSearch() {
  currentPage.value = 1
  fetchEvents()
}


function handleSortChange({ prop, order }: { prop: string; order: string }) {
  sortField.value = prop
  sortOrder.value = order
}

function onFilterChange(filters: Record<string, string[]>) {
  const vals = filters.status
  statusFilter.value = vals && vals.length ? vals[0] : ''
}
function resetSearch() {
  sortField.value = ''
  sortOrder.value = ''
  statusFilter.value = ''
  searchForm.priority = undefined
  searchForm.dateRange = []
  currentPage.value = 1
  fetchEvents()
}

function fetchEvents() {
  eventStore.fetchEvents({
    keyword: searchForm.keyword || undefined,
    eventType: searchForm.eventType || undefined,
    priority: searchForm.priority || undefined,
    startDate: searchForm.dateRange?.[0] || undefined,
    endDate: searchForm.dateRange?.[1] || undefined,
  })
}

// ==================== 分页 ====================

const sortField = ref('')
const sortOrder = ref('')
const filters = [
  { text: '全部', value: '' },
  { text: '已完成', value: 'completed' },
  { text: '未完成', value: 'uncompleted' }
]

const statusFilter = ref('')

const displayData = computed(() => {
  let r = [...tableData.value]
  if (statusFilter.value) {
    r = r.filter(e => statusFilter.value === 'completed' ? e.completed === true : e.completed !== true)
  }
  if (sortField.value && sortOrder.value) {
    r.sort((a, b) => {
      if (sortField.value === 'eventDate') {
        const da = a.eventDate + (a.startTime || '')
        const db = b.eventDate + (b.startTime || '')
        return sortOrder.value === 'ascending' ? da.localeCompare(db) : db.localeCompare(da)
      }
      if (sortField.value === 'priority') {
        return sortOrder.value === 'ascending' ? (a.priority||0)-(b.priority||0) : (b.priority||0)-(a.priority||0)
      }
      return 0
    })
  }
  return r
})
const currentPage = ref(1)
const pageSize = ref(10)

const total = computed(() => eventStore.events.length)

const tableData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return eventStore.events.slice(start, start + pageSize.value)
})

function handleSizeChange(size: number) {
  pageSize.value = size
}

function handleCurrentChange(page: number) {
  currentPage.value = page
}

// ==================== 批量操作 ====================

const selectedIds = ref<number[]>([])

function handleSelectionChange(selection: ScheduleEvent[]) {
  selectedIds.value = selection.map((s) => s.id!).filter(Boolean)
}

async function handleBatchComplete() {
  if (selectedIds.value.length === 0) return
  try {
    await eventApi.batchComplete(selectedIds.value)
    ElMessage.success(`已完成 ${selectedIds.value.length} 项日程`)
    selectedIds.value = []
    fetchEvents()
  } catch {
    ElMessage.error('批量操作失败')
  }
}

// ==================== 表格操作 ====================

async function handleToggleComplete(event: ScheduleEvent) {
  await eventStore.updateEvent(event.id!, { completed: event.completed })
  ElMessage.success(event.completed ? '已标记完成' : '已标记未完成')
}

async function handleQuickComplete(event: ScheduleEvent) {
  await eventStore.updateEvent(event.id!, { completed: true })
  ElMessage.success('已标记完成')
}

async function handleDelete(event: ScheduleEvent) {
  try {
    await ElMessageBox.confirm(`确定删除"${event.title}"吗？删除后不可恢复。`, '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })
    await eventStore.deleteEvent(event.id!)
    ElMessage.success('删除成功')
    fetchEvents()
  } catch {
    // 用户取消
  }
}

// ==================== 抽屉表单 ====================

const drawerVisible = ref(false)
const isEdit = ref(false)
const editingId = ref<number | null>(null)
const submitting = ref(false)
const formRef = ref<FormInstance>()

const formModel = reactive({
  title: '',
  description: '',
  eventType: 'meeting',
  eventDate: '',
  startTime: '',
  endTime: '',
  allDay: false,
  priority: 2,
  location: '',
  tags: [] as string[],
})

const rules: FormRules = {
  title: [{ required: true, message: '请输入日程标题', trigger: 'blur' }],
  eventDate: [{ required: true, message: '请选择日期', trigger: 'change' }],
}

const priorityMarks = {
  1: { label: '低' },
  2: { label: '中' },
  3: { label: '高' },
  4: { label: '紧急' },
}

const tagOptions = ['重要', '工作', '个人', '会议', '学习', '健康', '项目', '客户']

function resetForm() {
  formModel.title = ''
  formModel.description = ''
  formModel.eventType = 'meeting'
  formModel.eventDate = ''
  formModel.startTime = ''
  formModel.endTime = ''
  formModel.allDay = false
  formModel.priority = 2
  formModel.location = ''
  formModel.tags = []
  isEdit.value = false
  editingId.value = null
}

function openAddDialog() {
  resetForm()
  drawerVisible.value = true
}

function openEditDialog(event: ScheduleEvent) {
  isEdit.value = true
  editingId.value = event.id!
  formModel.title = event.title
  formModel.description = event.description || ''
  formModel.eventType = event.eventType || 'meeting'
  formModel.eventDate = event.eventDate
  formModel.startTime = event.startTime || ''
  formModel.endTime = event.endTime || ''
  formModel.allDay = event.allDay || false
  formModel.priority = event.priority || 2
  formModel.location = event.location || ''
  formModel.tags = event.tags ? event.tags.split(',').filter(Boolean) : []
  drawerVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    const payload = {
      userId: 1,
      title: formModel.title,
      description: formModel.description || undefined,
      eventType: formModel.eventType,
      eventDate: formModel.eventDate,
      startTime: formModel.allDay ? undefined : formModel.startTime || undefined,
      endTime: formModel.allDay ? undefined : formModel.endTime || undefined,
      allDay: formModel.allDay,
      priority: formModel.priority,
      location: formModel.location || undefined,
      tags: formModel.tags.length > 0 ? formModel.tags.join(',') : undefined,
    }

    if (isEdit.value && editingId.value) {
      await eventStore.updateEvent(editingId.value, payload)
      ElMessage.success('更新成功')
    } else {
      await eventStore.createEvent(payload)
      ElMessage.success('创建成功')
    }

    drawerVisible.value = false
    fetchEvents()
  } catch {
    ElMessage.error('操作失败')
  } finally {
    submitting.value = false
  }
}

// ==================== 工具函数 ====================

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
    meeting: '会议',
    task: '任务',
    personal: '个人',
    work: '工作',
    reminder: '提醒',
    ai_suggested: 'AI建议',
  }
  return map[eventType || ''] || eventType || '未知'
}

const typeOptions = [
  { label: '会议', value: 'meeting' },
  { label: '任务', value: 'task' },
  { label: '提醒', value: 'reminder' },
  { label: '个人', value: 'personal' },
  { label: '工作', value: 'work' },
  { label: 'AI建议', value: 'ai_suggested' },
]

const priorityMap: Record<number, { label: string; type: string }> = {
  1: { label: '低', type: 'info' },
  2: { label: '中', type: 'warning' },
  3: { label: '高', type: 'danger' },
  4: { label: '紧急', type: 'danger' },
}

// ==================== 初始化 ====================

fetchEvents()
</script>

<style scoped lang="scss">
.events-container {
  min-height: calc(100vh - 140px);
  display: flex;
  flex-direction: column;
  gap: 16px;
}

/* ===== 搜索区域 ===== */
.search-card {
  border-radius: 12px;

  :deep(.el-card__body) {
    padding: 16px 20px;
  }

  .search-form {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: 0;

    .el-form-item {
      margin-bottom: 0;
      margin-right: 12px;
    }
  }
}

/* ===== 批量操作栏 ===== */
.batch-bar {
  background: #ecf5ff;
  border: 1px solid #d9ecff;
  border-radius: 8px;
  padding: 10px 16px;
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 14px;
  color: #409eff;
}

/* ===== 表格区域 ===== */
.table-card {
  border-radius: 12px;

  :deep(.el-card__body) {
    padding: 0;
  }

  :deep(.el-table th.el-table__cell) {
    background-color: #f5f7fa;
    font-weight: 600;
    color: #606266;
  }
}

.event-title {
  font-weight: 600;
  color: #303133;
}

.date-cell {
  display: flex;
  flex-direction: column;
  gap: 2px;

  .time-slot {
    font-size: 12px;
    color: #909399;

    &.all-day {
      color: #409eff;
    }
  }
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  padding: 16px 20px;
}

/* ===== 抽屉表单 ===== */
:deep(.el-drawer__header) {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 0;
}

:deep(.el-drawer__body) {
  padding: 16px 20px;
}

.drawer-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

// 排序箭头与文字水平对齐
:deep(.is-sortable.el-table__cell > .cell) {
  display: inline-flex !important;
  align-items: center !important;
  gap: 4px !important;
}

</style>
