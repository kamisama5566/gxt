<template>
  <div class="user-management">
    <!-- 统计卡片 -->
    <div class="stats-row">
      <div class="stat-card">
        <div class="stat-value">{{ users.length }}</div>
        <div class="stat-label">用户总数</div>
      </div>
      <div class="stat-card admin">
        <div class="stat-value">{{ adminCount }}</div>
        <div class="stat-label">管理员</div>
      </div>
      <div class="stat-card active">
        <div class="stat-value">{{ activeCount }}</div>
        <div class="stat-label">正常用户</div>
      </div>
      <div class="stat-card banned">
        <div class="stat-value">{{ bannedCount }}</div>
        <div class="stat-label">已禁用</div>
      </div>
    </div>

    <!-- 表格卡片 -->
    <el-card class="content-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span class="title-text">用户管理</span>
          <div class="header-actions">
            <el-input
              v-model="searchQuery"
              placeholder="搜索用户名或昵称"
              clearable
              class="search-input"
              :prefix-icon="Search"
            />
            <el-button type="primary" @click="openAddDialog">
              <el-icon><Plus /></el-icon>
              添加管理员
            </el-button>
            <el-button @click="refreshUsers" :loading="loading">
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
          </div>
        </div>
      </template>

      <el-table :data="filteredUsers" border stripe class="data-table" v-loading="loading">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="nickname" label="昵称" width="120">
          <template #default="scope">
            {{ scope.row.nickname || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip>
          <template #default="scope">
            {{ scope.row.email || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机" width="130">
          <template #default="scope">
            {{ scope.row.phone || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="角色" width="120" align="center">
          <template #default="scope">
            <el-tag
              v-if="isAdmin(scope.row.role)"
              type="danger"
              size="default"
              effect="dark"
              class="role-tag"
            >
              <el-icon style="margin-right:4px"><Trophy /></el-icon>
              管理员
            </el-tag>
            <span v-else class="user-role-text">普通用户</span>
          </template>
        </el-table-column>
        <el-table-column label="账号状态" width="110" align="center">
          <template #default="scope">
            <el-tooltip
              :content="scope.row.status === 0 ? '该账号已被禁用，无法登录和使用' : '账号正常，可以正常使用'"
              placement="top"
            >
              <el-tag
                :type="scope.row.status === 0 ? 'danger' : 'success'"
                size="default"
                effect="plain"
                class="status-tag"
              >
                {{ scope.row.status === 0 ? '已禁用' : '正常' }}
              </el-tag>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column prop="balance" label="余额" width="90" align="center">
          <template #default="scope">
            {{ scope.row.balance ?? 0 }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" width="160">
          <template #default="scope">
            {{ scope.row.createTime ? scope.row.createTime.substring(0, 10) : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="scope">
            <el-button size="small" type="primary" link @click="openRoleEdit(scope.row)">
              角色
            </el-button>
            <el-button
              size="small"
              :type="scope.row.status === 0 ? 'success' : 'warning'"
              link
              @click="toggleStatus(scope.row)"
              :loading="scope.row._toggling"
            >
              {{ scope.row.status === 0 ? '启用' : '禁用' }}
            </el-button>
            <el-button
              size="small"
              type="danger"
              link
              @click="handleDelete(scope.row)"
              :disabled="isAdmin(scope.row.role)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 角色编辑弹窗 -->
    <el-dialog
      v-model="roleDialogVisible"
      title="编辑用户角色"
      width="460px"
      class="edit-dialog"
      destroy-on-close
    >
      <el-form :model="roleForm" label-width="80px">
        <el-form-item label="用户名">
          <span class="form-text">{{ roleForm.username }}</span>
        </el-form-item>
        <el-form-item label="当前角色">
          <el-tag :type="isAdmin(roleForm.currentRole) ? 'danger' : 'info'" size="small">
            {{ roleForm.currentRole === '管理员' ? '管理员' : roleForm.currentRole === 'admin' ? '管理员' : '普通用户' }}
          </el-tag>
        </el-form-item>
        <el-form-item label="新角色">
          <el-select v-model="roleForm.newRole" placeholder="选择角色" style="width: 100%">
            <el-option label="管理员" value="admin" />
            <el-option label="普通用户" value="user" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="roleDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="roleLoading" @click="handleRoleSubmit">确认</el-button>
      </template>
    </el-dialog>

    <!-- 添加管理员弹窗 -->
    <el-dialog
      v-model="addDialogVisible"
      title="添加管理员"
      width="480px"
      class="edit-dialog"
      destroy-on-close
    >
      <el-form :model="addForm" label-width="80px" :rules="addRules" ref="addFormRef">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="addForm.username" placeholder="登录用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="addForm.password" type="password" show-password placeholder="至少6位" />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="addForm.nickname" placeholder="显示名称" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="addForm.email" placeholder="可选" />
        </el-form-item>
        <el-form-item label="手机">
          <el-input v-model="addForm.phone" placeholder="可选" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="addLoading" @click="handleAddSubmit">确认添加</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
defineOptions({ name: 'UserManagement' })
import { ref, computed, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh, Search, Trophy } from '@element-plus/icons-vue'

const users = ref([])
const loading = ref(false)
const searchQuery = ref('')

// 角色编辑
const roleDialogVisible = ref(false)
const roleLoading = ref(false)
const roleForm = ref({ id: null, username: '', currentRole: '', newRole: '管理员' })

// 添加管理员
const addDialogVisible = ref(false)
const addLoading = ref(false)
const addFormRef = ref(null)
const addForm = ref({ username: '', password: '', nickname: '', email: '', phone: '' })
const addRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, min: 6, message: '密码至少6位', trigger: 'blur' }]
}

const adminCount = computed(() => users.value.filter(u => isAdmin(u.role)).length)
const activeCount = computed(() => users.value.filter(u => u.status !== 0).length)
const bannedCount = computed(() => users.value.filter(u => u.status === 0).length)

const filteredUsers = computed(() => {
  const q = searchQuery.value.trim().toLowerCase()
  if (!q) return users.value
  return users.value.filter(u => {
    const uname = (u.username || '').toLowerCase()
    const nick = (u.nickname || '').toLowerCase()
    return uname.includes(q) || nick.includes(q)
  })
})

function isAdmin(role) {
  return role === 'admin' || role === '管理员'
}

async function fetchUsers() {
  try {
    loading.value = true
    const res = await axios.get('/api/users/all')
    users.value = (res.data || []).map(u => ({ ...u, _toggling: false }))
  } catch (e) {
    ElMessage.error('获取用户失败')
  } finally {
    loading.value = false
  }
}

function refreshUsers() {
  fetchUsers()
}

function openRoleEdit(row) {
  roleForm.value = {
    id: row.id,
    username: row.username,
    currentRole: row.role,
    newRole: isAdmin(row.role) ? 'user' : 'admin'
  }
  roleDialogVisible.value = true
}

async function handleRoleSubmit() {
  try {
    roleLoading.value = true
    await axios.put(`/api/users/${roleForm.value.id}/role`, { role: roleForm.value.newRole })
    ElMessage.success('角色更新成功')
    roleDialogVisible.value = false
    fetchUsers()
  } catch (e) {
    ElMessage.error(e.response?.data?.error || '更新失败')
  } finally {
    roleLoading.value = false
  }
}

async function toggleStatus(row) {
  try {
    row._toggling = true
    await axios.put(`/api/users/${row.id}/status`)
    ElMessage.success(row.status === 0 ? '已启用' : '已禁用')
    fetchUsers()
  } catch (e) {
    ElMessage.error(e.response?.data?.error || '操作失败')
  } finally {
    row._toggling = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除用户「${row.username}」吗？此操作不可恢复。`, '删除确认', {
      confirmButtonText: '确认删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await axios.delete(`/api/users/${row.id}`)
    ElMessage.success('已删除')
    fetchUsers()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.response?.data?.error || '删除失败')
    }
  }
}

function openAddDialog() {
  addForm.value = { username: '', password: '', nickname: '', email: '', phone: '' }
  addDialogVisible.value = true
}

async function handleAddSubmit() {
  const valid = await addFormRef.value?.validate().catch(() => false)
  if (!valid) return
  try {
    addLoading.value = true
    await axios.post('/api/auth/register', {
      username: addForm.value.username,
      password: addForm.value.password,
      nickname: addForm.value.nickname || addForm.value.username,
      email: addForm.value.email,
      phone: addForm.value.phone,
      role: 'admin'
    })
    ElMessage.success('管理员添加成功')
    addDialogVisible.value = false
    fetchUsers()
  } catch (e) {
    ElMessage.error(e.response?.data?.error || '添加失败')
  } finally {
    addLoading.value = false
  }
}

onMounted(() => {
  fetchUsers()
})
</script>

<style scoped>
.user-management {
  animation: fadeIn 0.25s ease;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(8px); }
  to { opacity: 1; transform: translateY(0); }
}

.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 20px;
}

.stat-card {
  background: white;
  border-radius: 12px;
  padding: 20px 24px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06);
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #1e293b;
  line-height: 1.2;
}

.stat-label {
  font-size: 13px;
  color: #94a3b8;
  margin-top: 4px;
}

.stat-card.admin .stat-value { color: #ef4444; }
.stat-card.active .stat-value { color: #22c55e; }
.stat-card.banned .stat-value { color: #f59e0b; }

.content-card {
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06);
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
  flex-wrap: wrap;
  gap: 12px;
}

.title-text {
  font-size: 17px;
  font-weight: 600;
  color: #1e293b;
}

.header-actions {
  display: flex;
  gap: 10px;
  align-items: center;
}

.search-input {
  width: 200px;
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

.form-text {
  color: #1e293b;
  font-weight: 500;
}

.edit-dialog :deep(.el-dialog__header) {
  padding: 20px 24px 0;
}

.edit-dialog :deep(.el-dialog__body) {
  padding: 20px 24px;
}

.role-tag {
  font-weight: 600;
  padding: 4px 12px;
}

.status-tag {
  cursor: default;
}

.user-role-text {
  color: #94a3b8;
  font-size: 13px;
}
</style>
