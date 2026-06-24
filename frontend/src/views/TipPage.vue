<template>
  <div class="tip-page">
    <div class="tip-header">
      <h1>💝 打赏支持</h1>
      <p>如果觉得网站不错，可以请作者吃个广西特产哦~</p>
    </div>

    <!-- 用户钱包信息 -->
    <div class="wallet-card" v-if="user">
      <div class="wallet-info">
        <span class="label">我的余额</span>
        <span class="amount">¥{{ wallet.balance }}</span>
      </div>
      <el-button type="primary" @click="showRecharge = true">充值</el-button>
    </div>

    <!-- 打赏商品列表 -->
    <div class="items-grid">
      <div class="item-card" v-for="item in items" :key="item.id" @click="selectItem(item)">
        <div class="item-icon">{{ item.icon }}</div>
        <div class="item-name">{{ item.name }}</div>
        <div class="item-desc">{{ item.description }}</div>
        <div class="item-price">¥{{ item.price }}</div>
      </div>
    </div>

    <!-- 打赏弹窗 -->
    <el-dialog v-model="showTipDialog" title="打赏" width="400px">
      <div v-if="selectedItem" class="tip-confirm">
        <div class="tip-item">
          <span class="tip-icon">{{ selectedItem.icon }}</span>
          <span class="tip-name">{{ selectedItem.name }}</span>
          <span class="tip-price">¥{{ selectedItem.price }}</span>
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
        <div class="amount-btn" v-for="amount in [10, 20, 50, 100]" :key="amount"
             :class="{ active: rechargeAmount === amount }"
             @click="rechargeAmount = amount">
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
.tip-page {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.tip-header {
  text-align: center;
  margin-bottom: 30px;
}

.tip-header h1 {
  font-size: 28px;
  color: #333;
}

.tip-header p {
  color: #666;
  margin-top: 8px;
}

.wallet-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 20px;
  border-radius: 12px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}

.wallet-info {
  display: flex;
  flex-direction: column;
}

.wallet-info .label {
  font-size: 14px;
  opacity: 0.9;
}

.wallet-info .amount {
  font-size: 32px;
  font-weight: bold;
  margin-top: 4px;
}

.items-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 16px;
}

.item-card {
  background: white;
  border: 2px solid #f0f0f0;
  border-radius: 12px;
  padding: 20px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
}

.item-card:hover {
  border-color: #667eea;
  transform: translateY(-4px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
}

.item-icon {
  font-size: 48px;
  margin-bottom: 12px;
}

.item-name {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin-bottom: 8px;
}

.item-desc {
  font-size: 12px;
  color: #999;
  margin-bottom: 12px;
}

.item-price {
  font-size: 18px;
  color: #ff6b6b;
  font-weight: bold;
}

.tip-confirm {
  .tip-item {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 16px;
    background: #f5f5f5;
    border-radius: 8px;
    margin-bottom: 16px;

    .tip-icon {
      font-size: 32px;
    }

    .tip-name {
      flex: 1;
      margin: 0 12px;
      font-size: 16px;
    }

    .tip-price {
      font-size: 20px;
      color: #ff6b6b;
      font-weight: bold;
    }
  }

  .tip-actions {
    display: flex;
    justify-content: flex-end;
    gap: 12px;
    margin-top: 16px;
  }
}

.recharge-amounts {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;

  .amount-btn {
    padding: 12px;
    border: 2px solid #e0e0e0;
    border-radius: 8px;
    text-align: center;
    cursor: pointer;
    transition: all 0.2s;

    &.active {
      border-color: #667eea;
      background: #667eea;
      color: white;
    }
  }
}

.recharge-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 16px;
}
</style>
