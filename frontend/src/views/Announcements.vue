<template>
  <div class="announcements-page">
    <!-- 装饰性背景光晕 -->
    <div class="bg-orb orb-top"></div>
    <div class="bg-orb orb-bottom"></div>

    <div class="page-header">
      <div class="header-icon">
        <el-icon :size="32"><Bell /></el-icon>
      </div>
      <h1>系统公告</h1>
      <p>了解最新的旅游资讯和系统通知</p>
      <div class="header-line"></div>
    </div>

    <!-- 加载骨架屏 -->
    <div v-if="loading" class="announcements-list">
      <div v-for="i in 3" :key="'skeleton-' + i" class="skeleton-card">
        <div class="skeleton-header">
          <div class="skeleton-tag"></div>
          <div class="skeleton-title"></div>
          <div class="skeleton-date"></div>
        </div>
        <div class="skeleton-body">
          <div class="skeleton-line"></div>
          <div class="skeleton-line short"></div>
          <div class="skeleton-line medium"></div>
        </div>
      </div>
    </div>

    <!-- 空状态 -->
    <div v-else-if="announcements.length === 0" class="announcements-list">
      <div class="empty-state">
        <div class="empty-icon">
          <el-icon :size="48"><Bell /></el-icon>
        </div>
        <p>暂无公告</p>
        <span>有新公告时会第一时间通知您</span>
      </div>
    </div>

    <!-- 公告列表 -->
    <div v-else class="announcements-list">
      <div
        v-for="(item, index) in announcements"
        :key="item.id"
        class="announcement-card"
        :style="{ animationDelay: `${index * 0.08}s` }"
      >
        <div class="card-accent" :class="{ important: item.type === 1 }"></div>
        <div class="announcement-header">
          <div class="header-left">
            <span v-if="item.type === 1" class="badge badge-important">
              <span class="badge-dot"></span>
              重要
            </span>
            <span v-else class="badge badge-normal">
              <span class="badge-dot"></span>
              通知
            </span>
            <h3>{{ item.title }}</h3>
          </div>
          <span class="announcement-date">
            <el-icon :size="14"><Clock /></el-icon>
            {{ formatDate(item.publishTime) }}
          </span>
        </div>
        <div class="announcement-content" v-html="item.content"></div>
        <div class="card-footer">
          <span class="footer-link">
            查看详情
            <el-icon :size="14"><ArrowRight /></el-icon>
          </span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { Bell, Clock, ArrowRight } from '@element-plus/icons-vue'

const announcements = ref([])
const loading = ref(false)

const fetchAnnouncements = async () => {
  try {
    loading.value = true
    const res = await axios.get('/api/announcements/published')
    announcements.value = res.data
  } catch (e) {
    console.error('获取公告失败', e)
  } finally {
    loading.value = false
  }
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  const h = String(date.getHours()).padStart(2, '0')
  const min = String(date.getMinutes()).padStart(2, '0')
  return `${y}-${m}-${d} ${h}:${min}`
}

onMounted(() => {
  fetchAnnouncements()
})
</script>

<style scoped>
.announcements-page {
  position: relative;
  padding: 120px 40px 80px;
  max-width: 960px;
  margin: 0 auto;
  min-height: calc(100vh - 60px);
  overflow: hidden;
}

/* ========== 装饰性背景光晕 ========== */
.bg-orb {
  position: fixed;
  border-radius: 50%;
  pointer-events: none;
  z-index: 0;
}

.orb-top {
  top: -220px;
  right: -180px;
  width: 600px;
  height: 600px;
  background: radial-gradient(circle, rgba(99,102,241,0.10) 0%, transparent 70%);
}

.orb-bottom {
  bottom: -180px;
  left: -200px;
  width: 500px;
  height: 500px;
  background: radial-gradient(circle, rgba(139,92,246,0.07) 0%, transparent 70%);
}

/* ========== 页面头部 ========== */
.page-header {
  position: relative;
  z-index: 1;
  text-align: center;
  margin-bottom: 48px;
}

.header-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 64px;
  height: 64px;
  border-radius: 20px;
  background: rgba(255,255,255,0.55);
  backdrop-filter: blur(10px) saturate(180%);
  -webkit-backdrop-filter: blur(10px) saturate(180%);
  border: 1px solid rgba(255,255,255,0.65);
  box-shadow: 0 8px 32px rgba(99,102,241,0.12);
  color: #6366f1;
  margin-bottom: 20px;
}

.page-header h1 {
  font-size: 42px;
  font-weight: 800;
  background: linear-gradient(135deg, #1e3a8a 0%, #4f46e5 50%, #7c3aed 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin: 0 0 10px 0;
  letter-spacing: -0.5px;
}

.page-header p {
  font-size: 17px;
  color: #64748b;
  margin: 0;
  font-weight: 400;
}

.header-line {
  width: 60px;
  height: 3px;
  background: linear-gradient(90deg, #6366f1, #a78bfa, transparent);
  border-radius: 2px;
  margin: 16px auto 0;
}

/* ========== 公告列表容器 ========== */
.announcements-list {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* ========== 骨架屏 ========== */
.skeleton-card {
  background: rgba(255,255,255,0.50);
  backdrop-filter: blur(10px) saturate(160%);
  -webkit-backdrop-filter: blur(10px) saturate(160%);
  border: 1px solid rgba(255,255,255,0.65);
  border-radius: 24px;
  padding: 28px 32px;
  overflow: hidden;
}

.skeleton-header {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-bottom: 24px;
}

.skeleton-tag {
  width: 56px;
  height: 26px;
  border-radius: 13px;
  background: linear-gradient(90deg, rgba(99,102,241,0.1) 0%, rgba(99,102,241,0.2) 50%, rgba(99,102,241,0.1) 100%);
  background-size: 200% 100%;
  animation: shimmer 2s infinite;
}

.skeleton-title {
  flex: 1;
  height: 24px;
  border-radius: 8px;
  max-width: 400px;
  background: linear-gradient(90deg, rgba(148,163,184,0.15) 0%, rgba(148,163,184,0.25) 50%, rgba(148,163,184,0.15) 100%);
  background-size: 200% 100%;
  animation: shimmer 2s infinite;
}

.skeleton-date {
  width: 140px;
  height: 18px;
  border-radius: 6px;
  background: linear-gradient(90deg, rgba(148,163,184,0.1) 0%, rgba(148,163,184,0.2) 50%, rgba(148,163,184,0.1) 100%);
  background-size: 200% 100%;
  animation: shimmer 2s infinite;
}

.skeleton-body {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.skeleton-line {
  height: 15px;
  border-radius: 6px;
  background: linear-gradient(90deg, rgba(148,163,184,0.1) 0%, rgba(148,163,184,0.2) 50%, rgba(148,163,184,0.1) 100%);
  background-size: 200% 100%;
  animation: shimmer 2s infinite;
}

.skeleton-line.short {
  width: 65%;
}

.skeleton-line.medium {
  width: 80%;
}

@keyframes shimmer {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}

/* ========== 空状态 ========== */
.empty-state {
  text-align: center;
  padding: 80px 20px;
  background: rgba(255,255,255,0.45);
  backdrop-filter: blur(10px) saturate(160%);
  -webkit-backdrop-filter: blur(10px) saturate(160%);
  border: 1px solid rgba(255,255,255,0.60);
  border-radius: 24px;
}

.empty-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 88px;
  height: 88px;
  border-radius: 50%;
  background: rgba(148,163,184,0.12);
  color: #94a3b8;
  margin-bottom: 16px;
}

.empty-state p {
  font-size: 18px;
  color: #475569;
  margin: 0 0 8px 0;
  font-weight: 500;
}

.empty-state span {
  font-size: 14px;
  color: #94a3b8;
}

/* ========== 公告卡片 ========== */
.announcement-card {
  position: relative;
  background: rgba(255,255,255,0.50);
  backdrop-filter: blur(10px) saturate(160%);
  -webkit-backdrop-filter: blur(10px) saturate(160%);
  border: 1px solid rgba(255,255,255,0.65);
  border-radius: 24px;
  padding: 28px 32px;
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow:
    0 4px 24px rgba(0,0,0,0.04),
    inset 0 1px 0 rgba(255,255,255,0.6);
  overflow: hidden;
  animation: cardFadeIn 0.5s ease both;
}

@keyframes cardFadeIn {
  from {
    opacity: 0;
    transform: translateY(16px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.announcement-card:hover {
  transform: translateY(-3px);
  background: rgba(255,255,255,0.65);
  border-color: rgba(255,255,255,0.80);
  box-shadow:
    0 12px 40px rgba(99,102,241,0.10),
    inset 0 1px 0 rgba(255,255,255,0.8);
}

/* 左侧彩色装饰条 */
.card-accent {
  position: absolute;
  left: 0;
  top: 28px;
  bottom: 28px;
  width: 4px;
  border-radius: 0 3px 3px 0;
  background: linear-gradient(180deg, #6366f1, #818cf8, #a78bfa);
  transition: all 0.3s ease;
}

.card-accent.important {
  background: linear-gradient(180deg, #ef4444, #f87171, #fca5a5);
}

.announcement-card:hover .card-accent {
  width: 5px;
}

/* ========== 卡片头部 ========== */
.announcement-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 18px;
  gap: 20px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
  min-width: 0;
}

.header-left h3 {
  font-size: 19px;
  color: #1e293b;
  margin: 0;
  font-weight: 600;
  line-height: 1.4;
}

/* 类型徽章 */
.badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 4px 14px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.3px;
  flex-shrink: 0;
  backdrop-filter: blur(10px) saturate(150%);
  -webkit-backdrop-filter: blur(10px) saturate(150%);
}

.badge-important {
  background: rgba(239,68,68,0.12);
  border: 1px solid rgba(239,68,68,0.25);
  color: #dc2626;
}

.badge-normal {
  background: rgba(99,102,241,0.10);
  border: 1px solid rgba(99,102,241,0.20);
  color: #4f46e5;
}

.badge-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: currentColor;
}

/* 日期 */
.announcement-date {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #94a3b8;
  font-size: 13px;
  white-space: nowrap;
  flex-shrink: 0;
}

/* ========== 卡片内容 ========== */
.announcement-content {
  color: #475569;
  line-height: 1.85;
  font-size: 15px;
  margin-bottom: 16px;
}

.announcement-content :deep(p) {
  margin: 0 0 10px 0;
}

.announcement-content :deep(p:last-child) {
  margin-bottom: 0;
}

.announcement-content :deep(a) {
  color: #6366f1;
  text-decoration: none;
}

.announcement-content :deep(a:hover) {
  text-decoration: underline;
}

/* ========== 卡片底部 ========== */
.card-footer {
  padding-top: 14px;
  border-top: 1px solid rgba(148,163,184,0.15);
}

.footer-link {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  font-weight: 500;
  color: #6366f1;
  cursor: pointer;
  transition: all 0.2s;
}

.footer-link:hover {
  color: #4f46e5;
  gap: 8px;
}

/* ========== 响应式 ========== */
@media (max-width: 768px) {
  .announcements-page {
    padding: 100px 16px 60px;
  }

  .page-header h1 {
    font-size: 32px;
  }

  .announcement-card {
    padding: 20px;
  }

  .announcement-header {
    flex-direction: column;
    gap: 10px;
  }

  .card-accent {
    top: 20px;
    bottom: 20px;
  }
}
</style>
