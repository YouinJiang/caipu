<template>
  <div>
    <div class="page-header">
      <h2>购物车（实时共享）</h2>
      <el-popconfirm title="确认清空购物车？" @confirm="handleClear">
        <template #reference>
          <el-button type="danger" plain :disabled="!cartItems.length">清空购物车</el-button>
        </template>
      </el-popconfirm>
    </div>

    <div class="card">
      <div class="cart-summary" v-if="cartItems.length">
        <el-alert type="info" :closable="false" show-icon>
          共 <strong>{{ totalCount }}</strong> 种菜品，合计数量
          <strong>{{ totalQuantity }}</strong> 份，参考总价
          <strong style="color:#e94560">¥{{ totalPrice.toFixed(2) }}</strong>
        </el-alert>
      </div>

      <el-table :data="cartItems" style="width:100%" v-loading="loading" :border="false">
        <el-table-column label="菜品" min-width="220">
          <template #default="{ row }">
            <div class="dish-cell">
              <el-image v-if="row.dishImage" :src="row.dishImage" style="width:56px;height:56px;border-radius:8px" fit="cover" />
              <div v-else class="dish-no-img">🍽️</div>
              <span style="font-weight:500">{{ row.dishName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="单价" width="120">
          <template #default="{ row }">
            <span class="price">¥{{ row.dishPrice || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="数量" width="160">
          <template #default="{ row }">
            <el-input-number v-model="row.quantity" :min="1" :max="99" size="small" @change="(val) => handleUpdate(row.id, val)" />
          </template>
        </el-table-column>
        <el-table-column label="小计" width="120">
          <template #default="{ row }">
            <span class="price" v-if="row.dishPrice">¥{{ (row.dishPrice * row.quantity).toFixed(2) }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="添加时间" min-width="170">
          <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-popconfirm title="移除此项？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button type="danger" size="small" text>移除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && !cartItems.length" description="购物车空空如也" :image-size="120" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { cartApi } from '@/api/cart'

const loading = ref(false)
const cartItems = ref<any[]>([])

const totalCount = computed(() => cartItems.value.length)
const totalQuantity = computed(() => cartItems.value.reduce((sum, item) => sum + item.quantity, 0))
const totalPrice = computed(() =>
  cartItems.value.reduce((sum, item) => sum + (item.dishPrice || 0) * item.quantity, 0)
)

const loadData = async () => {
  loading.value = true
  try {
    const res = await cartApi.list() as any
    cartItems.value = res.data || []
  } finally {
    loading.value = false
  }
}

const handleUpdate = async (id: number, quantity: number) => {
  await cartApi.update(id, quantity)
}

const handleDelete = async (id: number) => {
  await cartApi.delete(id)
  ElMessage.success('已移除')
  loadData()
}

const handleClear = async () => {
  await cartApi.clear()
  ElMessage.success('购物车已清空')
  loadData()
}

const formatDate = (dateStr: string) => {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString('zh-CN')
}

onMounted(loadData)
</script>

<style scoped>
.cart-summary {
  margin-bottom: 16px;
}
.dish-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}
.dish-no-img {
  width: 56px;
  height: 56px;
  border-radius: 8px;
  background: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  flex-shrink: 0;
}
.price {
  color: #e94560;
  font-weight: 600;
}
</style>
