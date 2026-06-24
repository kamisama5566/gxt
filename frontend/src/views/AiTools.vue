<template>
  <div class="ai-tools-page">
    <!-- 装饰背景光球 -->
    <div class="bg-orb orb-top"></div>
    <div class="bg-orb orb-bottom"></div>

    <!-- 顶部标题 -->
    <div class="page-header">
      <div class="header-content">
        <span class="header-icon">🤖</span>
        <div>
          <h1 class="header-title">AI 工具箱</h1>
          <p class="header-sub">智能旅行规划  ·  人物风景合成</p>
        </div>
      </div>
    </div>

    <!-- Tab 切换 -->
    <div class="tab-bar">
      <button
        :class="['tab-btn', { active: activeTab === 'trip' }]"
        @click="activeTab = 'trip'"
      >
        <span class="tab-icon">🗺️</span>
        <span>行程规划</span>
      </button>
      <button
        :class="['tab-btn', { active: activeTab === 'composite' }]"
        @click="activeTab = 'composite'"
      >
        <span class="tab-icon">🎨</span>
        <span>人物合成</span>
      </button>
    </div>

    <!-- Tab 内容 -->
    <div class="tab-content">
      <KeepAlive>
        <TripPlannerPanel v-if="activeTab === 'trip'" key="trip" />
        <ImageCompositePanel v-else key="composite" />
      </KeepAlive>
    </div>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import TripPlannerPanel from '../components/ai-tools/TripPlannerPanel.vue'
import ImageCompositePanel from '../components/ai-tools/ImageCompositePanel.vue'

const route = useRoute()
const router = useRouter()

const activeTab = ref(route.query.tab || 'trip')

watch(activeTab, (val) => {
  router.replace({ query: { tab: val } })
})

watch(() => route.query.tab, (val) => {
  if (val === 'trip' || val === 'composite') {
    activeTab.value = val
  }
})
</script>

<style scoped>
.ai-tools-page {
  min-height: 100vh;
  background: linear-gradient(180deg, #eef2ff 0%, #f8fafd 25%, #f2f4fa 60%, #edeff6 100%);
  position: relative;
  overflow-x: hidden;
}

/* 装饰光球 */
.bg-orb {
  position: fixed;
  border-radius: 50%;
  pointer-events: none;
  z-index: 0;
}

.orb-top {
  top: -120px;
  right: -100px;
  width: 420px;
  height: 420px;
  background: radial-gradient(circle, rgba(99,102,241,0.10) 0%, transparent 70%);
}

.orb-bottom {
  bottom: -80px;
  left: -60px;
  width: 360px;
  height: 360px;
  background: radial-gradient(circle, rgba(139,92,246,0.08) 0%, transparent 70%);
}

/* 顶部标题 */
.page-header {
  position: relative;
  z-index: 1;
  padding: 100px 24px 12px;
  text-align: center;
}

.header-content {
  display: inline-flex;
  align-items: center;
  gap: 14px;
  text-align: left;
}

.header-icon {
  font-size: 44px;
  filter: drop-shadow(0 4px 8px rgba(99,102,241,0.3));
}

.header-title {
  font-size: 32px;
  font-weight: 800;
  color: #1e293b;
  margin: 0;
  letter-spacing: 1px;
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.header-sub {
  font-size: 14px;
  color: #94a3b8;
  margin: 2px 0 0;
  font-weight: 500;
}

/* Tab 切换栏 */
.tab-bar {
  display: flex;
  justify-content: center;
  gap: 12px;
  margin: 24px 0 32px;
  position: relative;
  z-index: 1;
}

.tab-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 28px;
  border-radius: 50px;
  border: 1px solid rgba(255,255,255,0.6);
  background: rgba(255,255,255,0.40);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  font-size: 15px;
  font-weight: 600;
  color: #64748b;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4,0,0.2,1);
}

.tab-btn:hover {
  background: rgba(255,255,255,0.65);
  color: #6366f1;
  border-color: rgba(99,102,241,0.3);
}

.tab-btn.active {
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  color: #fff;
  border-color: transparent;
  box-shadow: 0 4px 16px rgba(99,102,241,0.35);
}

.tab-icon {
  font-size: 18px;
}

.tab-content {
  position: relative;
  z-index: 1;
}

@media (max-width: 900px) {
  .page-header { padding-top: 60px; }
  .header-title { font-size: 26px; }
}
</style>
