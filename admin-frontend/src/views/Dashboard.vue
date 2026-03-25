<template>
  <div class="dashboard">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <div class="stat-card stat-card--primary">
          <div class="stat-icon"><el-icon size="32"><Grid /></el-icon></div>
          <div class="stat-info">
            <div class="stat-num">{{ stats.categoryCount }}</div>
            <div class="stat-label">菜品分类</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card stat-card--success">
          <div class="stat-icon"><el-icon size="32"><Food /></el-icon></div>
          <div class="stat-info">
            <div class="stat-num">{{ stats.dishCount }}</div>
            <div class="stat-label">菜品总数</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card stat-card--warning">
          <div class="stat-icon"><el-icon size="32"><View /></el-icon></div>
          <div class="stat-info">
            <div class="stat-num">{{ stats.availableCount }}</div>
            <div class="stat-label">已上架菜品</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card stat-card--danger">
          <div class="stat-icon"><el-icon size="32"><ShoppingCart /></el-icon></div>
          <div class="stat-info">
            <div class="stat-num">{{ stats.cartCount }}</div>
            <div class="stat-label">购物车总数量</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 最新菜品 -->
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="16">
        <div class="card">
          <div class="card-header">
            <h3>最新菜品</h3>
            <el-button text type="primary" @click="$router.push('/dishes')">查看全部</el-button>
          </div>
          <el-table :data="recentDishes" style="width: 100%" :border="false">
            <el-table-column label="菜品" min-width="200">
              <template #default="{ row }">
                <div class="dish-cell">
                  <el-image
                    v-if="row.imageUrl"
                    :src="row.imageUrl"
                    style="width:48px;height:48px;border-radius:8px;object-fit:cover;flex-shrink:0"
                    fit="cover"
                  />
                  <div v-else class="dish-no-img">🍽️</div>
                  <div class="dish-cell-info">
                    <div class="dish-cell-name">{{ row.name }}</div>
                    <div class="dish-cell-desc">{{ row.description?.substring(0, 30) }}...</div>
                  </div>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="price" label="价格" width="100">
              <template #default="{ row }">
                <span class="price">¥{{ row.price }}</span>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.isAvailable ? 'success' : 'danger'" size="small">
                  {{ row.isAvailable ? '已上架' : '已下架' }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="card">
          <div class="card-header">
            <h3>分类概览</h3>
            <el-button text type="primary" @click="$router.push('/categories')">管理</el-button>
          </div>
          <div class="category-list">
            <div v-for="cat in categories" :key="cat.id" class="category-item">
              <span class="cat-name">{{ cat.name }}</span>
              <el-tag size="small" type="info">排序 {{ cat.sort }}</el-tag>
            </div>
            <el-empty v-if="!categories.length" description="暂无分类" :image-size="60" />
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { categoryApi } from '@/api/category'
import { dishApi } from '@/api/dish'
import { cartApi } from '@/api/cart'

const stats = ref({ categoryCount: 0, dishCount: 0, availableCount: 0, cartCount: 0 })
const recentDishes = ref<any[]>([])
const categories = ref<any[]>([])

onMounted(async () => {
  try {
    const [catRes, dishRes, cartRes] = await Promise.all([
      categoryApi.list() as any,
      dishApi.list() as any,
      cartApi.list() as any
    ])
    categories.value = catRes.data || []
    const dishes = dishRes.data || []
    const cartItems = cartRes.data || []

    stats.value.categoryCount = categories.value.length
    stats.value.dishCount = dishes.length
    stats.value.availableCount = dishes.filter((d: any) => d.isAvailable).length
    stats.value.cartCount = cartItems.reduce((sum: number, item: any) => sum + item.quantity, 0)
    recentDishes.value = dishes.slice(0, 5)
  } catch (e) {
    // ignore
  }
})
</script>

<style scoped>
.stats-row {
  margin-bottom: 4px;
}

.stat-card {
  border-radius: 12px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 20px;
  color: #fff;
}

.stat-card--primary { background: linear-gradient(135deg, #667eea, #764ba2); }
.stat-card--success { background: linear-gradient(135deg, #43e97b, #38f9d7); }
.stat-card--warning { background: linear-gradient(135deg, #f7971e, #ffd200); }
.stat-card--danger  { background: linear-gradient(135deg, #e94560, #c23152); }

.stat-icon {
  opacity: 0.9;
}

.stat-num {
  font-size: 32px;
  font-weight: 700;
  line-height: 1;
}

.stat-label {
  font-size: 13px;
  opacity: 0.85;
  margin-top: 4px;
}

.card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.card-header h3 {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a2e;
}

.dish-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.dish-no-img {
  width: 48px;
  height: 48px;
  border-radius: 8px;
  background: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex-shrink: 0;
}

.dish-cell-name {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

.dish-cell-desc {
  font-size: 12px;
  color: #999;
  margin-top: 2px;
}

.price {
  color: #e94560;
  font-weight: 600;
}

.category-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.category-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 14px;
  background: #f8f9fa;
  border-radius: 8px;
}

.cat-name {
  font-size: 14px;
  color: #444;
}
</style>
