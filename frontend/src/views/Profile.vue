<template>
  <div class="profile-page">
    <div class="profile-container">
      <!-- 左侧边栏 -->
      <div class="sidebar">
        <!-- 用户信息卡片 -->
        <div class="user-card">
          <div class="user-bg"></div>
          <div class="user-avatar-wrap">
            <el-avatar :size="80" class="user-avatar">
              {{ userInfo.username?.charAt(0)?.toUpperCase() }}
            </el-avatar>
          </div>
          <div class="user-name">{{ userInfo.nickname || userInfo.username }}</div>
          <div class="user-tag">普通用户</div>
        </div>

        <!-- 导航菜单 -->
        <div class="nav-menu">
          <button
            v-for="item in menuItems"
            :key="item.key"
            :class="['nav-item', { active: activeMenu === item.key }]"
            @click="activeMenu = item.key"
          >
            <span class="nav-icon">{{ item.icon }}</span>
            <span class="nav-text">{{ item.label }}</span>
          </button>
        </div>
      </div>

      <!-- 右侧内容区 -->
      <div class="main-content">
        <!-- 账户与安全 -->
        <el-card v-if="activeMenu === 'security'" class="content-card">
          <div class="content-tabs">
            <button
              v-for="tab in contentTabs"
              :key="tab.key"
              :class="['content-tab', { active: activeContentTab === tab.key }]"
              @click="activeContentTab = tab.key"
            >
              {{ tab.label }}
            </button>
          </div>

          <!-- 安全中心 -->
          <div v-if="activeContentTab === 'security'" class="content-body">
            <div class="form-section">
              <div class="section-title">📱 联系手机号</div>
              <div class="form-row">
                <el-input
                  v-model="formData.phone"
                  placeholder="请输入手机号"
                  class="form-input"
                />
              </div>
            </div>

            <div class="form-section">
              <div class="section-title">✉️ 电子邮箱绑定</div>
              <div class="form-row">
                <el-input
                  v-model="formData.email"
                  placeholder="输入邮箱"
                  class="form-input"
                />
                <el-button type="primary" size="small" @click="sendEmailCode">发送验证码</el-button>
              </div>
            </div>

            <div class="form-section">
              <div class="section-title">🔐 修改登录密码</div>
              <div class="form-row">
                <el-input
                  v-model="formData.oldPassword"
                  type="password"
                  placeholder="输入旧密码"
                  class="form-input"
                />
              </div>
              <div class="form-row">
                <el-input
                  v-model="formData.newPassword"
                  type="password"
                  placeholder="新密码（至少10位）"
                  class="form-input"
                />
              </div>
              <div class="form-row">
                <el-input
                  v-model="formData.confirmPassword"
                  type="password"
                  placeholder="再次输入"
                  class="form-input"
                />
              </div>
              <div class="form-tip">提示：修改密码需谨慎保存。</div>
              <div class="form-actions">
                <el-button type="primary" @click="changePassword">确认修改密码</el-button>
              </div>
            </div>
          </div>

          <!-- 基本信息 -->
          <div v-else-if="activeContentTab === 'basic'" class="content-body">
            <div class="form-section">
              <div class="section-title">👤 基本信息</div>
              <div class="form-row">
                <label class="form-label">用户名</label>
                <el-input
                  v-model="formData.username"
                  placeholder="请输入用户名"
                  class="form-input"
                />
              </div>
              <div class="form-row">
                <label class="form-label">昵称</label>
                <el-input
                  v-model="formData.nickname"
                  placeholder="请输入昵称"
                  class="form-input"
                />
              </div>
              <div class="form-row">
                <label class="form-label">头像</label>
                <div class="avatar-upload">
                  <el-avatar :size="80" class="preview-avatar">
                    {{ userInfo.username?.charAt(0)?.toUpperCase() }}
                  </el-avatar>
                  <el-button type="primary" size="small">上传头像</el-button>
                </div>
              </div>
              <div class="form-actions">
                <el-button type="primary" @click="saveProfile">保存修改</el-button>
              </div>
            </div>
          </div>

        </el-card>

        <!-- 打赏支持 -->
        <el-card v-else-if="activeMenu === 'tip'" class="content-card">
          <div class="content-body">
            <div class="tip-header">
              <h2>💝 打赏支持</h2>
              <p>如果觉得网站不错，可以请作者吃个广西特产哦~</p>
            </div>

            <div class="wallet-card">
              <div class="wallet-info">
                <span class="wallet-label">我的余额</span>
                <span class="wallet-amount">¥{{ wallet.balance }}</span>
              </div>
              <el-button type="primary" @click="showRecharge = true">充值</el-button>
            </div>

            <div class="items-grid">
              <div
                v-for="item in tipItems"
                :key="item.id"
                class="item-card"
                @click="selectTipItem(item)"
              >
                <div class="item-icon">{{ item.icon }}</div>
                <div class="item-name">{{ item.name }}</div>
                <div class="item-desc">{{ item.description }}</div>
                <div class="item-price">¥{{ item.price }}</div>
              </div>
            </div>
          </div>
        </el-card>

        <!-- 收藏中心 -->
        <el-card v-else-if="activeMenu === 'favorites'" class="content-card" v-loading="favLoading">
          <div class="content-body">
            <!-- 收藏统计 -->
            <div class="fav-stats">
              <div class="fav-stat-item">
                <span class="fav-stat-num">{{ favSpots.length }}</span>
                <span class="fav-stat-label">景点收藏</span>
              </div>
              <div class="fav-stat-divider"></div>
              <div class="fav-stat-item">
                <span class="fav-stat-num">{{ favPosts.length }}</span>
                <span class="fav-stat-label">帖子收藏</span>
              </div>
            </div>

            <!-- 收藏的景点 -->
            <div class="fav-section">
              <div class="fav-section-header">
                <span class="fav-section-icon">🏞️</span>
                <span class="fav-section-title">收藏的景点</span>
              </div>
              <div v-if="favSpots.length === 0" class="fav-empty">
                <span class="fav-empty-icon">🏞️</span>
                <p>还没有收藏任何景点</p>
                <p class="fav-empty-hint">去逛逛，看到喜欢的景点记得点收藏哦~</p>
              </div>
              <div v-else class="fav-grid">
                <div
                  v-for="fav in favSpots"
                  :key="'spot-' + fav.id"
                  class="fav-spot-card"
                  @click="goSpotDetail(fav.spotId)"
                >
                  <div class="fav-spot-img-wrap">
                    <img v-if="getFirstImage(fav.spotImages)" :src="getFirstImage(fav.spotImages)" class="fav-spot-img" />
                    <div v-else class="fav-spot-img-fb">🏞️</div>
                    <div class="fav-spot-overlay">
                      <el-button size="small" round @click.stop="removeSpotFav(fav)">
                        取消收藏
                      </el-button>
                    </div>
                  </div>
                  <div class="fav-spot-info">
                    <span class="fav-spot-name">{{ fav.spotName }}</span>
                  </div>
                </div>
              </div>
            </div>

            <!-- 收藏的帖子 -->
            <div class="fav-section">
              <div class="fav-section-header">
                <span class="fav-section-icon">📝</span>
                <span class="fav-section-title">收藏的帖子</span>
              </div>
              <div v-if="favPosts.length === 0" class="fav-empty">
                <span class="fav-empty-icon">📝</span>
                <p>还没有收藏任何帖子</p>
                <p class="fav-empty-hint">社区里有很多精彩的游记，去看看吧~</p>
              </div>
              <div v-else class="fav-post-list">
                <div v-for="fav in favPosts" :key="'post-' + fav.id" class="fav-post-card" @click="goPostDetail(fav.postId)">
                  <div class="fav-post-left">
                    <div class="fav-post-avatar">{{ (fav.username || '匿').charAt(0) }}</div>
                  </div>
                  <div class="fav-post-body">
                    <div class="fav-post-top">
                      <span class="fav-post-author">{{ fav.username || '匿名用户' }}</span>
                      <span class="fav-post-time">{{ fav.createTime?.substring(0, 10) }}</span>
                    </div>
                    <div class="fav-post-text">{{ fav.content || '(无内容)' }}</div>
                    <div v-if="fav.images" class="fav-post-thumbs">
                      <img
                        v-for="(img, idx) in getImagesArray(fav.images).slice(0, 3)"
                        :key="idx"
                        :src="img"
                        class="fav-post-thumb"
                      />
                      <span v-if="getImagesArray(fav.images).length > 3" class="fav-post-more">
                        +{{ getImagesArray(fav.images).length - 3 }}
                      </span>
                    </div>
                  </div>
                  <el-button class="fav-post-del" size="small" type="danger" link @click.stop="removePostFav(fav)">
                    取消收藏
                  </el-button>
                </div>
              </div>
            </div>
          </div>
        </el-card>

        <!-- 其他菜单占位 -->
        <el-card v-else class="content-card">
          <div class="content-body">
            <div class="empty-section">
              <div class="empty-icon">{{ getMenuIcon(activeMenu) }}</div>
              <p>该功能开发中...</p>
            </div>
          </div>
        </el-card>

        <!-- 打赏弹窗 -->
        <el-dialog v-model="showTipDialog" title="打赏" width="400px">
          <div v-if="selectedTipItem" class="tip-confirm">
            <div class="tip-item">
              <span class="tip-icon">{{ selectedTipItem.icon }}</span>
              <span class="tip-name">{{ selectedTipItem.name }}</span>
              <span class="tip-price">¥{{ selectedTipItem.price }}</span>
            </div>
            <el-input
              v-model="tipMessage"
              type="textarea"
              placeholder="说点什么吧（选填）..."
              :rows="3"
            />
            <div class="tip-actions">
              <el-button @click="showTipDialog = false">取消</el-button>
              <el-button type="primary" @click="confirmTip" :loading="tipping">
                打赏
              </el-button>
            </div>
          </div>
        </el-dialog>

        <!-- 充值弹窗 -->
        <el-dialog v-model="showRecharge" title="充值" width="400px">
          <div class="recharge-amounts">
            <div
              v-for="amount in [10, 20, 50, 100]"
              :key="amount"
              :class="['amount-btn', { active: rechargeAmount === amount }]"
              @click="rechargeAmount = amount"
            >
              ¥{{ amount }}
            </div>
          </div>
          <el-input-number v-model="rechargeAmount" :min="1" :max="10000" style="width: 100%; margin-top: 16px" />
          <div class="recharge-actions">
            <el-button @click="showRecharge = false">取消</el-button>
            <el-button type="primary" @click="confirmRecharge" :loading="recharging">
              确认充值
            </el-button>
          </div>
        </el-dialog>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, reactive, watch } from 'vue'
import { useRouter } from 'vue-router'
import { currentUser } from '../utils/auth'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const router = useRouter()

const activeMenu = ref('security')
const activeContentTab = ref('security')

const userInfo = computed(() => currentUser.value || {})

// 导航菜单项
const menuItems = [
  { key: 'security', label: '账户与安全', icon: '🔒' },
  { key: 'orders', label: '订单管理', icon: '📋' },
  { key: 'favorites', label: '收藏中心', icon: '⭐' },
  { key: 'tip', label: '打赏支持', icon: '💰' }
]

// 内容标签页
const contentTabs = [
  { key: 'basic', label: '基本信息' },
  { key: 'security', label: '安全中心' }
]

// 表单数据
const formData = reactive({
  phone: '',
  email: '',
  oldPassword: '',
  newPassword: '',
  confirmPassword: '',
  username: userInfo.value.username || '',
  nickname: userInfo.value.nickname || ''
})

// 发送邮箱验证码
const sendEmailCode = () => {
  if (!formData.email) {
    ElMessage.warning('请先输入邮箱地址')
    return
  }
  ElMessage.success('验证码已发送')
}

// 修改密码
const changePassword = () => {
  if (!formData.oldPassword) {
    ElMessage.warning('请输入旧密码')
    return
  }
  if (!formData.newPassword || formData.newPassword.length < 10) {
    ElMessage.warning('新密码至少需要10位')
    return
  }
  if (formData.newPassword !== formData.confirmPassword) {
    ElMessage.warning('两次输入的密码不一致')
    return
  }
  ElMessage.success('密码修改成功')
}

// 保存基本信息
const saveProfile = () => {
  ElMessage.success('信息保存成功')
}

// 打赏相关状态
const wallet = ref({ balance: 0 })
const tipItems = ref([
  { id: 1, name: '桂林米粉', icon: '🍜', description: '请作者吃碗米粉', price: 10 },
  { id: 2, name: '柳州螺蛳粉', icon: '🍲', description: '来碗臭香的螺蛳粉', price: 15 },
  { id: 3, name: '南宁老友粉', icon: '🥣', description: '老友记的味道', price: 12 },
  { id: 4, name: '梧州龟苓膏', icon: '🧉', description: '清热降火佳品', price: 8 },
  { id: 5, name: '北海虾饼', icon: '🦐', description: '香脆可口', price: 12 },
  { id: 6, name: '横州茉莉花茶', icon: '🌸', description: '清香四溢', price: 20 }
])
const selectedTipItem = ref(null)
const tipMessage = ref('')
const showTipDialog = ref(false)
const showRecharge = ref(false)
const rechargeAmount = ref(10)
const tipping = ref(false)
const recharging = ref(false)

// 选择打赏商品
const selectTipItem = (item) => {
  selectedTipItem.value = item
  showTipDialog.value = true
  tipMessage.value = ''
}

// 确认打赏
const confirmTip = () => {
  if (!userInfo.value.userId) {
    ElMessage.warning('请先登录')
    return
  }

  tipping.value = true
  setTimeout(() => {
    ElMessage.success('打赏成功')
    showTipDialog.value = false
    wallet.value.balance -= selectedTipItem.value.price
    tipping.value = false
  }, 1000)
}

// 确认充值
const confirmRecharge = () => {
  if (!userInfo.value.userId) {
    ElMessage.warning('请先登录')
    return
  }

  recharging.value = true
  setTimeout(() => {
    ElMessage.success('充值成功')
    showRecharge.value = false
    wallet.value.balance += rechargeAmount.value
    recharging.value = false
  }, 1000)
}

// 收藏
const favSpots = ref([])
const favPosts = ref([])
const favLoading = ref(false)

function getFirstImage(images) {
  if (!images) return ''
  const first = images.split(',')[0] || ''
  return first.trim().replace(/[\[\]"]/g, '')
}

function getImagesArray(images) {
  if (!images) return []
  return images.split(',').map(i => i.trim().replace(/[\[\]"]/g, ''))
}

async function fetchFavorites() {
  const uid = userInfo.value?.userId
  if (!uid) return
  try {
    favLoading.value = true
    const [spotRes, postRes] = await Promise.all([
      axios.get(`/api/favorites/user/${uid}`),
      axios.get(`/api/posts/user/${uid}/favorites`)
    ])
    favSpots.value = spotRes.data || []
    favPosts.value = postRes.data || []
  } catch (e) {
    ElMessage.error('获取收藏失败')
  } finally {
    favLoading.value = false
  }
}

async function removeSpotFav(fav) {
  try {
    await ElMessageBox.confirm(`确定取消收藏「${fav.spotName}」吗？`, '取消收藏', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await axios.delete(`/api/favorites`, { params: { userId: userInfo.value.userId, spotId: fav.spotId } })
    ElMessage.success('已取消收藏')
    favSpots.value = favSpots.value.filter(f => f.id !== fav.id)
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('操作失败')
  }
}

async function removePostFav(fav) {
  try {
    await ElMessageBox.confirm('确定取消收藏该帖子吗？', '取消收藏', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await axios.delete(`/api/posts/${fav.postId}/favorite`, { params: { userId: userInfo.value.userId } })
    ElMessage.success('已取消收藏')
    favPosts.value = favPosts.value.filter(f => f.id !== fav.id)
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('操作失败')
  }
}

function goSpotDetail(spotId) {
  if (spotId) router.push(`/spot/${spotId}`)
}

function goPostDetail(postId) {
  if (postId) router.push(`/forum/post/${postId}`)
}

watch(() => activeMenu.value, (val) => {
  if (val === 'favorites') fetchFavorites()
})

// 获取菜单图标
const getMenuIcon = (menuKey) => {
  const icons = {
    orders: '📋',
    favorites: '⭐'
  }
  return icons[menuKey] || '🔧'
}
</script>

<style scoped>
.profile-page {
  min-height: calc(100vh - 60px);
  background: linear-gradient(180deg, #f0f4ff 0%, #f8fafd 30%, #f2f3f8 100%);
  padding-top: 90px;
}

.profile-container {
  display: flex;
  max-width: 1200px;
  margin: 0 auto;
  padding: 30px;
  gap: 28px;
}

/* ========== 左侧边栏 ========== */
.sidebar {
  width: 260px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  gap: 18px;
}

/* 用户卡片 — 玻璃 */
.user-card {
  background: rgba(255,255,255,0.6);
  backdrop-filter: blur(10px) saturate(150%);
  -webkit-backdrop-filter: blur(10px) saturate(150%);
  border: 1px solid rgba(255,255,255,0.7);
  border-radius: 20px;
  padding: 0 0 20px;
  text-align: center;
  overflow: hidden;
  box-shadow: 0 2px 14px rgba(0,0,0,0.04), 0 1px 3px rgba(0,0,0,0.03);
}

.user-bg {
  height: 80px;
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
}

.user-avatar-wrap {
  position: relative;
  margin-top: -40px;
}

.user-avatar {
  border: 4px solid rgba(255,255,255,0.9);
  box-shadow: 0 4px 16px rgba(59,130,246,0.2);
  background: linear-gradient(135deg, rgba(59,130,246,0.15) 0%, rgba(37,99,235,0.15) 100%);
  font-size: 30px;
  font-weight: 600;
}

.user-name {
  font-size: 17px;
  font-weight: 700;
  color: #1e293b;
  margin-top: 10px;
}

.user-tag {
  font-size: 11px;
  font-weight: 500;
  color: #3b82f6;
  background: rgba(59,130,246,0.08);
  border: 1px solid rgba(59,130,246,0.12);
  padding: 4px 14px;
  border-radius: 20px;
  display: inline-block;
  margin-top: 8px;
}

/* 导航菜单 — 玻璃 */
.nav-menu {
  background: rgba(255,255,255,0.55);
  backdrop-filter: blur(10px) saturate(150%);
  -webkit-backdrop-filter: blur(10px) saturate(150%);
  border: 1px solid rgba(255,255,255,0.7);
  border-radius: 20px;
  padding: 6px;
  box-shadow: 0 2px 14px rgba(0,0,0,0.04), 0 1px 3px rgba(0,0,0,0.03);
}

.nav-item {
  width: 100%;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 13px 16px;
  background: none;
  border: none;
  border-radius: 14px;
  cursor: pointer;
  font-size: 14px;
  color: #64748b;
  font-weight: 500;
  transition: all 0.2s cubic-bezier(0.25, 0.1, 0.25, 1);
}

.nav-item:hover {
  background: rgba(0,0,0,0.04);
  color: #334155;
}

.nav-item.active {
  background: rgba(255,255,255,0.85);
  color: #1e293b;
  font-weight: 600;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
}

.nav-icon {
  font-size: 18px;
  line-height: 1;
}

.nav-text {
  text-align: left;
}

/* ========== 右侧内容区 ========== */
.main-content {
  flex: 1;
  min-width: 0;
}

.content-card {
  background: rgba(255,255,255,0.55);
  backdrop-filter: blur(10px) saturate(150%);
  -webkit-backdrop-filter: blur(10px) saturate(150%);
  border: 1px solid rgba(255,255,255,0.7) !important;
  border-radius: 20px !important;
  box-shadow: 0 2px 14px rgba(0,0,0,0.04), 0 1px 3px rgba(0,0,0,0.03) !important;
  overflow: hidden;
}

.content-tabs {
  display: flex;
  gap: 8px;
  padding: 6px;
  margin: 20px 24px 0;
  background: rgba(0,0,0,0.03);
  border-radius: 16px;
  border-bottom: none;
}

.content-tab {
  flex: 1;
  background: none;
  border: none;
  font-size: 14px;
  font-weight: 500;
  color: #64748b;
  padding: 10px 0;
  cursor: pointer;
  border-radius: 12px;
  transition: all 0.25s cubic-bezier(0.25, 0.1, 0.25, 1);
}

.content-tab:hover {
  color: #334155;
}

.content-tab.active {
  color: #1e293b;
  font-weight: 600;
  background: rgba(255,255,255,0.8);
  box-shadow: 0 1px 3px rgba(0,0,0,0.06);
}

.content-tab.active::after {
  display: none;
}

.content-body {
  padding: 28px 30px;
}

.form-section {
  margin-bottom: 28px;
}

.form-section:last-child {
  margin-bottom: 0;
}

.section-title {
  font-size: 15px;
  font-weight: 600;
  color: #334155;
  margin-bottom: 18px;
  letter-spacing: 0.01em;
}

.form-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.form-label {
  width: 90px;
  font-size: 13px;
  font-weight: 500;
  color: #64748b;
  text-align: right;
  flex-shrink: 0;
}

.form-input {
  flex: 1;
  max-width: 400px;
}

.form-input :deep(.el-input__wrapper) {
  border-radius: 12px;
  background: rgba(0,0,0,0.03);
  border: 1px solid rgba(0,0,0,0.06);
  box-shadow: none !important;
  transition: all 0.2s;
}

.form-input :deep(.el-input__wrapper:hover) {
  background: rgba(0,0,0,0.05);
}

.form-input :deep(.el-input__wrapper.is-focus) {
  background: rgba(255,255,255,0.9);
  border-color: rgba(59,130,246,0.3);
  box-shadow: 0 0 0 3px rgba(59,130,246,0.06) !important;
}

.form-tip {
  font-size: 12px;
  color: #94a3b8;
  margin-bottom: 16px;
}

.form-actions :deep(.el-button) {
  border-radius: 24px;
  font-weight: 500;
  font-size: 13px;
  padding: 10px 28px;
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  border: none;
  box-shadow: 0 2px 10px rgba(59,130,246,0.2);
  transition: all 0.25s;
}

.form-actions :deep(.el-button:hover) {
  box-shadow: 0 4px 16px rgba(59,130,246,0.3);
  transform: translateY(-1px);
}

.avatar-upload {
  display: flex;
  align-items: center;
  gap: 20px;
}

.preview-avatar {
  background: linear-gradient(135deg, rgba(59,130,246,0.12) 0%, rgba(37,99,235,0.12) 100%);
  border: 3px solid rgba(255,255,255,0.8);
  box-shadow: 0 2px 10px rgba(0,0,0,0.06);
  font-size: 30px;
  font-weight: 600;
}

.avatar-upload :deep(.el-button) {
  border-radius: 24px;
  font-weight: 500;
  font-size: 13px;
  padding: 8px 20px;
  background: rgba(0,0,0,0.04);
  border: 1px solid rgba(0,0,0,0.1);
  color: #475569;
}

/* ========== 打赏 ========== */
.tip-header {
  text-align: center;
  margin-bottom: 28px;
}

.tip-header h2 {
  font-size: 22px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 6px;
}

.tip-header p {
  color: #94a3b8;
  font-size: 14px;
  margin: 0;
}

.wallet-card {
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  color: white;
  padding: 22px 28px;
  border-radius: 18px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 28px;
  box-shadow: 0 4px 20px rgba(59,130,246,0.25);
}

.wallet-label {
  font-size: 13px;
  opacity: 0.85;
  font-weight: 500;
}

.wallet-amount {
  font-size: 30px;
  font-weight: 700;
  margin-top: 2px;
}

.wallet-card :deep(.el-button) {
  background: rgba(255,255,255,0.2);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255,255,255,0.3);
  color: white;
  border-radius: 24px;
  font-weight: 500;
  padding: 10px 24px;
  transition: all 0.25s;
}

.wallet-card :deep(.el-button:hover) {
  background: rgba(255,255,255,0.3);
}

.items-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 14px;
}

.item-card {
  background: rgba(255,255,255,0.6);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255,255,255,0.7);
  border-radius: 18px;
  padding: 20px 16px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.25, 0.1, 0.25, 1);
}

.item-card:hover {
  border-color: rgba(59,130,246,0.25);
  background: rgba(255,255,255,0.85);
  transform: translateY(-3px);
  box-shadow: 0 8px 24px rgba(59,130,246,0.12);
}

.item-icon {
  font-size: 44px;
  margin-bottom: 10px;
}

.item-name {
  font-size: 14px;
  font-weight: 600;
  color: #334155;
  margin-bottom: 4px;
}

.item-desc {
  font-size: 12px;
  color: #94a3b8;
  margin-bottom: 10px;
}

.item-price {
  font-size: 16px;
  color: #ef4444;
  font-weight: 700;
}

/* ========== 弹窗 ========== */
.tip-confirm .tip-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px;
  background: rgba(0,0,0,0.03);
  border-radius: 14px;
  margin-bottom: 16px;
}

.tip-confirm .tip-icon {
  font-size: 30px;
}

.tip-confirm .tip-name {
  flex: 1;
  margin: 0 12px;
  font-size: 15px;
  font-weight: 500;
}

.tip-confirm .tip-price {
  font-size: 18px;
  color: #ef4444;
  font-weight: 700;
}

.tip-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 16px;
}

/* 充值 */
.recharge-amounts {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 10px;
}

.amount-btn {
  padding: 14px;
  border: 1px solid rgba(0,0,0,0.08);
  border-radius: 14px;
  text-align: center;
  cursor: pointer;
  font-weight: 600;
  font-size: 16px;
  color: #475569;
  background: rgba(255,255,255,0.5);
  transition: all 0.25s;
}

.amount-btn:hover {
  border-color: rgba(59,130,246,0.2);
  background: rgba(59,130,246,0.04);
}

.amount-btn.active {
  border-color: #3b82f6;
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  color: white;
  box-shadow: 0 2px 10px rgba(59,130,246,0.25);
}

.recharge-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 16px;
}

/* ========== 空状态 ========== */
.empty-section {
  text-align: center;
  padding: 80px 20px;
  color: #94a3b8;
}

.empty-icon {
  font-size: 56px;
  margin-bottom: 16px;
  opacity: 0.6;
}

.empty-section p {
  font-size: 15px;
}

/* ========== 收藏中心 ========== */
.fav-stats {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 32px;
  padding: 20px 24px;
  margin-bottom: 24px;
  background: linear-gradient(135deg, rgba(59,130,246,0.06) 0%, rgba(37,99,235,0.06) 100%);
  border-radius: 16px;
}

.fav-stat-item {
  text-align: center;
}

.fav-stat-num {
  display: block;
  font-size: 28px;
  font-weight: 700;
  color: #3b82f6;
  line-height: 1.2;
}

.fav-stat-label {
  font-size: 12px;
  color: #94a3b8;
  font-weight: 500;
}

.fav-stat-divider {
  width: 1px;
  height: 36px;
  background: rgba(0,0,0,0.08);
}

.fav-section {
  margin-bottom: 28px;
}

.fav-section:last-child {
  margin-bottom: 0;
}

.fav-section-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 16px;
}

.fav-section-icon {
  font-size: 18px;
}

.fav-section-title {
  font-size: 15px;
  font-weight: 600;
  color: #334155;
}

.fav-empty {
  text-align: center;
  padding: 48px 20px;
}

.fav-empty-icon {
  font-size: 48px;
  display: block;
  margin-bottom: 12px;
  opacity: 0.5;
}

.fav-empty p {
  color: #64748b;
  font-size: 14px;
  margin: 0;
}

.fav-empty-hint {
  font-size: 12px !important;
  color: #94a3b8 !important;
  margin-top: 6px !important;
}

/* 景点卡片网格 */
.fav-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 14px;
}

.fav-spot-card {
  background: rgba(255,255,255,0.5);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255,255,255,0.6);
  border-radius: 16px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.25, 0.1, 0.25, 1);
}

.fav-spot-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0,0,0,0.08);
  border-color: rgba(59,130,246,0.2);
}

.fav-spot-img-wrap {
  position: relative;
  height: 140px;
  overflow: hidden;
  background: rgba(0,0,0,0.03);
}

.fav-spot-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.4s;
}

.fav-spot-card:hover .fav-spot-img {
  transform: scale(1.06);
}

.fav-spot-img-fb {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 48px;
  opacity: 0.4;
}

.fav-spot-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(to top, rgba(0,0,0,0.4) 0%, transparent 50%);
  display: flex;
  align-items: flex-end;
  justify-content: center;
  padding: 12px;
  opacity: 0;
  transition: opacity 0.25s;
}

.fav-spot-card:hover .fav-spot-overlay {
  opacity: 1;
}

.fav-spot-overlay .el-button {
  background: rgba(255,255,255,0.9);
  backdrop-filter: blur(6px);
  border: none;
  color: #ef4444;
  font-weight: 500;
  font-size: 12px;
  padding: 6px 16px;
}

.fav-spot-info {
  padding: 12px 14px;
}

.fav-spot-name {
  font-size: 14px;
  font-weight: 600;
  color: #1e293b;
}

/* 帖子列表 */
.fav-post-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.fav-post-card {
  display: flex;
  align-items: flex-start;
  gap: 14px;
  background: rgba(255,255,255,0.5);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255,255,255,0.6);
  border-radius: 16px;
  padding: 16px 18px;
  cursor: pointer;
  transition: all 0.25s;
}

.fav-post-card:hover {
  border-color: rgba(59,130,246,0.18);
  box-shadow: 0 4px 16px rgba(0,0,0,0.05);
  transform: translateY(-1px);
}

.fav-post-left {
  flex-shrink: 0;
}

.fav-post-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  font-weight: 600;
}

.fav-post-body {
  flex: 1;
  min-width: 0;
}

.fav-post-top {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 6px;
}

.fav-post-author {
  font-size: 13px;
  font-weight: 600;
  color: #1e293b;
}

.fav-post-time {
  font-size: 11px;
  color: #94a3b8;
}

.fav-post-text {
  font-size: 13px;
  color: #475569;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.fav-post-thumbs {
  display: flex;
  gap: 6px;
  margin-top: 10px;
  overflow-x: auto;
}

.fav-post-thumb {
  width: 64px;
  height: 64px;
  object-fit: cover;
  border-radius: 10px;
  border: 1px solid rgba(0,0,0,0.06);
  transition: transform 0.2s;
}

.fav-post-thumb:hover {
  transform: scale(1.05);
}

.fav-post-more {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 64px;
  height: 64px;
  border-radius: 10px;
  background: rgba(0,0,0,0.05);
  color: #64748b;
  font-size: 13px;
  font-weight: 600;
  flex-shrink: 0;
}

.fav-post-del {
  flex-shrink: 0;
  margin-top: 2px;
}
</style>