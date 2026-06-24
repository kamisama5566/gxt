<template>
  <div class="trip-planner-panel">
    <div class="planner-body">
      <!-- ====== 左侧配置面板 ====== -->
      <div class="config-panel">
        <div class="config-card">
          <div class="card-header">
            <el-icon><Setting /></el-icon>
            <span>行程配置</span>
          </div>

          <div class="config-body">
            <!-- 目的地 -->
            <div class="form-group">
              <label class="form-label">
                <el-icon><Location /></el-icon>
                目的地
              </label>
              <el-select
                v-model="form.destination"
                placeholder="选择旅行目的地"
                class="form-select"
                filterable
                clearable
              >
                <el-option-group label="热门城市">
                  <el-option v-for="c in hotCities" :key="c" :label="c" :value="c" />
                </el-option-group>
              </el-select>
            </div>

            <!-- 行程天数 -->
            <div class="form-group">
              <label class="form-label">
                <el-icon><Calendar /></el-icon>
                行程天数
              </label>
              <div class="days-picker">
                <button
                  v-for="d in dayOptions"
                  :key="d"
                  :class="['day-btn', { active: form.days === d }]"
                  @click="form.days = d"
                >{{ d }}天</button>
              </div>
            </div>

            <!-- 出行方式 -->
            <div class="form-group">
              <label class="form-label">
                <el-icon><Van /></el-icon>
                出行方式
              </label>
              <div class="tag-row">
                <button
                  v-for="s in travelStyles"
                  :key="s.value"
                  :class="['tag-btn', { active: form.travelStyle === s.value }]"
                  @click="form.travelStyle = s.value"
                >
                  <span class="tag-emoji">{{ s.emoji }}</span>
                  <span>{{ s.label }}</span>
                </button>
              </div>
            </div>

            <!-- 兴趣偏好 -->
            <div class="form-group">
              <label class="form-label">
                <el-icon><Star /></el-icon>
                兴趣偏好
                <span class="label-hint">（可多选）</span>
              </label>
              <div class="tag-row">
                <button
                  v-for="item in interests"
                  :key="item.value"
                  :class="['tag-btn', { active: form.interests.includes(item.value) }]"
                  @click="toggleInterest(item.value)"
                >
                  <span class="tag-emoji">{{ item.emoji }}</span>
                  <span>{{ item.label }}</span>
                </button>
              </div>
            </div>

            <!-- 预算范围 -->
            <div class="form-group">
              <label class="form-label">
                <el-icon><Money /></el-icon>
                预算范围
              </label>
              <div class="budget-options">
                <button
                  v-for="b in budgets"
                  :key="b.value"
                  :class="['budget-btn', { active: form.budget === b.value }]"
                  @click="form.budget = b.value"
                >
                  <span class="budget-label">{{ b.label }}</span>
                  <span class="budget-desc">{{ b.desc }}</span>
                </button>
              </div>
            </div>

            <!-- 生成按钮 -->
            <button
              class="generate-btn"
              :disabled="!canGenerate || generating"
              @click="generatePlan"
            >
              <el-icon v-if="!generating"><MagicStick /></el-icon>
              <span v-if="generating" class="btn-spinner"></span>
              <span>{{ generating ? 'AI 正在规划中...' : '生成行程方案' }}</span>
            </button>
          </div>
        </div>
      </div>

      <!-- ====== 右侧结果面板 ====== -->
      <div class="result-panel">
        <!-- 空状态 -->
        <div v-if="!planContent && !generating" class="result-empty">
          <div class="empty-card">
            <div class="empty-illustration">🗺️</div>
            <h3>定制你的专属行程</h3>
            <p>在左侧配置好目的地、天数和偏好，<br/>点击「生成行程方案」即可获得 AI 智能规划</p>
            <div class="empty-features">
              <div class="feature-item">
                <span class="feature-dot"></span>
                每日详细时间安排
              </div>
              <div class="feature-item">
                <span class="feature-dot"></span>
                景点&美食推荐
              </div>
              <div class="feature-item">
                <span class="feature-dot"></span>
                交通&住宿建议
              </div>
            </div>
          </div>
        </div>

        <!-- 生成中骨架屏 -->
        <div v-if="generating" class="result-card">
          <div class="card-header">
            <el-icon><MagicStick /></el-icon>
            <span>正在生成行程方案...</span>
          </div>
          <div class="result-body">
            <el-skeleton animated :rows="2" style="margin-bottom:20px" />
            <div v-for="i in form.days || 3" :key="i" style="margin-bottom:24px">
              <el-skeleton animated :rows="1" style="width:30%;margin-bottom:12px" />
              <el-skeleton animated :rows="3" />
            </div>
          </div>
        </div>

        <!-- 生成结果 -->
        <div v-if="planContent && !generating" class="result-card">
          <div class="card-header">
            <el-icon><MagicStick /></el-icon>
            <span>{{ planTitle }}</span>
            <div class="header-actions">
              <button class="action-btn" title="重新生成" @click="generatePlan">
                <el-icon :size="16"><Refresh /></el-icon>
              </button>
            </div>
          </div>
          <div class="result-body">
            <div class="plan-content" v-html="renderMarkdown(planContent)"></div>

            <!-- 底部操作 -->
            <div class="result-footer">
              <button class="footer-btn" @click="generatePlan">
                <el-icon><Refresh /></el-icon>
                <span>重新生成</span>
              </button>
              <button class="footer-btn primary" @click="copyPlan">
                <el-icon><DocumentCopy /></el-icon>
                <span>{{ copied ? '已复制' : '复制方案' }}</span>
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { Location, Calendar, Van, Star, Money, Setting, MagicStick, Refresh, DocumentCopy } from '@element-plus/icons-vue'
import { marked } from 'marked'

const CACHE_KEY = 'trip_planner_state'

function loadCache() {
  try {
    const raw = localStorage.getItem(CACHE_KEY)
    if (raw) return JSON.parse(raw)
  } catch {}
  return null
}

function saveCache(data) {
  try {
    localStorage.setItem(CACHE_KEY, JSON.stringify(data))
  } catch {}
}

const cached = loadCache()

const form = ref({
  destination: cached?.form?.destination || '',
  days: cached?.form?.days || 3,
  travelStyle: cached?.form?.travelStyle || '自由行',
  interests: cached?.form?.interests || [],
  budget: cached?.form?.budget || '舒适标准'
})

const generating = ref(false)
const planContent = ref(cached?.planContent || '')
const planTitle = ref(cached?.planTitle || '')

watch(form, (val) => {
  saveCache({
    form: val,
    planContent: planContent.value,
    planTitle: planTitle.value
  })
}, { deep: true })

watch([planContent, planTitle], () => {
  saveCache({
    form: form.value,
    planContent: planContent.value,
    planTitle: planTitle.value
  })
})
const copied = ref(false)

const canGenerate = computed(() => form.value.destination && form.value.days >= 1 && form.value.days <= 10)

const hotCities = ['桂林', '南宁', '柳州', '北海', '崇左', '百色', '梧州', '钦州', '防城港', '贵港', '玉林', '来宾', '贺州', '河池']

const dayOptions = [1, 2, 3, 4, 5, 6, 7]

const travelStyles = [
  { value: '自由行', label: '自由行', emoji: '🎒' },
  { value: '跟团游', label: '跟团游', emoji: '🚩' },
  { value: '自驾游', label: '自驾游', emoji: '🚗' },
]

const interests = [
  { value: '自然风光', label: '自然风光', emoji: '🏔️' },
  { value: '美食之旅', label: '美食之旅', emoji: '🍜' },
  { value: '历史文化', label: '历史文化', emoji: '🏛️' },
  { value: '摄影打卡', label: '摄影打卡', emoji: '📸' },
  { value: '亲子游玩', label: '亲子游玩', emoji: '👨‍👩‍👧' },
  { value: '休闲度假', label: '休闲度假', emoji: '🌴' },
]

const budgets = [
  { value: '经济实惠', label: '经济实惠', desc: '人均200-500元/天' },
  { value: '舒适标准', label: '舒适标准', desc: '人均500-1000元/天' },
  { value: '高端奢华', label: '高端奢华', desc: '人均1000元+/天' },
]

function toggleInterest(value) {
  const idx = form.value.interests.indexOf(value)
  if (idx === -1) {
    form.value.interests.push(value)
  } else {
    form.value.interests.splice(idx, 1)
  }
}

function renderMarkdown(text) {
  if (!text) return ''
  return marked.parse(text, { breaks: true, gfm: true })
}

async function generatePlan() {
  if (!canGenerate.value || generating.value) return

  generating.value = true
  planContent.value = ''
  planTitle.value = `${form.value.destination} · ${form.value.days}天${form.value.travelStyle}`

  try {
    const res = await axios.post('/api/ai/trip-plan', {
      destination: form.value.destination,
      days: form.value.days,
      travelStyle: form.value.travelStyle,
      interests: form.value.interests,
      budget: form.value.budget
    }, { timeout: 90000 })

    if (res.data?.success) {
      planContent.value = res.data.content
      ElMessage.success('行程方案生成成功')
    } else {
      planContent.value = '抱歉，行程生成失败：' + (res.data?.error || '未知错误')
      ElMessage.error('生成失败')
    }
  } catch (e) {
    console.error('行程规划请求失败:', e)
    planContent.value = '网络请求失败，请检查后端服务是否启动。'
    ElMessage.error('生成失败，请重试')
  } finally {
    generating.value = false
  }
}

async function copyPlan() {
  try {
    const text = planContent.value.replace(/<[^>]*>/g, '')
    await navigator.clipboard.writeText(text)
    copied.value = true
    ElMessage.success('方案已复制到剪贴板')
    setTimeout(() => { copied.value = false }, 2000)
  } catch {
    ElMessage.error('复制失败，请手动复制')
  }
}
</script>

<style scoped>
/* ========== 主体双栏 ========== */
.planner-body {
  max-width: 1280px;
  margin: 0 auto 60px;
  padding: 0 24px;
  display: grid;
  grid-template-columns: 380px 1fr;
  gap: 28px;
  align-items: start;
}

/* ========== 左侧配置面板 ========== */
.config-card {
  background: rgba(255,255,255,0.50);
  backdrop-filter: blur(10px) saturate(160%);
  -webkit-backdrop-filter: blur(10px) saturate(160%);
  border: 1px solid rgba(255,255,255,0.65);
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 0 2px 16px rgba(0,0,0,0.035);
  position: sticky;
  top: 80px;
}

.config-card .card-header {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 22px 28px;
  border-bottom: 1px solid rgba(0,0,0,0.04);
  font-size: 17px;
  font-weight: 700;
  color: #1e293b;
  position: relative;
}

.config-card .card-header::before {
  content: '';
  width: 4px;
  height: 22px;
  background: linear-gradient(180deg, #6366f1, #8b5cf6);
  border-radius: 2px;
  margin-right: 2px;
}

.config-card .card-header .el-icon {
  color: #6366f1;
  font-size: 20px;
}

.config-body {
  padding: 24px 28px 28px;
}

/* 表单项 */
.form-group {
  margin-bottom: 28px;
}

.form-label {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  font-weight: 700;
  color: #334155;
  margin-bottom: 12px;
}

.form-label .el-icon {
  color: #6366f1;
  font-size: 16px;
}

.label-hint {
  font-weight: 400;
  font-size: 12px;
  color: #94a3b8;
}

/* 下拉选择器 */
.form-select {
  width: 100%;
}

.form-select :deep(.el-input__wrapper) {
  border-radius: 14px !important;
  background: rgba(255,255,255,0.55) !important;
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border: 1px solid rgba(255,255,255,0.6);
  box-shadow: none !important;
  transition: all 0.25s;
}

.form-select :deep(.el-input__wrapper:hover) {
  border-color: rgba(99,102,241,0.3);
}

.form-select :deep(.el-input__wrapper.is-focus) {
  border-color: rgba(99,102,241,0.5);
  box-shadow: 0 0 0 3px rgba(99,102,241,0.08) !important;
}

/* 天数选择器 */
.days-picker {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.day-btn {
  width: 42px;
  height: 42px;
  border-radius: 14px;
  border: 1px solid rgba(0,0,0,0.06);
  background: rgba(255,255,255,0.5);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  font-size: 13px;
  font-weight: 600;
  color: #64748b;
  cursor: pointer;
  transition: all 0.25s;
  display: flex;
  align-items: center;
  justify-content: center;
}

.day-btn:hover {
  border-color: rgba(99,102,241,0.3);
  color: #6366f1;
  background: rgba(99,102,241,0.06);
}

.day-btn.active {
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  color: #fff;
  border-color: transparent;
  box-shadow: 0 4px 12px rgba(99,102,241,0.3);
}

/* 标签按钮 */
.tag-row {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.tag-btn {
  display: flex;
  align-items: center;
  gap: 5px;
  padding: 8px 14px;
  border-radius: 14px;
  border: 1px solid rgba(0,0,0,0.06);
  background: rgba(255,255,255,0.5);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  font-size: 13px;
  font-weight: 500;
  color: #64748b;
  cursor: pointer;
  transition: all 0.25s;
}

.tag-btn:hover {
  border-color: rgba(99,102,241,0.3);
  color: #6366f1;
  background: rgba(99,102,241,0.05);
}

.tag-btn.active {
  background: rgba(99,102,241,0.08);
  border-color: rgba(99,102,241,0.4);
  color: #6366f1;
  font-weight: 600;
}

.tag-emoji {
  font-size: 15px;
}

/* 预算选项 */
.budget-options {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.budget-btn {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-radius: 14px;
  border: 1px solid rgba(0,0,0,0.06);
  background: rgba(255,255,255,0.5);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  cursor: pointer;
  transition: all 0.25s;
  text-align: left;
}

.budget-btn:hover {
  border-color: rgba(99,102,241,0.3);
  background: rgba(99,102,241,0.04);
}

.budget-btn.active {
  border-color: rgba(99,102,241,0.4);
  background: rgba(99,102,241,0.08);
}

.budget-label {
  font-size: 14px;
  font-weight: 600;
  color: #1e293b;
}

.budget-desc {
  font-size: 12px;
  color: #94a3b8;
}

.budget-btn.active .budget-label { color: #6366f1; }
.budget-btn.active .budget-desc { color: #818cf8; }

/* 生成按钮 */
.generate-btn {
  width: 100%;
  padding: 16px;
  margin-top: 8px;
  border-radius: 18px;
  border: none;
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  color: #fff;
  font-size: 16px;
  font-weight: 700;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  transition: all 0.35s cubic-bezier(0.25, 0.1, 0.25, 1);
  box-shadow: 0 4px 16px rgba(99,102,241,0.3);
  letter-spacing: 0.5px;
}

.generate-btn:hover:not(:disabled) {
  box-shadow: 0 8px 28px rgba(99,102,241,0.45);
  transform: translateY(-2px);
}

.generate-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn-spinner {
  width: 18px;
  height: 18px;
  border: 2px solid rgba(255,255,255,0.3);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin { to { transform: rotate(360deg); } }

/* ========== 右侧结果面板 ========== */
.result-panel {
  min-height: 500px;
}

/* 空状态 */
.result-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 500px;
}

.empty-card {
  text-align: center;
  padding: 60px 40px;
}

.empty-illustration {
  font-size: 72px;
  margin-bottom: 20px;
  filter: drop-shadow(0 4px 12px rgba(99,102,241,0.2));
}

.empty-card h3 {
  font-size: 22px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 8px;
}

.empty-card p {
  font-size: 14px;
  color: #94a3b8;
  line-height: 1.7;
  margin: 0 0 28px;
}

.empty-features {
  display: inline-flex;
  flex-direction: column;
  gap: 12px;
  text-align: left;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  color: #475569;
  font-weight: 500;
}

.feature-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
}

/* 结果卡片 */
.result-card {
  background: rgba(255,255,255,0.50);
  backdrop-filter: blur(10px) saturate(160%);
  -webkit-backdrop-filter: blur(10px) saturate(160%);
  border: 1px solid rgba(255,255,255,0.65);
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 0 2px 16px rgba(0,0,0,0.035);
  animation: cardFadeIn 0.5s ease;
}

@keyframes cardFadeIn {
  from { opacity: 0; transform: translateY(16px); }
  to { opacity: 1; transform: translateY(0); }
}

.result-card .card-header {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 22px 28px;
  border-bottom: 1px solid rgba(0,0,0,0.04);
  font-size: 17px;
  font-weight: 700;
  color: #1e293b;
}

.result-card .card-header::before {
  content: '';
  width: 4px;
  height: 22px;
  background: linear-gradient(180deg, #6366f1, #8b5cf6);
  border-radius: 2px;
  margin-right: 2px;
}

.result-card .card-header .el-icon {
  color: #6366f1;
  font-size: 20px;
}

.header-actions {
  margin-left: auto;
  display: flex;
  gap: 4px;
}

.action-btn {
  width: 34px;
  height: 34px;
  border-radius: 10px;
  border: 1px solid rgba(0,0,0,0.06);
  background: rgba(255,255,255,0.55);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  color: #64748b;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
}

.action-btn:hover {
  background: rgba(99,102,241,0.08);
  color: #6366f1;
  border-color: rgba(99,102,241,0.3);
}

/* 结果正文 */
.result-body {
  padding: 28px;
}

.plan-content {
  font-size: 15px;
  line-height: 1.9;
  color: #334155;
  word-break: break-word;
  overflow-wrap: break-word;
}

.plan-content :deep(h1),
.plan-content :deep(h2) {
  font-size: 20px;
  margin: 20px 0 12px;
  color: #1e3a8a;
  font-weight: 700;
  padding-bottom: 8px;
  border-bottom: 2px solid rgba(99,102,241,0.12);
}

.plan-content :deep(h3) {
  font-size: 17px;
  margin: 16px 0 8px;
  color: #4338ca;
  font-weight: 700;
}

.plan-content :deep(h4) {
  font-size: 15px;
  margin: 12px 0 6px;
  color: #6366f1;
  font-weight: 600;
}

.plan-content :deep(p) { margin: 6px 0; }

.plan-content :deep(ul),
.plan-content :deep(ol) {
  padding-left: 22px;
  margin: 8px 0;
}

.plan-content :deep(li) { margin: 4px 0; }

.plan-content :deep(strong) {
  color: #1e40af;
  font-weight: 700;
}

.plan-content :deep(blockquote) {
  margin: 12px 0;
  padding: 12px 18px;
  background: rgba(99,102,241,0.04);
  border-left: 4px solid #6366f1;
  border-radius: 0 12px 12px 0;
  color: #475569;
}

.plan-content :deep(code) {
  background: rgba(0,0,0,0.04);
  padding: 2px 8px;
  border-radius: 6px;
  font-size: 13px;
}

/* 底部操作 */
.result-footer {
  display: flex;
  gap: 12px;
  margin-top: 32px;
  padding-top: 20px;
  border-top: 1px solid rgba(0,0,0,0.05);
}

.footer-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 20px;
  border-radius: 20px;
  border: 1px solid rgba(0,0,0,0.08);
  background: rgba(255,255,255,0.55);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  color: #475569;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.25s;
}

.footer-btn:hover {
  border-color: rgba(99,102,241,0.3);
  color: #6366f1;
  background: rgba(99,102,241,0.05);
}

.footer-btn.primary {
  border-color: rgba(99,102,241,0.25);
  background: rgba(99,102,241,0.06);
  color: #6366f1;
}

.footer-btn.primary:hover {
  background: rgba(99,102,241,0.12);
  border-color: rgba(99,102,241,0.4);
}

/* ========== Responsive ========== */
@media (max-width: 900px) {
  .planner-body {
    grid-template-columns: 1fr;
  }
  .config-card { position: static; }
  .result-panel { min-height: 300px; }
}
</style>
