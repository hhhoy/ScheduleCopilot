

<template>
  <div class="dashboard-container">
    
    <el-row :gutter="20">
      <el-col v-for="card in statCards" :key="card.label" :span="6">
        <div class="stat-card" :style="{ background: card.bg }">
          <div class="stat-icon" :style="{ background: card.iconBg }">
            <el-icon :size="28" color="#fff">
              <component :is="card.icon" />
            </el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ card.value }}</div>
            <div class="stat-label">{{ card.label }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    
    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :sm="24" :md="12">
        <el-card shadow="hover">
          <template #header>
            <span class="card-title">Event Type Distribution</span>
          </template>
          <div ref="pieChartRef" class="chart-box"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="24" :md="12">
        <el-card shadow="hover">
          <template #header>
            <span class="card-title">Weekly Completion Trend</span>
          </template>
          <div ref="lineChartRef" class="chart-box"></div>
        </el-card>
      </el-col>
    </el-row>

    
    <el-row class="chart-row">
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header>
            <span class="card-title">?/span>
          </template>
          <div ref="heatmapChartRef" class="chart-box"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref } from 'vue'
import * as echarts from 'echarts'
import dayjs from 'dayjs'
import { Calendar, CircleCheck, TrendCharts, WarningFilled } from '@element-plus/icons-vue'
import type { Component } from 'vue'
import { eventApi } from '@/api/event'
import { useUserStore } from '@/stores/user'
import type { EventStats } from '@/types'


interface StatCard {
  label: string
  value: string | number
  icon: Component
  bg: string
  iconBg: string
}


const pieChartRef = ref<HTMLElement>()
const lineChartRef = ref<HTMLElement>()
const heatmapChartRef = ref<HTMLElement>()

let pieChartInstance: echarts.ECharts | null = null
let lineChartInstance: echarts.ECharts | null = null
let heatmapChartInstance: echarts.ECharts | null = null


const stats = ref<EventStats | null>(null)
const userStore = useUserStore()


const overdueCount = ref(0)

const statCards = computed<StatCard[]>(() => [
  {
    label: 'Total Events',
    value: stats.value?.totalEvents ?? 0,
    icon: Calendar,
    bg: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
    iconBg: 'rgba(255, 255, 255, 0.2)',
  },
  {
    label: '?,
    value: stats.value?.completedEvents ?? 0,
    icon: CircleCheck,
    bg: 'linear-gradient(135deg, #11998e 0%, #38ef7d 100%)',
    iconBg: 'rgba(255, 255, 255, 0.2)',
  },
  {
    label: '?,
    value: formatPercent(stats.value?.completionRate ?? 0),
    icon: TrendCharts,
    bg: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
    iconBg: 'rgba(255, 255, 255, 0.2)',
  },
  {
    label: 'Overdue',
    value: overdueCount.value,
    icon: WarningFilled,
    bg: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
    iconBg: 'rgba(255, 255, 255, 0.2)',
  },
])


/** ?*/
function formatPercent(value: number): string {
  return (value * 100).toFixed(1) + '%'
}

/**  ??*/
const typeNameMap: Record<string, string> = {
  meeting: '',
  task: '',
  personal: '',
  work: '',
  reminder: '',
  ai_suggested: 'AI',
}

/** ?*/
const dayOrder = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY']
const dayLabels = ['', '', '', '', '', '', '']


/** Event Type Distribution */
function initPieChart(distribution: Record<string, number>) {
  if (!pieChartRef.value) return

  const pieData = Object.entries(distribution)
    .filter(([, count]) => count > 0)
    .map(([type, count]) => ({
      name: typeNameMap[type] || type,
      value: count,
    }))

  pieChartInstance = echarts.init(pieChartRef.value)
  pieChartInstance.setOption({
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)',
    },
    legend: {
      orient: 'vertical',
      right: '5%',
      top: 'center',
      textStyle: { fontSize: 12 },
    },
    series: [
      {
        type: 'pie',
        radius: ['40%', '70%'],
        center: ['40%', '50%'],
        avoidLabelOverlap: false,
        padAngle: 2,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2,
        },
        label: { show: false },
        emphasis: {
          label: { show: true, fontSize: 14, fontWeight: 'bold' },
        },
        data: pieData.length > 0 ? pieData : [{ name: '', value: 1 }],
      },
    ],
  })
}

/** ?*/
function initLineChart(weeklyTrend: EventStats['weeklyTrend']) {
  if (!lineChartRef.value) return

  const weekLabels = weeklyTrend.map((item) => item.weekLabel)
  const totalData = weeklyTrend.map((item) => item.eventCount)
  const completedData = weeklyTrend.map((item) => item.completedCount)

  lineChartInstance = echarts.init(lineChartRef.value)
  lineChartInstance.setOption({
    tooltip: {
      trigger: 'axis',
      formatter: (params: any) => {
        const [p1, p2] = params
        return `${p1.axisValue}<br/>? ${p1.value}<br/>? ${p2.value}`
      },
    },
    legend: {
      data: ['?, '?],
      bottom: 0,
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '22%',
      containLabel: true,
    },
    xAxis: {
      type: 'category',
      data: weekLabels,
      boundaryGap: false,
      axisLabel: { fontSize: 11 },
    },
    yAxis: {
      type: 'value',
      minInterval: 1,
    },
    series: [
      {
        name: '?,
        type: 'line',
        smooth: true,
        data: totalData,
        areaStyle: { opacity: 0.25 },
        itemStyle: { color: '#409EFF' },
        lineStyle: { width: 2 },
        symbol: 'circle',
        symbolSize: 6,
      },
      {
        name: '?,
        type: 'line',
        smooth: true,
        data: completedData,
        itemStyle: { color: '#67C23A' },
        lineStyle: { width: 2 },
        symbol: 'circle',
        symbolSize: 6,
      },
    ],
  })
}

/** ?*/
function initHeatmapChart(timeHeatmap: EventStats['timeHeatmap']) {
  if (!heatmapChartRef.value) return

  // 
  const hourSlots = [...new Set(timeHeatmap.map((d) => d.hourSlot))].sort()

  //  (dayOfWeek|hourSlot) ?intensity 
  const lookup = new Map<string, number>()
  timeHeatmap.forEach((d) => {
    lookup.set(`${d.dayOfWeek}|${d.hourSlot}`, d.intensity)
  })

  // ? ? N 
  const heatmapData: [number, number, number][] = []
  for (let y = 0; y < 7; y++) {
    for (let x = 0; x < hourSlots.length; x++) {
      heatmapData.push([x, y, lookup.get(`${dayOrder[y]}|${hourSlots[x]}`) || 0])
    }
  }

  heatmapChartInstance = echarts.init(heatmapChartRef.value)
  heatmapChartInstance.setOption({
    tooltip: {
      formatter: (params: any) =>
        `${dayLabels[params.value[1]]}<br/>${hourSlots[params.value[0]]}<br/>? ${params.value[2]}`,
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '18%',
      containLabel: true,
    },
    xAxis: {
      type: 'category',
      data: hourSlots,
      splitArea: { show: true },
      axisLabel: { fontSize: 11 },
    },
    yAxis: {
      type: 'category',
      data: dayLabels,
      splitArea: { show: true },
    },
    visualMap: {
      min: 0,
      max: 100,
      calculable: true,
      orient: 'horizontal',
      left: 'center',
      bottom: '0%',
      inRange: {
        color: ['#e0f3f8', '#abd9e9', '#74add1', '#4575b4'],
      },
    },
    series: [
      {
        type: 'heatmap',
        data: heatmapData,
        label: { show: false },
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowColor: 'rgba(0, 0, 0, 0.5)',
          },
        },
      },
    ],
  })
}

/** ?*/
function initCharts() {
  if (!stats.value) return

  // ?tick ?DOM 
  setTimeout(() => {
    initPieChart(stats.value!.typeDistribution)
    initLineChart(stats.value!.weeklyTrend)
    initHeatmapChart(stats.value!.timeHeatmap)
  }, 100)
}


/**  */
async function fetchStats() {
  try {
    const now = dayjs()
    const startDate = now.startOf('month').format('YYYY-MM-DD')
    const endDate = now.endOf('month').format('YYYY-MM-DD')

    // userId  1 userStore 
    const res = await eventApi.getStats(userStore.userInfo?.id || Number(localStorage.getItem('userId')), startDate, endDate)
    stats.value = res
    
    // Overdue
    try {
      const allEvents = await eventApi.getEvents({ 
        userId: userStore.userInfo?.id || Number(localStorage.getItem('userId')), 
        uncompletedOnly: true 
      })
      overdueCount.value = allEvents.filter(e => {
        const endTime = e.endTime || '23:59'
        const eventEnd = dayjs(e.eventDate + 'T' + endTime)
        return eventEnd.isBefore(dayjs()) && !e.completed
      }).length
    } catch {
      overdueCount.value = 0
    }

    // 
    initCharts()
  } catch (error) {
    console.error(':', error)
  }
}


function handleResize() {
  pieChartInstance?.resize()
  lineChartInstance?.resize()
  heatmapChartInstance?.resize()
}


onMounted(() => {
  fetchStats()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  pieChartInstance?.dispose()
  lineChartInstance?.dispose()
  heatmapChartInstance?.dispose()
})
</script>

<style scoped lang="scss">
.dashboard-container {
  min-height: calc(100vh - 140px);
}

/* =====  ===== */
.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
  border-radius: 12px;
  color: #fff;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  transition: transform 0.2s, box-shadow 0.2s;

  &:hover {
    transform: translateY(-3px);
    box-shadow: 0 6px 20px rgba(0, 0, 0, 0.15);
  }

  .stat-icon {
    width: 60px;
    height: 60px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
  }

  .stat-info {
    margin-left: 16px;
    flex: 1;

    .stat-value {
      font-size: 28px;
      font-weight: 700;
      line-height: 1.2;
    }

    .stat-label {
      font-size: 14px;
      opacity: 0.85;
      margin-top: 4px;
    }
  }
}

/* =====  ===== */
.chart-row {
  margin-top: 20px;
}

:deep(.el-card) {
  border-radius: 12px;
  border: none;
}

:deep(.el-card__header) {
  padding: 14px 20px;
  border-bottom: 1px solid #f0f0f0;
}

.card-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.chart-box {
  width: 100%;
  height: 300px;
}

/* =====  ===== */
@media screen and (max-width: 768px) {
  .stat-card {
    padding: 14px;

    .stat-icon {
      width: 44px;
      height: 44px;
    }

    .stat-info .stat-value {
      font-size: 20px;
    }
  }

  .chart-box {
    height: 240px;
  }
}
</style>

