<template>
  <div>
    <div class="page-header">
      <h2>菜品管理</h2>
      <el-button type="primary" :icon="Plus" @click="openDialog()">新增菜品</el-button>
    </div>

    <!-- 搜索栏 -->
    <div class="card" style="margin-bottom:16px;padding:16px 20px">
      <el-row :gutter="12">
        <el-col :span="8">
          <el-input v-model="searchName" placeholder="搜索菜品名称" :prefix-icon="Search" clearable @keyup.enter="loadData" />
        </el-col>
        <el-col :span="6">
          <el-select v-model="filterCategory" placeholder="按分类筛选" clearable style="width:100%">
            <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
          </el-select>
        </el-col>
        <el-col :span="4">
          <el-button type="primary" @click="loadData">搜索</el-button>
        </el-col>
      </el-row>
    </div>

    <!-- 菜品列表 -->
    <div class="card">
      <el-table :data="filteredDishes" style="width:100%" v-loading="loading">
        <el-table-column label="菜品" min-width="220">
          <template #default="{ row }">
            <div class="dish-cell">
              <el-image v-if="row.imageUrl" :src="row.imageUrl" style="width:56px;height:56px;border-radius:8px" fit="cover" />
              <div v-else class="dish-no-img">🍽️</div>
              <div>
                <div class="dish-name">{{ row.name }}</div>
                <div class="dish-desc">{{ row.description?.substring(0, 35) }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="分类" width="120">
          <template #default="{ row }">
            <el-tag size="small">{{ getCategoryName(row.categoryId) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="price" label="价格" width="100">
          <template #default="{ row }">
            <span class="price">¥{{ row.price }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="tags" label="标签" min-width="120">
          <template #default="{ row }">
            <template v-if="row.tags">
              <el-tag v-for="tag in row.tags.split(',')" :key="tag" size="small" type="info" style="margin:2px">{{ tag }}</el-tag>
            </template>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-switch v-model="row.isAvailable" @change="toggleAvailable(row)" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" text @click="openDialog(row)">编辑</el-button>
            <el-popconfirm title="确认删除该菜品？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button size="small" type="danger" text>删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑菜品' : '新增菜品'" width="680px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="90px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="菜品名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入菜品名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所属分类">
              <el-select v-model="form.categoryId" placeholder="选择分类" style="width:100%">
                <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="菜品描述">
          <el-input v-model="form.description" type="textarea" :rows="2" placeholder="简要描述这道菜品" />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="参考价格">
              <el-input-number v-model="form.price" :precision="2" :step="1" :min="0" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="标签">
              <el-input v-model="form.tags" placeholder="多个标签用逗号分隔" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="菜品图片">
          <el-upload
            class="upload-area"
            :action="uploadUrl"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload"
            accept="image/*"
          >
            <div class="upload-btn-area">
              <el-image v-if="form.imageUrl" :src="form.imageUrl" style="width:100px;height:100px;border-radius:8px" fit="cover" />
              <div v-else class="upload-placeholder">
                <el-icon size="28" color="#999"><Plus /></el-icon>
                <div style="margin-top:6px;font-size:12px;color:#999">点击上传图片</div>
              </div>
            </div>
          </el-upload>
          <el-input v-model="form.imageUrl" placeholder="或直接输入图片URL" style="margin-top:8px" />
        </el-form-item>
        <el-form-item label="食材清单">
          <el-input
            v-model="form.ingredients"
            type="textarea"
            :rows="3"
            placeholder='JSON格式，如：[{"name":"鸡蛋","amount":"2个"}]'
          />
        </el-form-item>
        <el-form-item label="制作步骤">
          <el-input
            v-model="form.steps"
            type="textarea"
            :rows="4"
            placeholder='JSON格式，如：[{"step":1,"desc":"打散鸡蛋"}]'
          />
        </el-form-item>
        <el-form-item label="上架状态">
          <el-switch v-model="form.isAvailable" active-text="已上架" inactive-text="已下架" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, reactive, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import { dishApi, type Dish } from '@/api/dish'
import { categoryApi, type Category } from '@/api/category'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const formRef = ref()
const dishes = ref<Dish[]>([])
const categories = ref<Category[]>([])
const searchName = ref('')
const filterCategory = ref<number | null>(null)

const uploadUrl = '/api/upload'

const form = reactive<Dish & { price?: number }>({
  name: '', description: '', price: undefined, imageUrl: '',
  categoryId: undefined, ingredients: '', steps: '', tags: '', isAvailable: true
})

const rules = {
  name: [{ required: true, message: '请输入菜品名称', trigger: 'blur' }]
}

const filteredDishes = computed(() => {
  let list = dishes.value
  if (searchName.value) {
    list = list.filter(d => d.name.includes(searchName.value))
  }
  if (filterCategory.value) {
    list = list.filter(d => d.categoryId === filterCategory.value)
  }
  return list
})

const getCategoryName = (id?: number) => {
  if (!id) return '未分类'
  const cat = categories.value.find(c => c.id === id)
  return cat ? cat.name : '未知'
}

const loadData = async () => {
  loading.value = true
  try {
    const [dishRes, catRes] = await Promise.all([
      dishApi.list() as any,
      categoryApi.list() as any
    ])
    dishes.value = dishRes.data || []
    categories.value = catRes.data || []
  } finally {
    loading.value = false
  }
}

const openDialog = (row?: Dish) => {
  if (row) {
    Object.assign(form, { ...row })
  } else {
    Object.assign(form, {
      id: undefined, name: '', description: '', price: undefined, imageUrl: '',
      categoryId: undefined, ingredients: '', steps: '', tags: '', isAvailable: true
    })
  }
  dialogVisible.value = true
}

const handleUploadSuccess = (res: any) => {
  if (res.code === 200) {
    form.imageUrl = res.data.url
    ElMessage.success('图片上传成功')
  }
}

const beforeUpload = (file: File) => {
  const isImage = file.type.startsWith('image/')
  if (!isImage) ElMessage.error('只能上传图片文件')
  return isImage
}

const toggleAvailable = async (row: Dish) => {
  try {
    await dishApi.update(row.id!, { ...row })
  } catch (e) {
    row.isAvailable = !row.isAvailable
  }
}

const handleSubmit = async () => {
  await formRef.value.validate()
  submitting.value = true
  try {
    if (form.id) {
      await dishApi.update(form.id, form)
      ElMessage.success('更新成功')
    } else {
      await dishApi.create(form)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

const handleDelete = async (id: number) => {
  await dishApi.delete(id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(loadData)
</script>

<style scoped>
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
.dish-name {
  font-weight: 500;
  font-size: 14px;
  color: #333;
}
.dish-desc {
  font-size: 12px;
  color: #999;
  margin-top: 3px;
}
.price {
  color: #e94560;
  font-weight: 600;
}
.upload-area {
  display: inline-block;
}
.upload-btn-area {
  width: 100px;
  height: 100px;
  border: 2px dashed #ddd;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: border-color 0.2s;
}
.upload-btn-area:hover {
  border-color: #409eff;
}
.upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
}
</style>
