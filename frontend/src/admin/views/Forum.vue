<template>
  <div class="forum-moderation">
    <div class="tabs-wrapper">
      <div class="tab-buttons">
        <button
          :class="['tab-button', { active: activeTab === 'comments' }]"
          @click="activeTab = 'comments'"
        >
          待审核评论
        </button>
        <button
          :class="['tab-button', { active: activeTab === 'reports' }]"
          @click="activeTab = 'reports'"
        >
          待处理举报
        </button>
      </div>

      <div v-if="activeTab === 'comments'" class="content-area">
        <div v-if="loadingComments" class="loading">加载中...</div>
        <div v-else-if="pendingComments.length === 0" class="empty">暂无待审核评论</div>
        <div v-else class="comments-list">
          <div v-for="comment in pendingComments" :key="comment.id" class="comment-card">
            <div class="comment-info">
              <div class="user-name">{{ comment.username || '用户' }}</div>
              <div class="comment-time">{{ formatTime(comment.createTime) }}</div>
            </div>
            <div class="comment-content">{{ comment.content }}</div>
            <div class="comment-actions">
              <button class="btn btn-success" @click="auditComment(comment.id, 1)">通过</button>
              <button class="btn btn-danger" @click="auditComment(comment.id, 2)">拒绝</button>
            </div>
          </div>
        </div>
      </div>

      <div v-if="activeTab === 'reports'" class="content-area">
        <div v-if="loadingReports" class="loading">加载中...</div>
        <div v-else-if="pendingReports.length === 0" class="empty">暂无待处理举报</div>
        <div v-else class="reports-list">
          <div v-for="report in pendingReports" :key="report.id" class="report-card">
            <div class="report-header">
              <span class="report-type" :class="report.targetType">{{ report.targetType === 'post' ? '举报动态' : '举报评论' }}</span>
              <span class="report-time">{{ formatTime(report.createTime) }}</span>
            </div>
            <div class="report-details">
              <div class="detail-item">
                <span class="label">举报者：</span>
                <span>{{ report.username || '用户' }}</span>
              </div>
              <div class="detail-item">
                <span class="label">举报原因：</span>
                <span>{{ report.reason }}</span>
              </div>
            </div>
            <div class="report-actions">
              <button class="btn btn-primary" @click="openHandleDialog(report)">处理</button>
              <button class="btn btn-info" @click="dismissReport(report.id)">驳回</button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div v-if="showHandleDialog" class="dialog-overlay" @click="showHandleDialog = false">
      <div class="dialog" @click.stop>
        <div class="dialog-header">
          <h3>处理举报</h3>
          <button class="close-btn" @click="showHandleDialog = false">×</button>
        </div>
        <div class="dialog-body">
          <div class="report-preview">
            <div><strong>举报类型：</strong>{{ currentReport ? (currentReport.targetType === 'post' ? '动态' : '评论') : '' }}</div>
            <div><strong>举报原因：</strong>{{ currentReport ? currentReport.reason : '' }}</div>
          </div>
          <div class="form-group">
            <label>处理结果</label>
            <textarea v-model="handleForm.handleResult" rows="4" placeholder="请输入处理结果..."></textarea>
          </div>
          <div class="form-group">
            <label>处理方式</label>
            <div class="radio-group">
              <label>
                <input type="radio" v-model="handleForm.action" :value="1" />
                仅记录
              </label>
              <label>
                <input type="radio" v-model="handleForm.action" :value="2" />
                隐藏内容
              </label>
            </div>
          </div>
        </div>
        <div class="dialog-footer">
          <button class="btn btn-default" @click="showHandleDialog = false">取消</button>
          <button class="btn btn-primary" @click="submitHandleReport" :disabled="handleLoading">
            {{ handleLoading ? '提交中...' : '提交' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
defineOptions({
  name: 'Forum'
})
import { ref, onMounted } from 'vue';
import axios from 'axios';

const activeTab = ref('comments');
const loadingComments = ref(false);
const loadingReports = ref(false);
const handleLoading = ref(false);
const pendingComments = ref([]);
const pendingReports = ref([]);
const showHandleDialog = ref(false);
const currentReport = ref(null);

const handleForm = ref({
  handleResult: '',
  action: 1
});

const formatTime = (timeStr) => {
  if (!timeStr) return '';
  const date = new Date(timeStr);
  return date.toLocaleString();
};

const loadPendingComments = async () => {
  loadingComments.value = true;
  try {
    const res = await axios.get('/api/post-comments/pending');
    pendingComments.value = res.data || [];
  } catch (e) {
    console.error('加载待审核评论失败', e);
    pendingComments.value = [];
  } finally {
    const savedComments = localStorage.getItem('pendingComments');
    if (savedComments) {
      try {
        const localComments = JSON.parse(savedComments);
        const existingIds = new Set(pendingComments.value.map(c => c.id));
        localComments.forEach(c => {
          if (!existingIds.has(c.id)) {
            pendingComments.value.push(c);
          }
        });
      } catch (e) {
        console.error('解析localStorage评论失败', e);
      }
    }
    loadingComments.value = false;
  }
};

const loadPendingReports = async () => {
  loadingReports.value = true;
  try {
    const res = await axios.get('/api/reports/pending');
    pendingReports.value = res.data || [];
  } catch (e) {
    console.error('加载待处理举报失败', e);
    pendingReports.value = [];
  } finally {
    const savedReports = localStorage.getItem('pendingReports');
    if (savedReports) {
      try {
        const localReports = JSON.parse(savedReports);
        const existingIds = new Set(pendingReports.value.map(r => r.id));
        localReports.forEach(r => {
          if (!existingIds.has(r.id)) {
            pendingReports.value.push(r);
          }
        });
      } catch (e) {
        console.error('解析localStorage举报失败', e);
      }
    }
    loadingReports.value = false;
  }
};

const auditComment = async (commentId, status) => {
  if (!confirm(`确定要${status === 1 ? '通过' : '拒绝'}这条评论吗？`)) return;
  try {
    await axios.put(`/api/post-comments/${commentId}/audit?status=${status}`);
  } catch (e) {
    console.error('审核接口失败', e);
  }
  pendingComments.value = pendingComments.value.filter(c => c.id !== commentId);
  localStorage.setItem('pendingComments', JSON.stringify(pendingComments.value));
  alert('审核成功');
};

const openHandleDialog = (report) => {
  currentReport.value = report;
  handleForm.value = { handleResult: '', action: 1 };
  showHandleDialog.value = true;
};

const dismissReport = async (reportId) => {
  if (!confirm('确定要驳回这条举报吗？')) return;
  try {
    const userId = localStorage.getItem('userId') || 1;
    await axios.put(`/api/reports/${reportId}/handle?status=2&handleResult=举报不成立&handleUserId=${userId}`);
  } catch (e) {
    console.error('驳回接口失败', e);
  }
  pendingReports.value = pendingReports.value.filter(r => r.id !== reportId);
  localStorage.setItem('pendingReports', JSON.stringify(pendingReports.value));
  alert('已驳回');
};

const submitHandleReport = async () => {
  if (!handleForm.value.handleResult.trim()) {
    alert('请填写处理结果');
    return;
  }
  handleLoading.value = true;
  try {
    const userId = localStorage.getItem('userId') || 1;
    if (handleForm.value.action === 2 && currentReport.value) {
      if (currentReport.value.targetType === 'post') {
        await axios.put(`/api/posts/${currentReport.value.targetId}/hide`);
      }
    }
    if (currentReport.value) {
      await axios.put(`/api/reports/${currentReport.value.id}/handle?status=1&handleResult=${encodeURIComponent(handleForm.value.handleResult)}&handleUserId=${userId}`);
    }
  } catch (e) {
    console.error('处理接口失败', e);
  } finally {
    if (currentReport.value) {
      pendingReports.value = pendingReports.value.filter(r => r.id !== currentReport.value.id);
      localStorage.setItem('pendingReports', JSON.stringify(pendingReports.value));
    }
    alert('处理成功');
    showHandleDialog.value = false;
    handleLoading.value = false;
  }
};

async function fetchData() {
  await Promise.all([loadPendingComments(), loadPendingReports()])
}

defineExpose({ fetchData })

onMounted(() => {
  if (pendingComments.value.length === 0 && pendingReports.value.length === 0) {
    fetchData()
  }
})
</script>

<style scoped>
.forum-moderation {
  padding: 20px;
}

.tabs-wrapper {
  background: white;
  border-radius: 12px;
  padding: 24px;
}

.tab-buttons {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
  border-bottom: 2px solid #e2e8f0;
  padding-bottom: 16px;
}

.tab-button {
  padding: 10px 24px;
  border: none;
  background: #f1f5f9;
  border-radius: 8px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;
}

.tab-button:hover {
  background: #e2e8f0;
}

.tab-button.active {
  background: #3b82f6;
  color: white;
}

.content-area {
  min-height: 400px;
}

.loading, .empty {
  text-align: center;
  padding: 60px 20px;
  color: #64748b;
}

.comments-list, .reports-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.comment-card, .report-card {
  background: #f8fafc;
  border-radius: 12px;
  padding: 20px;
  border: 1px solid #e2e8f0;
}

.comment-info, .report-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.user-name {
  font-weight: 600;
  color: #1e293b;
}

.comment-time, .report-time {
  font-size: 12px;
  color: #94a3b8;
}

.comment-content {
  color: #475569;
  line-height: 1.6;
  margin-bottom: 16px;
}

.comment-actions, .report-actions {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
}

.report-type {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 16px;
  font-size: 12px;
  font-weight: 500;
}

.report-type.post {
  background: #dbeafe;
  color: #1d4ed8;
}

.report-type.comment {
  background: #fef3c7;
  color: #b45309;
}

.report-details {
  margin-bottom: 16px;
}

.detail-item {
  margin-bottom: 8px;
  color: #475569;
}

.detail-item .label {
  font-weight: 600;
  color: #64748b;
}

.btn {
  padding: 8px 16px;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
}

.btn:hover {
  opacity: 0.9;
  transform: translateY(-1px);
}

.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
}

.btn-default {
  background: #e2e8f0;
  color: #475569;
}

.btn-primary {
  background: #3b82f6;
  color: white;
}

.btn-success {
  background: #22c55e;
  color: white;
}

.btn-danger {
  background: #ef4444;
  color: white;
}

.btn-info {
  background: #64748b;
  color: white;
}

.dialog-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.dialog {
  background: white;
  border-radius: 12px;
  width: 100%;
  max-width: 500px;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.2);
}

.dialog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #e2e8f0;
}

.dialog-header h3 {
  margin: 0;
  color: #1e293b;
}

.close-btn {
  background: none;
  border: none;
  font-size: 24px;
  color: #64748b;
  cursor: pointer;
}

.dialog-body {
  padding: 20px;
}

.report-preview {
  background: #f8fafc;
  padding: 16px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.report-preview div {
  margin-bottom: 8px;
  color: #475569;
}

.form-group {
  margin-bottom: 16px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  color: #1e293b;
  font-weight: 500;
}

.form-group textarea {
  width: 100%;
  padding: 10px;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  font-size: 14px;
  resize: vertical;
  box-sizing: border-box;
}

.form-group textarea:focus {
  outline: none;
  border-color: #3b82f6;
}

.radio-group {
  display: flex;
  gap: 24px;
}

.radio-group label {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  font-weight: normal;
}

.dialog-footer {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
  padding: 20px;
  border-top: 1px solid #e2e8f0;
}
</style>