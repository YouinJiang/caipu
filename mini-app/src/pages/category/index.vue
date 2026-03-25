<template>
  <view class="category-page">
    <view class="layout">
      <!-- 左侧分类列表 -->
      <scroll-view scroll-y class="left-panel">
        <view
          v-for="cat in categories"
          :key="cat.id"
          class="left-item"
          :class="{ active: activeCategoryId === cat.id }"
          @tap="selectCategory(cat.id)"
        >
          <text>{{ cat.name }}</text>
        </view>
      </scroll-view>

      <!-- 右侧菜品列表 -->
      <scroll-view scroll-y class="right-panel">
        <view class="right-header">{{ currentCategoryName }}</view>
        <view v-if="loading" class="loading">加载中...</view>
        <view v-else-if="!dishes.length" class="empty">
          <text>🍽️</text>
          <text style="font-size:26rpx;color:#aaa">暂无菜品</text>
        </view>
        <view
          v-for="dish in dishes"
          :key="dish.id"
          class="dish-row"
          @tap="goDetail(dish.id)"
        >
          <view class="dish-img-wrap">
            <image v-if="dish.imageUrl" :src="dish.imageUrl" class="dish-img" mode="aspectFill" />
            <view v-else class="dish-img-placeholder">🍽️</view>
          </view>
          <view class="dish-info">
            <text class="dish-name">{{ dish.name }}</text>
            <text class="dish-desc" v-if="dish.description">{{ dish.description }}</text>
            <view class="dish-row-footer">
              <text class="dish-price" v-if="dish.price">¥{{ dish.price }}</text>
              <view class="add-btn" @tap.stop="addToCart(dish)">
                <text class="add-icon">+</text>
              </view>
            </view>
          </view>
        </view>
      </scroll-view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import api from '@/utils/request'

const loading = ref(false)
const activeCategoryId = ref(0)
const categories = ref<any[]>([])
const dishes = ref<any[]>([])

const currentCategoryName = computed(() => {
  const cat = categories.value.find(c => c.id === activeCategoryId.value)
  return cat ? cat.name : '全部'
})

const loadCategories = async () => {
  try {
    const data = await api.getCategories() as any[]
    categories.value = data || []
    if (categories.value.length > 0) {
      activeCategoryId.value = categories.value[0].id
      loadDishes()
    }
  } catch (e) {}
}

const loadDishes = async () => {
  loading.value = true
  try {
    const data = await api.getDishes({ categoryId: activeCategoryId.value }) as any[]
    dishes.value = data || []
  } finally {
    loading.value = false
  }
}

const selectCategory = (id: number) => {
  activeCategoryId.value = id
  loadDishes()
}

const goDetail = (id: number) => {
  uni.navigateTo({ url: `/pages/dish/detail?id=${id}` })
}

const addToCart = async (dish: any) => {
  try {
    await api.addToCart(dish.id)
    uni.showToast({ title: '已加入购物车', icon: 'success', duration: 1000 })
  } catch (e) {}
}

onMounted(loadCategories)
</script>

<style scoped>
.category-page {
  height: 100vh;
  background: #f5f5f5;
}
.layout {
  display: flex;
  height: 100%;
}
/* 左侧 */
.left-panel {
  width: 180rpx;
  background: #fff;
  height: 100%;
  flex-shrink: 0;
}
.left-item {
  padding: 30rpx 16rpx;
  font-size: 26rpx;
  color: #555;
  text-align: center;
  border-left: 4rpx solid transparent;
  transition: all 0.2s;
}
.left-item.active {
  color: #e94560;
  font-weight: 600;
  border-left-color: #e94560;
  background: #fff8f9;
}
/* 右侧 */
.right-panel {
  flex: 1;
  height: 100%;
  padding: 0 16rpx;
}
.right-header {
  font-size: 32rpx;
  font-weight: 700;
  color: #222;
  padding: 24rpx 8rpx 16rpx;
}
.loading, .empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12rpx;
  padding: 60rpx 0;
  font-size: 60rpx;
  color: #ccc;
}
.dish-row {
  display: flex;
  background: #fff;
  border-radius: 12rpx;
  overflow: hidden;
  margin-bottom: 16rpx;
  box-shadow: 0 2rpx 10rpx rgba(0,0,0,0.05);
  gap: 16rpx;
  padding: 16rpx;
  align-items: center;
}
.dish-img-wrap {
  width: 120rpx;
  height: 120rpx;
  border-radius: 10rpx;
  overflow: hidden;
  flex-shrink: 0;
}
.dish-img {
  width: 100%;
  height: 100%;
}
.dish-img-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fef3f0;
  font-size: 48rpx;
}
.dish-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 6rpx;
}
.dish-name {
  font-size: 28rpx;
  font-weight: 600;
  color: #222;
}
.dish-desc {
  font-size: 22rpx;
  color: #aaa;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}
.dish-row-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 8rpx;
}
.dish-price {
  font-size: 28rpx;
  font-weight: 700;
  color: #e94560;
}
.add-btn {
  width: 48rpx;
  height: 48rpx;
  border-radius: 50%;
  background: #e94560;
  display: flex;
  align-items: center;
  justify-content: center;
}
.add-icon {
  color: #fff;
  font-size: 32rpx;
  line-height: 1;
}
</style>
