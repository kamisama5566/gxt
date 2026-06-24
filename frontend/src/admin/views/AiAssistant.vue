<template>
  <div class="ai-assistant">
    <div class="chat-container">
      <!-- 头部 -->
      <div class="chat-header">
        <div class="header-brand">
          <span class="ai-icon">🤖</span>
          <div>
            <h2>桂小游 · AI 旅游助手</h2>
            <p>广西旅游智能顾问，随时为你解答</p>
          </div>
        </div>
        <el-button text @click="clearChat" :disabled="messages.length === 0">
          <el-icon><Delete /></el-icon>
          清空对话
        </el-button>
      </div>

      <!-- 消息区域 -->
      <div class="chat-messages" ref="msgContainer">
        <!-- 欢迎消息 -->
        <div v-if="messages.length === 0" class="welcome-area">
          <div class="welcome-icon">🗺️</div>
          <h3>你好！我是桂小游</h3>
          <p>你的广西旅游专属AI助手，我可以帮你：</p>
          <div class="feature-grid">
            <div class="feature-item" v-for="f in features" :key="f.icon">
              <span class="feature-icon">{{ f.icon }}</span>
              <span>{{ f.text }}</span>
            </div>
          </div>
          <p class="hint-text">试试下面的问题，或直接输入你想了解的~</p>
        </div>

        <!-- 消息气泡 -->
        <div
          v-for="(msg, i) in messages"
          :key="i"
          :class="['message-row', msg.role]"
        >
          <div class="message-avatar">
            {{ msg.role === 'user' ? '👤' : '🤖' }}
          </div>
          <div class="message-bubble">
            <div v-if="msg.role === 'assistant'" class="message-content" v-html="renderMarkdown(msg.content)"></div>
            <div v-else class="message-content">{{ msg.content }}</div>
            <div class="message-time">{{ msg.time }}</div>
          </div>
        </div>

        <!-- 加载动画 -->
        <div v-if="loading" class="message-row assistant">
          <div class="message-avatar">🤖</div>
          <div class="message-bubble typing-bubble">
            <span class="dot"></span><span class="dot"></span><span class="dot"></span>
          </div>
        </div>
      </div>

      <!-- 建议问题（新对话时显示） -->
      <div v-if="messages.length === 0" class="suggestions-bar">
        <span class="suggest-label">💡 试试问：</span>
        <el-button
          v-for="q in suggestedQuestions"
          :key="q"
          size="small"
          round
          class="suggest-btn"
          @click="sendMessage(q)"
        >{{ q }}</el-button>
      </div>

      <!-- 输入区域 -->
      <div class="chat-input-area">
        <el-input
          v-model="inputText"
          placeholder="输入你的问题，如：推荐桂林3日游路线..."
          class="chat-input"
          :rows="2"
          type="textarea"
          :disabled="loading"
          @keydown.enter.exact.prevent="sendMessage()"
          @keydown.shift.enter.exact="inputText += '\n'"
          resize="none"
        >
          <template #suffix>
            <el-button
              type="primary"
              :disabled="!inputText.trim() || loading"
              @click="sendMessage()"
              class="send-btn"
            >
              <el-icon><Promotion /></el-icon>
            </el-button>
          </template>
        </el-input>
      </div>
    </div>
  </div>
</template>

<script setup>
defineOptions({ name: 'AiAssistant' })
import { ref, nextTick, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { Delete, Promotion } from '@element-plus/icons-vue'
import { marked } from 'marked'

marked.use({ breaks: true, gfm: true })

const messages = ref([])
const inputText = ref('')
const loading = ref(false)
const msgContainer = ref(null)

const features = [
  { icon: '🗺️', text: '规划景点游玩攻略' },
  { icon: '🍜', text: '推荐当地特色美食' },
  { icon: '🏨', text: '推荐住宿酒店' },
  { icon: '🚗', text: '规划出行交通路线' },
  { icon: '📸', text: '推荐最佳拍照打卡点' },
  { icon: '🌤️', text: '建议最佳旅游季节' },
]

const suggestedQuestions = [
  '推荐桂林3日游路线',
  '漓江有哪些必玩景点？',
  '北海涠洲岛怎么玩？',
  '南宁有什么特色美食？',
  '广西有哪些5A景区？',
  '柳州除了螺蛳粉还有什么？',
]

function renderMarkdown(text) {
  if (!text) return ''
  return marked.parse(text)
}

function getTime() {
  return new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}

async function sendMessage(text) {
  const content = (text || inputText.value).trim()
  if (!content || loading.value) return

  inputText.value = ''

  // 添加用户消息
  messages.value.push({ role: 'user', content, time: getTime() })
  await scrollToBottom()

  // 构建消息历史（发给API）
  const history = messages.value.map(m => ({ role: m.role, content: m.content }))

  loading.value = true
  try {
    const res = await axios.post('/api/ai/chat', { messages: history }, { timeout: 60000 })
    if (res.data.success) {
      messages.value.push({ role: 'assistant', content: res.data.content, time: getTime() })
    } else {
      messages.value.push({ role: 'assistant', content: '抱歉，出了点问题：' + (res.data.error || '未知错误'), time: getTime() })
    }
  } catch (e) {
    console.error('AI请求失败:', e)
    messages.value.push({ role: 'assistant', content: '网络请求失败，请检查后端服务是否启动。', time: getTime() })
  } finally {
    loading.value = false
    await scrollToBottom()
  }
}

function clearChat() {
  messages.value = []
  inputText.value = ''
}

async function scrollToBottom() {
  await nextTick()
  if (msgContainer.value) {
    msgContainer.value.scrollTop = msgContainer.value.scrollHeight
  }
}

defineExpose({ fetchData: () => {} })
</script>

<style scoped>
.ai-assistant {
  height: 100%;
  display: flex;
  animation: fadeIn 0.25s ease;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(8px); }
  to { opacity: 1; transform: translateY(0); }
}

.chat-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: white;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.06);
  overflow: hidden;
}

/* ====== 头部 ====== */
.chat-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 24px;
  border-bottom: 1px solid #f1f5f9;
  background: linear-gradient(135deg, #eff6ff 0%, #faf5ff 100%);
}

.header-brand {
  display: flex;
  align-items: center;
  gap: 12px;
}

.ai-icon {
  font-size: 32px;
}

.header-brand h2 {
  margin: 0;
  font-size: 18px;
  font-weight: 700;
  color: #1e3a8a;
}

.header-brand p {
  margin: 2px 0 0;
  font-size: 12px;
  color: #64748b;
}

/* ====== 消息区域 ====== */
.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px 24px;
  background: #fafbfc;
}

/* 欢迎区 */
.welcome-area {
  text-align: center;
  padding: 32px 0;
}

.welcome-icon {
  font-size: 56px;
  margin-bottom: 12px;
}

.welcome-area h3 {
  font-size: 22px;
  color: #1e293b;
  margin: 0 0 8px;
}

.welcome-area > p {
  color: #64748b;
  font-size: 14px;
  margin: 0 0 16px;
}

.feature-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
  max-width: 480px;
  margin: 0 auto 20px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 6px;
  background: white;
  padding: 10px 14px;
  border-radius: 10px;
  font-size: 13px;
  color: #475569;
  box-shadow: 0 1px 2px rgba(0,0,0,0.04);
}

.feature-icon {
  font-size: 18px;
}

.hint-text {
  color: #94a3b8;
  font-size: 13px;
}

/* 消息行 */
.message-row {
  display: flex;
  gap: 10px;
  margin-bottom: 18px;
  max-width: 85%;
}

.message-row.user {
  margin-left: auto;
  flex-direction: row-reverse;
}

.message-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #f1f5f9;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  flex-shrink: 0;
}

.message-row.user .message-avatar {
  background: #dbeafe;
}

.message-row.assistant .message-avatar {
  background: #fef3c7;
}

.message-bubble {
  padding: 12px 16px;
  border-radius: 12px;
  font-size: 14px;
  line-height: 1.7;
}

.message-row.user .message-bubble {
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  color: white;
}

.message-row.assistant .message-bubble {
  background: white;
  color: #334155;
  box-shadow: 0 1px 3px rgba(0,0,0,0.06);
}

.message-content {
  word-break: break-word;
}

/* Markdown 内容样式 */
.message-content :deep(h1),
.message-content :deep(h2),
.message-content :deep(h3) {
  font-size: 15px;
  font-weight: 600;
  margin: 8px 0 4px;
  color: #1e3a8a;
}

.message-content :deep(p) {
  margin: 4px 0;
}

.message-content :deep(ul),
.message-content :deep(ol) {
  padding-left: 20px;
  margin: 4px 0;
}

.message-content :deep(li) {
  margin: 2px 0;
}

.message-content :deep(strong) {
  font-weight: 600;
  color: #1e40af;
}

.message-content :deep(code) {
  background: #f1f5f9;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 13px;
}

.message-content :deep(blockquote) {
  border-left: 3px solid #3b82f6;
  padding-left: 12px;
  margin: 8px 0;
  color: #64748b;
}

.message-time {
  font-size: 11px;
  color: #94a3b8;
  margin-top: 4px;
  text-align: right;
}

.message-row.user .message-time {
  color: rgba(255,255,255,0.7);
}

/* 打字动画 */
.typing-bubble {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 16px 20px;
}

.dot {
  width: 6px;
  height: 6px;
  background: #94a3b8;
  border-radius: 50%;
  animation: bounce 1.4s infinite ease-in-out both;
}

.dot:nth-child(1) { animation-delay: -0.32s; }
.dot:nth-child(2) { animation-delay: -0.16s; }
.dot:nth-child(3) { animation-delay: 0s; }

@keyframes bounce {
  0%, 80%, 100% { transform: scale(0); }
  40% { transform: scale(1); }
}

/* ====== 建议问题 ====== */
.suggestions-bar {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 24px;
  border-top: 1px solid #f1f5f9;
  flex-wrap: wrap;
  background: #fafbfc;
}

.suggest-label {
  font-size: 13px;
  color: #64748b;
  white-space: nowrap;
  font-weight: 500;
}

.suggest-btn {
  border: 1px solid #e2e8f0;
  color: #475569;
  background: white;
  font-size: 12px;
  transition: all 0.2s;
}

.suggest-btn:hover {
  border-color: #3b82f6;
  color: #3b82f6;
  background: #eff6ff;
}

/* ====== 输入区 ====== */
.chat-input-area {
  padding: 16px 24px;
  border-top: 1px solid #f1f5f9;
  background: white;
}

.chat-input :deep(.el-textarea__inner) {
  border-radius: 12px;
  padding: 12px 40px 12px 16px;
  font-size: 14px;
  line-height: 1.6;
  border-color: #e2e8f0;
  transition: border-color 0.2s;
}

.chat-input :deep(.el-textarea__inner):focus {
  border-color: #3b82f6;
  box-shadow: 0 0 0 3px rgba(59,130,246,0.1);
}

.send-btn {
  position: absolute;
  right: 8px;
  bottom: 8px;
  border-radius: 8px;
  width: 36px;
  height: 36px;
  padding: 0;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 响应式 */
@media (max-width: 768px) {
  .feature-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .message-row {
    max-width: 95%;
  }
}
</style>
