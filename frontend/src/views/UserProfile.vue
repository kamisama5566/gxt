<template>
  <div class="user-profile-page">
    <div class="profile-container">
      <!-- 返回按钮 -->
      <button class="back-btn" @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon>
        <span>返回</span>
      </button>

      <!-- 用户信息卡片 -->
      <div class="user-card" v-if="!loading">
        <div class="user-cover"></div>
        <div class="user-info">
          <el-avatar :size="96" class="user-avatar" :src="profile.avatar">
            {{ (profile.username || '用').charAt(0).toUpperCase() }}
          </el-avatar>
          <h1 class="user-name">{{ profile.nickname || profile.username }}</h1>
          <p class="user-username">@{{ profile.username }}</p>
          <p class="user-bio">{{ profile.role === '管理员' ? '管理员' : '旅行爱好者' }}</p>
          <div class="user-stats">
            <div class="stat">
              <span class="stat-num">{{ profile.postCount || 0 }}</span>
              <span class="stat-label">动态</span>
            </div>
            <div class="stat">
              <span class="stat-num">{{ profile.followerCount || 0 }}</span>
              <span class="stat-label">粉丝</span>
            </div>
            <div class="stat">
              <span class="stat-num">{{ profile.followingCount || 0 }}</span>
              <span class="stat-label">关注</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 用户帖子列表 -->
      <div class="posts-section">
        <h2 class="section-title">TA 的动态</h2>
        <div v-if="postsLoading" class="loading-state">
          <el-skeleton :loading="true" animated :count="3" :rows="4" />
        </div>
        <div v-else-if="posts.length === 0" class="empty-state">
          <el-empty description="暂无动态" />
        </div>
        <div v-else class="posts-list">
          <div
            v-for="post in posts"
            :key="post.id"
            class="post-card"
          >
            <div class="post-header">
              <el-avatar :size="44" class="post-avatar" :src="profile.avatar">
                {{ (profile.username || '用').charAt(0).toUpperCase() }}
              </el-avatar>
              <div class="post-meta">
                <div class="post-author">{{ profile.username }}</div>
                <div class="post-time">{{ formatTime(post.createTime) }}</div>
              </div>
            </div>
            <div class="post-body">
              <p class="post-text">{{ post.content }}</p>
              <div v-if="post.images && parsedImages(post).length > 0" class="post-images">
                <el-image
                  v-for="(img, index) in parsedImages(post)"
                  :key="index"
                  :src="img"
                  :preview-src-list="parsedImages(post)"
                  class="post-image-item"
                  :class="{ 'single-image': parsedImages(post).length === 1 }"
                />
              </div>
              <div v-if="post.videos && parsedVideos(post).length > 0" class="post-videos">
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
            <div class="post-footer">
              <span class="footer-item">❤️ {{ post.likeCount || 0 }}</span>
              <span class="footer-item">💬 {{ post.commentCount || 0 }}</span>
              <span class="footer-item">⭐ {{ post.favoriteCount || 0 }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import axios from 'axios'
import { ArrowLeft } from '@element-plus/icons-vue'

const route = useRoute()
const profile = ref({})
const posts = ref([])
const loading = ref(true)
const postsLoading = ref(true)

function parsedImages(post) {
  if (!post.images) return []
  if (Array.isArray(post.images)) return post.images
  if (typeof post.images === 'string') return post.images.split(',').filter(Boolean)
  return []
}

function parsedVideos(post) {
  if (!post.videos) return []
  if (Array.isArray(post.videos)) return post.videos
  if (typeof post.videos === 'string') return post.videos.split(',').filter(Boolean)
  return []
}

function formatTime(timeStr) {
  if (!timeStr) return ''
  const date = new Date(timeStr)
  const now = new Date()
  const diff = now - date
  const minutes = Math.floor(diff / 60000)
  const hours = Math.floor(diff / 3600000)
  const days = Math.floor(diff / 86400000)
  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 7) return `${days}天前`
  return date.toLocaleDateString('zh-CN')
}

async function loadProfile() {
  const userId = route.params.id
  if (!userId) return
  loading.value = true
  postsLoading.value = true
  try {
    const res = await axios.get(`/api/users/${userId}/profile`)
    const data = res.data
    profile.value = data
    posts.value = data.posts || []
  } catch (e) {
    console.error('加载用户资料失败', e)
  } finally {
    loading.value = false
    postsLoading.value = false
  }
}

onMounted(() => {
  loadProfile()
})
</script>

<style scoped>
.user-profile-page {
  min-height: 100vh;
  background: linear-gradient(180deg, #f0f4ff 0%, #f8fafd 30%, #f2f3f8 100%);
  padding-top: 60px;
}

.profile-container {
  max-width: 720px;
  margin: 0 auto;
  padding: 24px 20px 60px;
}

/* 返回按钮 — 玻璃胶囊 */
.back-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 10px 20px;
  border: 1px solid rgba(255,255,255,0.7);
  border-radius: 24px;
  background: rgba(255,255,255,0.55);
  backdrop-filter: blur(10px);
  color: #475569;
  cursor: pointer;
  font-size: 13px;
  font-weight: 500;
  margin-bottom: 22px;
  transition: all 0.25s;
}

.back-btn:hover {
  background: rgba(255,255,255,0.8);
  border-color: rgba(59,130,246,0.2);
  color: #3b82f6;
  transform: translateX(-2px);
}

/* ========== 用户信息卡 — 玻璃 ========== */
.user-card {
  background: rgba(255,255,255,0.55);
  backdrop-filter: blur(10px) saturate(150%);
  -webkit-backdrop-filter: blur(10px) saturate(150%);
  border: 1px solid rgba(255,255,255,0.7);
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 0 2px 14px rgba(0,0,0,0.04), 0 1px 3px rgba(0,0,0,0.03);
}

.user-cover {
  height: 150px;
  background: linear-gradient(135deg, #3b82f6 0%, #6366f1 50%, #8b5cf6 100%);
}

.user-info {
  text-align: center;
  padding: 0 32px 30px;
  margin-top: -48px;
}

.user-avatar {
  border: 4px solid rgba(255,255,255,0.9);
  box-shadow: 0 4px 16px rgba(59,130,246,0.2);
}

.user-name {
  font-size: 22px;
  font-weight: 700;
  color: #1e293b;
  margin: 12px 0 2px;
}

.user-username {
  color: #94a3b8;
  font-size: 13px;
  margin: 0 0 6px;
}

.user-bio {
  color: #64748b;
  font-size: 13px;
  margin: 0 0 18px;
}

.user-stats {
  display: flex;
  justify-content: center;
  gap: 44px;
}

.stat {
  text-align: center;
}

.stat-num {
  display: block;
  font-size: 20px;
  font-weight: 700;
  color: #1e293b;
  line-height: 1;
}

.stat-label {
  font-size: 12px;
  color: #94a3b8;
  margin-top: 4px;
  display: block;
}

/* ========== 帖子列表 ========== */
.posts-section {
  margin-top: 28px;
}

.section-title {
  font-size: 17px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 16px;
}

.posts-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.post-card {
  background: rgba(255,255,255,0.6);
  backdrop-filter: blur(10px) saturate(150%);
  -webkit-backdrop-filter: blur(10px) saturate(150%);
  border: 1px solid rgba(255,255,255,0.7);
  border-radius: 20px;
  padding: 20px 22px;
  box-shadow: 0 2px 10px rgba(0,0,0,0.03), 0 1px 2px rgba(0,0,0,0.02);
  transition: all 0.3s cubic-bezier(0.25, 0.1, 0.25, 1);
}

.post-card:hover {
  background: rgba(255,255,255,0.8);
  box-shadow: 0 6px 20px rgba(0,0,0,0.05), 0 2px 4px rgba(0,0,0,0.03);
}

.post-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.post-author {
  font-weight: 600;
  font-size: 14px;
  color: #1e293b;
}

.post-time {
  font-size: 12px;
  color: #94a3b8;
  margin-top: 2px;
}

.post-text {
  color: #334155;
  line-height: 1.7;
  font-size: 15px;
  margin: 0 0 12px;
  white-space: pre-wrap;
}

.post-images {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 6px;
  margin-bottom: 12px;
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
  max-height: 400px;
  border-radius: 14px;
}

.post-videos {
  display: flex;
  flex-direction: column;
  gap: 6px;
  margin-bottom: 12px;
}

.post-video-item {
  width: 100%;
  max-height: 360px;
  border-radius: 12px;
  background: #000;
}

.post-footer {
  display: flex;
  gap: 22px;
  padding-top: 12px;
  border-top: 1px solid rgba(0,0,0,0.04);
}

.footer-item {
  color: #94a3b8;
  font-size: 13px;
  font-weight: 500;
}

.loading-state,
.empty-state {
  padding: 40px 0;
}
</style>
