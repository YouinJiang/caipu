<template>
  <view class="cart-page">
    <!-- 空状态 -->
    <view class="empty-cart" v-if="!loading && !cartItems.length">
      <text class="empty-icon">🛒</text>
      <text class="empty-title">购物车还是空的</text>
      <text class="empty-sub">快去挑选心仪的菜品吧~</text>
      <view class="goto-btn" @tap="goHome">去逛逛</view>
    </view>

    <!-- 购物车列表 -->
    <view v-else>
      <!-- 共享提示 -->
      <view class="share-notice">
        <text class="notice-icon">📢</text>
        <text class="notice-text">购物车内容所有人共享可见</text>
      </view>

      <view class="cart-list">
        <view
          class="cart-item"
          v-for="item in cartItems"
          :key="item.id"
        >
          <image v-if="item.dishImage" :src="item.dishImage" class="item-img" mode="aspectFill" />
          <view v-else class="item-img-placeholder">🍽️</view>
          <view class="item-info">
            <text class="item-name">{{ item.dishName }}</text>
            <text class="item-price" v-if="item.dishPrice">¥{{ item.dishPrice }}</text>
          </view>
          <view class="item-qty">
            <view class="qty-btn" @tap="decrease(item)">
              <text class="qty-icon">−</text>
            </view>
            <text class="qty-num">{{ item.quantity }}</text>
            <view class="qty-btn" @tap="increase(item)">
              <text class="qty-icon">+</text>
            </view>
          </view>
        </view>
      </view>

      <!-- 结算栏 -->
      <view class="checkout-bar">
        <view class="total-info">
          <text class="total-label">合计</text>
          <text class="total-price">¥{{ totalPrice.toFixed(2) }}</text>
          <text class="total-count">共{{ totalQuantity }}件</text>
        </view>
        <view class="checkout-actions">
          <view class="clear-btn" @tap="handleClear">清空</view>
          <view class="order-btn">去结算</view>
        </view>
      </view>
    </view>

    <view class="loading" v-if="loading">加载中...</view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onShow } from '@dcloudio/uni-app'
import api from '@/utils/request'

const loading = ref(false)
const cartItems = ref<any[]>([])

const totalQuantity = computed(() => cartItems.value.reduce((s, i) => s + i.quantity, 0))
const totalPrice = computed(() => cartItems.value.reduce((s, i) => s + (i.dishPrice || 0) * i.quantity, 0))

const loadCart = async () => {
  loading.value = true
  try {
    const data = await api.getCart() as any[]
    cartItems.value = data || []
  } finally {
    loading.value = false
  }
}

const increase = async (item: any) => {
  item.quantity++
  await api.updateCart(item.id, item.quantity)
}

const decrease = async (item: any) => {
  if (item.quantity <= 1) {
    uni.showModal({
      title: '提示',
      content: '确定移除此菜品？',
      success: async (res) => {
        if (res.confirm) {
          await api.deleteCart(item.id)
          loadCart()
        }
      }
    })
  } else {
    item.quantity--
    await api.updateCart(item.id, item.quantity)
  }
}

const handleClear = () => {
  uni.showModal({
    title: '提示',
    content: '确定清空购物车？',
    success: async (res) => {
      if (res.confirm) {
        await api.clearCart()
        uni.showToast({ title: '已清空', icon: 'success' })
        loadCart()
      }
    }
  })
}

const goHome = () => {
  uni.switchTab({ url: '/pages/index/index' })
}

onShow(() => loadCart())
onMounted(() => loadCart())
</script>

<style scoped>
.cart-page {
  background: #f5f5f5;
  min-height: 100vh;
  padding-bottom: 140rpx;
}

/* 空状态 */
.empty-cart {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: 160rpx;
  gap: 16rpx;
}
.empty-icon { font-size: 120rpx; }
.empty-title { font-size: 32rpx; font-weight: 700; color: #333; }
.empty-sub { font-size: 26rpx; color: #aaa; }
.goto-btn {
  margin-top: 20rpx;
  background: #e94560;
  color: #fff;
  padding: 18rpx 60rpx;
  border-radius: 60rpx;
  font-size: 28rpx;
}

/* 共享提示 */
.share-notice {
  display: flex;
  align-items: center;
  gap: 10rpx;
  background: #fff8e6;
  padding: 18rpx 24rpx;
  margin: 16rpx 20rpx 0;
  border-radius: 12rpx;
  border-left: 6rpx solid #ffc107;
}
.notice-icon { font-size: 28rpx; }
.notice-text { font-size: 24rpx; color: #856404; }

/* 购物车列表 */
.cart-list {
  margin: 16rpx 20rpx;
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}
.cart-item {
  background: #fff;
  border-radius: 16rpx;
  padding: 20rpx;
  display: flex;
  align-items: center;
  gap: 16rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.05);
}
.item-img {
  width: 100rpx;
  height: 100rpx;
  border-radius: 12rpx;
  flex-shrink: 0;
}
.item-img-placeholder {
  width: 100rpx;
  height: 100rpx;
  border-radius: 12rpx;
  background: #fef3f0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 48rpx;
  flex-shrink: 0;
}
.item-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}
.item-name {
  font-size: 28rpx;
  font-weight: 600;
  color: #222;
}
.item-price {
  font-size: 26rpx;
  font-weight: 700;
  color: #e94560;
}
.item-qty {
  display: flex;
  align-items: center;
  gap: 16rpx;
}
.qty-btn {
  width: 52rpx;
  height: 52rpx;
  border-radius: 50%;
  border: 2rpx solid #e94560;
  display: flex;
  align-items: center;
  justify-content: center;
}
.qty-icon {
  font-size: 32rpx;
  color: #e94560;
  line-height: 1;
}
.qty-num {
  font-size: 30rpx;
  font-weight: 600;
  color: #333;
  min-width: 36rpx;
  text-align: center;
}

/* 结算栏 */
.checkout-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: #fff;
  padding: 20rpx 24rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 -4rpx 16rpx rgba(0,0,0,0.08);
  z-index: 100;
}
.total-info {
  display: flex;
  align-items: baseline;
  gap: 8rpx;
}
.total-label { font-size: 26rpx; color: #666; }
.total-price { font-size: 38rpx; font-weight: 700; color: #e94560; }
.total-count { font-size: 22rpx; color: #aaa; }
.checkout-actions {
  display: flex;
  gap: 16rpx;
  align-items: center;
}
.clear-btn {
  padding: 16rpx 28rpx;
  border-radius: 60rpx;
  border: 2rpx solid #e94560;
  color: #e94560;
  font-size: 26rpx;
}
.order-btn {
  padding: 16rpx 40rpx;
  border-radius: 60rpx;
  background: linear-gradient(135deg, #e94560, #c23152);
  color: #fff;
  font-size: 28rpx;
  font-weight: 600;
}
.loading {
  text-align: center;
  padding: 40rpx;
  color: #aaa;
  font-size: 26rpx;
}
</style>
