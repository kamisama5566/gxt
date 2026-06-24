<template>
  <div class="announcement-management">
    <el-card class="content-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span class="title-text">公告管理</span>
          <el-button type="primary" @click="openAddAnnouncement">
            <el-icon><Plus /></el-icon>
            新增公告
          </el-button>
        </div>
      </template>

      <el-table :data="displayAnnouncements" border stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column label="类型" width="120">
          <template #default="scope">
            <el-tag :type="scope.row.type === 0 ? 'primary' : 'success'">
              {{ scope.row.type === 0 ? '普通公告' : '重要公告' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="120">
          <template #default="scope">
            <el-tag :type="scope.row.status === 0 ? 'warning' : 'success'">
              {{ scope.row.status === 0 ? '草稿' : '已发布' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="scope">
            {{ formatDate(scope.row.createTime || scope.row.publishTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button type="primary" size="small" @click="openEditAnnouncement(scope.row)">
              编辑
            </el-button>
            <el-button type="danger" size="small" @click="handleDeleteAnnouncement(scope.row.id)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :total="total"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <el-dialog
        v-model="announcementDialogVisible"
        :title="announcementForm.id ? '编辑公告' : '新增公告'"
        width="700px"
        class="edit-dialog"
    >
      <el-form :model="announcementForm" label-width="100px">
        <el-form-item label="公告标题" required>
          <el-input v-model="announcementForm.title" placeholder="请输入公告标题" />
        </el-form-item>

        <el-form-item label="公告内容" required>
          <el-input
              v-model="announcementForm.content"
              type="textarea"
              :rows="6"
              placeholder="请输入公告内容"
          />
        </el-form-item>

        <el-form-item label="公告类型">
          <el-radio-group v-model="announcementForm.type">
            <el-radio :label="0">普通公告</el-radio>
            <el-radio :label="1">重要公告</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="发布状态">
          <el-radio-group v-model="announcementForm.status">
            <el-radio :label="0">草稿</el-radio>
            <el-radio :label="1">立即发布</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="announcementDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitAnnouncement" :loading="submitting">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
defineOptions({
  name: 'Announcements'
})
import { ref, computed, onMounted, onActivated } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

const announcements = ref([])
const announcementDialogVisible = ref(false)
const loading = ref(false)
const submitting = ref(false)
const announcementForm = ref({
  id: null,
  title: '',
  content: '',
  type: 0,
  status: 0
})

const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const displayAnnouncements = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return announcements.value.slice(start, end)
})

const fetchAnnouncements = async () => {
  try {
    loading.value = true
    const res = await axios.get('/api/announcements/all')
    announcements.value = res.data
    total.value = res.data.length
  } catch (e) {
    console.error('获取公告失败', e)
    ElMessage.error('获取公告失败: ' + (e.response?.data?.error || e.message))
  } finally {
    loading.value = false
  }
}

const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
}

const handleCurrentChange = (val) => {
  currentPage.value = val
}

const openAddAnnouncement = () => {
  announcementForm.value = {
    id: null,
    title: '',
    content: '',
    type: 0,
    status: 0
  }
  announcementDialogVisible.value = true
}

const openEditAnnouncement = (row) => {
  announcementForm.value = {
    id: row.id,
    title: row.title,
    content: row.content,
    type: row.type || 0,
    status: row.status || 0
  }
  announcementDialogVisible.value = true
}

const handleSubmitAnnouncement = async () => {
  if (!announcementForm.value.title || !announcementForm.value.title.trim()) {
    ElMessage.warning('请输入公告标题')
    return
  }
  if (!announcementForm.value.content || !announcementForm.value.content.trim()) {
    ElMessage.warning('请输入公告内容')
    return
  }

  try {
    submitting.value = true

    if (announcementForm.value.id) {
      await axios.put(`/api/announcements/${announcementForm.value.id}`, announcementForm.value)
      ElMessage.success('更新成功')
    } else {
      await axios.post('/api/announcements', announcementForm.value)
      ElMessage.success('创建成功')
    }
    announcementDialogVisible.value = false
    fetchAnnouncements()
  } catch (e) {
    console.error('公告操作失败', e)
    ElMessage.error('操作失败: ' + (e.response?.data?.error || e.message))
  } finally {
    submitting.value = false
  }
}

const handleDeleteAnnouncement = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该公告吗？', '提示', {
      type: 'warning'
    })
    await axios.delete(`/api/announcements/${id}`)
    ElMessage.success('删除成功')
    fetchAnnouncements()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('删除失败', e)
      ElMessage.error('删除失败: ' + (e.response?.data?.error || e.message))
    }
  }
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

defineExpose({ fetchAnnouncements })

onMounted(() => {
  if (announcements.value.length === 0) {
    fetchAnnouncements()
  }
})

onActivated(() => {
  if (announcements.value.length > 0) return
  fetchAnnouncements()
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

.title-text {
  font-size: 16px;
  font-weight: 600;
  color: #1e3a8a;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  padding: 16px 24px;
  background: white;
  border-radius: 0 0 8px 8px;
  border-top: 1px solid #e2e8f0;
}

.edit-dialog :deep(.el-dialog__body) {
  padding: 20px 30px;
}
</style>