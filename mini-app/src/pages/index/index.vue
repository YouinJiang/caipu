<template>
  <view class="home">
    <!-- 搜索栏 -->
    <view class="search-bar">
      <view class="search-input-wrap" @tap="focusSearch">
        <text class="search-icon">🔍</text>
        <input
          v-model="searchKeyword"
          class="search-input"
          placeholder="搜索菜品名称..."
          placeholder-style="color:#bbb"
          @confirm="doSearch"
          confirm-type="search"
        />
        <text v-if="searchKeyword" class="search-clear" @tap="clearSearch">✕</text>
      </view>
    </view>

    <!-- 分类横向滚动 -->
    <scroll-view scroll-x class="category-scroll" :scroll-with-animation="true">
      <view class="category-list">
        <view
          class="category-tag"
          :class="{ active: activeCategoryId === 0 }"
          @tap="selectCategory(0)"
        >全部</view>
        <view
          v-for="cat in categories"
          :key="cat.id"
          class="category-tag"
          :class="{ active: activeCategoryId === cat.id }"
          @tap="selectCategory(cat.id)"
        >{{ cat.name }}</view>
      </view>
    </scroll-view>

    <!-- 菜品网格 -->
    <view class="section-title" v-if="!searchKeyword">
      {{ activeCategoryId === 0 ? '🍴 全部菜品' : '📂 ' + currentCategoryName }}
    </view>
    <view class="section-title" v-else>搜索"{{ searchKeyword }}"的结果</view>

    <view class="dish-grid" v-if="dishes.length">
      <view
        class="dish-card"
        v-for="dish in dishes"
        :key="dish.id"
        @tap="goDetail(dish.id)"
      >
        <view class="dish-img-wrap">
          <image
            v-if="dish.imageUrl"
            :src="dish.imageUrl"
            class="dish-img"
            mode="aspectFill"
          />
          <view v-else class="dish-img-placeholder">🍽️</view>
          <view class="dish-tags" v-if="dish.tags">
            <text class="dish-tag">{{ dish.tags.split(',')[0] }}</text>
          </view>
        </view>
        <view class="dish-info">
          <text class="dish-name">{{ dish.name }}</text>
          <text class="dish-desc" v-if="dish.description">{{ dish.description }}</text>
          <view class="dish-footer">
            <text class="dish-price" v-if="dish.price">¥{{ dish.price }}</text>
            <text class="dish-price-free" v-else>免费</text>
            <view class="add-btn" @tap.stop="addToCart(dish)">
              <text class="add-icon">+</text>
            </view>
          </view>
        </view>
      </view>
    </view>

    <view class="empty-state" v-else-if="!loading">
      <text class="empty-icon">🍜</text>
      <text class="empty-text">暂无菜品</text>
    </view>

    <!-- 加载中 -->
    <view class="loading" v-if="loading">
      <text>加载中...</text>
    </view>

    <!-- 购物车悬浮按钮 -->
    <view class="cart-float" @tap="goCart" v-if="cartCount > 0">
      <text class="cart-float-icon">🛒</text>
      <view class="cart-badge">{{ cartCount }}</view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import api from '@/utils/request'

const loading = ref(false)
const searchKeyword = ref('')
const activeCategoryId = ref(0)
const categories = ref<any[]>([])
const dishes = ref<any[]>([])
const cartCount = ref(0)

const currentCategoryName = computed(() => {
  const cat = categories.value.find(c => c.id === activeCategoryId.value)
  return cat ? cat.name : '全部'
})

const loadCategories = async () => {
  try {
    const data = await api.getCategories() as any[]
    categories.value = data || []
  } catch (e) {}
}

const loadDishes = async () => {
  loading.value = true
  try {
    const params: any = {}
    if (activeCategoryId.value) params.categoryId = activeCategoryId.value
    if (searchKeyword.value) params.keyword = searchKeyword.value
    const data = await api.getDishes(params) as any[]
    dishes.value = data || []
  } finally {
    loading.value = false
  }
}

const loadCartCount = async () => {
  try {
    const data = await api.getCart() as any[]
    cartCount.value = (data || []).reduce((sum: number, item: any) => sum + item.quantity, 0)
  } catch (e) {}
}

const selectCategory = (id: number) => {
  activeCategoryId.value = id
  searchKeyword.value = ''
  loadDishes()
}

const doSearch = () => {
  activeCategoryId.value = 0
  loadDishes()
}

const clearSearch = () => {
  searchKeyword.value = ''
  loadDishes()
}

const goDetail = (id: number) => {
  uni.navigateTo({ url: `/pages/dish/detail?id=${id}` })
}

const goCart = () => {
  uni.switchTab({ url: '/pages/cart/index' })
}

const addToCart = async (dish: any) => {
  try {
    await api.addToCart(dish.id)
    uni.showToast({ title: '已加入购物车', icon: 'success', duration: 1000 })
    loadCartCount()
  } catch (e) {}
}

onMounted(async () => {
  await Promise.all([loadCategories(), loadDishes(), loadCartCount()])
})
</script>

<style scoped>
.home {
  background: #f5f5f5;
  min-height: 100vh;
  padding-bottom: 30rpx;
}

/* 搜索栏 */
.search-bar {
  background: linear-gradient(135deg, #e94560, #c23152);
  padding: 20rpx 24rpx 28rpx;
}
.search-input-wrap {
  display: flex;
  align-items: center;
  background: #fff;
  border-radius: 40rpx;
  padding: 12rpx 20rpx;
  gap: 10rpx;
}
.search-icon { font-size: 28rpx; }
.search-input {
  flex: 1;
  font-size: 28rpx;
  color: #333;
  background: transparent;
}
.search-clear {
  font-size: 26rpx;
  color: #bbb;
  padding: 0 4rpx;
}

/* 分类 */
.category-scroll {
  background: #fff;
  padding: 16rpx 0;
  white-space: nowrap;
}
.category-list {
  display: flex;
  padding: 0 20rpx;
  gap: 16rpx;
  white-space: nowrap;
}
.category-tag {
  display: inline-flex;
  align-items: center;
  padding: 10rpx 28rpx;
  border-radius: 32rpx;
  background: #f5f5f5;
  color: #666;
  font-size: 26rpx;
  white-space: nowrap;
  flex-shrink: 0;
}
.category-tag.active {
  background: #e94560;
  color: #fff;
  font-weight: 600;
}

/* 标题 */
.section-title {
  padding: 24rpx 24rpx 12rpx;
  font-size: 30rpx;
  font-weight: 700;
  color: #222;
}

/* 网格 */
.dish-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16rpx;
  padding: 0 16rpx;
}

.dish-card {
  background: #fff;
  border-radius: 16rpx;
  overflow: hidden;
  box-shadow: 0 2rpx 16rpx rgba(0,0,0,0.06);
}

.dish-img-wrap {
  position: relative;
  width: 100%;
  height: 220rpx;
  background: #f8f8f8;
}
.dish-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.dish-img-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 64rpx;
  background: #fef3f0;
}
.dish-tags {
  position: absolute;
  top: 12rpx;
  left: 12rpx;
}
.dish-tag {
  background: rgba(233, 69, 96, 0.85);
  color: #fff;
  font-size: 20rpx;
  padding: 4rpx 12rpx;
  border-radius: 20rpx;
}

.dish-info {
  padding: 16rpx;
}
.dish-name {
  font-size: 28rpx;
  font-weight: 600;
  color: #222;
  display: block;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.dish-desc {
  font-size: 22rpx;
  color: #999;
  display: block;
  margin-top: 6rpx;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.dish-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 14rpx;
}
.dish-price {
  font-size: 30rpx;
  font-weight: 700;
  color: #e94560;
}
.dish-price-free {
  font-size: 24rpx;
  color: #43c09c;
}
.add-btn {
  width: 52rpx;
  height: 52rpx;
  border-radius: 50%;
  background: #e94560;
  display: flex;
  align-items: center;
  justify-content: center;
}
.add-icon {
  color: #fff;
  font-size: 36rpx;
  font-weight: 300;
  line-height: 1;
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 80rpx 0;
  gap: 16rpx;
}
.empty-icon { font-size: 100rpx; }
.empty-text { font-size: 28rpx; color: #999; }

/* 加载 */
.loading {
  text-align: center;
  padding: 40rpx;
  color: #999;
  font-size: 26rpx;
}

/* 购物车悬浮 */
.cart-float {
  position: fixed;
  right: 32rpx;
  bottom: 120rpx;
  width: 100rpx;
  height: 100rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #e94560, #c23152);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 6rpx 24rpx rgba(233,69,96,0.4);
  z-index: 100;
}
.cart-float-icon { font-size: 42rpx; }
.cart-badge {
  position: absolute;
  top: -4rpx;
  right: -4rpx;
  background: #ff4d4f;
  color: #fff;
  font-size: 20rpx;
  min-width: 36rpx;
  height: 36rpx;
  border-radius: 18rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 6rpx;
  border: 2rpx solid #fff;
}
</style>
