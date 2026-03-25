<template>
  <view class="detail-page">
    <!-- 自定义导航 -->
    <view class="custom-nav" :style="{ paddingTop: statusBarHeight + 'px' }">
      <view class="nav-back" @tap="goBack">
        <text class="nav-back-icon">‹</text>
      </view>
      <text class="nav-title">菜品详情</text>
      <view class="nav-right"></view>
    </view>

    <view v-if="loading" class="loading">加载中...</view>

    <view v-else-if="dish">
      <!-- 大图 -->
      <view class="hero-img-wrap">
        <image v-if="dish.imageUrl" :src="dish.imageUrl" class="hero-img" mode="aspectFill" />
        <view v-else class="hero-placeholder">🍽️</view>
      </view>

      <!-- 基本信息 -->
      <view class="info-card">
        <view class="info-header">
          <text class="dish-name">{{ dish.name }}</text>
          <text class="dish-price" v-if="dish.price">¥{{ dish.price }}</text>
        </view>
        <text class="dish-desc" v-if="dish.description">{{ dish.description }}</text>
        <view class="tags-wrap" v-if="dish.tags">
          <text class="tag" v-for="tag in dish.tags.split(',')" :key="tag">{{ tag }}</text>
        </view>
      </view>

      <!-- 食材清单 -->
      <view class="section-card" v-if="ingredients.length">
        <view class="section-header">
          <text class="section-icon">🥦</text>
          <text class="section-title">食材清单</text>
        </view>
        <view class="ingredient-grid">
          <view class="ingredient-item" v-for="(item, idx) in ingredients" :key="idx">
            <text class="ing-name">{{ item.name }}</text>
            <text class="ing-amount">{{ item.amount }}</text>
          </view>
        </view>
      </view>

      <!-- 制作步骤 -->
      <view class="section-card" v-if="steps.length">
        <view class="section-header">
          <text class="section-icon">📝</text>
          <text class="section-title">制作步骤</text>
        </view>
        <view class="step-list">
          <view class="step-item" v-for="step in steps" :key="step.step">
            <view class="step-num">{{ step.step }}</view>
            <text class="step-desc">{{ step.desc }}</text>
          </view>
        </view>
      </view>

      <!-- 底部加入购物车 -->
      <view class="bottom-bar">
        <view class="qty-control">
          <view class="qty-btn" @tap="qty > 1 && qty--">
            <text class="qty-icon">−</text>
          </view>
          <text class="qty-num">{{ qty }}</text>
          <view class="qty-btn" @tap="qty++">
            <text class="qty-icon">+</text>
          </view>
        </view>
        <view class="add-cart-btn" @tap="addToCart">
          <text class="cart-icon">🛒</text>
          <text>加入购物车</text>
        </view>
      </view>
    </view>

    <view class="error-state" v-else>
      <text>菜品不存在</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import api from '@/utils/request'

const dish = ref<any>(null)
const loading = ref(false)
const qty = ref(1)
const statusBarHeight = ref(20)

const ingredients = computed(() => {
  try { return JSON.parse(dish.value?.ingredients || '[]') } catch { return [] }
})
const steps = computed(() => {
  try { return JSON.parse(dish.value?.steps || '[]') } catch { return [] }
})

const goBack = () => {
  uni.navigateBack({ delta: 1 })
}

const addToCart = async () => {
  try {
    await api.addToCart(dish.value.id, qty.value)
    uni.showToast({ title: `已加入${qty.value}份`, icon: 'success', duration: 1500 })
  } catch (e) {}
}

onMounted(() => {
  // 获取状态栏高度
  try {
    const info = uni.getSystemInfoSync()
    statusBarHeight.value = info.statusBarHeight || 20
  } catch (e) {}

  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1] as any
  const id = currentPage?.options?.id
  if (id) {
    loading.value = true
    api.getDish(Number(id)).then((data: any) => {
      dish.value = data
    }).catch(() => {
      dish.value = null
    }).finally(() => {
      loading.value = false
    })
  }
})
</script>

<style scoped>
.detail-page {
  background: #f5f5f5;
  min-height: 100vh;
  padding-bottom: 140rpx;
}

/* 自定义导航 */
.custom-nav {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-bottom: 16rpx;
  padding-left: 20rpx;
  padding-right: 20rpx;
  background: rgba(233, 69, 96, 0.92);
  backdrop-filter: blur(10px);
  z-index: 100;
}
.nav-back {
  width: 64rpx;
  height: 64rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: rgba(255,255,255,0.2);
}
.nav-back-icon {
  font-size: 50rpx;
  color: #fff;
  font-weight: 300;
  line-height: 1;
}
.nav-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #fff;
}
.nav-right { width: 64rpx; }

/* 大图 */
.hero-img-wrap {
  width: 100%;
  height: 520rpx;
  margin-top: 0;
  padding-top: 180rpx;
}
.hero-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.hero-placeholder {
  width: 100%;
  height: 100%;
  background: #fef3f0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 120rpx;
}

/* 信息卡 */
.info-card {
  background: #fff;
  margin: 16rpx;
  border-radius: 20rpx;
  padding: 24rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.05);
}
.info-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12rpx;
}
.dish-name {
  font-size: 36rpx;
  font-weight: 700;
  color: #1a1a2e;
  flex: 1;
}
.dish-price {
  font-size: 38rpx;
  font-weight: 700;
  color: #e94560;
  flex-shrink: 0;
}
.dish-desc {
  font-size: 26rpx;
  color: #888;
  line-height: 1.6;
  margin-bottom: 16rpx;
}
.tags-wrap {
  display: flex;
  flex-wrap: wrap;
  gap: 10rpx;
  margin-top: 12rpx;
}
.tag {
  background: #fff0f2;
  color: #e94560;
  font-size: 22rpx;
  padding: 6rpx 16rpx;
  border-radius: 20rpx;
}

/* section */
.section-card {
  background: #fff;
  margin: 0 16rpx 16rpx;
  border-radius: 20rpx;
  padding: 24rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.05);
}
.section-header {
  display: flex;
  align-items: center;
  gap: 10rpx;
  margin-bottom: 20rpx;
}
.section-icon { font-size: 32rpx; }
.section-title {
  font-size: 30rpx;
  font-weight: 700;
  color: #222;
}

/* 食材 */
.ingredient-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12rpx;
}
.ingredient-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fafafa;
  border-radius: 10rpx;
  padding: 14rpx 16rpx;
}
.ing-name { font-size: 26rpx; color: #444; }
.ing-amount { font-size: 24rpx; color: #999; }

/* 步骤 */
.step-list {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}
.step-item {
  display: flex;
  gap: 16rpx;
  align-items: flex-start;
}
.step-num {
  width: 48rpx;
  height: 48rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #e94560, #c23152);
  color: #fff;
  font-size: 24rpx;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.step-desc {
  font-size: 26rpx;
  color: #555;
  line-height: 1.8;
  flex: 1;
  padding-top: 8rpx;
}

/* 底部栏 */
.bottom-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: #fff;
  padding: 16rpx 24rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20rpx;
  box-shadow: 0 -4rpx 16rpx rgba(0,0,0,0.08);
}
.qty-control {
  display: flex;
  align-items: center;
  gap: 20rpx;
}
.qty-btn {
  width: 60rpx;
  height: 60rpx;
  border-radius: 50%;
  border: 2rpx solid #e94560;
  display: flex;
  align-items: center;
  justify-content: center;
}
.qty-icon {
  font-size: 36rpx;
  color: #e94560;
  line-height: 1;
}
.qty-num {
  font-size: 32rpx;
  font-weight: 700;
  color: #333;
  min-width: 50rpx;
  text-align: center;
}
.add-cart-btn {
  flex: 1;
  background: linear-gradient(135deg, #e94560, #c23152);
  color: #fff;
  border-radius: 60rpx;
  height: 80rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10rpx;
  font-size: 28rpx;
  font-weight: 600;
}
.cart-icon { font-size: 32rpx; }

.loading, .error-state {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 80rpx;
  font-size: 28rpx;
  color: #aaa;
}
</style>
