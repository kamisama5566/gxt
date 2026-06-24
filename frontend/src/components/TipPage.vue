<template>
  <div class="tip-page">
    <!-- 装饰性背景 -->
    <div class="bg-decoration">
      <div class="floating-circle circle-1"></div>
      <div class="floating-circle circle-2"></div>
      <div class="floating-circle circle-3"></div>
    </div>

    <!-- 头部区域 -->
    <div class="tip-header">
      <div class="header-content">
        <div class="title-wrapper">
          <span class="emoji-wave">💝</span>
          <h1>打赏支持</h1>
        </div>
        <p class="subtitle">如果觉得网站不错，可以请作者吃个广西特产哦~</p>
        <div class="divider"></div>
      </div>
    </div>

    <!-- 用户钱包卡片 -->
    <div class="wallet-section" v-if="user">
      <div class="wallet-card">
        <div class="wallet-glow"></div>
        <div class="wallet-content">
          <div class="wallet-left">
            <div class="balance-label">
              <svg class="icon-wallet" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M21 12V7H5a2 2 0 0 1 0-4h14v4"/>
                <path d="M3 5v14a2 2 0 0 0 2 2h16v-5"/>
                <path d="M18 12a2 2 0 0 0 0 4h4v-4Z"/>
              </svg>
              <span>我的余额</span>
            </div>
            <div class="balance-amount">
              <span class="currency">¥</span>
              <span class="number">{{ wallet.balance }}</span>
            </div>
            <div class="wallet-stats">
              <div class="stat-item">
                <span class="stat-label">累计充值</span>
                <span class="stat-value">¥{{ wallet.totalRecharge }}</span>
              </div>
              <div class="stat-divider"></div>
              <div class="stat-item">
                <span class="stat-label">累计打赏</span>
                <span class="stat-value">¥{{ wallet.totalTip }}</span>
              </div>
            </div>
          </div>
          <div class="wallet-right">
            <el-button class="recharge-btn" type="primary" @click="showRecharge = true">
              <svg class="icon-plus" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5">
                <path d="M12 5v14M5 12h14"/>
              </svg>
              <span>立即充值</span>
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 打赏商品网格 -->
    <div class="items-section">
      <div class="section-title">
        <h2>选择打赏礼物</h2>
        <p>每一份支持都是对我们最大的鼓励</p>
      </div>

      <div class="items-grid">
        <div
          class="item-card"
          v-for="(item, index) in items"
          :key="item.id"
          @click="selectItem(item)"
          :style="{ animationDelay: `${index * 0.05}s` }"
        >
          <div class="card-shine"></div>
          <div class="item-icon-wrapper">
            <div class="item-icon">{{ item.icon }}</div>
            <div class="icon-glow"></div>
          </div>
          <div class="item-info">
            <div class="item-name">{{ item.name }}</div>
            <div class="item-desc">{{ item.description }}</div>
          </div>
          <div class="item-footer">
            <div class="item-price">
              <span class="price-symbol">¥</span>
              <span class="price-value">{{ item.price }}</span>
            </div>
            <div class="buy-hint">点击打赏</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 打赏确认弹窗 -->
    <el-dialog
      v-model="showTipDialog"
      :show-close="false"
      width="480px"
      class="tip-dialog"
    >
      <template #header>
        <div class="dialog-header">
          <span class="dialog-title">✨ 确认打赏</span>
        </div>
      </template>

      <div v-if="selectedItem" class="tip-confirm">
        <div class="confirm-item-card">
          <div class="confirm-icon">{{ selectedItem.icon }}</div>
          <div class="confirm-details">
            <div class="confirm-name">{{ selectedItem.name }}</div>
            <div class="confirm-desc">{{ selectedItem.description }}</div>
          </div>
          <div class="confirm-price">
            <span class="price-tag">¥{{ selectedItem.price }}</span>
          </div>
        </div>

        <div class="message-section">
          <label class="message-label">留言祝福（选填）</label>
          <el-input
            v-model="tipMessage"
            type="textarea"
            placeholder="说点什么吧..."
            :rows="3"
            maxlength="200"
            show-word-limit
            class="message-input"
          />
        </div>

        <div class="confirm-actions">
          <el-button class="cancel-btn" @click="showTipDialog = false">
            取消
          </el-button>
          <el-button
            class="confirm-btn"
            type="primary"
            @click="confirmTip"
            :loading="tipping"
          >
            <span v-if="!tipping">💝 确认打赏</span>
            <span v-else>处理中...</span>
          </el-button>
        </div>
      </div>
    </el-dialog>

    <!-- 充值弹窗 -->
    <el-dialog
      v-model="showRecharge"
      :show-close="false"
      width="480px"
      class="recharge-dialog"
    >
      <template #header>
        <div class="dialog-header">
          <span class="dialog-title">💰 账户充值</span>
        </div>
      </template>

      <div class="recharge-content">
        <div class="quick-amounts">
          <label class="amounts-label">快捷金额</label>
          <div class="amount-buttons">
            <div
              class="amount-btn"
              v-for="amount in [10, 20, 50, 100]"
              :key="amount"
              :class="{ active: rechargeAmount === amount }"
              @click="rechargeAmount = amount"
            >
              <span class="btn-currency">¥</span>
              <span class="btn-value">{{ amount }}</span>
            </div>
          </div>
        </div>

        <div class="custom-amount">
          <label class="custom-label">自定义金额</label>
          <div class="amount-input-wrapper">
            <span class="input-prefix">¥</span>
            <el-input-number
              v-model="rechargeAmount"
              :min="1"
              :max="10000"
              :step="10"
              controls-position="right"
              class="custom-input"
            />
          </div>
        </div>

        <div class="recharge-tips">
          <svg class="tip-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="12" cy="12" r="10"/>
            <path d="M12 16v-4M12 8h.01"/>
          </svg>
          <span>充值金额将存入您的账户余额，可用于打赏支持</span>
        </div>

        <div class="recharge-actions">
          <el-button class="cancel-btn" @click="showRecharge = false">
            取消
          </el-button>
          <el-button
            class="confirm-btn"
            type="primary"
            @click="confirmRecharge"
            :loading="recharging"
          >
            <span v-if="!recharging">💳 确认充值</span>
            <span v-else>处理中...</span>
          </el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const user = ref(null) // 从登录状态获取
const wallet = ref({ balance: 0, totalRecharge: 0, totalTip: 0 })
const items = ref([])
const selectedItem = ref(null)
const tipMessage = ref('')
const showTipDialog = ref(false)
const showRecharge = ref(false)
const rechargeAmount = ref(10)
const tipping = ref(false)
const recharging = ref(false)

// 获取商品列表
const fetchItems = async () => {
  try {
    const res = await axios.get('/api/tip/items')
    items.value = res.data
  } catch (e) {
    ElMessage.error('加载失败')
  }
}

// 获取钱包信息
const fetchWallet = async () => {
  if (!user.value) return
  try {
    const res = await axios.get('/api/tip/wallet', {
      params: { userId: user.value.id }
    })
    wallet.value = res.data
  } catch (e) {
    console.error(e)
  }
}

// 选择商品
const selectItem = (item) => {
  selectedItem.value = item
  showTipDialog.value = true
  tipMessage.value = ''
}

// 确认打赏
const confirmTip = async () => {
  if (!user.value) {
    ElMessage.warning('请先登录')
    return
  }

  tipping.value = true
  try {
    const res = await axios.post('/api/tip/send', {
      userId: user.value.id,
      itemId: selectedItem.value.id,
      message: tipMessage.value
    })

    if (res.data.success) {
      ElMessage.success(res.data.message)
      showTipDialog.value = false
      fetchWallet()
    } else {
      ElMessage.warning(res.data.message)
    }
  } catch (e) {
    ElMessage.error('打赏失败')
  } finally {
    tipping.value = false
  }
}

// 确认充值
const confirmRecharge = async () => {
  if (!user.value) return

  recharging.value = true
  try {
    const res = await axios.post('/api/tip/recharge', {
      userId: user.value.id,
      amount: rechargeAmount
    })

    if (res.data.success) {
      ElMessage.success('充值成功')
      showRecharge.value = false
      fetchWallet()
    }
  } catch (e) {
    ElMessage.error('充值失败')
  } finally {
    recharging.value = false
  }
}

onMounted(() => {
  fetchItems()
  // 假设用户已登录，从本地存储获取
  const userInfo = localStorage.getItem('userInfo')
  if (userInfo) {
    user.value = JSON.parse(userInfo)
    fetchWallet()
  }
})
</script>

<style scoped>
/* 页面容器 */
.tip-page {
  min-height: 100vh;
  padding: 100px 20px 40px;
  position: relative;
  overflow-x: hidden;
  background: linear-gradient(180deg, #f5f7fa 0%, #e8ecf1 50%, #c3cfe2 100%);
}

/* 背景装饰 */
.bg-decoration {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 0;
}

.floating-circle {
  position: absolute;
  border-radius: 50%;
  opacity: 0.1;
  animation: float 20s infinite ease-in-out;
}

.circle-1 {
  width: 300px;
  height: 300px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  top: -100px;
  right: -50px;
  animation-delay: 0s;
}

.circle-2 {
  width: 200px;
  height: 200px;
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  bottom: 10%;
  left: -50px;
  animation-delay: 5s;
}

.circle-3 {
  width: 150px;
  height: 150px;
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  top: 40%;
  right: 10%;
  animation-delay: 10s;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0) rotate(0deg);
  }
  50% {
    transform: translateY(-30px) rotate(180deg);
  }
}

/* 头部区域 */
.tip-header {
  text-align: center;
  margin-bottom: 40px;
  position: relative;
  z-index: 1;
}

.header-content {
  display: inline-block;
}

.title-wrapper {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  margin-bottom: 12px;
}

.emoji-wave {
  font-size: 48px;
  animation: wave 2s infinite;
  display: inline-block;
}

@keyframes wave {
  0%, 100% { transform: rotate(0deg); }
  25% { transform: rotate(-15deg); }
  75% { transform: rotate(15deg); }
}

.tip-header h1 {
  font-size: 42px;
  font-weight: 800;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin: 0;
}

.subtitle {
  font-size: 16px;
  color: #666;
  margin: 0;
  line-height: 1.6;
}

.divider {
  width: 60px;
  height: 4px;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
  margin: 20px auto 0;
  border-radius: 2px;
}

/* 钱包区域 */
.wallet-section {
  max-width: 900px;
  margin: 0 auto 50px;
  position: relative;
  z-index: 1;
}

.wallet-card {
  background: white;
  border-radius: 20px;
  padding: 32px;
  position: relative;
  overflow: hidden;
  box-shadow: 0 10px 40px rgba(102, 126, 234, 0.15);
  transition: all 0.3s ease;
}

.wallet-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 15px 50px rgba(102, 126, 234, 0.25);
}

.wallet-glow {
  position: absolute;
  top: -50%;
  right: -20%;
  width: 400px;
  height: 400px;
  background: radial-gradient(circle, rgba(102, 126, 234, 0.1) 0%, transparent 70%);
  pointer-events: none;
}

.wallet-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  position: relative;
  z-index: 1;
}

.wallet-left {
  flex: 1;
}

.balance-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #666;
  margin-bottom: 12px;
}

.icon-wallet {
  width: 20px;
  height: 20px;
  color: #667eea;
}

.balance-amount {
  display: flex;
  align-items: baseline;
  gap: 4px;
  margin-bottom: 20px;
}

.currency {
  font-size: 24px;
  font-weight: 600;
  color: #667eea;
}

.number {
  font-size: 48px;
  font-weight: 800;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.wallet-stats {
  display: flex;
  gap: 24px;
  align-items: center;
}

.stat-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stat-label {
  font-size: 12px;
  color: #999;
}

.stat-value {
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

.stat-divider {
  width: 1px;
  height: 30px;
  background: #e0e0e0;
}

.wallet-right {
  margin-left: 32px;
}

.recharge-btn {
  height: 52px;
  padding: 0 32px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 8px;
}

.recharge-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
}

.icon-plus {
  width: 20px;
  height: 20px;
}

/* 商品区域 */
.items-section {
  max-width: 1200px;
  margin: 0 auto;
  position: relative;
  z-index: 1;
}

.section-title {
  text-align: center;
  margin-bottom: 40px;
}

.section-title h2 {
  font-size: 32px;
  font-weight: 700;
  color: #333;
  margin: 0 0 8px 0;
}

.section-title p {
  font-size: 14px;
  color: #999;
  margin: 0;
}

.items-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 24px;
}

.item-card {
  background: white;
  border-radius: 16px;
  padding: 24px;
  position: relative;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  animation: fadeInUp 0.5s ease backwards;
  border: 2px solid transparent;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.card-shine {
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: linear-gradient(
    45deg,
    transparent 0%,
    rgba(255, 255, 255, 0.3) 50%,
    transparent 100%
  );
  transform: rotate(45deg);
  transition: all 0.6s;
  opacity: 0;
}

.item-card:hover .card-shine {
  opacity: 1;
  left: 100%;
}

.item-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 40px rgba(102, 126, 234, 0.2);
  border-color: #667eea;
}

.item-icon-wrapper {
  position: relative;
  width: 80px;
  height: 80px;
  margin: 0 auto 16px;
}

.item-icon {
  font-size: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  z-index: 1;
  transition: transform 0.3s ease;
}

.item-card:hover .item-icon {
  transform: scale(1.1);
}

.icon-glow {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 60px;
  height: 60px;
  background: radial-gradient(circle, rgba(102, 126, 234, 0.2) 0%, transparent 70%);
  border-radius: 50%;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.item-card:hover .icon-glow {
  opacity: 1;
}

.item-info {
  text-align: center;
  margin-bottom: 16px;
}

.item-name {
  font-size: 18px;
  font-weight: 700;
  color: #333;
  margin-bottom: 6px;
}

.item-desc {
  font-size: 13px;
  color: #999;
  line-height: 1.5;
}

.item-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}

.item-price {
  display: flex;
  align-items: baseline;
  gap: 2px;
}

.price-symbol {
  font-size: 16px;
  font-weight: 600;
  color: #ff6b6b;
}

.price-value {
  font-size: 24px;
  font-weight: 800;
  color: #ff6b6b;
}

.buy-hint {
  font-size: 12px;
  color: #667eea;
  font-weight: 600;
  opacity: 0;
  transform: translateX(-10px);
  transition: all 0.3s ease;
}

.item-card:hover .buy-hint {
  opacity: 1;
  transform: translateX(0);
}

/* 弹窗样式 */
:deep(.tip-dialog),
:deep(.recharge-dialog) {
  border-radius: 20px;
  overflow: hidden;
}

:deep(.el-dialog__header) {
  padding: 24px 24px 0;
  margin: 0;
}

:deep(.el-dialog__body) {
  padding: 24px;
}

.dialog-header {
  text-align: center;
}

.dialog-title {
  font-size: 24px;
  font-weight: 700;
  color: #333;
}

/* 打赏确认卡片 */
.confirm-item-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e8ecf1 100%);
  border-radius: 12px;
  margin-bottom: 20px;
}

.confirm-icon {
  font-size: 48px;
  flex-shrink: 0;
}

.confirm-details {
  flex: 1;
}

.confirm-name {
  font-size: 18px;
  font-weight: 700;
  color: #333;
  margin-bottom: 4px;
}

.confirm-desc {
  font-size: 13px;
  color: #666;
}

.confirm-price {
  flex-shrink: 0;
}

.price-tag {
  font-size: 28px;
  font-weight: 800;
  color: #ff6b6b;
}

/* 留言区域 */
.message-section {
  margin-bottom: 24px;
}

.message-label {
  display: block;
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 12px;
}

:deep(.message-input) {
  border-radius: 12px;
}

:deep(.message-input textarea) {
  border-radius: 12px;
  border: 2px solid #e0e0e0;
  transition: all 0.3s ease;
}

:deep(.message-input textarea:focus) {
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

/* 操作按钮 */
.confirm-actions,
.recharge-actions {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
}

.cancel-btn {
  flex: 1;
  height: 48px;
  font-size: 15px;
  border-radius: 12px;
  border: 2px solid #e0e0e0;
  background: white;
  color: #666;
  transition: all 0.3s ease;
}

.cancel-btn:hover {
  border-color: #667eea;
  color: #667eea;
}

.confirm-btn {
  flex: 2;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
  transition: all 0.3s ease;
}

.confirm-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
}

/* 充值内容 */
.recharge-content {
  padding: 8px 0;
}

.quick-amounts {
  margin-bottom: 24px;
}

.amounts-label,
.custom-label {
  display: block;
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 12px;
}

.amount-buttons {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
}

.amount-btn {
  padding: 16px 12px;
  border: 2px solid #e0e0e0;
  border-radius: 12px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
  background: white;
  display: flex;
  align-items: baseline;
  justify-content: center;
  gap: 2px;
}

.btn-currency {
  font-size: 16px;
  font-weight: 600;
  color: #667eea;
}

.btn-value {
  font-size: 24px;
  font-weight: 800;
  color: #333;
}

.amount-btn:hover {
  border-color: #667eea;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.15);
}

.amount-btn.active {
  border-color: #667eea;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
}

.amount-btn.active .btn-currency,
.amount-btn.active .btn-value {
  color: white;
}

.custom-amount {
  margin-bottom: 20px;
}

.amount-input-wrapper {
  position: relative;
}

.input-prefix {
  position: absolute;
  left: 16px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 18px;
  font-weight: 600;
  color: #667eea;
  z-index: 1;
}

:deep(.custom-input) {
  width: 100%;
}

:deep(.custom-input .el-input__wrapper) {
  padding-left: 36px;
  border-radius: 12px;
  border: 2px solid #e0e0e0;
  transition: all 0.3s ease;
}

:deep(.custom-input .el-input__wrapper.is-focus) {
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.recharge-tips {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 12px 16px;
  background: #f0f7ff;
  border-radius: 8px;
  margin-bottom: 24px;
}

.tip-icon {
  width: 16px;
  height: 16px;
  color: #667eea;
  flex-shrink: 0;
  margin-top: 2px;
}

.recharge-tips span {
  font-size: 13px;
  color: #666;
  line-height: 1.5;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .tip-header h1 {
    font-size: 32px;
  }

  .wallet-content {
    flex-direction: column;
    gap: 20px;
  }

  .wallet-right {
    margin-left: 0;
    width: 100%;
  }

  .recharge-btn {
    width: 100%;
  }

  .items-grid {
    grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
    gap: 16px;
  }

  .amount-buttons {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
