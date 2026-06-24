<template>
  <div class="item-management">
    <div class="header">
      <h2>虚拟商品管理</h2>
      <el-button type="primary" @click="showAddDialog = true">添加商品</el-button>
    </div>

    <el-table :data="items" border>
      <el-table-column prop="icon" label="图标" width="80">
        <template #default="{ row }">{{ row.icon }}</template>
      </el-table-column>
      <el-table-column prop="name" label="商品名称" />
      <el-table-column prop="description" label="描述" />
      <el-table-column prop="price" label="价格" width="100">
        <template #default="{ row }">¥{{ row.price }}</template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '上架' : '下架' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button size="small" @click="editItem(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteItem(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showAddDialog" :title="editingItem ? '编辑商品' : '添加商品'" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="图标">
          <el-input v-model="form.icon" placeholder="输入emoji，如🍌" />
        </el-form-item>
        <el-form-item label="名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" />
        </el-form-item>
        <el-form-item label="价格">
          <el-input-number v-model="form.price" :min="0.01" :step="0.01" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="form.category">
            <el-option label="水果" value="fruit" />
            <el-option label="美食" value="food" />
            <el-option label="特产" value="specialty" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="saveItem">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
defineOptions({
  name: 'VirtualItems'
})
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const items = ref([])
const loading = ref(false)
const showAddDialog = ref(false)
const editingItem = ref(null)
const form = ref({
  icon: '',
  name: '',
  description: '',
  price: 1,
  category: 'fruit',
  status: 1
})

const fetchItems = async () => {
  loading.value = true
  try {
    const res = await axios.get('/api/admin/tip/items')
    items.value = res.data || []
  } catch (e) {
    console.error('加载商品失败:', e)
    ElMessage.error('加载商品列表失败：' + (e.response?.data?.message || e.message))
  } finally {
    loading.value = false
  }
}

const editItem = (item) => {
  editingItem.value = item
  form.value = { ...item }
  showAddDialog.value = true
}

const saveItem = async () => {
  try {
    if (editingItem.value) {
      await axios.put(`/admin/tip/item/${editingItem.value.id}`, form.value)
    } else {
      await axios.post('/api/admin/tip/item', form.value)
    }
    ElMessage.success('保存成功')
    showAddDialog.value = false
    fetchItems()
  } catch (e) {
    ElMessage.error('保存失败')
  }
}

const deleteItem = async (id) => {
  await axios.delete(`/admin/tip/item/${id}`)
  ElMessage.success('删除成功')
  fetchItems()
}

defineExpose({ fetchItems })

onMounted(() => {
  if (items.value.length === 0) fetchItems()
})
</script>

<style scoped>
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header h2 {
  margin: 0;
  color: #1e3a8a;
}
</style>