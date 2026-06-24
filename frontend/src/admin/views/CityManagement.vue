<template>
  <div class="city-management">
    <el-card class="content-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span class="title-text">城市管理</span>
          <el-button type="primary" size="small" @click="refreshCities" :loading="loading">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
        </div>
      </template>

      <el-table :data="cities" border stripe class="data-table" v-loading="loading">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="name" label="城市名称" width="120" />
        <el-table-column label="城市图片" width="160" align="center">
          <template #default="scope">
            <div v-if="scope.row.image" class="city-image-wrap">
              <img :src="scope.row.image" class="city-image" @error="onImgError" />
            </div>
            <span v-else class="no-image">暂无图片</span>
          </template>
        </el-table-column>
        <el-table-column prop="spotCount" label="景点数" width="80" align="center" />
        <el-table-column prop="description" label="描述" min-width="260" show-overflow-tooltip />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="scope">
            <el-button size="small" type="primary" link @click="openEdit(scope.row)">
              编辑
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="'编辑城市 - ' + formData.name"
      width="560px"
      class="edit-dialog"
      destroy-on-close
    >
      <el-form :model="formData" label-width="80px">
        <el-form-item label="城市名称">
          <el-input v-model="formData.name" placeholder="城市名称" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="formData.description" type="textarea" :rows="3" placeholder="城市描述" />
        </el-form-item>
        <el-form-item label="城市图片">
          <div class="upload-area">
            <div v-if="formData.image" class="current-image">
              <img :src="formData.image" class="preview-img" />
            </div>
            <el-upload
              action="#"
              :http-request="handleUpload"
              :show-file-list="false"
              accept="image/*"
              :disabled="uploadLoading"
            >
              <el-button type="primary" :loading="uploadLoading" size="small" plain>
                <el-icon><Plus /></el-icon>
                {{ formData.image ? '更换图片' : '上传图片' }}
              </el-button>
            </el-upload>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="formLoading" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
defineOptions({ name: 'CityManagement' })
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { Plus, Refresh } from '@element-plus/icons-vue'
import { getAuthHeaders } from '../../utils/auth'
import { setCache } from '../../utils/cache'

const cities = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const formLoading = ref(false)
const uploadLoading = ref(false)

const formData = ref({
  id: null, name: '', description: '', image: ''
})

const fetchCities = async () => {
  try {
    loading.value = true
    const res = await axios.get('/api/cities')
    cities.value = res.data
    setCache('admin:cities', res.data)
  } catch (e) {
    console.error('获取城市失败', e)
    ElMessage.error('获取城市失败')
  } finally {
    loading.value = false
  }
}

const openEdit = (row) => {
  formData.value = {
    id: row.id,
    name: row.name,
    description: row.description || '',
    image: row.image || ''
  }
  dialogVisible.value = true
}

const handleUpload = async (options) => {
  try {
    uploadLoading.value = true
    const form = new FormData()
    form.append('file', options.file)
    const res = await axios.post('/api/upload/image', form, {
      headers: { ...getAuthHeaders(), 'Content-Type': 'multipart/form-data' }
    })
    if (res.data.success) {
      formData.value.image = res.data.url
      ElMessage.success('上传成功')
    }
  } catch (e) {
    ElMessage.error('上传失败: ' + (e.response?.data?.message || e.message))
  } finally {
    uploadLoading.value = false
  }
}

const handleSubmit = async () => {
  try {
    formLoading.value = true
    await axios.put(`/api/cities/${formData.value.id}`, {
      name: formData.value.name,
      description: formData.value.description,
      image: formData.value.image
    })
    ElMessage.success('保存成功')
    dialogVisible.value = false
    fetchCities()
  } catch (e) {
    ElMessage.error('保存失败: ' + (e.response?.data?.error || e.message))
  } finally {
    formLoading.value = false
  }
}

const refreshCities = () => fetchCities()

const onImgError = (e) => {
  e.target.style.display = 'none'
}

onMounted(() => {
  fetchCities()
})
</script>

<style scoped>
.city-management {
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

.city-image-wrap {
  width: 100px;
  height: 64px;
  border-radius: 8px;
  overflow: hidden;
  background: #f1f5f9;
  display: inline-block;
}

.city-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.no-image {
  color: #c0c4cc;
  font-size: 13px;
}

.upload-area {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.current-image {
  width: 200px;
  height: 120px;
  border-radius: 12px;
  overflow: hidden;
  border: 2px solid #e2e8f0;
  background: #f1f5f9;
}

.preview-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.edit-dialog :deep(.el-dialog__header) {
  padding: 20px 24px 0;
}

.edit-dialog :deep(.el-dialog__body) {
  padding: 20px 24px;
}
</style>
