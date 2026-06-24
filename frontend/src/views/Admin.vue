<template>
  <div class="admin-container">
    <!-- 顶部导航 -->
    <div class="admin-header">
      <div class="header-title">
        <span class="title-icon">⚙️</span>
        <span>广西旅游 - 管理后台</span>
      </div>
      <div class="header-actions">
        <span class="admin-label">管理员</span>
        <button class="logout-btn" @click="logout">退出登录</button>
      </div>
    </div>

    <div class="admin-body">
      <!-- 左侧菜单 -->
      <div class="sidebar">
        <button
          v-for="menu in menuItems"
          :key="menu.key"
          :class="['menu-item', { active: activeMenu === menu.key }]"
          @click="activeMenu = menu.key"
        >
          <span class="menu-icon">{{ menu.icon }}</span>
          <span class="menu-text">{{ menu.label }}</span>
          <span v-if="menu.badge" class="menu-badge">{{ menu.badge }}</span>
        </button>
      </div>

      <!-- 右侧内容 -->
      <div class="main-content">
        <!-- 帖子审核 -->
        <div v-if="activeMenu === 'posts'" class="content-section">
          <div class="section-header">
            <h2>📝 帖子审核</h2>
            <div class="filter-bar">
              <el-select v-model="postFilter" placeholder="筛选状态">
                <el-option label="全部" value="all" />
                <el-option label="待审核" value="pending" />
                <el-option label="已通过" value="approved" />
                <el-option label="已拒绝" value="rejected" />
              </el-select>
              <el-button type="primary" @click="refreshPosts">刷新</el-button>
            </div>
          </div>

          <div v-if="postsLoading" class="loading">
            <el-skeleton :loading="postsLoading" animated :count="5" :rows="3" />
          </div>
          <div v-else-if="filteredPosts.length === 0" class="empty">
            <el-empty description="暂无数据" />
          </div>
          <div v-else class="data-table">
            <el-table :data="filteredPosts" border>
              <el-table-column prop="id" label="ID" width="80" />
              <el-table-column prop="username" label="作者" width="120" />
              <el-table-column prop="content" label="内容" min-width="300" show-overflow-tooltip />
              <el-table-column prop="createTime" label="发布时间" width="160">
                <template #default="scope">
                  {{ formatTime(scope.row.createTime) }}
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="100">
                <template #default="scope">
                  <el-tag :type="getStatusType(scope.row.status)">
                    {{ getStatusText(scope.row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="180">
                <template #default="scope">
                  <el-button
                    v-if="scope.row.status === 'pending'"
                    type="success"
                    size="small"
                    @click="approveItem('posts', scope.row.id)"
                  >
                    通过
                  </el-button>
                  <el-button
                    v-if="scope.row.status === 'pending'"
                    type="danger"
                    size="small"
                    @click="rejectItem('posts', scope.row.id)"
                  >
                    拒绝
                  </el-button>
                  <el-button
                    v-if="scope.row.status !== 'pending'"
                    type="warning"
                    size="small"
                    @click="deleteItem('posts', scope.row.id)"
                  >
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </div>

        <!-- 评论审核 -->
        <div v-if="activeMenu === 'comments'" class="content-section">
          <div class="section-header">
            <h2>💬 评论审核</h2>
            <div class="filter-bar">
              <el-select v-model="commentFilter" placeholder="筛选状态">
                <el-option label="全部" value="all" />
                <el-option label="待审核" value="pending" />
                <el-option label="已通过" value="approved" />
                <el-option label="已拒绝" value="rejected" />
              </el-select>
              <el-button type="primary" @click="refreshComments">刷新</el-button>
            </div>
          </div>

          <div v-if="commentsLoading" class="loading">
            <el-skeleton :loading="commentsLoading" animated :count="5" :rows="3" />
          </div>
          <div v-else-if="filteredComments.length === 0" class="empty">
            <el-empty description="暂无数据" />
          </div>
          <div v-else class="data-table">
            <el-table :data="filteredComments" border>
              <el-table-column prop="id" label="ID" width="80" />
              <el-table-column prop="username" label="评论者" width="120" />
              <el-table-column prop="content" label="评论内容" min-width="300" show-overflow-tooltip />
              <el-table-column prop="postTitle" label="所属帖子" width="150" show-overflow-tooltip />
              <el-table-column prop="createTime" label="评论时间" width="160">
                <template #default="scope">
                  {{ formatTime(scope.row.createTime) }}
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="100">
                <template #default="scope">
                  <el-tag :type="getStatusType(scope.row.status)">
                    {{ getStatusText(scope.row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="180">
                <template #default="scope">
                  <el-button
                    v-if="scope.row.status === 'pending'"
                    type="success"
                    size="small"
                    @click="approveItem('comments', scope.row.id)"
                  >
                    通过
                  </el-button>
                  <el-button
                    v-if="scope.row.status === 'pending'"
                    type="danger"
                    size="small"
                    @click="rejectItem('comments', scope.row.id)"
                  >
                    拒绝
                  </el-button>
                  <el-button
                    v-if="scope.row.status !== 'pending'"
                    type="warning"
                    size="small"
                    @click="deleteItem('comments', scope.row.id)"
                  >
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </div>

        <!-- 举报管理 -->
        <div v-if="activeMenu === 'reports'" class="content-section">
          <div class="section-header">
            <h2>🚨 举报管理</h2>
            <div class="filter-bar">
              <el-select v-model="reportFilter" placeholder="筛选状态">
                <el-option label="全部" value="all" />
                <el-option label="待处理" value="pending" />
                <el-option label="已处理" value="processed" />
              </el-select>
              <el-button type="primary" @click="refreshReports">刷新</el-button>
            </div>
          </div>

          <div v-if="reportsLoading" class="loading">
            <el-skeleton :loading="reportsLoading" animated :count="5" :rows="3" />
          </div>
          <div v-else-if="reports.length === 0" class="empty">
            <el-empty description="暂无数据" />
          </div>
          <div v-else class="data-table">
            <el-table :data="reports" border>
              <el-table-column prop="id" label="ID" width="80" />
              <el-table-column prop="reporter" label="举报人" width="120" />
              <el-table-column prop="targetType" label="举报类型" width="100">
                <template #default="scope">
                  {{ scope.row.targetType === 'post' ? '帖子' : '评论' }}
                </template>
              </el-table-column>
              <el-table-column prop="reportType" label="举报原因" width="120">
                <template #default="scope">
                  {{ getReportTypeText(scope.row.reportType) }}
                </template>
              </el-table-column>
              <el-table-column prop="reason" label="详细描述" min-width="300" show-overflow-tooltip />
              <el-table-column prop="createTime" label="举报时间" width="160">
                <template #default="scope">
                  {{ formatTime(scope.row.createTime) }}
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="100">
                <template #default="scope">
                  <el-tag :type="scope.row.status === 'pending' ? 'warning' : 'success'">
                    {{ scope.row.status === 'pending' ? '待处理' : '已处理' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="200">
                <template #default="scope">
                  <el-button
                    v-if="scope.row.status === 'pending'"
                    type="primary"
                    size="small"
                    @click="handleReport(scope.row)"
                  >
                    处理
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </div>
      </div>
    </div>

    <!-- 处理举报弹窗 -->
    <el-dialog
      v-model="showReportDialog"
      title="处理举报"
      width="500px"
    >
      <div class="report-detail">
        <div class="detail-row">
          <span class="detail-label">举报ID：</span>
          <span>{{ currentReport?.id }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">举报人：</span>
          <span>{{ currentReport?.reporter }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">举报类型：</span>
          <span>{{ currentReport?.targetType === 'post' ? '帖子' : '评论' }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">举报原因：</span>
          <span>{{ getReportTypeText(currentReport?.reportType) }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">详细描述：</span>
          <span>{{ currentReport?.reason }}</span>
        </div>
      </div>
      <template #footer>
        <el-button @click="showReportDialog = false">取消</el-button>
        <el-button type="success" @click="confirmReportHandle('approve')">
          驳回举报
        </el-button>
        <el-button type="danger" @click="confirmReportHandle('punish')">
          处罚内容
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>import { ref, computed, onMounted } from 'vue';
import axios from 'axios';
import { ElMessage } from 'element-plus';
import { clearAuth } from '../utils/auth';
const activeMenu = ref('posts');
const postFilter = ref('all');
const commentFilter = ref('all');
const reportFilter = ref('all');
const posts = ref([]);
const comments = ref([]);
const reports = ref([]);
const postsLoading = ref(false);
const commentsLoading = ref(false);
const reportsLoading = ref(false);
const showReportDialog = ref(false);
const currentReport = ref(null);
const menuItems = computed(() => [
 { key: 'posts', label: '帖子审核', icon: '📝', badge: pendingPostsCount },
 { key: 'comments', label: '评论审核', icon: '💬', badge: pendingCommentsCount },
 { key: 'reports', label: '举报管理', icon: '🚨', badge: pendingReportsCount }
]);
const pendingPostsCount = computed(() => posts.value.filter(p => p.status === 'pending').length);
const pendingCommentsCount = computed(() => comments.value.filter(c => c.status === 'pending').length);
const pendingReportsCount = computed(() => reports.value.filter(r => r.status === 'pending').length);
const filteredPosts = computed(() => {
 if (postFilter.value === 'all')
 return posts.value;
 return posts.value.filter(p => p.status === postFilter.value);
});
const filteredComments = computed(() => {
 if (commentFilter.value === 'all')
 return comments.value;
 return comments.value.filter(c => c.status === commentFilter.value);
});
const filteredReports = computed(() => {
 if (reportFilter.value === 'all')
 return reports.value;
 return reports.value.filter(r => r.status === reportFilter.value);
});
const formatTime = (timeStr) => {
 if (!timeStr)
 return '';
 const date = new Date(timeStr);
 return date.toLocaleString('zh-CN');
};
const getStatusType = (status) => {
 switch (status) {
 case 'pending': return 'warning';
 case 'approved': return 'success';
 case 'rejected': return 'danger';
 default: return 'info';
 }
};
const getStatusText = (status) => {
 switch (status) {
 case 'pending': return '待审核';
 case 'approved': return '已通过';
 case 'rejected': return '已拒绝';
 default: return status;
 }
};
const getReportTypeText = (type) => {
 const types = {
 porn: '色情内容',
 violence: '暴力内容',
 spam: '垃圾信息',
 illegal: '违法信息',
 other: '其他'
 };
 return types[type] || type;
};
// Mock数据
const mockPosts = [
 { id: 1, username: '旅行达人小王', content: '黄果树大瀑布真的很壮观！值得一去', createTime: Date.now() - 3600000, status: 'pending' },
 { id: 2, username: '美食猎人', content: '阳朔米粉太好吃了', createTime: Date.now() - 7200000, status: 'pending' },
 { id: 3, username: '摄影爱好者', content: '北海银滩日落美景', createTime: Date.now() - 10800000, status: 'approved' },
 { id: 4, username: '户外探险家', content: '德天瀑布一日游', createTime: Date.now() - 14400000, status: 'rejected' }
];

const mockComments = [
 { id: 1, username: '小明', content: '确实很壮观！', postTitle: '黄果树瀑布游记', createTime: Date.now() - 1800000, status: 'pending' },
 { id: 2, username: '游客A', content: '我也想去看看', postTitle: '北海银滩攻略', createTime: Date.now() - 3600000, status: 'pending' },
 { id: 3, username: '旅行家', content: '写得不错', postTitle: '桂林山水游记', createTime: Date.now() - 7200000, status: 'approved' }
];

const mockReports = [
 { id: 1, reporter: '用户举报', targetType: 'post', reportType: 'spam', reason: '该帖子涉及广告推广', createTime: Date.now() - 1800000, status: 'pending' },
 { id: 2, reporter: '管理员', targetType: 'comment', reportType: 'porn', reason: '评论包含色情内容', createTime: Date.now() - 3600000, status: 'pending' },
 { id: 3, reporter: '游客B', targetType: 'post', reportType: 'illegal', reason: '内容涉及违法信息', createTime: Date.now() - 7200000, status: 'processed' }
];

const loadPosts = async () => {
 postsLoading.value = true;
 try {
 const res = await axios.get('/api/admin/posts');
 posts.value = res.data || [];
 }
 catch (e) {
 console.error('加载帖子失败，使用mock数据', e);
 posts.value = mockPosts;
 }
 finally {
 postsLoading.value = false;
 }
};
const loadComments = async () => {
 commentsLoading.value = true;
 try {
 const res = await axios.get('/api/admin/comments');
 comments.value = res.data || [];
 }
 catch (e) {
 console.error('加载评论失败，使用空数组', e);
 comments.value = [];
 }
 finally {
 // 总是合并localStorage中的待审核评论
 const savedComments = localStorage.getItem('pendingComments');
 if (savedComments) {
 try {
 const localComments = JSON.parse(savedComments);
 // 合并数据，避免重复
 const existingIds = new Set(comments.value.map(c => c.id));
 localComments.forEach(c => {
 if (!existingIds.has(c.id)) {
 comments.value.push(c);
 }
 });
 } catch (e) {
 console.error('解析localStorage评论失败', e);
 }
 }
 // 如果没有数据，使用mock数据
 if (comments.value.length === 0) {
 comments.value = mockComments;
 }
 commentsLoading.value = false;
 }
};
const loadReports = async () => {
 reportsLoading.value = true;
 try {
 const res = await axios.get('/api/admin/reports');
 reports.value = res.data || [];
 }
 catch (e) {
 console.error('加载举报失败，使用空数组', e);
 reports.value = [];
 }
 finally {
 // 总是合并localStorage中的待审核举报
 const savedReports = localStorage.getItem('pendingReports');
 if (savedReports) {
 try {
 const localReports = JSON.parse(savedReports);
 // 合并数据，避免重复
 const existingIds = new Set(reports.value.map(r => r.id));
 localReports.forEach(r => {
 if (!existingIds.has(r.id)) {
 reports.value.push(r);
 }
 });
 } catch (e) {
 console.error('解析localStorage举报失败', e);
 }
 }
 // 如果没有数据，使用mock数据
 if (reports.value.length === 0) {
 reports.value = mockReports;
 }
 reportsLoading.value = false;
 }
};
// 更新localStorage中的待审核数据
const updateLocalStorage = () => {
 localStorage.setItem('pendingComments', JSON.stringify(comments.value));
 localStorage.setItem('pendingReports', JSON.stringify(reports.value));
};

const approveItem = async (type, id) => {
 try {
 await axios.put(`/api/admin/${type}/${id}/approve`);
 }
 catch (e) {
 console.error('审核接口失败', e);
 }
 // 更新本地数据
 if (type === 'posts') {
 const post = posts.value.find(p => p.id === id);
 if (post) post.status = 'approved';
 loadPosts();
 } else {
 const comment = comments.value.find(c => c.id === id);
 if (comment) comment.status = 'approved';
 comments.value = comments.value.filter(c => c.id !== id);
 updateLocalStorage();
 }
 ElMessage.success('审核通过');
};
const rejectItem = async (type, id) => {
 try {
 await axios.put(`/api/admin/${type}/${id}/reject`);
 }
 catch (e) {
 console.error('拒绝接口失败', e);
 }
 // 更新本地数据
 if (type === 'posts') {
 const post = posts.value.find(p => p.id === id);
 if (post) post.status = 'rejected';
 loadPosts();
 } else {
 const comment = comments.value.find(c => c.id === id);
 if (comment) comment.status = 'rejected';
 comments.value = comments.value.filter(c => c.id !== id);
 updateLocalStorage();
 }
 ElMessage.success('已拒绝');
};
const deleteItem = async (type, id) => {
 try {
 await axios.delete(`/api/admin/${type}/${id}`);
 }
 catch (e) {
 console.error('删除接口失败', e);
 }
 // 更新本地数据
 if (type === 'posts') {
 posts.value = posts.value.filter(p => p.id !== id);
 } else {
 comments.value = comments.value.filter(c => c.id !== id);
 updateLocalStorage();
 }
 ElMessage.success('删除成功');
};
const handleReport = (report) => {
 currentReport.value = report;
 showReportDialog.value = true;
};
const confirmReportHandle = async (action) => {
 try {
 await axios.put(`/api/admin/reports/${currentReport.value.id}/handle`, {
 action
 });
 }
 catch (e) {
 console.error('处理接口失败', e);
 }
 // 更新本地数据
 reports.value = reports.value.filter(r => r.id !== currentReport.value.id);
 updateLocalStorage();
 ElMessage.success(action === 'approve' ? '举报已驳回' : '已处罚内容');
 showReportDialog.value = false;
};
const refreshPosts = () => loadPosts();
const refreshComments = () => loadComments();
const refreshReports = () => loadReports();
const logout = () => {
 clearAuth();
 window.location.href = '/login';
};
onMounted(() => {
 loadPosts();
 loadComments();
 loadReports();
});
</script>

<style scoped>
.admin-container {
  min-height: 100vh;
  background: #f5f7fa;
}

.admin-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 32px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.header-title {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 20px;
  font-weight: 700;
}

.title-icon {
  font-size: 24px;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.admin-label {
  padding: 6px 12px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 20px;
  font-size: 14px;
}

.logout-btn {
  padding: 8px 20px;
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 8px;
  color: white;
  cursor: pointer;
  transition: all 0.3s;
}

.logout-btn:hover {
  background: rgba(255, 255, 255, 0.3);
}

.admin-body {
  display: flex;
  height: calc(100vh - 72px);
}

.sidebar {
  width: 220px;
  background: white;
  padding: 16px 0;
  border-right: 1px solid #e8eaed;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 12px;
  width: 100%;
  padding: 14px 24px;
  border: none;
  background: none;
  cursor: pointer;
  transition: all 0.3s;
  text-align: left;
  font-size: 15px;
  color: #666;
}

.menu-item:hover {
  background: #f5f7fa;
  color: #667eea;
}

.menu-item.active {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
  color: #667eea;
  border-left: 3px solid #667eea;
}

.menu-icon {
  font-size: 18px;
}

.menu-badge {
  margin-left: auto;
  padding: 2px 8px;
  background: #ff6b6b;
  color: white;
  border-radius: 10px;
  font-size: 12px;
}

.main-content {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
}

.content-section {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  padding: 24px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.section-header h2 {
  margin: 0;
  font-size: 20px;
  color: #333;
}

.filter-bar {
  display: flex;
  gap: 12px;
}

.loading {
  padding: 40px;
}

.empty {
  padding: 60px;
}

.data-table {
  overflow-x: auto;
}

.report-detail {
  padding: 16px 0;
}

.detail-row {
  display: flex;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}

.detail-row:last-child {
  border-bottom: none;
}

.detail-label {
  width: 100px;
  font-weight: 600;
  color: #666;
}
</style>