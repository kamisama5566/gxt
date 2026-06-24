<template>
  <div class="composite-panel">
    <div class="composite-layout">
      <!-- Left: Person -->
      <div class="panel person-panel">
        <h3>人物照</h3>
        <div class="upload-zone" :class="{ 'has-image': personPreview }"
             @click="personInput.click()"
             @dragover.prevent @dragleave.prevent @drop.prevent="onDropPerson">
          <input ref="personInput" type="file" accept="image/*" style="display:none"
                 @change="onPersonSelected" />
          <img v-if="personPreview" :src="personPreview" class="preview-img" />
          <div v-else class="upload-placeholder">
            <span class="upload-icon">👤</span>
            <span>点击、拖拽或粘贴人物照</span>
          </div>
        </div>
      </div>

      <!-- Center: Scene + position marker -->
      <div class="panel scene-panel">
        <h3>风景照</h3>
        <div class="upload-zone scene-zone" :class="{ 'has-image': scenePreview }"
             @click="!scenePreview ? sceneInput.click() : null"
             @dragover.prevent @dragleave.prevent @drop.prevent="onDropScene">
          <input ref="sceneInput" type="file" accept="image/*" style="display:none"
                 @change="onSceneSelected" />
          <div v-if="scenePreview" class="scene-container" ref="sceneContainer">
            <img :src="scenePreview" class="scene-img" />
            <div class="person-marker" :style="markerStyle"
                 @mousedown.prevent="startDragPerson">
              <span class="marker-dot"></span>
            </div>
            <div class="person-outline" :style="outlineStyle"></div>
          </div>
          <div v-else class="upload-placeholder">
            <span class="upload-icon">🏞️</span>
            <span>点击、拖拽或粘贴风景照</span>
          </div>
        </div>
      </div>

      <!-- Right: Controls + Result -->
      <div class="panel control-panel">
        <h3>合成参数</h3>
        <div class="control-group">
          <label>缩放比例: {{ scale.toFixed(1) }}x</label>
          <el-slider v-model="scale" :min="0.3" :max="2.0" :step="0.1" show-input />
        </div>
        <div class="control-group">
          <label>光影描述</label>
          <el-input v-model="prompt" type="textarea" :rows="3"
                    placeholder="如：夕阳逆光，自然站立，半身，柔和阴影..." />
        </div>
        <el-button type="primary" size="large" class="generate-btn"
                   :disabled="!personPreview || !scenePreview || generating"
                   :loading="generating" @click="startComposite">
          {{ generating ? '合成中...' : '开始合成' }}
        </el-button>

        <div v-if="resultUrl" class="result-section">
          <h4>合成结果</h4>
          <img :src="resultUrl" class="result-img" @click="previewImage = resultUrl" />
          <div class="result-actions">
            <el-button size="small" @click="downloadResult">下载</el-button>
            <el-button size="small" type="warning" @click="resetAll">重新合成</el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- Fullscreen preview -->
    <div v-if="previewImage" class="preview-overlay" @click="previewImage = null">
      <img :src="previewImage" class="preview-full" @click.stop />
      <button class="preview-close" @click="previewImage = null">✕</button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const personInput = ref(null)
const sceneInput = ref(null)
const personPreview = ref(null)
const scenePreview = ref(null)
const personFile = ref(null)
const sceneFile = ref(null)
const scale = ref(1.0)
const prompt = ref('')
const generating = ref(false)
const resultUrl = ref(null)
const previewImage = ref(null)

const markerX = ref(0.5)
const markerY = ref(0.5)
const sceneContainer = ref(null)

const markerStyle = computed(() => ({
  left: `${markerX.value * 100}%`,
  top: `${markerY.value * 100}%`
}))

const outlineW = computed(() => Math.round(120 * scale.value))
const outlineH = computed(() => Math.round(200 * scale.value))
const outlineStyle = computed(() => ({
  left: `${markerX.value * 100}%`,
  top: `${markerY.value * 100}%`,
  width: `${outlineW.value}px`,
  height: `${outlineH.value}px`,
  marginLeft: `-${outlineW.value / 2}px`,
  marginTop: `-${outlineH.value / 2}px`
}))

function onPersonSelected(e) {
  const f = e.target.files[0]
  if (!f) return
  personFile.value = f
  personPreview.value = URL.createObjectURL(f)
}

function onSceneSelected(e) {
  const f = e.target.files[0]
  if (!f) return
  sceneFile.value = f
  scenePreview.value = URL.createObjectURL(f)
}

function onDropPerson(e) {
  const f = e.dataTransfer?.files[0]
  if (f?.type.startsWith('image/')) {
    personFile.value = f
    personPreview.value = URL.createObjectURL(f)
  }
}

function onDropScene(e) {
  const f = e.dataTransfer?.files[0]
  if (f?.type.startsWith('image/')) {
    sceneFile.value = f
    scenePreview.value = URL.createObjectURL(f)
  }
}

function startDragPerson(e) {
  const onMove = (ev) => {
    if (!sceneContainer.value) return
    const rect = sceneContainer.value.getBoundingClientRect()
    markerX.value = Math.max(0, Math.min(1, (ev.clientX - rect.left) / rect.width))
    markerY.value = Math.max(0, Math.min(1, (ev.clientY - rect.top) / rect.height))
  }
  const onUp = () => {
    document.removeEventListener('mousemove', onMove)
    document.removeEventListener('mouseup', onUp)
  }
  document.addEventListener('mousemove', onMove)
  document.addEventListener('mouseup', onUp)
}

async function startComposite() {
  if (!personFile.value || !sceneFile.value) return
  generating.value = true
  try {
    const fd = new FormData()
    fd.append('personImage', personFile.value)
    fd.append('sceneImage', sceneFile.value)
    fd.append('positionX', markerX.value)
    fd.append('positionY', markerY.value)
    fd.append('scale', scale.value)
    fd.append('prompt', prompt.value)

    const res = await axios.post('/api/image/composite', fd, {
      timeout: 180000
    })
    if (res.data.success) {
      resultUrl.value = res.data.compositeUrl
      ElMessage.success('合成完成！')
    } else {
      ElMessage.error(res.data.message || '合成失败')
    }
  } catch (e) {
    console.error('合成失败:', e)
    const msg = e.response?.data?.message || e.message || '请求失败'
    ElMessage.error('合成失败: ' + msg)
  } finally {
    generating.value = false
  }
}

function downloadResult() {
  if (!resultUrl.value) return
  const a = document.createElement('a')
  a.href = resultUrl.value
  a.download = 'composite.jpg'
  a.click()
}

function resetAll() {
  resultUrl.value = null
  personPreview.value = null
  personFile.value = null
  scenePreview.value = null
  sceneFile.value = null
  markerX.value = 0.5
  markerY.value = 0.5
  scale.value = 1.0
  prompt.value = ''
}
</script>

<style scoped>
.composite-layout {
  display: grid;
  grid-template-columns: 1fr 1.5fr 1fr;
  gap: 20px;
  align-items: start;
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
}

.panel {
  background: rgba(255,255,255,0.50);
  backdrop-filter: blur(10px) saturate(160%);
  -webkit-backdrop-filter: blur(10px) saturate(160%);
  border: 1px solid rgba(255,255,255,0.65);
  border-radius: 24px;
  padding: 24px;
  box-shadow: 0 2px 16px rgba(0,0,0,0.035);
}

.panel h3 {
  margin: 0 0 16px;
  color: #1e293b;
  font-size: 16px;
  font-weight: 700;
  display: flex;
  align-items: center;
  gap: 8px;
}

.panel h3::before {
  content: '';
  width: 4px;
  height: 18px;
  background: linear-gradient(180deg, #6366f1, #8b5cf6);
  border-radius: 2px;
}

.upload-zone {
  border: 2px dashed rgba(0,0,0,0.08);
  border-radius: 16px;
  min-height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.25s;
  overflow: hidden;
  background: rgba(255,255,255,0.35);
}

.upload-zone:hover {
  border-color: rgba(99,102,241,0.35);
  background: rgba(99,102,241,0.04);
}

.upload-zone.has-image {
  border-style: solid;
  border-color: rgba(0,0,0,0.06);
  padding: 0;
}

.upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  color: #94a3b8;
  font-size: 14px;
}

.upload-icon { font-size: 48px; }

.preview-img {
  width: 100%;
  max-height: 350px;
  object-fit: contain;
  border-radius: 12px;
}

.scene-zone { min-height: 350px; position: relative; }

.scene-container {
  position: relative;
  width: 100%;
}

.scene-img {
  width: 100%;
  border-radius: 12px;
  display: block;
}

.person-marker {
  position: absolute;
  width: 32px;
  height: 32px;
  transform: translate(-50%, -50%);
  cursor: grab;
  z-index: 5;
}

.marker-dot {
  display: block;
  width: 16px;
  height: 16px;
  border-radius: 50%;
  background: #3b82f6;
  border: 3px solid white;
  box-shadow: 0 0 12px rgba(59,130,246,0.6);
  margin: 8px auto;
}

.person-outline {
  position: absolute;
  border: 2px dashed rgba(255,255,255,0.8);
  border-radius: 4px;
  pointer-events: none;
  z-index: 4;
}

.control-group { margin-bottom: 20px; }

.control-group label {
  display: block;
  font-size: 14px;
  color: #475569;
  margin-bottom: 8px;
  font-weight: 500;
}

.generate-btn {
  width: 100%;
  margin-top: 8px;
  border-radius: 18px;
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  border: none;
  box-shadow: 0 4px 16px rgba(99,102,241,0.3);
  font-weight: 700;
}

.generate-btn:hover:not(:disabled) {
  box-shadow: 0 8px 28px rgba(99,102,241,0.45);
  transform: translateY(-2px);
}

.result-section {
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid rgba(0,0,0,0.05);
}

.result-section h4 {
  margin: 0 0 12px;
  color: #1e293b;
}

.result-img {
  width: 100%;
  border-radius: 12px;
  cursor: pointer;
  border: 1px solid rgba(0,0,0,0.06);
}

.result-actions {
  display: flex;
  gap: 8px;
  margin-top: 12px;
}

.preview-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0,0,0,0.85);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 10000;
}

.preview-full {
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
  font-size: 20px;
  cursor: pointer;
}

.preview-close:hover { background: rgba(255,255,255,0.3); }

@media (max-width: 960px) {
  .composite-layout { grid-template-columns: 1fr; }
}
</style>
