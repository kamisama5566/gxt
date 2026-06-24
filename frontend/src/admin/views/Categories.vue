<template>
  <div class="category-management">
    <el-card class="content-card" shadow="never">
      <template #header>
        <div class="card-header">
          <div class="header-title-section">
            <span class="title-text">标签筛选</span>
            <el-tag v-if="isFilterMode" type="success" class="filter-tag">
              已筛选
            </el-tag>
          </div>
          <el-button type="primary" size="small" @click="refreshData" :loading="loading">
            <el-icon><Refresh /></el-icon>
            刷新数据
          </el-button>
        </div>
      </template>

      <div class="filter-section">
        <el-alert
          v-if="loading"
          title="正在加载标签数据..."
          type="info"
          :closable="false"
          show-icon
          style="margin-bottom: 16px;"
        />

        <el-alert
          v-else-if="Object.keys(tagStats).length === 0"
          title="标签数据为空"
          type="warning"
          :closable="false"
          show-icon
          style="margin-bottom: 16px;"
        >
          <template #default>
            <p>数据库中spot表的tags字段可能为空或格式不正确</p>
            <p>请执行以下SQL修复数据：</p>
            <code style="display: block; background: #f5f5f5; padding: 8px; margin: 8px 0; border-radius: 4px;">
              UPDATE spot SET tags = '["自然风光","5A景区"]' WHERE id = 1;
            </code>
          </template>
        </el-alert>

        <div class="filter-row">
          <el-select
              v-model="selectedTags"
              multiple
              filterable
              placeholder="选择标签进行筛选（多选将显示同时拥有这些标签的景色）"
              class="tag-select"
              style="flex: 1; margin-right: 12px;"
              :disabled="Object.keys(tagStats).length === 0"
          >
            <el-option
                v-for="(count, tag) in tagStats"
                :key="tag"
                :label="`${tag} (${count})`"
                :value="tag"
            />
          </el-select>
          <el-button type="primary" @click="filterByTags" :disabled="selectedTags.length === 0">
            <el-icon><Search /></el-icon>
            筛选
          </el-button>
          <el-button @click="clearFilter" :disabled="!isFilterMode">
            清除筛选
          </el-button>
        </div>

        <div v-if="isFilterMode && selectedTags.length > 0" class="selected-tags-display">
          <span class="label">已选标签（AND关系）：</span>
          <el-tag
              v-for="tag in selectedTags"
              :key="tag"
              closable
              @close="removeTag(tag)"
              class="tag-item"
              type="primary"
          >
            {{ tag }}
          </el-tag>
        </div>

        <div class="filter-hint">
          <el-alert
              title="筛选规则"
              type="info"
              :closable="false"
              show-icon
          >
            <template #default>
              <p v-if="selectedTags.length === 0">请选择标签进行筛选</p>
              <p v-else-if="selectedTags.length === 1">将显示包含标签「{{ selectedTags[0] }}」的所有景色</p>
              <p v-else>将显示<strong>同时包含</strong>所有已选标签的景色</p>
            </template>
          </el-alert>
        </div>
      </div>

      <el-table :data="filteredSpots" border stripe v-loading="loading" class="result-table">
        <el-table-column prop="name" label="景色名称" width="150" />
        <el-table-column label="图片" min-width="200">
          <template #default="scope">
            <div v-if="scope.row.images && scope.row.images.length > 0" class="image-list">
              <el-image
                  v-for="(img, index) in scope.row.images.slice(0, 3)"
                  :key="index"
                  :src="img"
                  :preview-src-list="scope.row.images"
                  :initial-index="index"
                  class="spot-image"
                  fit="cover"
              >
                <template #error>
                  <div class="image-error">
                    <span>加载失败</span>
                  </div>
                </template>
              </el-image>
            </div>
            <span v-else class="no-image">暂无图片</span>
          </template>
        </el-table-column>
        <el-table-column label="标签" width="300">
          <template #default="scope">
            <div class="tags-container">
              <el-tag
                  v-for="(tag, index) in getTags(scope.row)"
                  :key="index"
                  class="spot-tag"
                  :type="getTagType(tag)"
                  size="small"
                  :effect="isTagSelected(tag) ? 'dark' : 'plain'"
              >
                {{ tag }}
              </el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
      </el-table>

      <div v-if="isFilterMode" class="result-info">
        <el-alert
            :title="`找到 ${filteredSpots.length} 个同时包含所选标签的景色`"
            type="success"
            :closable="false"
            show-icon
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
defineOptions({
  name: 'Categories'
})
import { ref, onMounted, onActivated } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const tagStats = ref({})
const selectedTags = ref([])
const isFilterMode = ref(false)
const loading = ref(false)
const filteredSpots = ref([])

const getTagType = (tag) => {
  if (selectedTags.value.includes(tag)) {
    return 'success'
  }
  return ''
}

const isTagSelected = (tag) => {
  return selectedTags.value.includes(tag)
}

const getTags = (row) => {
  if (row.tags) {
    try {
      const tags = typeof row.tags === 'string' ? JSON.parse(row.tags) : row.tags
      return Array.isArray(tags) ? tags : []
    } catch (e) {
      console.error('标签解析错误:', e, row.tags)
      return []
    }
  }
  return []
}

const fetchTagStats = async () => {
  try {
    loading.value = true
    const res = await axios.get('/api/spots/tag-stats')
    tagStats.value = res.data

    if (Object.keys(tagStats.value).length === 0) {
      ElMessage.warning('暂无标签数据，请检查数据库中spot表的tags字段')
    } else {
      ElMessage.success(`成功加载 ${Object.keys(tagStats.value).length} 个标签`)
    }
  } catch (e) {
    console.error("获取标签统计失败", e)
    ElMessage.error('获取标签统计失败: ' + (e.response?.data?.error || e.message))
  } finally {
    loading.value = false
  }
}

const refreshData = () => {
  fetchTagStats()
}

const filterByTags = async () => {
  if (selectedTags.value.length === 0) {
    ElMessage.warning('请至少选择一个标签')
    return
  }

  try {
    loading.value = true
    isFilterMode.value = true

    const res = await axios.get('/api/spots/by-tags', {
      params: { tags: selectedTags.value }
    })

    filteredSpots.value = res.data

    if (res.data.length === 0) {
      ElMessage.warning('没有找到同时包含所选标签的景色')
    } else {
      ElMessage.success(`找到 ${res.data.length} 个匹配的景色`)
    }
  } catch (e) {
    console.error("筛选失败", e)
    ElMessage.error('筛选失败: ' + (e.response?.data?.error || e.message))
  } finally {
    loading.value = false
  }
}

const clearFilter = () => {
  selectedTags.value = []
  isFilterMode.value = false
  filteredSpots.value = []
  ElMessage.success('已清除筛选')
}

const removeTag = (tag) => {
  selectedTags.value = selectedTags.value.filter(t => t !== tag)
  if (selectedTags.value.length === 0) {
    clearFilter()
  } else {
    filterByTags()
  }
}



defineExpose({ fetchTagStats })

onMounted(() => {
  // 首次进入时自动加载（兼容直接URL访问）
  if (Object.keys(tagStats.value).length === 0) {
    fetchTagStats()
  }
})

onActivated(() => {
  // keep-alive 保留数据则跳过
  if (Object.keys(tagStats.value).length > 0) return
  fetchTagStats()
})
</script>

<style scoped>
.content-card {
  border-radius: 8px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-title-section {
  display: flex;
  align-items: center;
  gap: 12px;
}

.title-text {
  font-size: 16px;
  font-weight: 600;
  color: #1e3a8a;
}

.filter-tag {
  font-size: 12px;
}

.filter-section {
  margin-bottom: 20px;
}

.filter-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.tag-select {
  flex: 1;
}

.selected-tags-display {
  margin-top: 12px;
  padding: 12px;
  background: #f8fafc;
  border-radius: 8px;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}

.selected-tags-display .label {
  font-size: 13px;
  color: #64748b;
  font-weight: 500;
}

.tag-item {
  margin: 0;
}

.filter-hint {
  margin-top: 12px;
}

.filter-hint :deep(.el-alert__content) {
  font-size: 13px;
}

.result-table {
  margin-top: 10px;
}

.image-list {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.spot-image {
  width: 80px;
  height: 60px;
  border-radius: 4px;
  cursor: pointer;
}

.image-error {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  background: #f5f7fa;
  color: #909399;
  font-size: 12px;
}

.no-image {
  color: #909399;
  font-size: 12px;
}

.tags-container {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.spot-tag {
  margin: 2px;
}

.result-info {
  margin-top: 16px;
}
</style>