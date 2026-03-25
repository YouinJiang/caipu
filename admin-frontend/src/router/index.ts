import { createRouter, createWebHistory } from 'vue-router'
import Layout from '@/components/Layout.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      component: Layout,
      children: [
        {
          path: '',
          name: 'Dashboard',
          component: () => import('@/views/Dashboard.vue'),
          meta: { title: '首页概览' }
        },
        {
          path: 'categories',
          name: 'Categories',
          component: () => import('@/views/Categories.vue'),
          meta: { title: '分类管理' }
        },
        {
          path: 'dishes',
          name: 'Dishes',
          component: () => import('@/views/Dishes.vue'),
          meta: { title: '菜品管理' }
        },
        {
          path: 'cart',
          name: 'Cart',
          component: () => import('@/views/CartView.vue'),
          meta: { title: '购物车' }
        }
      ]
    }
  ]
})

export default router
