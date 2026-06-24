<template>
  <div class="forum-container">
    <!-- 顶部搜索栏 -->
    <div class="forum-header">
      <div class="header-content">
        <div class="search-box">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索你想看的帖子、话题或人..."
            :prefix-icon="Search"
            @keyup.enter="searchPosts"
            clearable
          />
        </div>
        <!-- 管理员审核按钮 -->
        <div v-if="currentUser && currentUser.role === '管理员'" class="admin-actions">
          <el-button type="primary" @click="openAuditPanel">
            ⚠️ 审核管理 ({{ pendingPosts.length }})
          </el-button>
        </div>
      </div>
    </div>

    <div class="forum-body">
      <!-- 左侧：动态列表 -->
      <div class="main-content">
        <!-- 标签页 -->
        <div class="tabs-bar">
          <button
            v-for="tab in tabs"
            :key="tab.key"
            :class="['tab-btn', { active: activeTab === tab.key }]"
            @click="activeTab = tab.key"
          >
            {{ tab.label }}
          </button>
        </div>

        <!-- 动态列表 -->
        <div class="posts-wrapper">
          <div v-if="loading" class="loading-state">
            <el-skeleton :loading="loading" animated :count="3" :rows="4" />
          </div>
          <div v-else-if="posts.length === 0" class="empty-state">
            <el-empty description="暂无动态内容" />
          </div>
          
          <!-- 动态卡片 -->
          <div
            v-for="post in posts"
            :key="post.id"
            class="post-card"
          >
            <!-- 动态头部 -->
            <div class="post-header">
              <router-link :to="'/user/' + post.userId" class="avatar-link">
                <el-avatar :size="48" class="post-avatar" :src="post.avatar">
                  {{ (post.username || '用户').charAt(0).toUpperCase() }}
                </el-avatar>
              </router-link>
              <div class="post-meta">
                <router-link :to="'/user/' + post.userId" class="author-link">
                  {{ post.username || '用户' }}
                </router-link>
                <div class="post-time">{{ formatTime(post.createTime) }}</div>
              </div>
              <el-dropdown @command="handlePostCommand($event, post)">
                <el-button text :icon="More" class="more-btn"></el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="share">分享</el-dropdown-item>
                    <el-dropdown-item command="report">举报</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>

            <!-- 动态内容 -->
            <div class="post-body">
              <p class="post-text">{{ post.content }}</p>
              
              <!-- 图片展示 -->
              <div v-if="parsedImages(post).length > 0" class="post-images">
                <el-image
                  v-for="(img, index) in parsedImages(post)"
                  :key="index"
                  :src="img"
                  :preview-src-list="parsedImages(post)"
                  class="post-image-item"
                  :class="{ 'single-image': parsedImages(post).length === 1 }"
                />
              </div>
              <!-- 视频展示 -->
              <div v-if="parsedVideos(post).length > 0" class="post-videos">
                <video
                  v-for="(vid, index) in parsedVideos(post)"
                  :key="index"
                  :src="vid"
                  controls
                  class="post-video-item"
                  preload="metadata"
                />
              </div>
            </div>

            <!-- 互动栏 -->
            <div class="post-footer">
              <button
                :class="['interaction-btn', { active: postLiked[post.id] }]"
                @click="toggleLike(post)"
              >
                <span class="icon">❤️</span>
                <span>{{ post.likeCount || 0 }}</span>
              </button>
              <button class="interaction-btn" @click="openComments(post)">
                <span class="icon">💬</span>
                <span>{{ post.commentCount || 0 }}</span>
              </button>
              <button
                :class="['interaction-btn', { active: postFavorited[post.id] }]"
                @click="toggleFavorite(post)"
              >
                <span class="icon">⭐</span>
                <span>{{ post.favoriteCount || 0 }}</span>
              </button>
              <button class="interaction-btn" @click="sharePost(post)">
                <span class="icon">🔗</span>
                <span>分享</span>
              </button>
            </div>

            <!-- 评论预览 -->
            <div v-if="post.lastComments && post.lastComments.length > 0" class="comment-preview">
              <div
                v-for="comment in post.lastComments.slice(0, 2)"
                :key="comment.id"
                class="preview-item"
              >
                <span class="preview-author">{{ comment.username }}：</span>
                <span class="preview-content">{{ comment.content }}</span>
              </div>
              <button v-if="post.commentCount > 2" class="view-all-comments" @click="openComments(post)">
                查看全部 {{ post.commentCount }} 条评论
              </button>
            </div>
          </div>

          <!-- 加载更多 -->
          <div v-if="!loading && hasMore" class="load-more">
            <el-button type="primary" @click="loadMorePosts">加载更多</el-button>
          </div>
        </div>
      </div>

      <!-- 右侧：侧边栏 -->
      <div class="sidebar">
        <!-- 用户信息卡片 -->
        <el-card class="sidebar-card user-info-card">
          <div class="user-avatar-large">
            <el-avatar :size="80" :src="currentUserInfo.avatar">
              {{ (currentUserInfo.username || '用').charAt(0).toUpperCase() }}
            </el-avatar>
          </div>
          <div class="user-name">{{ currentUserInfo.username || '用户' }}</div>
          <div class="user-desc">{{ currentUserInfo.nickname || '分享旅行故事' }}</div>
          <div class="user-stats">
            <div class="stat">
              <span class="stat-num">{{ currentUserInfo.postCount || 0 }}</span>
              <span class="stat-label">动态</span>
            </div>
            <div class="stat">
              <span class="stat-num">{{ currentUserInfo.followerCount || 0 }}</span>
              <span class="stat-label">粉丝</span>
            </div>
            <div class="stat">
              <span class="stat-num">{{ currentUserInfo.followingCount || 0 }}</span>
              <span class="stat-label">关注</span>
            </div>
          </div>
          <div class="user-actions">
            <el-button
              type="primary"
              size="small"
              :icon="Edit"
              @click="showCreateDialog = true"
              v-if="isLoggedIn"
              class="post-btn"
            >
              发布新动态
            </el-button>
            <el-button size="small" :icon="User" @click="$router.push('/profile')" class="profile-btn">
              去个人主页
            </el-button>
          </div>
        </el-card>

        <!-- 大家都在搜 - 实时热搜 -->
        <el-card class="sidebar-card trending-searches-card">
          <template #header>
            <div class="trending-header">
              <span class="trending-title">🔥 大家都在搜</span>
              <span class="trending-badge">LIVE</span>
            </div>
          </template>
          <div v-if="hotSearchesLoading" class="trending-loading">
            <el-skeleton :rows="5" animated />
          </div>
          <div v-else-if="hotSearches.length === 0" class="trending-empty">
            <div class="trending-empty-icon">🔍</div>
            <span>暂无热搜，快去搜索吧</span>
          </div>
          <div v-else class="trending-list">
            <div
              v-for="item in hotSearches"
              :key="item.keyword"
              class="trending-item"
              @click="searchKeyword = item.keyword; searchPosts()"
            >
              <span :class="['trending-rank', { 'top3': item.rank <= 3 }]">{{ item.rank }}</span>
              <span class="trending-keyword">{{ item.keyword }}</span>
              <span class="trending-heat">{{ formatHeat(item.count) }}</span>
            </div>
          </div>
        </el-card>
      </div>
    </div>

    <!-- 发布动态按钮（右下角悬浮） -->
    <button
      v-if="isLoggedIn"
      class="float-post-btn"
      @click="showCreateDialog = true"
    >
      <span class="float-btn-icon">+</span>
    </button>

    <!-- 创建动态对话框 -->
    <el-dialog
      v-model="showCreateDialog"
      title="发布新动态"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form :model="newPost">
        <el-form-item>
          <el-input
            v-model="newPost.content"
            type="textarea"
            :rows="6"
            placeholder="分享你的旅行故事、美景照片..."
            show-word-limit
            maxlength="1000"
          />
        </el-form-item>
        <el-form-item label="图片（最多9张）">
          <div class="upload-area">
            <el-upload
              action="/api/upload/image"
              :headers="uploadHeaders"
              :multiple="true"
              :limit="9"
              :file-list="imageFileList"
              :on-success="handleImageUpload"
              :on-error="handleUploadError"
              list-type="picture-card"
              accept="image/*"
            >
              <el-icon><Plus /></el-icon>
            </el-upload>
          </div>
        </el-form-item>
        <el-form-item label="视频（最多3个）">
          <div class="upload-area">
            <el-upload
              action="/api/upload/video"
              :headers="uploadHeaders"
              :multiple="true"
              :limit="3"
              :file-list="videoFileList"
              :on-success="handleVideoUpload"
              :on-error="handleUploadError"
              list-type="text"
              accept="video/*"
            >
              <el-button type="primary" plain>
                <el-icon><VideoCamera /></el-icon>
                选择视频
              </el-button>
              <template #tip>
                <div class="el-upload__tip">支持 MP4、MOV 等常见视频格式</div>
              </template>
            </el-upload>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button
          type="primary"
          :loading="createLoading"
          @click="createPost"
          :disabled="!newPost.content.trim()"
        >
          发布动态
        </el-button>
      </template>
    </el-dialog>

    <!-- 评论对话框 -->
    <el-dialog
      v-model="showCommentDialog"
      title="评论"
      width="600px"
    >
      <div class="comments-dialog">
        <div v-if="commentsLoading" class="comments-loading">
          <el-skeleton :rows="3" animated />
        </div>
        <div v-else-if="currentComments.length === 0" class="empty-comments">
          <el-empty description="暂无评论" />
        </div>
        <div v-else class="comments-list">
          <div
            v-for="comment in currentComments"
            :key="comment.id"
            class="comment-item"
          >
            <el-avatar :size="40" :src="comment.avatar">
              {{ (comment.username || '用').charAt(0).toUpperCase() }}
            </el-avatar>
            <div class="comment-content">
              <div class="comment-header">
                <span class="comment-author">{{ comment.username }}</span>
                <span class="comment-time">{{ formatTime(comment.createTime) }}</span>
              </div>
              <p class="comment-text">{{ comment.content }}</p>
              <div class="comment-actions">
                <button class="reply-btn" @click="replyToComment(comment)">
                  回复
                </button>
                <button class="like-btn" @click="likeComment(comment)">
                  ❤️ {{ comment.likeCount || 0 }}
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
      <template #footer v-if="isLoggedIn">
        <el-input
          v-model="newComment.content"
          placeholder="写下你的评论..."
          @keyup.enter="addComment"
        >
          <template #append>
            <el-button
              @click="addComment"
              :disabled="!newComment.content.trim()"
            >
              发送
            </el-button>
          </template>
        </el-input>
      </template>
    </el-dialog>

    <!-- 举报对话框 -->
    <el-dialog
      v-model="showReportDialog"
      title="举报"
      width="500px"
    >
      <el-form :model="newReport">
        <el-form-item label="举报类型">
          <el-select v-model="newReport.type" placeholder="选择举报类型">
            <el-option label="垃圾信息" value="spam" />
            <el-option label="恶意攻击" value="attack" />
            <el-option label="色情内容" value="porn" />
            <el-option label="违法信息" value="illegal" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="举报原因">
          <el-input
            v-model="newReport.reason"
            type="textarea"
            :rows="4"
            placeholder="请详细描述举报原因..."
            show-word-limit
            maxlength="500"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showReportDialog = false">取消</el-button>
        <el-button
          type="primary"
          :loading="reportLoading"
          @click="submitReport"
          :disabled="!newReport.type || !newReport.reason.trim()"
        >
          提交举报
        </el-button>
      </template>
    </el-dialog>

    <!-- 审核面板对话框 -->
    <el-dialog
      v-model="showAuditPanel"
      title="⚠️ 审核管理"
      width="800px"
      :close-on-click-modal="false"
    >
      <!-- 审核标签页 -->
      <div class="audit-tabs">
        <button
          v-for="tab in auditTabs"
          :key="tab.key"
          :class="['audit-tab', { active: activeAuditTab === tab.key }]"
          @click="activeAuditTab = tab.key"
        >
          {{ tab.label }}
          <span v-if="tab.badge" class="audit-tab-badge">{{ tab.badge }}</span>
        </button>
      </div>

      <!-- 帖子审核 -->
      <div v-if="activeAuditTab === 'posts'" class="audit-content-panel">
        <div v-if="auditLoading" class="audit-loading">
          <el-skeleton :loading="auditLoading" animated :count="3" :rows="3" />
        </div>
        <div v-else-if="pendingPosts.length === 0" class="audit-empty">
          <el-empty description="暂无待审核帖子" />
        </div>
        <div v-else class="audit-list">
          <div
            v-for="post in pendingPosts"
            :key="post.id"
            class="audit-item"
          >
            <div class="audit-content">
              <div class="audit-header">
                <span class="audit-author">{{ post.username }}</span>
                <span class="audit-time">{{ formatTime(post.createTime) }}</span>
              </div>
              <p class="audit-text">{{ post.content }}</p>
              <div v-if="post.images && post.images.length > 0" class="audit-images">
                <el-image
                  v-for="(img, index) in post.images.slice(0, 3)"
                  :key="index"
                  :src="img"
                  class="audit-image-item"
                />
              </div>
            </div>
            <div class="audit-actions">
              <el-button type="success" size="small" @click="approvePost(post.id)">
                通过
              </el-button>
              <el-button type="danger" size="small" @click="rejectPost(post.id)">
                拒绝
              </el-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 评论审核 -->
      <div v-if="activeAuditTab === 'comments'" class="audit-content-panel">
        <div v-if="commentsLoading" class="audit-loading">
          <el-skeleton :loading="commentsLoading" animated :count="3" :rows="3" />
        </div>
        <div v-else-if="pendingComments.length === 0" class="audit-empty">
          <el-empty description="暂无待审核评论" />
        </div>
        <div v-else class="audit-list">
          <div
            v-for="comment in pendingComments"
            :key="comment.id"
            class="audit-item"
          >
            <div class="audit-content">
              <div class="audit-header">
                <span class="audit-author">{{ comment.username }}</span>
                <span class="audit-time">{{ formatTime(comment.createTime) }}</span>
              </div>
              <p class="audit-text">{{ comment.content }}</p>
              <p class="audit-post-title">所属帖子：{{ comment.postTitle || '未知' }}</p>
            </div>
            <div class="audit-actions">
              <el-button type="success" size="small" @click="approveComment(comment.id)">
                通过
              </el-button>
              <el-button type="danger" size="small" @click="rejectComment(comment.id)">
                拒绝
              </el-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 举报管理 -->
      <div v-if="activeAuditTab === 'reports'" class="audit-content-panel">
        <div v-if="reportsLoading" class="audit-loading">
          <el-skeleton :loading="reportsLoading" animated :count="3" :rows="3" />
        </div>
        <div v-else-if="pendingReports.length === 0" class="audit-empty">
          <el-empty description="暂无待处理举报" />
        </div>
        <div v-else class="audit-list">
          <div
            v-for="report in pendingReports"
            :key="report.id"
            class="audit-item report-item"
          >
            <div class="audit-content">
              <div class="audit-header">
                <span class="audit-author">{{ report.reporter }}</span>
                <span class="report-type">{{ report.targetType === 'post' ? '帖子举报' : '评论举报' }}</span>
              </div>
              <div class="report-reason-type">举报原因：{{ getReportTypeText(report.reportType) }}</div>
              <p class="audit-text">{{ report.reason }}</p>
            </div>
            <div class="audit-actions">
              <el-button type="success" size="small" @click="handleReportApprove(report)">
                驳回举报
              </el-button>
              <el-button type="danger" size="small" @click="handleReportPunish(report)">
                处罚内容
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue';
import axios from 'axios';
import { ElMessage } from 'element-plus';
import { Search, More, Edit, Plus, VideoCamera, User } from '@element-plus/icons-vue';
import { isLoggedIn as isLoggedInAuth, currentUser } from '../utils/auth';

// 响应式状态
const posts = ref([]);
const loading = ref(false);
const createLoading = ref(false);
const commentsLoading = ref(false);
const reportLoading = ref(false);
const showCreateDialog = ref(false);
const showCommentDialog = ref(false);
const showReportDialog = ref(false);
const postLiked = ref({});
const postFavorited = ref({});
const currentComments = ref([]);
const currentPost = ref(null);
const currentReportPost = ref(null);
const searchKeyword = ref('');
const activeTab = ref('all');
const page = ref(1);
const hasMore = ref(true);
const imageFileList = ref([]);
const videoFileList = ref([]);

// 表单数据
const newPost = ref({
  content: '',
  images: [],
  videos: []
});

const newComment = ref({
  content: '',
  replyTo: null
});

const newReport = ref({
  type: '',
  reason: ''
});

// 计算属性
const isLoggedIn = computed(() => isLoggedInAuth.value);

const uploadHeaders = computed(() => {
  const token = localStorage.getItem('token');
  return token ? { Authorization: `Bearer ${token}` } : {};
});

const currentUserInfo = computed(() => {
  const user = currentUser.value;
  return user ? {
    username: user.username,
    nickname: user.nickname,
    avatar: user.avatar,
    postCount: Math.floor(Math.random() * 50) + 10,
    followerCount: Math.floor(Math.random() * 500) + 50,
    followingCount: Math.floor(Math.random() * 200) + 20
  } : {
    username: '游客',
    nickname: '分享旅行故事',
    postCount: 0,
    followerCount: 0,
    followingCount: 0
  };
});

// 标签页配置
const tabs = [
  { key: 'all', label: '看全部' },
  { key: 'my', label: '我发的' },
  { key: 'liked', label: '我赞的' },
  { key: 'commented', label: '我评的' }
];

// 热门搜索 - 从后端获取真实数据
const hotSearches = ref([]);
const hotSearchesLoading = ref(false);

// 加载热门搜索
const loadHotSearches = async () => {
  hotSearchesLoading.value = true;
  try {
    const res = await axios.get('/api/posts/hot-searches');
    const data = res.data || [];
    hotSearches.value = data;
  } catch (e) {
    console.error('加载热门搜索失败', e);
    hotSearches.value = [
      { keyword: '黄果树瀑布', count: 0, rank: 1 },
      { keyword: '荔波小七孔', count: 0, rank: 2 },
      { keyword: '西江苗寨', count: 0, rank: 3 },
      { keyword: '梵净山', count: 0, rank: 4 },
      { keyword: '青岩古镇', count: 0, rank: 5 }
    ];
  } finally {
    hotSearchesLoading.value = false;
  }
};

const formatHeat = (count) => {
  if (!count) return '';
  if (count >= 10000) return (count / 10000).toFixed(1) + 'w';
  if (count >= 1000) return (count / 1000).toFixed(1) + 'k';
  return count + '次';
};

// 审核相关状态
const showAuditPanel = ref(false);
const activeAuditTab = ref('posts');
const auditLoading = ref(false);
const reportsLoading = ref(false);

// 从localStorage读取待审核数据
const loadPendingData = () => {
  const savedComments = localStorage.getItem('pendingComments');
  const savedReports = localStorage.getItem('pendingReports');
  if (savedComments) {
    try {
      pendingComments.value = JSON.parse(savedComments);
    } catch (e) {
      pendingComments.value = [];
    }
  }
  if (savedReports) {
    try {
      pendingReports.value = JSON.parse(savedReports);
    } catch (e) {
      pendingReports.value = [];
    }
  }
};

// 保存待审核数据到localStorage
const savePendingData = () => {
  localStorage.setItem('pendingComments', JSON.stringify(pendingComments.value));
  localStorage.setItem('pendingReports', JSON.stringify(pendingReports.value));
};

const pendingPosts = ref([]);
const pendingComments = ref([]);
const pendingReports = ref([]);

// 初始化加载
loadPendingData();

// 审核标签页配置
const auditTabs = computed(() => [
  { key: 'posts', label: '待审核帖子', badge: pendingPosts.value.length },
  { key: 'comments', label: '待审核评论', badge: pendingComments.value.length },
  { key: 'reports', label: '待处理举报', badge: pendingReports.value.length }
]);

// 举报类型映射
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

// 格式化时间
const formatTime = (timeStr) => {
  if (!timeStr) return '';
  const date = new Date(timeStr);
  const now = new Date();
  const diff = now - date;
  const minutes = Math.floor(diff / 60000);
  const hours = Math.floor(diff / 3600000);
  const days = Math.floor(diff / 86400000);

  if (minutes < 1) return '刚刚';
  if (minutes < 60) return `${minutes}分钟前`;
  if (hours < 24) return `${hours}小时前`;
  if (days < 7) return `${days}天前`;
  return date.toLocaleDateString('zh-CN');
};

// 加载帖子
const loadPosts = async (reset = true) => {
  if (reset) {
    page.value = 1;
    hasMore.value = true;
  }
  loading.value = true;
  try {
    const tab = activeTab.value;
    const userId = currentUser.value?.userId;
    let res;

    if (tab === 'my' && userId) {
      res = await axios.get(`/api/posts/user/${userId}`);
    } else if (tab === 'liked' && userId) {
      res = await axios.get(`/api/posts/liked/${userId}`);
    } else if (tab === 'commented' && userId) {
      res = await axios.get(`/api/posts/commented/${userId}`);
    } else {
      res = await axios.get('/api/posts', {
        params: {
          page: page.value,
          size: 10,
          keyword: searchKeyword.value || undefined
        }
      });
    }

    const data = res.data || [];
    if (reset) {
      posts.value = data;
    } else {
      posts.value.push(...data);
    }
    if (data.length < 10) {
      hasMore.value = false;
    }
  } catch (e) {
    console.error('加载动态失败', e);
    ElMessage.error('加载动态失败');
    if (reset) {
      posts.value = [];
    }
  } finally {
    loading.value = false;
  }
};

// Mock审核数据
const mockPendingPosts = [
  { id: 1, username: '旅行达人小王', content: '黄果树大瀑布真的很壮观！值得一去', createTime: Date.now() - 3600000, images: [] },
  { id: 2, username: '美食猎人', content: '阳朔米粉太好吃了', createTime: Date.now() - 7200000, images: [] }
];

const mockPendingComments = [
  { id: 1, username: '小明', content: '确实很壮观！', postTitle: '黄果树瀑布游记', createTime: Date.now() - 1800000 },
  { id: 2, username: '游客A', content: '我也想去看看', postTitle: '北海银滩攻略', createTime: Date.now() - 3600000 }
];

const mockPendingReports = [
  { id: 1, reporter: '用户举报', targetType: 'post', reportType: 'spam', reason: '该帖子涉及广告推广', createTime: Date.now() - 1800000 },
  { id: 2, reporter: '管理员', targetType: 'comment', reportType: 'porn', reason: '评论包含色情内容', createTime: Date.now() - 3600000 }
];

// 加载待审核帖子
const loadPendingPosts = async () => {
  if (!currentUser.value || currentUser.value.role !== '管理员') {
    return;
  }
  auditLoading.value = true;
  try {
    const res = await axios.get('/api/posts/pending');
    pendingPosts.value = res.data || [];
  } catch (e) {
    console.error('加载待审核帖子失败，使用mock数据', e);
    pendingPosts.value = mockPendingPosts;
  } finally {
    auditLoading.value = false;
  }
};

// 加载待审核评论
const loadPendingComments = async () => {
  if (!currentUser.value || currentUser.value.role !== '管理员') {
    return;
  }
  commentsLoading.value = true;
  try {
    const res = await axios.get('/api/post-comments/pending');
    pendingComments.value = res.data || [];
  } catch (e) {
    console.error('加载待审核评论失败，使用mock数据', e);
    pendingComments.value = mockPendingComments;
  } finally {
    commentsLoading.value = false;
  }
};

// 加载待处理举报
const loadPendingReports = async () => {
  if (!currentUser.value || currentUser.value.role !== '管理员') {
    return;
  }
  reportsLoading.value = true;
  try {
    const res = await axios.get('/api/reports/pending');
    pendingReports.value = res.data || [];
  } catch (e) {
    console.error('加载待处理举报失败，使用mock数据', e);
    pendingReports.value = mockPendingReports;
  } finally {
    reportsLoading.value = false;
  }
};

// 审核通过帖子（帖子默认可见，通过即从待审核列表移除）
const approvePost = async (postId) => {
  try {
    ElMessage.success('审核通过');
    pendingPosts.value = pendingPosts.value.filter(p => p.id !== postId);
    loadPosts(true);
  } catch (e) {
    console.error('审核失败', e);
    ElMessage.error('审核失败');
  }
};

// 拒绝帖子审核（隐藏帖子）
const rejectPost = async (postId) => {
  try {
    await axios.put(`/api/posts/${postId}/hide`);
    ElMessage.success('已拒绝并隐藏');
    pendingPosts.value = pendingPosts.value.filter(p => p.id !== postId);
  } catch (e) {
    console.error('拒绝失败', e);
    ElMessage.error('拒绝失败');
  }
};

// 审核通过评论
const approveComment = async (commentId) => {
  try {
    await axios.put(`/api/post-comments/${commentId}/audit?status=1`);
    ElMessage.success('审核通过');
    pendingComments.value = pendingComments.value.filter(c => c.id !== commentId);
  } catch (e) {
    console.error('审核失败', e);
    ElMessage.error('审核失败');
  }
};

// 拒绝评论审核
const rejectComment = async (commentId) => {
  try {
    await axios.put(`/api/post-comments/${commentId}/audit?status=2`);
    ElMessage.success('已拒绝');
    pendingComments.value = pendingComments.value.filter(c => c.id !== commentId);
  } catch (e) {
    console.error('拒绝失败', e);
    ElMessage.error('拒绝失败');
  }
};

// 驳回举报
const handleReportApprove = async (report) => {
  try {
    const userId = currentUser.value?.userId || 1;
    const handleResult = report.reportType ? `举报不成立（${getReportTypeText(report.reportType)}）` : '举报不成立';
    await axios.put(`/api/reports/${report.id}/handle`, null, {
      params: { status: 2, handleResult, handleUserId: userId }
    });
    ElMessage.success('举报已驳回');
    pendingReports.value = pendingReports.value.filter(r => r.id !== report.id);
    savePendingData();
  } catch (e) {
    console.error('处理失败', e);
    ElMessage.error('处理失败');
  }
};

// 处罚内容
const handleReportPunish = async (report) => {
  try {
    const userId = currentUser.value?.userId || 1;
    const handleResult = report.reportType ? `举报成立：${getReportTypeText(report.reportType)}` : '举报成立';
    await axios.put(`/api/reports/${report.id}/handle`, null, {
      params: { status: 1, handleResult, handleUserId: userId }
    });
    ElMessage.success('已处罚内容');
    pendingReports.value = pendingReports.value.filter(r => r.id !== report.id);
    savePendingData();
  } catch (e) {
    console.error('处理失败', e);
    ElMessage.error('处理失败');
  }
};

// 打开审核面板
const openAuditPanel = () => {
  showAuditPanel.value = true;
  loadPendingPosts();
  loadPendingComments();
  loadPendingReports();
};

// 加载更多
const loadMorePosts = () => {
  page.value++;
  loadPosts(false);
};

// 搜索帖子（同时记录搜索日志并立即刷新热搜）
const logSearch = async (keyword) => {
  if (!keyword || !keyword.trim()) return;
  try {
    const userId = currentUser.value?.userId || null;
    await axios.post('/api/posts/search-log', { keyword: keyword.trim(), userId });
    // 搜索后立即刷新热搜，不等30秒轮询
    await loadHotSearches();
  } catch (e) {
    console.warn('[HotSearch] 搜索日志记录失败:', e.message);
  }
};

const searchPosts = () => {
  if (searchKeyword.value && searchKeyword.value.trim()) {
    logSearch(searchKeyword.value);
  }
  loadPosts();
};

// 辅助函数：解析图片（兼容数组和逗号分隔字符串）
const parsedImages = (post) => {
  if (!post.images) return []
  if (Array.isArray(post.images)) return post.images
  if (typeof post.images === 'string') return post.images.split(',').filter(Boolean)
  return []
}

// 辅助函数：解析视频（兼容数组和逗号分隔字符串）
const parsedVideos = (post) => {
  if (!post.videos) return []
  if (Array.isArray(post.videos)) return post.videos
  if (typeof post.videos === 'string') return post.videos.split(',').filter(Boolean)
  return []
}

// 图片上传成功
const handleImageUpload = (response) => {
  if (response.url) {
    if (!newPost.value.images) newPost.value.images = [];
    newPost.value.images.push(response.url);
  }
};

// 视频上传成功
const handleVideoUpload = (response) => {
  if (response.url) {
    if (!newPost.value.videos) newPost.value.videos = [];
    newPost.value.videos.push(response.url);
  }
};

// 上传失败
const handleUploadError = () => {
  ElMessage.error('文件上传失败');
};

// 创建帖子
const createPost = async () => {
  if (!newPost.value.content.trim()) {
    ElMessage.warning('请输入内容');
    return;
  }
  if (!isLoggedIn.value) {
    ElMessage.warning('请先登录');
    return;
  }
  createLoading.value = true;
  try {
    const payload = {
      userId: currentUser.value?.userId,
      content: newPost.value.content,
      images: (newPost.value.images || []).join(','),
      videos: (newPost.value.videos || []).join(',')
    };
    const res = await axios.post('/api/posts', payload);
    const saved = res.data;
    posts.value.unshift({
      ...saved,
      username: currentUser.value?.username || '用户',
      avatar: currentUser.value?.avatar || '',
      createTime: saved.createTime || new Date().toISOString(),
      likeCount: saved.likeCount || 0,
      commentCount: saved.commentCount || 0,
      favoriteCount: saved.favoriteCount || 0
    });
    ElMessage.success('发布成功！');
    newPost.value = { content: '', images: [], videos: [] };
    imageFileList.value = [];
    videoFileList.value = [];
    showCreateDialog.value = false;
  } catch (e) {
    console.error('发布失败', e);
    const msg = e.response?.data?.error || e.response?.data?.message || e.message || '发布失败';
    ElMessage.error('发布失败：' + msg);
  } finally {
    createLoading.value = false;
  }
};

// 点赞
const toggleLike = async (post) => {
  if (!isLoggedIn.value) {
    ElMessage.warning('请先登录');
    return;
  }
  const userId = currentUser.value?.userId;
  try {
    if (postLiked.value[post.id]) {
      await axios.delete(`/api/posts/${post.id}/like`, { params: { userId } });
      post.likeCount--;
      postLiked.value[post.id] = false;
    } else {
      await axios.post(`/api/posts/${post.id}/like`, null, { params: { userId } });
      post.likeCount++;
      postLiked.value[post.id] = true;
    }
  } catch (e) {
    console.error('操作失败', e);
  }
};

// 收藏
const toggleFavorite = async (post) => {
  if (!isLoggedIn.value) {
    ElMessage.warning('请先登录');
    return;
  }
  const userId = currentUser.value?.userId;
  try {
    if (postFavorited.value[post.id]) {
      await axios.delete(`/api/posts/${post.id}/favorite`, { params: { userId } });
      post.favoriteCount--;
      postFavorited.value[post.id] = false;
      ElMessage.success('已取消收藏');
    } else {
      await axios.post(`/api/posts/${post.id}/favorite`, null, { params: { userId } });
      post.favoriteCount++;
      postFavorited.value[post.id] = true;
      ElMessage.success('收藏成功！');
    }
  } catch (e) {
    console.error('操作失败', e);
  }
};

// 分享
const sharePost = (post) => {
  if (navigator.share) {
    navigator.share({
      title: post.content.substring(0, 50) + '...',
      text: '来自广西旅游社区',
      url: window.location.origin + '/forum'
    });
  } else {
    navigator.clipboard.writeText(window.location.href);
    ElMessage.success('链接已复制到剪贴板');
  }
};

// 打开评论
const openComments = async (post) => {
  currentPost.value = post;
  showCommentDialog.value = true;
  newComment.value = { content: '', replyTo: null };
  await loadPostComments(post.id);
};

// 添加评论
const addComment = async () => {
  if (!newComment.value.content.trim()) return;
  if (!isLoggedIn.value) {
    ElMessage.warning('请先登录');
    return;
  }
  try {
    const newItem = {
      id: Date.now(),
      username: currentUser.value?.username || '用户',
      avatar: '',
      content: newComment.value.content,
      createTime: Date.now(),
      likeCount: 0,
      status: 'pending',
      postTitle: currentPost.value.content.substring(0, 30) + '...'
    };
    // 评论提交到审核队列，不立即显示
    await axios.post('/api/post-comments', {
      postId: currentPost.value.id,
      userId: currentUser.value?.userId,
      content: newComment.value.content
    });
    // 添加到本地待审核队列（用于管理端显示）
    pendingComments.value.push(newItem);
    // 保存到localStorage，供管理端读取
    savePendingData();
    ElMessage.success('评论已提交，等待审核通过后显示');
    newComment.value = { content: '', replyTo: null };
    // 重新加载评论（只显示已审核的）
    loadPostComments(currentPost.value.id);
  } catch (e) {
    console.error('评论提交失败，使用本地mock数据', e);
    // 接口失败时，使用mock数据保存到本地待审核队列
    const newItem = {
      id: Date.now(),
      username: currentUser.value?.username || '用户',
      avatar: '',
      content: newComment.value.content,
      createTime: Date.now(),
      likeCount: 0,
      status: 'pending',
      postTitle: currentPost.value?.content?.substring(0, 30) + '...' || '未知帖子'
    };
    pendingComments.value.push(newItem);
    // 保存到localStorage，供管理端读取
    savePendingData();
    ElMessage.success('评论已提交，等待审核通过后显示');
    newComment.value = { content: '', replyTo: null };
    // 重新加载评论（只显示已审核的）
    loadPostComments(currentPost.value.id);
  }
};

// 加载帖子评论（只显示已审核的）
const loadPostComments = async (postId) => {
  commentsLoading.value = true;
  try {
    const res = await axios.get(`/api/posts/${postId}/comments`);
    currentComments.value = res.data || [];
  } catch (e) {
    console.error('加载评论失败，使用模拟数据', e);
    // 模拟数据：只有status为approved的评论显示
    const mockComments = [
      { id: 1, username: '游客A', avatar: '', content: '写得不错！', createTime: Date.now() - 3600000, likeCount: 5, status: 'approved' },
      { id: 2, username: '旅行达人', avatar: '', content: '很详细的攻略', createTime: Date.now() - 7200000, likeCount: 3, status: 'approved' }
    ];
    currentComments.value = mockComments;
  } finally {
    commentsLoading.value = false;
  }
};

// 回复评论
const replyToComment = (comment) => {
  newComment.value.replyTo = comment.id;
  newComment.value.content = `@${comment.username} `;
};

// 评论点赞
const likeComment = (comment) => {
  comment.likeCount = (comment.likeCount || 0) + 1;
};

// 打开举报
const openReportDialog = (post) => {
  currentReportPost.value = post;
  newReport.value = { type: '', reason: '' };
  showReportDialog.value = true;
};

// 处理帖子命令
const handlePostCommand = (command, post) => {
  if (command === 'share') {
    sharePost(post);
  } else if (command === 'report') {
    openReportDialog(post);
  }
};

// 提交举报
const submitReport = async () => {
  if (!newReport.value.type || !newReport.value.reason.trim()) {
    ElMessage.warning('请填写完整举报信息');
    return;
  }
  if (!isLoggedIn.value) {
    ElMessage.warning('请先登录');
    return;
  }
  reportLoading.value = true;
  try {
    await axios.post('/api/reports', {
      targetType: 'post',
      targetId: currentReportPost.value.id,
      reportType: newReport.value.type,
      reason: newReport.value.reason
    });
    // 添加到本地待审核队列
    pendingReports.value.push({
      id: Date.now(),
      reporter: currentUser.value?.username || '用户',
      targetType: 'post',
      reportType: newReport.value.type,
      reason: newReport.value.reason,
      createTime: Date.now(),
      status: 'pending'
    });
    // 保存到localStorage，供管理端读取
    savePendingData();
    ElMessage.success('举报已提交，感谢您的监督！');
    showReportDialog.value = false;
  } catch (e) {
    console.error('举报提交失败，使用本地mock数据', e);
    // 接口失败时，使用mock数据保存到本地待审核队列
    pendingReports.value.push({
      id: Date.now(),
      reporter: currentUser.value?.username || '用户',
      targetType: 'post',
      reportType: newReport.value.type,
      reason: newReport.value.reason,
      createTime: Date.now(),
      status: 'pending'
    });
    // 保存到localStorage，供管理端读取
    savePendingData();
    ElMessage.success('举报已提交，感谢您的监督！');
    showReportDialog.value = false;
  } finally {
    reportLoading.value = false;
  }
};

// 实时热搜定时器
let hotSearchTimer = null;

// 初始化
onMounted(() => {
  console.log('[Forum] v2 - API base:', '/api/posts');
  loadPosts();
  loadHotSearches();
  // 每30秒刷新热搜数据
  hotSearchTimer = setInterval(loadHotSearches, 30000);
});

onUnmounted(() => {
  if (hotSearchTimer) {
    clearInterval(hotSearchTimer);
    hotSearchTimer = null;
  }
});

// 切换标签页时重新加载
watch(activeTab, () => {
  if (['my', 'liked', 'commented'].includes(activeTab.value) && !isLoggedIn.value) {
    ElMessage.warning('请先登录');
    activeTab.value = 'all';
    return;
  }
  loadPosts();
});
</script>

<style scoped>
/* ========== 全局背景 & 布局 ========== */
.forum-container {
  min-height: 100vh;
  background: linear-gradient(180deg, #f0f4ff 0%, #f8fafd 30%, #f2f3f8 100%);
  padding-top: 84px;
}

/* 顶部搜索栏 — 玻璃效果 */
.forum-header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 100;
  background: rgba(255,255,255,0.72);
  backdrop-filter: blur(10px) saturate(180%);
  -webkit-backdrop-filter: blur(10px) saturate(180%);
  border-bottom: 1px solid rgba(0,0,0,0.06);
  padding: 12px 0;
}

.header-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 40px;
  display: flex;
  align-items: center;
  gap: 16px;
}

.search-box {
  max-width: 540px;
  margin: 0 auto;
  flex: 1;
}

.search-box :deep(.el-input__wrapper) {
  border-radius: 24px;
  background: rgba(0,0,0,0.04);
  border: 1px solid rgba(0,0,0,0.06);
  box-shadow: none !important;
  transition: all 0.25s;
  padding-left: 16px;
}

.search-box :deep(.el-input__wrapper:hover) {
  background: rgba(0,0,0,0.06);
  border-color: rgba(0,0,0,0.1);
}

.search-box :deep(.el-input__wrapper.is-focus) {
  background: rgba(255,255,255,0.9);
  border-color: rgba(59,130,246,0.35);
  box-shadow: 0 0 0 3px rgba(59,130,246,0.08) !important;
}

.search-box :deep(.el-input__inner) {
  color: #1e293b;
  font-size: 14px;
}

.search-box :deep(.el-input__inner::placeholder) {
  color: #94a3b8;
}

/* ========== 主体双栏 ========== */
.forum-body {
  display: flex;
  max-width: 1400px;
  margin: 0 auto;
  padding: 30px 40px 60px;
  gap: 28px;
}

.main-content {
  flex: 1;
  min-width: 0;
}

.sidebar {
  width: 320px;
  flex-shrink: 0;
  position: sticky;
  top: 100px;
  display: flex;
  flex-direction: column;
  gap: 18px;
}

/* ========== 标签页 — 悬浮玻璃胶囊 ========== */
.tabs-bar {
  display: flex;
  background: rgba(255,255,255,0.6);
  backdrop-filter: blur(10px) saturate(160%);
  -webkit-backdrop-filter: blur(10px) saturate(160%);
  border: 1px solid rgba(255,255,255,0.6);
  border-radius: 18px;
  padding: 5px;
  margin-bottom: 22px;
  box-shadow: 0 2px 16px rgba(0,0,0,0.04), 0 1px 2px rgba(0,0,0,0.04);
}

.tab-btn {
  flex: 1;
  padding: 11px 18px;
  border: none;
  background: transparent;
  border-radius: 14px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  color: #64748b;
  transition: all 0.25s cubic-bezier(0.25, 0.1, 0.25, 1);
  letter-spacing: 0.015em;
}

.tab-btn:hover {
  background: rgba(0,0,0,0.04);
  color: #334155;
}

.tab-btn.active {
  background: rgba(255,255,255,0.9);
  color: #1e293b;
  font-weight: 600;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08), 0 0 0 1px rgba(0,0,0,0.04);
}

/* ========== 帖子卡片 — 玻璃卡片 ========== */
.posts-wrapper {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.post-card {
  background: rgba(255,255,255,0.68);
  backdrop-filter: blur(10px) saturate(150%);
  -webkit-backdrop-filter: blur(10px) saturate(150%);
  border: 1px solid rgba(255,255,255,0.7);
  border-radius: 20px;
  padding: 22px 24px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.04), 0 1px 3px rgba(0,0,0,0.03);
  transition: all 0.3s cubic-bezier(0.25, 0.1, 0.25, 1);
}

.post-card:hover {
  background: rgba(255,255,255,0.85);
  box-shadow: 0 8px 30px rgba(0,0,0,0.07), 0 2px 6px rgba(0,0,0,0.04);
  transform: translateY(-1px);
  border-color: rgba(255,255,255,0.9);
}

.post-header {
  display: flex;
  align-items: center;
  margin-bottom: 14px;
}

.post-avatar {
  flex-shrink: 0;
}

.post-meta {
  flex: 1;
  margin-left: 12px;
}

.author-link {
  font-weight: 600;
  color: #1e293b;
  font-size: 14px;
  text-decoration: none;
  transition: color 0.2s;
}

.author-link:hover {
  color: #3b82f6;
}

.avatar-link {
  flex-shrink: 0;
  text-decoration: none;
}

.avatar-link :deep(.el-avatar) {
  transition: transform 0.2s;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  border: 2px solid rgba(255,255,255,0.8);
}

.avatar-link:hover :deep(.el-avatar) {
  transform: scale(1.06);
}

.post-time {
  color: #94a3b8;
  font-size: 12px;
  margin-top: 3px;
}

.more-btn {
  padding: 4px;
  color: #94a3b8;
}

.more-btn:hover {
  color: #475569;
}

/* 帖子正文 */
.post-body {
  margin-bottom: 14px;
}

.post-text {
  color: #334155;
  line-height: 1.72;
  font-size: 15px;
  margin: 0;
  white-space: pre-wrap;
  letter-spacing: 0.01em;
}

.post-images {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 6px;
  margin-top: 12px;
}

.post-image-item {
  width: 100%;
  aspect-ratio: 1;
  object-fit: cover;
  border-radius: 12px;
  transition: transform 0.2s;
}

.post-image-item:hover {
  transform: scale(1.02);
}

.post-image-item.single-image {
  grid-column: span 3;
  max-height: 420px;
  border-radius: 14px;
}

.post-videos {
  display: flex;
  flex-direction: column;
  gap: 6px;
  margin-top: 12px;
}

.post-video-item {
  width: 100%;
  max-height: 360px;
  border-radius: 12px;
  background: #000;
}

/* ========== 互动栏 — iOS风格按钮 ========== */
.post-footer {
  display: flex;
  gap: 4px;
  padding-top: 14px;
  border-top: 1px solid rgba(0,0,0,0.05);
}

.interaction-btn {
  display: flex;
  align-items: center;
  gap: 5px;
  padding: 7px 14px;
  border: none;
  background: transparent;
  cursor: pointer;
  color: #64748b;
  font-size: 13px;
  font-weight: 500;
  border-radius: 20px;
  transition: all 0.2s cubic-bezier(0.25, 0.1, 0.25, 1);
  letter-spacing: 0.01em;
}

.interaction-btn:hover {
  background: rgba(0,0,0,0.04);
  color: #334155;
}

.interaction-btn:active {
  transform: scale(0.96);
}

.interaction-btn.active {
  color: #ef4444;
  background: rgba(239,68,68,0.06);
}

.interaction-btn .icon {
  font-size: 16px;
  line-height: 1;
}

/* 评论预览 */
.comment-preview {
  margin-top: 14px;
  padding: 14px 16px 0;
  border-top: 1px solid rgba(0,0,0,0.04);
}

.preview-item {
  display: flex;
  gap: 6px;
  margin-bottom: 6px;
  font-size: 13px;
}

.preview-author {
  font-weight: 600;
  color: #475569;
  white-space: nowrap;
}

.preview-content {
  color: #64748b;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.view-all-comments {
  background: none;
  border: none;
  color: #3b82f6;
  font-size: 12px;
  cursor: pointer;
  padding: 4px 0;
  font-weight: 500;
  transition: opacity 0.2s;
}

.view-all-comments:hover {
  opacity: 0.75;
}

.load-more {
  text-align: center;
  padding: 20px;
}

.load-more :deep(.el-button) {
  border-radius: 24px;
  background: rgba(255,255,255,0.6);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255,255,255,0.7);
  color: #475569;
  font-weight: 500;
  padding: 10px 32px;
  transition: all 0.25s;
}

.load-more :deep(.el-button:hover) {
  background: rgba(255,255,255,0.85);
  border-color: rgba(59,130,246,0.25);
  color: #1e293b;
}

/* ========== 侧边栏卡片 — 玻璃风格 ========== */
.sidebar-card {
  border-radius: 20px !important;
  border: 1px solid rgba(255,255,255,0.7) !important;
  background: rgba(255,255,255,0.6) !important;
  backdrop-filter: blur(10px) saturate(150%);
  -webkit-backdrop-filter: blur(10px) saturate(150%);
  box-shadow: 0 2px 14px rgba(0,0,0,0.04), 0 1px 3px rgba(0,0,0,0.03) !important;
  overflow: hidden;
}

.sidebar-card :deep(.el-card__header) {
  border-bottom: 1px solid rgba(0,0,0,0.05);
  padding: 16px 20px 12px;
  font-size: 14px;
  font-weight: 600;
  color: #334155;
}

.sidebar-card :deep(.el-card__body) {
  padding: 14px 20px;
}

.user-info-card {
  text-align: center;
}

.user-avatar-large {
  margin-bottom: 10px;
}

.user-avatar-large :deep(.el-avatar) {
  width: 80px;
  height: 80px;
  font-size: 30px;
  box-shadow: 0 4px 16px rgba(0,0,0,0.1);
  border: 3px solid rgba(255,255,255,0.8);
}

.user-name {
  font-weight: 700;
  font-size: 17px;
  color: #1e293b;
  margin-bottom: 2px;
}

.user-desc {
  color: #94a3b8;
  font-size: 13px;
  margin-bottom: 14px;
}

.user-stats {
  display: flex;
  justify-content: center;
  gap: 30px;
  margin-bottom: 18px;
}

.stat {
  text-align: center;
}

.stat-num {
  display: block;
  font-size: 18px;
  font-weight: 700;
  color: #1e293b;
  line-height: 1;
}

.stat-label {
  font-size: 11px;
  color: #94a3b8;
  margin-top: 4px;
  display: block;
}

.user-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

/* iOS风格按钮 */
.user-actions :deep(.el-button) {
  border-radius: 24px;
  font-weight: 500;
  font-size: 13px;
  letter-spacing: 0.01em;
  transition: all 0.25s cubic-bezier(0.25, 0.1, 0.25, 1);
}

.post-btn {
  width: 100%;
  background: linear-gradient(135deg, #3b82f6 0%, #6366f1 100%) !important;
  border: none !important;
  color: white !important;
  box-shadow: 0 2px 10px rgba(59,130,246,0.25) !important;
}

.post-btn:hover {
  box-shadow: 0 4px 16px rgba(59,130,246,0.35) !important;
  transform: translateY(-1px);
}

.post-btn:active {
  transform: scale(0.98);
}

.profile-btn {
  width: 100%;
  background: rgba(0,0,0,0.03) !important;
  border: 1px solid rgba(0,0,0,0.08) !important;
  color: #475569 !important;
}

.profile-btn:hover {
  background: rgba(0,0,0,0.06) !important;
  border-color: rgba(0,0,0,0.14) !important;
}

/* 实时热搜 */
.trending-searches-card :deep(.el-card__header) {
  padding: 12px 16px 8px;
  border-bottom: none;
}

.trending-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.trending-title {
  font-size: 14px;
  font-weight: 600;
  color: #1e293b;
}

.trending-badge {
  font-size: 10px;
  font-weight: 700;
  color: #ef4444;
  background: rgba(239,68,68,0.1);
  padding: 2px 8px;
  border-radius: 10px;
  animation: pulse-live 1.5s ease-in-out infinite;
}

@keyframes pulse-live {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

.trending-loading {
  padding: 0 16px 12px;
}

.trending-empty {
  padding: 24px 16px;
  text-align: center;
  font-size: 13px;
  color: #94a3b8;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.trending-empty-icon {
  font-size: 28px;
  opacity: 0.6;
}

.trending-list {
  padding: 4px 16px 12px;
}

.trending-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 0;
  cursor: pointer;
  transition: background 0.15s;
  border-radius: 6px;
}

.trending-item:hover {
  background: rgba(59,130,246,0.04);
}

.trending-item:hover .trending-keyword {
  color: #3b82f6;
}

.trending-rank {
  width: 18px;
  height: 18px;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 11px;
  font-weight: 700;
  color: #94a3b8;
  background: rgba(0,0,0,0.04);
  flex-shrink: 0;
}

.trending-rank.top3 {
  color: #fff;
  background: linear-gradient(135deg, #f97316, #ef4444);
}

.trending-keyword {
  font-size: 13px;
  font-weight: 500;
  color: #334155;
  flex: 1;
  transition: color 0.15s;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.trending-heat {
  font-size: 11px;
  color: #94a3b8;
  flex-shrink: 0;
  font-variant-numeric: tabular-nums;
}

/* ========== 悬浮发布按钮 — 玻璃+发光 ========== */
.float-post-btn {
  position: fixed;
  right: 36px;
  bottom: 44px;
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background: rgba(255,255,255,0.7);
  backdrop-filter: blur(10px) saturate(180%);
  -webkit-backdrop-filter: blur(10px) saturate(180%);
  border: 1px solid rgba(255,255,255,0.8);
  box-shadow: 0 4px 20px rgba(59,130,246,0.2), 0 1px 4px rgba(0,0,0,0.06);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s cubic-bezier(0.25, 0.1, 0.25, 1);
  z-index: 999;
}

.float-post-btn:hover {
  transform: scale(1.08);
  box-shadow: 0 8px 30px rgba(59,130,246,0.3), 0 2px 8px rgba(0,0,0,0.08);
  border-color: rgba(59,130,246,0.25);
}

.float-post-btn:active {
  transform: scale(0.95);
}

.float-btn-icon {
  font-size: 28px;
  background: linear-gradient(135deg, #3b82f6 0%, #6366f1 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  font-weight: 400;
  line-height: 1;
}

/* ========== 对话框 — 玻璃风格 ========== */
.comments-dialog {
  max-height: 450px;
  overflow-y: auto;
}

.comments-list {
  padding: 4px 0;
}

.comment-item {
  display: flex;
  gap: 12px;
  padding: 14px 0;
  border-bottom: 1px solid rgba(0,0,0,0.04);
}

.comment-item:last-child {
  border-bottom: none;
}

.comment-content {
  flex: 1;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.comment-author {
  font-weight: 600;
  font-size: 13px;
  color: #334155;
}

.comment-time {
  font-size: 11px;
  color: #94a3b8;
}

.comment-text {
  color: #475569;
  line-height: 1.55;
  margin: 0;
  font-size: 14px;
}

.comment-actions {
  display: flex;
  gap: 14px;
  margin-top: 6px;
}

.reply-btn, .like-btn {
  background: none;
  border: none;
  color: #94a3b8;
  font-size: 12px;
  cursor: pointer;
  padding: 3px 8px;
  border-radius: 12px;
  transition: all 0.2s;
}

.reply-btn:hover, .like-btn:hover {
  background: rgba(0,0,0,0.04);
  color: #3b82f6;
}

.empty-comments {
  padding: 40px 0;
}

.loading-state {
  padding: 20px;
}

.empty-state {
  padding: 60px 0;
}

/* ========== 管理按钮 ========== */
.admin-actions :deep(.el-button) {
  border-radius: 24px;
  background: rgba(255,255,255,0.5);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255,255,255,0.5);
  color: #475569;
  font-weight: 500;
  font-size: 13px;
  transition: all 0.25s;
}

.admin-actions :deep(.el-button:hover) {
  background: rgba(255,255,255,0.75);
  border-color: rgba(239,68,68,0.2);
  color: #ef4444;
}

/* ========== 审核面板 ========== */
.audit-tabs {
  display: flex;
  gap: 6px;
  margin-bottom: 20px;
  padding: 4px;
  background: rgba(0,0,0,0.03);
  border-radius: 16px;
}

.audit-tab {
  padding: 10px 20px;
  border: none;
  background: transparent;
  border-radius: 13px;
  cursor: pointer;
  font-size: 13px;
  font-weight: 500;
  color: #64748b;
  display: flex;
  align-items: center;
  gap: 6px;
  transition: all 0.25s;
}

.audit-tab:hover {
  background: rgba(0,0,0,0.04);
}

.audit-tab.active {
  background: rgba(255,255,255,0.85);
  color: #1e293b;
  font-weight: 600;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
}

.audit-tab-badge {
  background: #ef4444;
  color: white;
  font-size: 11px;
  padding: 2px 7px;
  border-radius: 10px;
  min-width: 18px;
  text-align: center;
}

.audit-content-panel {
  min-height: 300px;
}

.audit-loading {
  padding: 20px;
}

.audit-empty {
  padding: 40px 0;
}

.audit-list {
  max-height: 500px;
  overflow-y: auto;
}

.audit-item {
  display: flex;
  gap: 14px;
  padding: 14px;
  background: rgba(255,255,255,0.4);
  border-radius: 14px;
  margin-bottom: 10px;
  border: 1px solid rgba(0,0,0,0.04);
}

.audit-content {
  flex: 1;
}

.audit-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}

.audit-author {
  font-weight: 600;
  font-size: 13px;
  color: #334155;
}

.audit-time {
  font-size: 11px;
  color: #94a3b8;
}

.audit-text {
  color: #475569;
  line-height: 1.55;
  margin: 0 0 10px 0;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
  font-size: 14px;
}

.audit-images {
  display: flex;
  gap: 6px;
}

.audit-image-item {
  width: 72px;
  height: 72px;
  object-fit: cover;
  border-radius: 10px;
}

.audit-post-title {
  font-size: 12px;
  color: #94a3b8;
  margin: 4px 0 0 0;
}

.report-item {
  background: rgba(254,226,226,0.5) !important;
  border-color: rgba(239,68,68,0.15) !important;
}

.report-type {
  font-size: 11px;
  padding: 3px 10px;
  background: #ef4444;
  color: white;
  border-radius: 10px;
  font-weight: 500;
}

.report-reason-type {
  font-size: 12px;
  color: #ef4444;
  margin-bottom: 6px;
  font-weight: 500;
}

.audit-actions {
  display: flex;
  flex-direction: column;
  gap: 6px;
  justify-content: center;
}

.audit-actions :deep(.el-button) {
  min-width: 80px;
  border-radius: 16px;
  font-size: 12px;
  font-weight: 500;
}

/* ========== 对话框 — iOS 玻璃风格 ========== */
:deep(.el-dialog) {
  background: rgba(255,255,255,0.78) !important;
  backdrop-filter: blur(10px) saturate(180%) !important;
  -webkit-backdrop-filter: blur(10px) saturate(180%) !important;
  border: 1px solid rgba(255,255,255,0.7) !important;
  border-radius: 24px !important;
  box-shadow: 0 16px 48px rgba(0,0,0,0.12), 0 2px 8px rgba(0,0,0,0.06) !important;
  overflow: hidden;
}

:deep(.el-dialog__header) {
  padding: 22px 28px 14px;
  border-bottom: 1px solid rgba(0,0,0,0.04);
  margin: 0;
  background: transparent;
}

:deep(.el-dialog__title) {
  font-size: 17px;
  font-weight: 700;
  color: #1e293b;
}

:deep(.el-dialog__headerbtn) {
  top: 22px;
  right: 24px;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  transition: background 0.2s;
}

:deep(.el-dialog__headerbtn:hover) {
  background: rgba(0,0,0,0.05);
}

:deep(.el-dialog__body) {
  padding: 24px 28px;
  background: transparent;
}

:deep(.el-dialog__footer) {
  padding: 14px 28px 22px;
  border-top: 1px solid rgba(0,0,0,0.04);
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  background: transparent;
}

/* 对话框内按钮 */
:deep(.el-dialog__footer .el-button) {
  border-radius: 24px;
  font-weight: 500;
  font-size: 13px;
  padding: 9px 24px;
  transition: all 0.25s cubic-bezier(0.25, 0.1, 0.25, 1);
}

:deep(.el-dialog__footer .el-button--default) {
  background: rgba(0,0,0,0.04);
  border: 1px solid rgba(0,0,0,0.1);
  color: #475569;
}

:deep(.el-dialog__footer .el-button--default:hover) {
  background: rgba(0,0,0,0.08);
  border-color: rgba(0,0,0,0.16);
}

:deep(.el-dialog__footer .el-button--primary) {
  background: linear-gradient(135deg, #3b82f6 0%, #6366f1 100%);
  border: none;
  color: white;
  box-shadow: 0 2px 10px rgba(59,130,246,0.25);
}

:deep(.el-dialog__footer .el-button--primary:hover) {
  box-shadow: 0 4px 16px rgba(59,130,246,0.35);
  transform: translateY(-1px);
}

/* 文本域 — iOS 风格 */
:deep(.el-textarea__inner) {
  border-radius: 14px !important;
  background: rgba(0,0,0,0.025) !important;
  border: 1px solid rgba(0,0,0,0.06) !important;
  font-size: 14px !important;
  line-height: 1.7 !important;
  color: #334155 !important;
  padding: 14px 16px !important;
  resize: none !important;
  transition: all 0.25s !important;
  box-shadow: none !important;
}

:deep(.el-textarea__inner:hover) {
  background: rgba(0,0,0,0.04) !important;
}

:deep(.el-textarea__inner:focus) {
  background: rgba(255,255,255,0.9) !important;
  border-color: rgba(59,130,246,0.35) !important;
  box-shadow: 0 0 0 3px rgba(59,130,246,0.06) !important;
}

/* 上传区域 */
.upload-area {
  width: 100%;
}

.upload-area :deep(.el-upload--picture-card) {
  width: 96px;
  height: 96px;
  border-radius: 14px;
  background: rgba(0,0,0,0.025);
  border: 1px dashed rgba(0,0,0,0.12);
  transition: all 0.25s;
}

.upload-area :deep(.el-upload--picture-card:hover) {
  border-color: rgba(59,130,246,0.35);
  background: rgba(59,130,246,0.04);
}

.upload-area :deep(.el-upload-list--picture-card .el-upload-list__item) {
  width: 96px;
  height: 96px;
  border-radius: 14px;
  border: 1px solid rgba(0,0,0,0.06);
}

/* 表单标签 */
:deep(.el-form-item__label) {
  font-size: 13px;
  font-weight: 500;
  color: #64748b;
}

/* 侧边栏按钮对齐修正 */
.user-actions :deep(.el-button .el-icon) {
  margin-right: 4px;
}

:deep(.el-overlay) {
  background: rgba(0,0,0,0.3) !important;
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
}

/* 评论对话框输入 */
:deep(.el-dialog__footer .el-input__wrapper) {
  border-radius: 20px;
  background: rgba(0,0,0,0.03);
  border: 1px solid rgba(0,0,0,0.06);
  box-shadow: none !important;
}

:deep(.el-dialog__footer .el-input__wrapper:hover) {
  background: rgba(0,0,0,0.05);
}

:deep(.el-dialog__footer .el-input__wrapper.is-focus) {
  background: rgba(255,255,255,0.9);
  border-color: rgba(59,130,246,0.3);
  box-shadow: 0 0 0 3px rgba(59,130,246,0.06) !important;
}
</style>
