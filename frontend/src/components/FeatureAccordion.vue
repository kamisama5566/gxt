<template>
  <div class="horizontal-accordion">
    <!-- Section Header -->
    <div class="section-header-top">
      <div class="section-eyebrow">
        <span class="eyebrow-line"></span>
        <span class="eyebrow-text">GUANGXI HIGHLIGHTS</span>
        <span class="eyebrow-line"></span>
      </div>
      <h2 class="section-main-title">知桂 · 览胜</h2>
      <p class="section-main-subtitle">从山川地理到民族风物，一站式读懂广西</p>
    </div>

    <!-- 手风琴 -->
    <div class="accordion-track">
        <!-- Panel 1: 地理与区位 -->
        <div
          class="accordion-panel panel-geo"
          :class="{ active: activePanel === 'geo', collapsed: activePanel && activePanel !== 'geo' }"
          @click="expandPanel('geo')"
        >
          <div class="panel-collapsed-label">
            <span class="panel-num">01</span>
            <span class="panel-label-icon">🗺️</span>
            <span class="panel-label-text">
              <span class="panel-label-title">地理与区位</span>
              <span class="panel-label-sub">山水壮乡</span>
            </span>
          </div>
          <div class="panel-expanded-content">
            <div class="panel-inner-header">
              <div class="panel-badge geo-badge-bg">
                <span>🗺️</span> 地理区位
              </div>
              <h3 class="panel-title geo-title-text">山水壮乡 · 区位天赐</h3>
              <p class="panel-subtitle">坐拥北部湾，毗邻粤港澳，面向东南亚</p>
            </div>
            <div class="geo-grid">
              <div class="geo-card" v-for="card in geoCards" :key="card.title">
                <div class="geo-card-top-accent" :style="{ background: card.accent }"></div>
                <div class="geo-card-icon-wrap" :style="{ background: card.iconBg, color: card.iconColor }">
                  {{ card.icon }}
                </div>
                <h4>{{ card.title }}</h4>
                <p>{{ card.desc }}</p>
                <div class="geo-card-stat">
                  <span class="geo-stat-num" :style="{ background: card.statGradient, WebkitBackgroundClip: 'text', WebkitTextFillColor: 'transparent', backgroundClip: 'text' }">{{ card.stat }}</span>
                  <span class="geo-stat-unit">{{ card.unit }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- Panel 2: 经济与农业 -->
        <div
          class="accordion-panel panel-economy"
          :class="{ active: activePanel === 'economy', collapsed: activePanel && activePanel !== 'economy' }"
          @click="expandPanel('economy')"
        >
          <div class="panel-collapsed-label">
            <span class="panel-num">02</span>
            <span class="panel-label-icon">🌾</span>
            <span class="panel-label-text">
              <span class="panel-label-title">经济与农业</span>
              <span class="panel-label-sub">物华天宝</span>
            </span>
          </div>
          <div class="panel-expanded-content">
            <div class="panel-inner-header">
              <div class="panel-badge economy-badge-bg">
                <span>🌾</span> 经济农业
              </div>
              <h3 class="panel-title economy-title-text">物华天宝 · 鱼米之乡</h3>
              <p class="panel-subtitle">中国糖都、水果王国、南国粮仓</p>
            </div>
            <div class="economy-highlights">
              <div class="economy-highlight-card" v-for="item in economyCards" :key="item.title">
                <div class="highlight-icon-box" :style="{ background: item.gradient }">
                  <span class="highlight-emoji">{{ item.icon }}</span>
                </div>
                <div class="highlight-text">
                  <strong>{{ item.title }}</strong>
                  <span>{{ item.desc }}</span>
                </div>
              </div>
            </div>
            <div class="economy-stats-row">
              <div class="economy-stat-item" v-for="(stat, i) in economyStats" :key="i">
                <div class="e-stat-icon-wrap">
                  <span>{{ stat.icon }}</span>
                </div>
                <div class="e-stat-value">{{ stat.value }}</div>
                <div class="e-stat-desc">{{ stat.label }}</div>
              </div>
            </div>
          </div>
        </div>

        <!-- Panel 3: 民族风情 -->
        <div
          class="accordion-panel panel-ethnic"
          :class="{ active: activePanel === 'ethnic', collapsed: activePanel && activePanel !== 'ethnic' }"
          @click="expandPanel('ethnic')"
        >
          <div class="panel-collapsed-label">
            <span class="panel-num">03</span>
            <span class="panel-label-icon">🎭</span>
            <span class="panel-label-text">
              <span class="panel-label-title">民族风情</span>
              <span class="panel-label-sub">多彩民族</span>
            </span>
          </div>
          <div class="panel-expanded-content">
            <div class="panel-inner-header">
              <div class="panel-badge ethnic-badge-bg">
                <span>🎭</span> 民族风情
              </div>
              <h3 class="panel-title ethnic-title-text">多彩民族 · 千年传承</h3>
              <p class="panel-subtitle">12个世居民族，中国少数民族人口最多的自治区</p>
            </div>
            <div class="ethnic-grid">
              <div class="ethnic-card" v-for="(eth, idx) in ethnicGroups" :key="idx">
                <div class="ethnic-card-top">
                  <div class="ethnic-badge-icon" :style="{ background: eth.color }">
                    {{ eth.icon }}
                  </div>
                  <div class="ethnic-name-group">
                    <h4>{{ eth.name }}</h4>
                    <div class="ethnic-tags">
                      <span v-for="tag in eth.tags" :key="tag" class="ethnic-tag">{{ tag }}</span>
                    </div>
                  </div>
                </div>
                <p>{{ eth.desc }}</p>
              </div>
            </div>
            <div class="ethnic-festivals">
              <div class="festival-header">
                <span class="festival-icon">🎉</span>
                <h4>特色节庆</h4>
              </div>
              <div class="festival-row">
                <div class="festival-item" v-for="(fest, idx) in festivals" :key="idx" :style="{ '--fest-color': fest.color }">
                  <div class="festival-date">{{ fest.date }}</div>
                  <div class="festival-name">{{ fest.name }}</div>
                  <div class="festival-ethnic">{{ fest.ethnic }}</div>
                </div>
              </div>
            </div>
          </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'

defineProps({
  ethnicGroups: { type: Array, default: () => [] },
  festivals: { type: Array, default: () => [] }
})

const activePanel = ref('geo')

const expandPanel = (id) => {
  if (activePanel.value === id) {
    activePanel.value = null
  } else {
    activePanel.value = id
  }
}

const geoCards = [
  {
    icon: '📍', title: '地理位置',
    desc: '广西位于中国华南地区，东连广东，南临北部湾，西南与越南接壤，是中国唯一沿海的少数民族自治区。',
    stat: '23.76', unit: '万km²',
    accent: '#2563eb', iconBg: '#eff6ff', iconColor: '#2563eb',
    statGradient: 'linear-gradient(135deg, #1e40af, #3b82f6)'
  },
  {
    icon: '⛰️', title: '地形地貌',
    desc: '喀斯特地貌广布，"桂林山水甲天下"即为典型代表。地势西北高东南低，山地丘陵占总面积70%以上。',
    stat: '70%', unit: '山地丘陵',
    accent: '#059669', iconBg: '#ecfdf5', iconColor: '#059669',
    statGradient: 'linear-gradient(135deg, #065f46, #10b981)'
  },
  {
    icon: '🌊', title: '水文水系',
    desc: '珠江流域西江水系贯穿全境，漓江、红水河、左江等大小河流密布，北部湾海域面积约12.93万km²。',
    stat: '1628', unit: 'km 海岸线',
    accent: '#0284c7', iconBg: '#ecfeff', iconColor: '#0284c7',
    statGradient: 'linear-gradient(135deg, #0c4a6e, #0ea5e9)'
  },
  {
    icon: '🌤️', title: '气候特征',
    desc: '亚热带季风气候，全年温暖湿润，年平均气温17-22℃，雨量充沛，是中国光热水资源最丰富的地区之一。',
    stat: '17-22', unit: '℃ 年均温',
    accent: '#f59e0b', iconBg: '#fffbeb', iconColor: '#d97706',
    statGradient: 'linear-gradient(135deg, #92400e, #fbbf24)'
  }
]

const economyCards = [
  {
    icon: '🍬', title: '全国最大蔗糖基地',
    desc: '年产糖量占全国60%以上，被誉为"中国糖都"',
    gradient: 'linear-gradient(135deg, #fef3c7, #fde68a)'
  },
  {
    icon: '🥭', title: '热带水果之乡',
    desc: '芒果、龙眼、荔枝、香蕉等产量位居全国前列',
    gradient: 'linear-gradient(135deg, #fce7f3, #fbcfe8)'
  },
  {
    icon: '🌾', title: '南国粮仓',
    desc: '水稻一年两熟至三熟，是全国重要商品粮基地',
    gradient: 'linear-gradient(135deg, #d1fae5, #a7f3d0)'
  },
  {
    icon: '🐟', title: '北部湾渔场',
    desc: '中国四大渔场之一，海洋渔业资源丰富',
    gradient: 'linear-gradient(135deg, #dbeafe, #bfdbfe)'
  }
]

const economyStats = [
  { icon: '🏭', value: '汽车/冶金/电子', label: '三大支柱产业' },
  { icon: '🚢', value: '北部湾港', label: '西部陆海新通道' },
  { icon: '🌿', value: '林业大省', label: '森林覆盖率超60%' }
]
</script>

<style scoped>
/* ================================================================
   LAYER 0 — 最外层容器
   ================================================================ */
.horizontal-accordion {
  width: min(1300px, calc(100% - 48px));
  margin: 0 auto;
  padding: 100px 0;
}

/* ================================================================
   LAYER 1 — 区域标题
   ================================================================ */
.section-header-top {
  text-align: center;
  margin-bottom: 48px;
}

.section-eyebrow {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16px;
  margin-bottom: 20px;
}

.eyebrow-line {
  width: 40px;
  height: 1px;
  background: linear-gradient(90deg, transparent, #94a3b8, transparent);
}

.eyebrow-text {
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 4px;
  color: #94a3b8;
}

.section-main-title {
  font-size: 52px;
  font-weight: 800;
  letter-spacing: 2px;
  background: linear-gradient(135deg, #1e293b 0%, #334155 50%, #475569 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin: 0 0 12px 0;
}

.section-main-subtitle {
  font-size: 17px;
  color: #94a3b8;
  font-weight: 400;
  letter-spacing: 1px;
}

/* ================================================================
   LAYER 2 — 轨道
   ================================================================ */
.accordion-track {
  display: flex;
  gap: 12px;
  height: 560px;
  align-items: stretch;
}

/* ================================================================
   LAYER 3 — 面板基础样式
   ================================================================ */
.accordion-panel {
  position: relative;
  background: #fff;
  border-radius: 20px;
  border: 1.5px solid rgba(0, 0, 0, 0.1);
  box-shadow:
    0 1px 2px rgba(0,0,0,0.04),
    0 6px 16px rgba(0,0,0,0.06);
  cursor: pointer;
  transition: flex 0.6s cubic-bezier(0.22, 0.61, 0.36, 1), box-shadow 0.4s ease;
  overflow: hidden;
  flex: 0 0 96px;
  display: flex;
  align-items: stretch;
  min-width: 0;
}

.accordion-panel:hover {
  border-color: rgba(0,0,0,0.18);
  box-shadow:
    0 1px 2px rgba(0,0,0,0.06),
    0 10px 30px rgba(0,0,0,0.1);
}

/* ---------- 主题色注入：折叠条 ---------- */
.panel-geo { --theme: #2563eb; --theme-bg: #f0f7ff; --theme-glow: rgba(37,99,235,0.06); }
.panel-economy { --theme: #d97706; --theme-bg: #fffbf0; --theme-glow: rgba(217,119,6,0.06); }
.panel-ethnic { --theme: #db2777; --theme-bg: #fdf4f8; --theme-glow: rgba(219,39,119,0.06); }

/* ---------- 折叠态：主题色背景，一眼可辨 ---------- */
.accordion-panel.collapsed {
  background: var(--theme-bg);
  border-color: color-mix(in srgb, var(--theme) 22%, #cbd5e1);
}

.accordion-panel.collapsed:hover {
  background: color-mix(in srgb, var(--theme-bg) 70%, #fff);
  border-color: color-mix(in srgb, var(--theme) 40%, #94a3b8);
}

/* ---------- 展开态：白底 + 主题光晕 + 深边框 ---------- */
.accordion-panel.active {
  flex: 1 1 0%;
  cursor: default;
  background:
    radial-gradient(ellipse at 20% 0%, var(--theme-glow) 0%, transparent 60%),
    radial-gradient(ellipse at 80% 100%, var(--theme-glow) 0%, transparent 50%),
    #fff;
  border-color: color-mix(in srgb, var(--theme) 25%, #94a3b8);
  box-shadow:
    0 1px 2px rgba(0,0,0,0.04),
    0 12px 40px rgba(0,0,0,0.1),
    0 0 0 1px color-mix(in srgb, var(--theme) 8%, transparent);
}

/* ================================================================
   LAYER 4 — 折叠态竖标签
   ================================================================ */
.panel-collapsed-label {
  writing-mode: vertical-rl;
  text-orientation: mixed;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  padding: 28px 0;
  width: 100%;
  flex-shrink: 0;
  transition: opacity 0.3s ease;
}

.accordion-panel.active .panel-collapsed-label {
  opacity: 0;
  pointer-events: none;
  position: absolute;
}

.panel-num {
  font-family: 'Georgia', 'Times New Roman', serif;
  font-size: 22px;
  font-weight: 700;
  color: var(--theme);
  opacity: 0.65;
  transition: opacity 0.3s ease;
}

.accordion-panel:hover .panel-num { opacity: 1; }

.panel-label-icon { font-size: 22px; }

.panel-label-text {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
}

.panel-label-title {
  font-size: 15px;
  font-weight: 700;
  color: #334155;
  letter-spacing: 2px;
}

.panel-label-sub {
  font-size: 12px;
  color: #94a3b8;
  font-weight: 500;
  letter-spacing: 1px;
}

/* ================================================================
   LAYER 5 — 展开内容区
   ================================================================ */
.panel-expanded-content {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  padding: 36px 40px 32px;
  opacity: 0;
  transition: opacity 0.35s ease 0.2s;
  min-width: 0;
}

.accordion-panel.active .panel-expanded-content { opacity: 1; }

.panel-expanded-content::-webkit-scrollbar { width: 4px; }
.panel-expanded-content::-webkit-scrollbar-track { background: transparent; }
.panel-expanded-content::-webkit-scrollbar-thumb {
  background: #d1d5db;
  border-radius: 4px;
}

/* ================================================================
   LAYER 6 — 面板内标题
   ================================================================ */
.panel-inner-header {
  text-align: center;
  margin-bottom: 32px;
}

.panel-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 18px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 600;
  margin-bottom: 18px;
}

.geo-badge-bg {
  background: linear-gradient(135deg, #dbeafe, #bfdbfe);
  border: 1px solid rgba(37, 99, 235, 0.2);
  color: #2563eb;
}

.economy-badge-bg {
  background: linear-gradient(135deg, #fef3c7, #fde68a);
  border: 1px solid rgba(245, 158, 11, 0.25);
  color: #d97706;
}

.ethnic-badge-bg {
  background: linear-gradient(135deg, #fce7f3, #fbcfe8);
  border: 1px solid rgba(219, 39, 119, 0.2);
  color: #db2777;
}

.panel-title {
  font-size: 32px;
  font-weight: 800;
  margin: 0 0 10px 0;
}

.geo-title-text {
  background: linear-gradient(135deg, #1e40af 0%, #2563eb 40%, #0ea5e9 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.economy-title-text {
  background: linear-gradient(135deg, #92400e 0%, #d97706 40%, #f59e0b 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.ethnic-title-text {
  background: linear-gradient(135deg, #9d174d 0%, #db2777 40%, #f472b6 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.panel-subtitle {
  font-size: 15px;
  color: #94a3b8;
  font-weight: 400;
}

/* ================================================================
   LAYER 7 — 地理卡片（2×2 网格）
   ================================================================ */
.geo-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 14px;
}

.geo-card {
  position: relative;
  padding: 22px 18px;
  background: #fafbfc;
  border-radius: 14px;
  border: 1.5px solid rgba(0,0,0,0.1);
  box-shadow: 0 1px 3px rgba(0,0,0,0.05);
  transition: all 0.35s cubic-bezier(0.25, 0.46, 0.45, 0.94);
  overflow: hidden;
}

.geo-card::after {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: 14px;
  padding: 1px;
  background: linear-gradient(135deg, rgba(255,255,255,0.5), rgba(255,255,255,0));
  -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  -webkit-mask-composite: xor;
  mask-composite: exclude;
  pointer-events: none;
}

.geo-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 10px 36px rgba(0,0,0,0.12);
  border-color: rgba(0,0,0,0.18);
  background: #fff;
}

.geo-card-top-accent {
  position: absolute;
  top: 0; left: 0; right: 0;
  height: 3px;
  border-radius: 14px 14px 0 0;
}

.geo-card-icon-wrap {
  width: 40px; height: 40px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  margin-bottom: 12px;
}

.geo-card h4 {
  font-size: 16px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 6px 0;
}

.geo-card p {
  font-size: 13px;
  color: #64748b;
  line-height: 1.65;
  margin: 0 0 14px 0;
}

.geo-card-stat {
  display: flex;
  align-items: baseline;
  gap: 6px;
  padding-top: 12px;
  border-top: 1px solid #f1f5f9;
}

.geo-stat-num {
  font-size: 24px;
  font-weight: 800;
}

.geo-stat-unit {
  font-size: 12px;
  color: #94a3b8;
  font-weight: 500;
}

/* ================================================================
   LAYER 8 — 经济卡片（2×2 网格）
   ================================================================ */
.economy-highlights {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  margin-bottom: 24px;
}

.economy-highlight-card {
  display: flex;
  align-items: center;
  gap: 16px;
  background: #fafbfc;
  border-radius: 14px;
  padding: 20px;
  border: 1.5px solid rgba(0,0,0,0.1);
  box-shadow: 0 1px 3px rgba(0,0,0,0.05);
  transition: all 0.35s cubic-bezier(0.25, 0.46, 0.45, 0.94);
}

.economy-highlight-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 10px 30px rgba(0,0,0,0.1);
  border-color: rgba(0,0,0,0.17);
  background: #fff;
}

.highlight-icon-box {
  width: 50px; height: 50px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  border: 1px solid rgba(0,0,0,0.07);
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}

.highlight-emoji { font-size: 26px; }

.highlight-text {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.highlight-text strong {
  font-size: 15px;
  color: #1e293b;
  font-weight: 700;
}

.highlight-text span {
  font-size: 13px;
  color: #64748b;
  line-height: 1.5;
}

.economy-stats-row {
  display: flex;
  align-items: center;
  background: linear-gradient(135deg, #fbfaf8 0%, #f6f5f3 100%);
  border-radius: 16px;
  padding: 24px 32px;
  border: 1.5px solid rgba(0,0,0,0.08);
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
}

.economy-stat-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  position: relative;
}

.economy-stat-item + .economy-stat-item::before {
  content: '';
  position: absolute;
  left: 0; top: 15%;
  height: 70%;
  width: 1px;
  background: linear-gradient(180deg, transparent, #d6d3d1, transparent);
}

.e-stat-icon-wrap {
  width: 44px; height: 44px;
  background: #fff;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  border: 1.5px solid rgba(0,0,0,0.08);
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}

.e-stat-value {
  font-size: 16px;
  font-weight: 700;
  color: #1e293b;
}

.e-stat-desc {
  font-size: 12px;
  color: #78716c;
  font-weight: 500;
}

/* ================================================================
   LAYER 9 — 民族卡片（3 列网格）
   ================================================================ */
.ethnic-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
  margin-bottom: 28px;
}

.ethnic-card {
  background: #fafbfc;
  border-radius: 14px;
  padding: 20px 18px;
  border: 1.5px solid rgba(0,0,0,0.1);
  box-shadow: 0 1px 3px rgba(0,0,0,0.05);
  transition: all 0.35s cubic-bezier(0.25, 0.46, 0.45, 0.94);
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.ethnic-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 10px 30px rgba(0,0,0,0.1);
  border-color: rgba(0,0,0,0.17);
  background: #fff;
}

.ethnic-card-top {
  display: flex;
  align-items: flex-start;
  gap: 12px;
}

.ethnic-badge-icon {
  width: 40px; height: 40px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  color: #fff;
  flex-shrink: 0;
  box-shadow: 0 2px 8px rgba(0,0,0,0.12);
}

.ethnic-name-group {
  display: flex;
  flex-direction: column;
  gap: 6px;
  flex: 1;
  min-width: 0;
}

.ethnic-name-group h4 {
  font-size: 16px;
  font-weight: 700;
  color: #1e293b;
  margin: 0;
}

.ethnic-card p {
  font-size: 12px;
  color: #64748b;
  line-height: 1.6;
  margin: 0;
}

.ethnic-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
}

.ethnic-tag {
  padding: 2px 8px;
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 6px;
  font-size: 11px;
  color: #64748b;
  font-weight: 500;
}

.ethnic-festivals {
  background: linear-gradient(135deg, #fbfaf8 0%, #fdf4f8 100%);
  border-radius: 16px;
  padding: 24px 28px;
  border: 1.5px solid rgba(219,39,119,0.12);
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
}

.festival-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 16px;
}

.festival-icon { font-size: 22px; }

.festival-header h4 {
  font-size: 17px;
  font-weight: 700;
  color: #1e293b;
  margin: 0;
}

.festival-row {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 10px;
}

.festival-item {
  background: #fafbfc;
  border-radius: 12px;
  padding: 14px 10px;
  text-align: center;
  border: 1px solid rgba(0,0,0,0.08);
  border-top: 3px solid var(--fest-color);
  transition: all 0.3s ease;
  box-shadow: 0 1px 2px rgba(0,0,0,0.04);
}

.festival-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(0,0,0,0.09);
  border-color: rgba(0,0,0,0.14);
  border-top: 3px solid var(--fest-color);
  background: #fff;
}

.festival-date {
  font-size: 11px;
  color: #94a3b8;
  margin-bottom: 4px;
  font-weight: 500;
}

.festival-name {
  font-size: 14px;
  font-weight: 700;
  color: #1e293b;
  margin-bottom: 4px;
}

.festival-ethnic {
  font-size: 11px;
  color: #64748b;
  font-weight: 500;
  padding: 2px 8px;
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 6px;
  display: inline-block;
}

/* ================================================================
   RESPONSIVE
   ================================================================ */
@media (max-width: 1024px) {
  .accordion-track { height: 500px; }
  .geo-grid { grid-template-columns: 1fr; }
  .ethnic-grid { grid-template-columns: repeat(2, 1fr); }
  .festival-row { grid-template-columns: repeat(3, 1fr); }
  .panel-title { font-size: 26px; }
}

@media (max-width: 768px) {
  .horizontal-accordion { padding: 60px 0; }
  .section-main-title { font-size: 36px; }

  .accordion-track {
    flex-direction: column;
    height: auto;
    gap: 10px;
  }

  .accordion-panel {
    flex: 1 1 auto;
    min-height: 64px;
    transition: all 0.6s cubic-bezier(0.22, 0.61, 0.36, 1);
  }

  .accordion-panel.active { min-height: 520px; }

  .panel-collapsed-label {
    writing-mode: horizontal-tb;
    flex-direction: row;
    padding: 18px 24px;
    justify-content: flex-start;
    gap: 14px;
  }

  .panel-expanded-content {
    padding: 24px 20px;
  }

  .economy-highlights { grid-template-columns: 1fr; }
  .festival-row { grid-template-columns: repeat(2, 1fr); }
  .economy-stats-row {
    flex-direction: column;
    gap: 20px;
    padding: 20px;
  }
  .economy-stat-item + .economy-stat-item::before {
    left: 10%; top: 0;
    height: 1px;
    width: 80%;
  }
}

@media (max-width: 640px) {
  .geo-grid,
  .economy-highlights { grid-template-columns: 1fr; }
  .ethnic-grid { grid-template-columns: 1fr; }
  .festival-row { grid-template-columns: repeat(2, 1fr); }
  .panel-expanded-content { padding: 20px 16px; }
  .panel-collapsed-label { padding: 16px 18px; gap: 10px; }
  .panel-label-title { font-size: 14px; }
  .panel-inner-header { margin-bottom: 24px; }
  .panel-title { font-size: 24px; }
}
</style>
