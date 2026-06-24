<template>
  <div class="food-management">
    <div class="header">
      <h2>美食管理</h2>
      <el-button type="primary" @click="openAddDialog">添加美食</el-button>
    </div>

    <el-table :data="filteredFoods" border v-loading="loading" stripe>
      <el-table-column label="图片" width="90">
        <template #default="{ row }">
          <div class="table-thumb" v-if="getFirstImage(row.images)">
            <img :src="getFirstImage(row.images)" />
          </div>
          <span v-else class="no-image">无图</span>
        </template>
      </el-table-column>
      <el-table-column prop="name" label="名称" width="130" />
      <el-table-column prop="category" label="分类" width="90">
        <template #default="{ row }">
          <el-tag size="small">{{ row.category }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="description" label="描述" show-overflow-tooltip />
      <el-table-column prop="price" label="参考价" width="90">
        <template #default="{ row }">
          <span v-if="row.price">¥{{ row.price }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="restaurant" label="推荐餐厅" width="130" />
      <el-table-column prop="isRecommended" label="推荐" width="70">
        <template #default="{ row }">
          <el-tag :type="row.isRecommended === 1 ? 'success' : 'info'" size="small">
            {{ row.isRecommended === 1 ? '是' : '否' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="260" fixed="right">
        <template #default="{ row }">
          <el-button
            size="small"
            type="warning"
            :loading="generatingId === row.id"
            @click="handleGenerateImage(row)"
          >
            {{ generatingId === row.id ? '生成中' : 'AI配图' }}
          </el-button>
          <el-button size="small" @click="openEditDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showDialog" :title="editingFood ? '编辑美食' : '添加美食'" width="600px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="名称">
          <el-input v-model="form.name" placeholder="如：桂林米粉" />
        </el-form-item>
        <el-form-item label="所属城市">
          <el-select v-model="form.cityId" placeholder="选择城市">
            <el-option v-for="c in cities" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="form.category" placeholder="选择分类">
            <el-option label="米粉" value="米粉" />
            <el-option label="小吃" value="小吃" />
            <el-option label="海鲜" value="海鲜" />
            <el-option label="特色菜" value="特色菜" />
            <el-option label="甜品" value="甜品" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="美食描述" />
        </el-form-item>
        <el-form-item label="图片管理">
          <div class="image-manager">
            <div class="image-grid" v-if="formImageList.length > 0">
              <div
                v-for="(url, i) in formImageList"
                :key="i"
                class="image-item"
              >
                <img :src="url" />
                <button class="image-remove" @click="removeImage(i)" title="删除图片">×</button>
              </div>
            </div>
            <p class="image-empty" v-else>暂无图片，请上传或让AI生成</p>

            <div class="image-actions">
              <el-upload
                :action="'/api/upload/image'"
                :headers="authHeaders"
                :show-file-list="false"
                :on-success="onUploadSuccess"
                :on-error="onUploadError"
                accept="image/*"
                style="display:inline-block"
              >
                <el-button size="small" type="primary" :loading="uploading">
                  <el-icon><Plus /></el-icon> 本地上传
                </el-button>
              </el-upload>

              <el-button
                size="small"
                type="warning"
                :loading="generatingDialog"
                @click="generateImageForForm"
              >
                <el-icon><MagicStick /></el-icon> AI生成配图
              </el-button>

              <el-popover placement="bottom" :width="320" trigger="click">
                <template #reference>
                  <el-button size="small">添加URL</el-button>
                </template>
                <div class="url-add-form">
                  <el-input
                    v-model="urlInput"
                    placeholder="粘贴图片URL"
                    size="small"
                  />
                  <el-button
                    size="small"
                    type="primary"
                    style="margin-top:8px"
                    @click="addImageUrl"
                    :disabled="!urlInput.trim()"
                  >确认添加</el-button>
                </div>
              </el-popover>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="参考价">
          <el-input-number v-model="form.price" :min="0" :step="1" :precision="2" />
        </el-form-item>
        <el-form-item label="推荐餐厅">
          <el-input v-model="form.restaurant" placeholder="如：老东江米粉" />
        </el-form-item>
        <el-form-item label="餐厅地址">
          <el-input v-model="form.address" placeholder="详细地址" />
        </el-form-item>
        <el-form-item label="首页推荐">
          <el-switch v-model="form.isRecommended" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
defineOptions({
  name: 'FoodManagement'
})

import { ref, computed, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, MagicStick } from '@element-plus/icons-vue'
import { getAuthHeaders } from '../../utils/auth'

const props = defineProps({
  cities: { type: Array, default: () => [] },
  selectedCityId: { type: Number, default: null }
})

const foods = ref([])
const loading = ref(false)
const saving = ref(false)
const generatingId = ref(null)
const showDialog = ref(false)
const editingFood = ref(null)
const uploading = ref(false)
const generatingDialog = ref(null)
const urlInput = ref('')
const authHeaders = computed(() => getAuthHeaders())
const form = ref({
  name: '',
  cityId: null,
  category: '',
  description: '',
  images: '',
  price: 0,
  restaurant: '',
  address: '',
  isRecommended: 0
})

const filteredFoods = computed(() => {
  if (props.selectedCityId != null) {
    return foods.value.filter(f => f.cityId === props.selectedCityId)
  }
  return foods.value
})

const formImageList = computed(() => {
  if (!form.value.images) return []
  return form.value.images.split(',').map(u => u.trim()).filter(Boolean)
})

const removeImage = (index) => {
  const list = [...formImageList.value]
  list.splice(index, 1)
  form.value.images = list.join(',')
}

const addImageUrl = () => {
  const url = urlInput.value.trim()
  if (!url) return
  const existing = formImageList.value
  existing.push(url)
  form.value.images = existing.join(',')
  urlInput.value = ''
}

const onUploadSuccess = (res) => {
  uploading.value = false
  if (res?.url) {
    const existing = formImageList.value
    existing.push(res.url)
    form.value.images = existing.join(',')
    ElMessage.success('上传成功')
  } else {
    ElMessage.error('上传返回异常')
  }
}

const onUploadError = () => {
  uploading.value = false
  ElMessage.error('上传失败，请检查网络')
}

const generateImageForForm = async () => {
  // If editing an existing food, use its ID
  if (editingFood.value?.id) {
    generatingDialog.value = editingFood.value.id
    try {
      ElMessage.info('正在用AI生成美食图片，大约需要10-30秒...')
      const res = await axios.post(`/api/admin/food/${editingFood.value.id}/generate-image`)
      if (res.data?.success) {
        const existing = formImageList.value
        existing.push(res.data.imageUrl)
        form.value.images = existing.join(',')
        ElMessage.success('AI配图生成成功')
        await fetchFoods()
      } else {
        ElMessage.error('生成失败')
      }
    } catch (e) {
      ElMessage.error('生成失败')
    } finally {
      generatingDialog.value = null
    }
  } else {
    // New food: save first, then generate
    ElMessage.warning('请先保存美食，再使用AI配图')
  }
}

const getFirstImage = (images) => {
  if (!images) return ''
  return images.split(',')[0].trim()
}

const fetchFoods = async () => {
  loading.value = true
  try {
    const res = await axios.get('/api/admin/food')
    foods.value = res.data?.data || []
  } catch (e) {
    console.error('加载美食失败:', e)
    ElMessage.error('加载美食列表失败')
  } finally {
    loading.value = false
  }
}

const openAddDialog = () => {
  editingFood.value = null
  urlInput.value = ''
  form.value = {
    name: '',
    cityId: props.selectedCityId || null,
    category: '',
    description: '',
    images: '',
    price: 0,
    restaurant: '',
    address: '',
    isRecommended: 0
  }
  showDialog.value = true
}

const openEditDialog = (food) => {
  editingFood.value = food
  form.value = { ...food }
  showDialog.value = true
}

const handleSave = async () => {
  saving.value = true
  try {
    let savedId
    if (editingFood.value) {
      await axios.put(`/api/admin/food/${editingFood.value.id}`, form.value)
      ElMessage.success('更新成功')
      savedId = editingFood.value.id
    } else {
      const res = await axios.post('/api/admin/food', form.value)
      ElMessage.success('添加成功')
      // After adding, the list will have the new id
      await fetchFoods()
      // Find newly added food by name
      const latest = foods.value.find(f =>
        f.name === form.value.name &&
        (!f.images || f.images === '')
      )
      if (latest) {
        savedId = latest.id
        // Auto-generate image for new food
        setTimeout(() => handleGenerateImage({ id: savedId, name: form.value.name }), 500)
      }
    }
    showDialog.value = false
    if (!savedId || editingFood.value) fetchFoods()
  } catch (e) {
    ElMessage.error('保存失败：' + (e.response?.data?.message || e.message))
  } finally {
    saving.value = false
  }
}

const handleGenerateImage = async (row) => {
  try {
    generatingId.value = row.id
    ElMessage.info('正在用AI生成美食图片，大约需要10-30秒...')
    const res = await axios.post(`/api/admin/food/${row.id}/generate-image`)
    if (res.data?.success) {
      ElMessage.success('图片生成成功！已自动上传至OSS')
      await fetchFoods()
    } else {
      ElMessage.error('生成失败：' + (res.data?.message || '未知错误'))
    }
  } catch (e) {
    ElMessage.error('图片生成失败：' + (e.response?.data?.message || e.message))
  } finally {
    generatingId.value = null
  }
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该美食吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await axios.delete(`/api/admin/food/${id}`)
    ElMessage.success('删除成功')
    fetchFoods()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

defineExpose({ fetchFoods })

onMounted(() => {
  fetchFoods()
})
</script>

<style scoped>
.food-management {
  background: white;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06);
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header h2 {
  margin: 0;
  color: #1e3a8a;
  font-size: 18px;
}

.table-thumb {
  width: 56px;
  height: 56px;
  border-radius: 6px;
  overflow: hidden;
}

.table-thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.no-image {
  color: #cbd5e1;
  font-size: 12px;
}

.image-manager {
  width: 100%;
}

.image-grid {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-bottom: 12px;
}

.image-item {
  position: relative;
  width: 90px;
  height: 90px;
  border-radius: 8px;
  overflow: hidden;
  border: 2px solid #e2e8f0;
}

.image-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-remove {
  position: absolute;
  top: 2px;
  right: 2px;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  background: rgba(239, 68, 68, 0.9);
  color: white;
  border: none;
  cursor: pointer;
  font-size: 14px;
  line-height: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: transform 0.15s;
}

.image-remove:hover {
  transform: scale(1.2);
}

.image-empty {
  color: #94a3b8;
  font-size: 13px;
  margin-bottom: 10px;
}

.image-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.url-add-form {
  display: flex;
  flex-direction: column;
  gap: 4px;
}
</style>
