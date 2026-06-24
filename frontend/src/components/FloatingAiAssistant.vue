<template>
  <div v-if="!isAdminRoute" class="floating-ai">
    <!-- 展开的聊天面板 -->
    <transition name="panel">
      <div v-if="isOpen" class="chat-panel" @paste="onPaste" @dragover.prevent @dragenter="dragOver = true" @dragleave="dragOver = false" @drop.prevent="onDrop">
        <div class="panel-header">
          <div class="header-left">
            <span class="bot-avatar">🤖</span>
            <div>
              <span class="bot-name">桂小游</span>
              <span class="bot-status">在线</span>
            </div>
          </div>
          <div class="header-actions">
            <button class="action-btn" title="清空对话" @click="clearChat" :disabled="messages.length === 0">
              <el-icon :size="16"><Delete /></el-icon>
            </button>
            <button class="action-btn" title="关闭" @click="isOpen = false">
              <el-icon :size="16"><Close /></el-icon>
            </button>
          </div>
        </div>

        <div class="panel-body" ref="msgContainer">
          <div v-if="dragOver" class="drop-overlay">
            <span class="drop-icon">📷</span>
            <span>松手上传图片识别景点</span>
          </div>
          <div v-if="messages.length === 0" class="welcome">
            <p class="welcome-title">👋 你好！我是桂小游</p>
            <p class="welcome-desc">你的广西旅游AI助手，随时为你解答~</p>
            <div class="quick-asks">
              <button
                v-for="q in quickQuestions"
                :key="q"
                class="quick-btn"
                @click="sendMessage(q)"
              >{{ q }}</button>
            </div>
          </div>

          <div
            v-for="(msg, i) in messages"
            :key="i"
            :class="['msg-row', msg.role]"
          >
            <span class="msg-avatar">{{ msg.role === 'user' ? '👤' : '🤖' }}</span>
            <div class="msg-bubble">
              <img
                v-if="msg.imageUrl"
                :src="msg.imageUrl"
                class="msg-image"
                @click="previewImage = msg.imageUrl"
              />
              <div v-if="msg.role === 'assistant'" class="msg-text" v-html="renderMarkdown(msg.content)"></div>
              <div v-else class="msg-text">{{ msg.content }}</div>
            </div>
          </div>

          <div v-if="loading" class="msg-row assistant">
            <span class="msg-avatar">🤖</span>
            <div class="msg-bubble typing">
              <span class="dot"></span><span class="dot"></span><span class="dot"></span>
            </div>
          </div>
        </div>

        <div class="panel-footer">
          <input
            ref="fileInput"
            type="file"
            accept="image/*"
            style="display:none"
            @change="onFileSelected"
          />
          <button
            class="upload-btn"
            :disabled="loading"
            title="上传图片识别景点"
            @click="$refs.fileInput.click()"
          >
            <el-icon :size="18"><Camera /></el-icon>
          </button>
          <input
            v-model="inputText"
            class="chat-input"
            placeholder="输入问题..."
            :disabled="loading"
            @keydown.enter="sendMessage()"
          />
          <button
            class="send-btn"
            :disabled="!inputText.trim() || loading"
            @click="sendMessage()"
          >
            <el-icon :size="18"><Promotion /></el-icon>
          </button>
        </div>
        <div v-if="previewImage" class="image-preview-overlay" @click="previewImage = null">
          <img :src="previewImage" class="preview-img" @click.stop />
          <button class="preview-close" @click="previewImage = null">
            <el-icon :size="24"><Close /></el-icon>
          </button>
        </div>
      </div>
    </transition>

    <!-- 悬浮按钮 -->
    <transition name="btn">
      <button
        v-if="!isOpen"
        class="float-btn"
        :style="btnStyle"
        @mousedown="startDrag"
        @click="onBtnClick"
      >
        <span class="btn-icon">🤖</span>
        <span class="btn-pulse"></span>
      </button>
    </transition>
  </div>
</template>

<script setup>
import { ref, computed, nextTick, watch } from 'vue'
import { useRoute } from 'vue-router'
import axios from 'axios'
import { Delete, Close, Promotion, Camera } from '@element-plus/icons-vue'
import { marked } from 'marked'

marked.use({ breaks: true, gfm: true })

const route = useRoute()
const isOpen = ref(false)
const messages = ref([])
const inputText = ref('')
const loading = ref(false)
const fileInput = ref(null)
const dragOver = ref(false)
const previewImage = ref(null)
const pendingImage = ref(null)
const msgContainer = ref(null)

const isAdminRoute = computed(() => route.path.startsWith('/admin'))

const quickQuestions = [
  '推荐桂林3日游路线',
  '北海涠洲岛怎么玩？',
  '南宁有什么特色美食？',
  '广西有哪些5A景区？',
]

// ---- 拖拽 ----
const btnPos = ref({ x: null, y: null })
const dragging = ref(false)
const dragStart = ref({ x: 0, y: 0 })
const dragOffset = ref({ x: 0, y: 0 })

const btnStyle = computed(() => {
  if (btnPos.value.x == null) return {}
  return {
    right: 'auto',
    bottom: 'auto',
    left: btnPos.value.x + 'px',
    top: btnPos.value.y + 'px',
  }
})

function startDrag(e) {
  if (e.button !== 0) return
  dragging.value = true
  const rect = e.currentTarget.getBoundingClientRect()
  dragStart.value = { x: e.clientX, y: e.clientY }
  dragOffset.value = { x: e.clientX - rect.left, y: e.clientY - rect.top }
  e.preventDefault()
}

function onDrag(e) {
  if (!dragging.value) return
  const x = e.clientX - dragOffset.value.x
  const y = e.clientY - dragOffset.value.y
  btnPos.value = {
    x: Math.max(0, Math.min(window.innerWidth - 60, x)),
    y: Math.max(0, Math.min(window.innerHeight - 60, y)),
  }
}

function stopDrag() {
  dragging.value = false
}

let moved = false
function onBtnClick() {
  if (moved) {
    moved = false
    return
  }
  isOpen.value = true
}

document.addEventListener('mousemove', (e) => {
  if (dragging.value) {
    moved = true
    onDrag(e)
  }
})
document.addEventListener('mouseup', stopDrag)

// ---- 初始化按钮位置 ----
function initPos() {
  btnPos.value = {
    x: window.innerWidth - 80,
    y: window.innerHeight - 160,
  }
}
if (typeof window !== 'undefined') {
  initPos()
  window.addEventListener('resize', () => {
    if (btnPos.value.x > window.innerWidth - 60) btnPos.value.x = window.innerWidth - 60
    if (btnPos.value.y > window.innerHeight - 60) btnPos.value.y = window.innerHeight - 60
  })
}

// ---- 聊天逻辑 ----
function renderMarkdown(text) {
  if (!text) return ''
  return marked.parse(text)
}

async function sendMessage(text) {
  const content = (text || inputText.value).trim()
  if (!content || loading.value) return

  inputText.value = ''
  messages.value.push({ role: 'user', content })
  await scrollToBottom()

  const history = messages.value.map(m => ({ role: m.role, content: m.content }))
  loading.value = true
  try {
    const res = await axios.post('/api/ai/chat', { messages: history }, { timeout: 60000 })
    if (res.data.success) {
      messages.value.push({ role: 'assistant', content: res.data.content })
    } else {
      messages.value.push({ role: 'assistant', content: '抱歉，出了点问题：' + (res.data.error || '未知错误') })
    }
  } catch (e) {
    console.error('AI请求失败:', e)
    const errMsg = e.response?.data?.error || e.message || '未知错误'
    messages.value.push({ role: 'assistant', content: '请求失败：' + errMsg })
  } finally {
    loading.value = false
    await scrollToBottom()
  }
}

function clearChat() {
  messages.value = []
  inputText.value = ''
  pendingImage.value = null
}

async function scrollToBottom() {
  await nextTick()
  if (msgContainer.value) {
    msgContainer.value.scrollTop = msgContainer.value.scrollHeight
  }
}

function onFileSelected(e) {
  const file = e.target.files[0]
  if (!file) return
  pendingImage.value = file
  sendImageMessage(file)
}

function onPaste(e) {
  const items = e.clipboardData?.items
  if (!items) return
  for (const item of items) {
    if (item.type.startsWith('image/')) {
      const file = item.getAsFile()
      pendingImage.value = file
      sendImageMessage(file)
      break
    }
  }
}

function onDrop(e) {
  dragOver.value = false
  const file = e.dataTransfer?.files[0]
  if (!file || !file.type.startsWith('image/')) return
  pendingImage.value = file
  sendImageMessage(file)
}

async function sendImageMessage(file) {
  if (loading.value) return

  const previewUrl = URL.createObjectURL(file)
  const userText = inputText.value.trim() || '帮我看看这是哪个景点'
  inputText.value = ''

  messages.value.push({
    role: 'user',
    content: userText,
    imageUrl: previewUrl
  })
  await scrollToBottom()

  loading.value = true
  try {
    const formData = new FormData()
    formData.append('image', file)
    if (userText !== '帮我看看这是哪个景点') {
      formData.append('contextPrompt', userText)
    }

    const res = await axios.post('/api/ai/identify-spot', formData, {
      timeout: 60000,
      headers: { 'Content-Type': 'multipart/form-data' }
    })

    if (res.data.success) {
      const strat = res.data.strategy
        ? `\n\n${res.data.strategy}`
        : '\n\n攻略生成暂时不可用，请稍后再试。'
      messages.value.push({
        role: 'assistant',
        content: `### 📍 ${res.data.spotName}\n\n**城市：**${res.data.cityName}\n\n${res.data.description}${strat}`
      })
    } else {
      messages.value.push({
        role: 'assistant',
        content: '抱歉，识别失败：' + (res.data.error || '未知错误')
      })
    }
  } catch (e) {
    console.error('图片识别失败:', e)
    messages.value.push({
      role: 'assistant',
      content: '图片识别请求失败，请检查后端服务。'
    })
  } finally {
    loading.value = false
    pendingImage.value = null
    if (fileInput.value) fileInput.value.value = ''
    await scrollToBottom()
  }
}

watch(isOpen, async (val) => {
  if (val) await scrollToBottom()
})
</script>

<style scoped>
.floating-ai {
  position: fixed;
  z-index: 9999;
  pointer-events: none;
}

.floating-ai > * {
  pointer-events: auto;
}

/* ====== 悬浮按钮 ====== */
.float-btn {
  position: fixed;
  right: 20px;
  bottom: 120px;
  width: 60px;
  height: 60px;
  border-radius: 50%;
  border: none;
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  box-shadow: 0 4px 16px rgba(59, 130, 246, 0.45);
  cursor: grab;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: transform 0.2s, box-shadow 0.2s;
  z-index: 9999;
}

.float-btn:active {
  cursor: grabbing;
}

.float-btn:hover {
  transform: scale(1.08);
  box-shadow: 0 6px 24px rgba(59, 130, 246, 0.6);
}

.btn-icon {
  font-size: 28px;
  position: relative;
  z-index: 1;
}

.btn-pulse {
  position: absolute;
  inset: -4px;
  border-radius: 50%;
  border: 2px solid rgba(59, 130, 246, 0.3);
  animation: pulse-ring 2s ease-out infinite;
}

@keyframes pulse-ring {
  0% { transform: scale(1); opacity: 1; }
  100% { transform: scale(1.5); opacity: 0; }
}

/* ====== 聊天面板 ====== */
.chat-panel {
  position: fixed;
  right: 20px;
  bottom: 120px;
  width: 380px;
  height: 520px;
  max-height: calc(100vh - 140px);
  background: white;
  border-radius: 16px;
  box-shadow: 0 8px 40px rgba(0, 0, 0, 0.15), 0 0 0 1px rgba(0, 0, 0, 0.05);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
  background: linear-gradient(135deg, #eff6ff 0%, #faf5ff 100%);
  border-bottom: 1px solid #f1f5f9;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.bot-avatar {
  font-size: 28px;
}

.bot-name {
  display: block;
  font-size: 15px;
  font-weight: 600;
  color: #1e3a8a;
}

.bot-status {
  font-size: 11px;
  color: #22c55e;
}

.header-actions {
  display: flex;
  gap: 4px;
}

.action-btn {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  border: none;
  background: transparent;
  color: #94a3b8;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
}

.action-btn:hover {
  background: #f1f5f9;
  color: #475569;
}

.action-btn:disabled {
  opacity: 0.4;
  cursor: default;
}

/* ====== 消息区 ====== */
.panel-body {
  flex: 1;
  overflow-y: auto;
  padding: 14px 16px;
  background: #fafbfc;
  display: flex;
  flex-direction: column;
  gap: 14px;
  position: relative;
}

.welcome {
  text-align: center;
  padding: 20px 0;
}

.welcome-title {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
  margin: 0 0 4px;
}

.welcome-desc {
  font-size: 13px;
  color: #94a3b8;
  margin: 0 0 16px;
}

.quick-asks {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  justify-content: center;
}

.quick-btn {
  padding: 6px 14px;
  border-radius: 20px;
  border: 1px solid #e2e8f0;
  background: white;
  color: #475569;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.quick-btn:hover {
  border-color: #3b82f6;
  color: #3b82f6;
  background: #eff6ff;
}

/* 消息行 */
.msg-row {
  display: flex;
  gap: 8px;
  max-width: 92%;
}

.msg-row.user {
  align-self: flex-end;
  flex-direction: row-reverse;
}

.msg-avatar {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  background: #f1f5f9;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  flex-shrink: 0;
}

.msg-row.user .msg-avatar { background: #dbeafe; }
.msg-row.assistant .msg-avatar { background: #fef3c7; }

.msg-bubble {
  padding: 10px 14px;
  border-radius: 12px;
  font-size: 13px;
  line-height: 1.6;
}

.msg-row.user .msg-bubble {
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  color: white;
}

.msg-row.assistant .msg-bubble {
  background: white;
  color: #334155;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
}

.msg-text {
  word-break: break-word;
}

.msg-text :deep(h1),
.msg-text :deep(h2),
.msg-text :deep(h3) {
  font-size: 14px;
  margin: 6px 0 3px;
  color: #1e3a8a;
}

.msg-text :deep(p) { margin: 3px 0; }
.msg-text :deep(ul), .msg-text :deep(ol) { padding-left: 18px; margin: 3px 0; }
.msg-text :deep(strong) { color: #1e40af; }

/* 打字动画 */
.typing {
  display: flex;
  gap: 4px;
  padding: 14px 18px;
}

.dot {
  width: 5px;
  height: 5px;
  background: #94a3b8;
  border-radius: 50%;
  animation: bounce 1.4s infinite ease-in-out both;
}

.dot:nth-child(1) { animation-delay: -0.32s; }
.dot:nth-child(2) { animation-delay: -0.16s; }

@keyframes bounce {
  0%, 80%, 100% { transform: scale(0); }
  40% { transform: scale(1); }
}

/* ====== 输入区 ====== */
.panel-footer {
  display: flex;
  gap: 8px;
  padding: 12px 16px;
  border-top: 1px solid #f1f5f9;
  background: white;
}

.chat-input {
  flex: 1;
  border: 1px solid #e2e8f0;
  border-radius: 20px;
  padding: 8px 16px;
  font-size: 13px;
  outline: none;
  transition: border-color 0.2s;
  font-family: inherit;
}

.chat-input:focus {
  border-color: #3b82f6;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
}

.send-btn {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  border: none;
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  color: white;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
  flex-shrink: 0;
}

.send-btn:hover:not(:disabled) {
  transform: scale(1.05);
  box-shadow: 0 2px 8px rgba(59, 130, 246, 0.4);
}

.send-btn:disabled {
  opacity: 0.4;
  cursor: default;
}

/* ====== 过渡动画 ====== */
.panel-enter-active,
.panel-leave-active {
  transition: all 0.3s cubic-bezier(0.34, 1.56, 0.64, 1);
}

.panel-enter-from,
.panel-leave-to {
  opacity: 0;
  transform: translateY(20px) scale(0.95);
}

.btn-enter-active,
.btn-leave-active {
  transition: all 0.3s cubic-bezier(0.34, 1.56, 0.64, 1);
}

.btn-enter-from,
.btn-leave-to {
  opacity: 0;
  transform: scale(0);
}

.upload-btn {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  border: 1px solid #e2e8f0;
  background: white;
  color: #64748b;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
  flex-shrink: 0;
}
.upload-btn:hover:not(:disabled) {
  border-color: #3b82f6;
  color: #3b82f6;
  background: #eff6ff;
}
.upload-btn:disabled {
  opacity: 0.4;
  cursor: default;
}
.msg-image {
  max-width: 200px;
  max-height: 160px;
  border-radius: 8px;
  margin-bottom: 6px;
  cursor: pointer;
  object-fit: cover;
  border: 1px solid rgba(0,0,0,0.06);
}
.drop-overlay {
  position: absolute;
  inset: 0;
  background: rgba(59,130,246,0.92);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: white;
  font-size: 16px;
  font-weight: 500;
  z-index: 10;
  border-radius: 0 0 16px 16px;
}
.drop-icon {
  font-size: 48px;
}
.image-preview-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0,0,0,0.85);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 10000;
}
.preview-img {
  max-width: 90vw;
  max-height: 90vh;
  border-radius: 8px;
  object-fit: contain;
}
.preview-close {
  position: absolute;
  top: 20px;
  right: 20px;
  width: 40px;
  height: 40px;
  border-radius: 50%;
  border: none;
  background: rgba(255,255,255,0.15);
  color: white;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
}
.preview-close:hover {
  background: rgba(255,255,255,0.3);
}

@media (max-width: 480px) {
  .chat-panel {
    right: 4px;
    bottom: 80px;
    width: calc(100vw - 8px);
    height: 460px;
    border-radius: 16px 16px 0 0;
  }

  .float-btn {
    right: 12px;
    bottom: 80px;
    width: 52px;
    height: 52px;
  }

  .btn-icon { font-size: 24px; }
}
</style>
