
<template>
  <div class="ai-assistant-container">
    <el-card class="chat-card" shadow="hover">
      <template #header>
        <div class="chat-header">
          <div class="header-left">
            <el-icon :size="24" color="#409EFF"><ChatDotRound /></el-icon>
            <span class="header-title">AI Schedule Assistant</span>
          </div>
          <el-tag size="small" type="success" effect="dark">Online</el-tag>
        </div>
      </template>
      <div ref="messagesContainer" class="messages-container">
        <div v-for="(msg, index) in messages" :key="index" class="message-item" :class="msg.role">
          <el-avatar v-if="msg.role === 'ai'" :size="36" class="ai-avatar" icon="ChatDotRound" />
          <el-avatar v-if="msg.role === 'user'" :size="36" icon="UserFilled" class="user-avatar" />
          <div class="message-content" :class="msg.role + '-message'">
            <div class="msg-text">{{ msg.content }}</div>
            <div class="msg-time">{{ msg.time }}</div>
          </div>
        </div>
        <div v-if="aiLoading" class="message-item ai">
          <el-avatar :size="36" class="ai-avatar" icon="ChatDotRound" />
          <div class="message-content ai-message">
            <el-skeleton :rows="2" animated />
          </div>
        </div>
      </div>
      <div class="quick-actions">
        <el-tag v-for="action in quickActions" :key="action" class="quick-tag" @click="handleQuickAction(action)">
          {{ action }}
        </el-tag>
      </div>
      <div class="input-area">
        <el-input v-model="inputText" type="textarea" :rows="2" placeholder="?..." :disabled="aiLoading" @keydown="handleKeydown" />
        <el-button type="primary" :icon="Promotion" :loading="aiLoading" class="send-btn" @click="sendMessage">?/el-button>
      </div>
    </el-card>
    <el-card v-if="currentSuggestion" class="suggestion-card" shadow="hover">
      <template #header>
        <div class="suggestion-header">
          <el-icon :size="20" color="#67C23A"><CircleCheck /></el-icon>
          <span>AI Recommendation</span>
        </div>
      </template>
      <div class="suggestion-body">
        <div class="suggestion-info">
          <el-descriptions :column="1" border size="small">
            <el-descriptions-item label="">{{ currentSuggestion.suggestedTitle }}</el-descriptions-item>
            <el-descriptions-item label="">{{ currentSuggestion.suggestedDate }}</el-descriptions-item>
            <el-descriptions-item label="">{{ currentSuggestion.suggestedStartTime }} ?{{ currentSuggestion.suggestedEndTime }}</el-descriptions-item>
            <el-descriptions-item label="Reason">{{ currentSuggestion.reason }}</el-descriptions-item>
            <el-descriptions-item label="Efficiency">
              <el-rate :model-value="scoreToStars(currentSuggestion.efficiencyScore)" disabled show-score :score-template="String(currentSuggestion.efficiencyScore) + '?" />
              <span class="score-num">{{ currentSuggestion.efficiencyScore }}/100</span>
            </el-descriptions-item>
          </el-descriptions>
        </div>
        <el-alert v-if="currentSuggestion.hasConflict" type="warning" show-icon :closable="false" class="conflict-alert">
          <template #title>Time conflict detected{ (currentSuggestion.conflicts || []).length }}</template>
          <div v-for="c in (currentSuggestion.conflicts || [])" :key="c.eventId" class="conflict-item"> {{ c.eventTitle }}{ c.conflictType }}?/div>
        </el-alert>
        <div v-if="(currentSuggestion.alternatives || []).length > 0" class="alternatives-section">
          <div class="alt-section-title">Alternative slots</div>
          <el-timeline>
            <el-timeline-item v-for="(alt, idx) in (currentSuggestion.alternatives || []).slice(0, 3)" :key="idx" :type="idx === 0 ? 'primary' : 'info'" :timestamp="alt.date">
              {{ alt.startTime }} ?{{ alt.endTime }}
              <p class="alt-reason">{{ alt.reason }}</p>
            </el-timeline-item>
          </el-timeline>
        </div>
        <div class="suggestion-actions">
          <el-button type="primary" :icon="Check" @click="adoptSuggestion" v-if="!currentSuggestion.intent || currentSuggestion.intent === 'CREATE'">Adopt</el-button>
          <el-button :icon="Close" @click="rejectSuggestion">Regenerate</el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import { ChatDotRound, UserFilled, Promotion, CircleCheck, Check, Close } from '@element-plus/icons-vue'
import { aiApi, eventApi } from '@/api/event'
import { useUserStore } from '@/stores/user'
import type { AiSuggestion } from '@/types'

interface ChatMessage {
  role: 'user' | 'ai'
  content: string
  time: string
}

const inputText = ref('')
const aiLoading = ref(false)
const currentSuggestion = ref<AiSuggestion | null>(null)
const userStore = useUserStore()
const messagesContainer = ref<HTMLElement>()

const messages = ref<ChatMessage[]>([
  {
    role: 'ai',
    content: 'ISchedule Assistant \n\n\n?Analyze schedule conflicts\n?n?n?Optimize time planning\n\n??"',
    time: dayjs().format('HH:mm'),
  },
])

const quickActions = ['?, '?, 'Plan next week', '?]

function handleQuickAction(text: string) {
  inputText.value = text
  sendMessage()
}

function scrollToBottom() {
  nextTick(() => {
    if (messagesContainer.value) {
      messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
    }
  })
}

function handleKeydown(e: KeyboardEvent) {
  if (e.key === 'Enter' && !e.shiftKey) {
    e.preventDefault()
    sendMessage()
  }
}

async function sendMessage() {
  const text = inputText.value.trim()
  if (!text || aiLoading.value) return
  messages.value.push({ role: 'user', content: text, time: dayjs().format('HH:mm') })
  inputText.value = ''
  scrollToBottom()
  aiLoading.value = true
  try {
    const suggestion = await aiApi.quickSuggest(userStore.userInfo?.id || Number(localStorage.getItem('userId')), text)
    currentSuggestion.value = suggestion
    const reply = formatSuggestionResponse(suggestion)
    messages.value.push({ role: 'ai', content: reply, time: dayjs().format('HH:mm') })
  } catch (error: any) {
    ElMessage.error('AI ?)
    messages.value.push({ role: 'ai', content: 'I ?, time: dayjs().format('HH:mm') })
  } finally {
    aiLoading.value = false
    scrollToBottom()
  }
}

function formatSuggestionResponse(suggestion: AiSuggestion): string {
  const lines: string[] = []
  // Handle delete operation
  if (suggestion.suggestedTitle === '? || suggestion.intent === 'DELETE') {
    lines.push('??)
    lines.push('')
    lines.push(suggestion.reason)
    return lines.join('\n')
  }
  // Handle ask_user operation
  if (suggestion.suggestedTitle === '?) {
    lines.push(' ' + suggestion.reason)
    return lines.join('\n')
  }
  // Handle preference save
  if (suggestion.suggestedTitle === '?) {
    lines.push(' ' + suggestion.reason)
    return lines.join('\n')
  }
  // Handle CREATE from backend (already saved)
  lines.push(' ')
  lines.push('')
  lines.push('? + suggestion.suggestedTitle)
  lines.push('? + suggestion.suggestedDate)
  lines.push('? + suggestion.suggestedStartTime + ' ?' + suggestion.suggestedEndTime)
  lines.push('? + suggestion.reason)
  if (suggestion.efficiencyScore) lines.push('Efficiency? + suggestion.efficiencyScore + '/100')
  if (suggestion.hasConflict) {
    lines.push('')
    lines.push('  ' + ((suggestion.conflicts || []).length) + ' ')
    ;(suggestion.conflicts || []).forEach((c) => { lines.push('   ' + c.eventTitle) })
  }
  if ((suggestion.alternatives || []).length > 0) {
    lines.push('')
    lines.push(' ?' + ((suggestion.alternatives || []).length) + '  alternatives')
  }
  return lines.join('\n')
}

function scoreToStars(score?: number): number {
  if (!score) return 0
  return Math.round(score / 20)
}

async function adoptSuggestion() {
  if (!currentSuggestion.value) return
  if (currentSuggestion.value.intent && currentSuggestion.value.intent !== 'CREATE') {
    messages.value.push({ role: 'ai', content: '??, time: dayjs().format('HH:mm') })
    currentSuggestion.value = null
    scrollToBottom()
    return
  }
  try {
    await eventApi.createEvent({
      userId: 1,
      title: currentSuggestion.value.suggestedTitle,
      eventDate: currentSuggestion.value.suggestedDate,
      startTime: currentSuggestion.value.suggestedStartTime,
      endTime: currentSuggestion.value.suggestedEndTime,
      eventType: 'ai_suggested',
      aiGenerated: true,
      aiAnalysis: currentSuggestion.value.reason,
    })
    messages.value.push({ role: 'ai', content: '??, time: dayjs().format('HH:mm') })
    currentSuggestion.value = null
    ElMessage.success('')
  } catch (error) {
    ElMessage.error('')
  }
  scrollToBottom()
}

function rejectSuggestion() {
  messages.value.push({ role: 'ai', content: ' ', time: dayjs().format('HH:mm') })
  currentSuggestion.value = null
  scrollToBottom()
}
</script>

<style scoped lang="scss">
.ai-assistant-container {
  max-width: 900px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  gap: 20px;
  min-height: calc(100vh - 140px);
}
.chat-card { border-radius: 12px; }
.chat-card :deep(.el-card__header) { padding: 14px 20px; border-bottom-color: #f0f0f0; }
.chat-card :deep(.el-card__body) { padding: 0; }
.chat-header { display: flex; align-items: center; justify-content: space-between; }
.header-left { display: flex; align-items: center; gap: 10px; }
.header-title { font-size: 16px; font-weight: 600; color: #303133; }
.messages-container { height: 400px; background: #f5f7fa; padding: 16px; overflow-y: auto; display: flex; flex-direction: column; gap: 16px; }
.message-item { display: flex; gap: 12px; align-items: flex-start; }
.message-item.user { flex-direction: row-reverse; }
.ai-avatar { background: linear-gradient(135deg, #667eea, #764ba2) !important; flex-shrink: 0; }
.user-avatar { flex-shrink: 0; background: #409eff !important; }
.message-content { max-width: 70%; padding: 12px 16px; border-radius: 12px; box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06); }
.user-message { background: #409eff; color: #fff; border-bottom-right-radius: 4px; }
.ai-message { background: #fff; color: #303133; border-bottom-left-radius: 4px; }
.msg-text { font-size: 14px; line-height: 1.7; white-space: pre-wrap; word-break: break-word; }
.msg-time { font-size: 11px; color: inherit; opacity: 0.6; text-align: right; margin-top: 4px; }
.quick-actions { padding: 12px 16px; display: flex; flex-wrap: wrap; gap: 8px; border-top: 1px solid #f0f0f0; }
.quick-tag { cursor: pointer; padding: 4px 12px; border-radius: 16px; transition: all 0.25s; font-size: 12px; }
.quick-tag:hover { background: #409eff !important; color: #fff !important; border-color: #409eff !important; }
.input-area { padding: 12px 16px; display: flex; gap: 12px; align-items: flex-end; border-top: 1px solid #f0f0f0; }
.input-area :deep(.el-textarea__inner) { border-radius: 8px; resize: none; }
.send-btn { height: 44px; flex-shrink: 0; border-radius: 8px; }
.suggestion-card { border-radius: 12px; }
.suggestion-card :deep(.el-card__header) { padding: 14px 20px; border-bottom-color: #f0f0f0; }
.suggestion-header { display: flex; align-items: center; gap: 8px; font-size: 15px; font-weight: 600; color: #303133; }
.suggestion-body { display: flex; flex-direction: column; gap: 16px; }
.score-num { margin-left: 8px; font-size: 12px; color: #909399; }
.conflict-alert { border-radius: 8px; }
.conflict-item { font-size: 13px; margin-top: 4px; color: #e6a23c; }
.alt-section-title { font-size: 14px; font-weight: 600; color: #303133; margin-bottom: 12px; }
.alt-reason { font-size: 12px; color: #909399; margin-top: 4px; }
.suggestion-actions { display: flex; justify-content: center; gap: 16px; padding-top: 8px; }
@media screen and (max-width: 768px) {
  .message-content { max-width: 85%; }
  .quick-tag { font-size: 11px !important; }
  .input-area { flex-direction: column; }
  .send-btn { width: 100%; }
}
</style>
