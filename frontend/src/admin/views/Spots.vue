<template>
  <div class="spot-management">
    <el-card class="content-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span class="title-text">景色列表</span>
          <div class="header-actions">
            <el-input
              v-model="searchQuery"
              placeholder="搜索景色名称、描述、标签..."
              clearable
              class="search-input"
              :prefix-icon="Search"
            />
            <el-button type="primary" @click="openAddDialog" class="add-btn">
              <el-icon><Plus /></el-icon>
              新增景色
            </el-button>
          </div>
        </div>
      </template>

      <el-table :data="displaySpots" border stripe class="data-table" v-loading="loading">
        <el-table-column prop="name" label="景色名称" width="160" />
        <el-table-column label="所属城市" width="100">
          <template #default="scope">
            {{ getCityName(scope.row.cityId) }}
          </template>
        </el-table-column>
        <el-table-column label="图片" width="100" align="center">
          <template #default="scope">
            <div
              v-if="scope.row.images && scope.row.images.length > 0"
              class="image-cell"
              @click="previewImages(scope.row.images, 0)"
            >
              <img
                :src="scope.row.images[0]"
                class="spot-thumb"
                loading="lazy"
                @error="onImgError"
              />
              <span v-if="scope.row.images.length > 1" class="img-count">
                +{{ scope.row.images.length - 1 }}
              </span>
            </div>
            <span v-else class="no-image">-</span>
          </template>
        </el-table-column>
        <el-table-column label="标签" width="220">
          <template #default="scope">
            <div class="tags-container">
              <el-tag
                v-for="(tag, index) in (scope.row.tags || []).slice(0, 4)"
                :key="index"
                class="spot-tag"
                :type="index % 3 === 0 ? '' : index % 3 === 1 ? 'success' : 'warning'"
                size="small"
              >
                {{ tag }}
              </el-tag>
              <span v-if="(scope.row.tags || []).length > 4" class="more-tags">
                +{{ (scope.row.tags || []).length - 4 }}
              </span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column label="探索展示" width="100" align="center">
          <template #default="scope">
            <el-switch
              v-model="scope.row.showInExplore"
              :active-value="1"
              :inactive-value="0"
              @change="handleToggleExplore(scope.row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="scope">
            <el-button size="small" type="primary" link @click="openEditDialog(scope.row)">
              编辑
            </el-button>
            <el-button size="small" type="danger" link @click="handleDelete(scope.row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="filteredSpots.length"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 图片预览浮层 -->
    <teleport to="body">
      <div
        v-if="previewData.visible"
        class="preview-overlay"
        @click.self="previewData.visible = false"
      >
        <button class="preview-close" @click="previewData.visible = false">✕</button>
        <button
          v-if="previewData.images.length > 1 && previewData.index > 0"
          class="preview-arrow preview-prev"
          @click.stop="previewData.index--"
        >‹</button>
        <img :src="previewData.images[previewData.index]" class="preview-full" />
        <button
          v-if="previewData.images.length > 1 && previewData.index < previewData.images.length - 1"
          class="preview-arrow preview-next"
          @click.stop="previewData.index++"
        >›</button>
        <span class="preview-counter" v-if="previewData.images.length > 1">
          {{ previewData.index + 1 }} / {{ previewData.images.length }}
        </span>
      </div>
    </teleport>

    <!-- 编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="680px"
      class="edit-dialog"
      destroy-on-close
    >
      <el-form :model="formData" label-width="90px">
        <el-form-item label="景色名称">
          <el-input v-model="formData.name" placeholder="请输入景色名称" />
        </el-form-item>
        <el-form-item label="所属城市">
          <el-select v-model="formData.cityId" placeholder="请选择城市" style="width: 100%">
            <el-option v-for="city in cities" :key="city.id" :label="city.name" :value="city.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="formData.description" type="textarea" :rows="3" placeholder="请输入景色描述" />
        </el-form-item>
        <el-form-item label="图片">
          <div class="upload-section">
            <el-upload
              action="#"
              :http-request="handleImageUpload"
              :show-file-list="false"
              accept="image/*"
              :disabled="uploadLoading"
              :before-upload="beforeUpload"
            >
              <el-button type="primary" :loading="uploadLoading" size="small" plain>
                <el-icon><Plus /></el-icon> 上传图片
              </el-button>
            </el-upload>
            <div v-if="formData.images.length > 0" class="image-preview-list">
              <div v-for="(img, index) in formData.images" :key="index" class="preview-item">
                <img :src="img" class="preview-image" />
                <el-button type="danger" size="small" circle class="remove-btn" @click="removeImage(index)">×</el-button>
              </div>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="标签">
          <el-select
            v-model="formData.tags"
            multiple filterable allow-create default-first-option
            placeholder="选择或输入标签"
            style="width: 100%"
          >
            <el-option v-for="tag in presetTags" :key="tag" :label="tag" :value="tag" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="formLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
defineOptions({ name: 'Spots' })
import { ref, computed, watch } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import { getAuthHeaders } from '../../utils/auth'

const props = defineProps({
  cities: { type: Array, required: true },
  selectedCityId: { type: [Number, String], default: null }
})

const spots = ref([])
const loading = ref(false)
const isInitialized = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增景色')
const formLoading = ref(false)
const uploadLoading = ref(false)

const currentPage = ref(1)
const pageSize = ref(10)
const searchQuery = ref('')

const filteredSpots = computed(() => {
  const q = searchQuery.value.trim().toLowerCase()
  if (!q) return spots.value
  return spots.value.filter(s => {
    const name = (s.name || '').toLowerCase()
    const desc = (s.description || '').toLowerCase()
    const tags = (s.tags || []).join(' ').toLowerCase()
    return name.includes(q) || desc.includes(q) || tags.includes(q)
  })
})

const presetTags = [
  '自然风光', '5A景区', '4A景区', '历史文化', '民族风情',
  '城市地标', '登山', '海滩', '海岛', '瀑布', '峡谷',
  '湖泊', '森林公园', '避暑', '摄影', '亲子', '美食',
  '购物', '度假', '潜水', '漂流', '宗教文化', '红色旅游',
  '世界遗产', '建筑', '生态', '梯田', '水上游览', '夜景',
  '古镇', '文化体验', '养生', '长寿文化', '喀斯特', '边境',
  '田园', '森林', '水景', '动物', '海洋生物', '白海豚'
]

const formData = ref({
  id: null, name: '', cityId: null, description: '', images: [], tags: []
})

const previewData = ref({ visible: false, images: [], index: 0 })

function parseSpotFields(list) {
  return list.map(spot => {
    const parsed = { ...spot }
    if (typeof spot.images === 'string') {
      try { parsed.images = JSON.parse(spot.images) } catch (e) { parsed.images = [] }
    }
    if (typeof spot.tags === 'string') {
      try { parsed.tags = JSON.parse(spot.tags) } catch (e) { parsed.tags = [] }
    }
    return parsed
  })
}

const displaySpots = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredSpots.value.slice(start, start + pageSize.value)
})

function getCityName(cityId) {
  const city = props.cities.find(c => c.id === cityId)
  return city ? city.name : '-'
}

// ====== 数据获取 ======

async function fetchSpots(cityId) {
  const id = cityId || props.selectedCityId
  if (!id) return

  try {
    loading.value = true
    isInitialized.value = false
    const res = await axios.get('/api/spots', { params: { cityId: id } })
    spots.value = parseSpotFields(res.data)
    currentPage.value = 1
    isInitialized.value = true
  } catch (e) {
    console.error('获取景色失败', e)
    isInitialized.value = true
  } finally {
    loading.value = false
  }
}

watch(() => props.selectedCityId, (newId) => {
  if (newId) fetchSpots(newId)
}, { immediate: true })

watch(searchQuery, () => {
  currentPage.value = 1
})

// ====== 分页 ======

function handleSizeChange() {
  currentPage.value = 1
}

function handleCurrentChange() {}

// ====== 对话框 ======

function openAddDialog() {
  dialogTitle.value = '新增景色'
  formData.value = {
    id: null, name: '',
    cityId: props.selectedCityId || (props.cities[0]?.id ?? null),
    description: '', images: [], tags: []
  }
  dialogVisible.value = true
}

function openEditDialog(row) {
  dialogTitle.value = '编辑景色'
  formData.value = {
    id: row.id,
    name: row.name,
    cityId: row.cityId,
    description: row.description,
    images: [...(row.images || [])],
    tags: [...(row.tags || [])]
  }
  dialogVisible.value = true
}

// ====== 图片上传 ======

async function handleImageUpload(options) {
  try {
    uploadLoading.value = true
    const form = new FormData()
    form.append('file', options.file)
    const res = await axios.post('/api/upload/image', form, {
      headers: { ...getAuthHeaders(), 'Content-Type': 'multipart/form-data' }
    })
    if (res.data.success) {
      formData.value.images.push(res.data.url)
      ElMessage.success('上传成功')
    }
  } catch (e) {
    ElMessage.error('上传失败: ' + (e.response?.data?.message || e.message))
  } finally {
    uploadLoading.value = false
  }
}

function removeImage(index) {
  formData.value.images.splice(index, 1)
}

function beforeUpload(file) {
  if (!file.type.startsWith('image/')) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (file.size / 1024 / 1024 > 10) {
    ElMessage.error('图片大小不能超过 10MB!')
    return false
  }
  return true
}

// ====== 增删改 ======

async function handleSubmit() {
  try {
    formLoading.value = true
    if (!formData.value.cityId) {
      formData.value.cityId = props.selectedCityId
    }
    const submitData = {
      name: formData.value.name,
      cityId: formData.value.cityId,
      description: formData.value.description || '',
      images: JSON.stringify(formData.value.images),
      tags: JSON.stringify(formData.value.tags),
      showInExplore: formData.value.showInExplore || 0
    }
    if (formData.value.id) {
      await axios.put(`/api/spots/${formData.value.id}`, submitData)
      ElMessage.success('编辑成功')
    } else {
      await axios.post('/api/spots', submitData)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchSpots(formData.value.cityId)
  } catch (e) {
    ElMessage.error('操作失败: ' + (e.response?.data?.error || e.message))
  } finally {
    formLoading.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定要删除该景色吗？', '提示', {
      confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
    })
    await axios.delete(`/api/spots/${row.id}`)
    ElMessage.success('删除成功')
    fetchSpots()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('删除失败')
  }
}

async function handleToggleExplore(row) {
  if (!isInitialized.value) return
  const newValue = row.showInExplore === 1 ? 0 : 1
  row.showInExplore = newValue
  try {
    await axios.put(`/api/spots/${row.id}`, {
      name: row.name,
      cityId: row.cityId,
      description: row.description || '',
      images: JSON.stringify(row.images || []),
      tags: JSON.stringify(row.tags || []),
      showInExplore: newValue
    })
    ElMessage.success(newValue === 1 ? '已添加到探索页面' : '已从探索页面移除')
  } catch (e) {
    row.showInExplore = row.showInExplore === 1 ? 0 : 1
    ElMessage.error('操作失败')
  }
}

// ====== 图片预览 ======

function previewImages(images, index) {
  previewData.value = { visible: true, images, index }
}

function onImgError(e) {
  e.target.style.display = 'none'
  e.target.parentElement.classList.add('img-broken')
}

defineExpose({ fetchSpots, spots })
</script>

<style scoped>
.spot-management {
  animation: fadeIn 0.25s ease;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(8px); }
  to { opacity: 1; transform: translateY(0); }
}

.content-card {
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.06);
  border: none;
}

.content-card :deep(.el-card__header) {
  padding: 16px 24px;
  border-bottom: 1px solid #f1f5f9;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.title-text {
  font-size: 17px;
  font-weight: 600;
  color: #1e293b;
  flex-shrink: 0;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.search-input {
  width: 280px;
}

.add-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  border: none;
  box-shadow: 0 2px 8px rgba(59, 130, 246, 0.3);
  transition: all 0.2s;
}

.add-btn:hover {
  box-shadow: 0 4px 14px rgba(59, 130, 246, 0.4);
  transform: translateY(-1px);
}

.data-table {
  margin: 0;
}

.data-table :deep(.el-table__header-wrapper th) {
  background: #f8fafc;
  color: #64748b;
  font-weight: 600;
  font-size: 13px;
}

.data-table :deep(.el-table__row:hover) {
  background: #f8fafc;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  padding: 14px 24px;
  border-top: 1px solid #f1f5f9;
}

/* 图片单元格 */
.image-cell {
  position: relative;
  width: 64px;
  height: 64px;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  background: #f1f5f9;
  display: inline-block;
}

.image-cell.img-broken::before {
  content: '加载失败';
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #94a3b8;
  font-size: 10px;
}

.spot-thumb {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
  transition: transform 0.2s;
}

.image-cell:hover .spot-thumb {
  transform: scale(1.08);
}

.img-count {
  position: absolute;
  top: 2px;
  right: 2px;
  background: rgba(0,0,0,0.55);
  color: white;
  font-size: 10px;
  padding: 1px 5px;
  border-radius: 4px;
  line-height: 1.4;
}

.no-image { color: #c0c4cc; font-size: 13px; }

/* 标签 */
.tags-container { display: flex; flex-wrap: wrap; gap: 4px; }
.spot-tag { border-radius: 4px; }
.more-tags { font-size: 11px; color: #94a3b8; align-self: center; }

/* 图片上传 */
.upload-section { width: 100%; }
.image-preview-list { display: flex; gap: 10px; flex-wrap: wrap; margin-top: 10px; }
.preview-item {
  position: relative;
  width: 88px;
  height: 88px;
  border-radius: 8px;
  overflow: hidden;
  border: 2px solid #e2e8f0;
  transition: border-color 0.2s;
}
.preview-item:hover { border-color: #3b82f6; }
.preview-image { width: 100%; height: 100%; object-fit: cover; display: block; }
.remove-btn {
  position: absolute;
  top: 2px;
  right: 2px;
  width: 22px;
  height: 22px;
  padding: 0;
  font-size: 12px;
}

/* 图片预览浮层 */
.preview-overlay {
  position: fixed;
  inset: 0;
  z-index: 9999;
  background: rgba(0,0,0,0.88);
  display: flex;
  align-items: center;
  justify-content: center;
}
.preview-close {
  position: absolute;
  top: 20px;
  right: 24px;
  background: transparent;
  border: none;
  color: white;
  font-size: 30px;
  cursor: pointer;
  z-index: 1;
}
.preview-arrow {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  background: rgba(255,255,255,0.12);
  border: none;
  color: white;
  font-size: 44px;
  width: 50px;
  height: 72px;
  cursor: pointer;
  border-radius: 8px;
  transition: background 0.2s;
}
.preview-arrow:hover { background: rgba(255,255,255,0.22); }
.preview-prev { left: 20px; }
.preview-next { right: 20px; }
.preview-full { max-width: 90vw; max-height: 85vh; object-fit: contain; border-radius: 6px; }
.preview-counter {
  position: absolute;
  bottom: 24px;
  left: 50%;
  transform: translateX(-50%);
  color: white;
  font-size: 14px;
  background: rgba(0,0,0,0.5);
  padding: 4px 16px;
  border-radius: 20px;
}

.edit-dialog :deep(.el-dialog__header) {
  padding: 20px 24px 0;
}
.edit-dialog :deep(.el-dialog__body) {
  padding: 20px 24px;
}
</style>
