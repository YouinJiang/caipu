// API 基础地址，生产环境请修改
// 部署时修改此处为实际后端地址
const BASE_URL = 'http://localhost:8080/api'

interface RequestOptions {
  method?: 'GET' | 'POST' | 'PUT' | 'DELETE'
  data?: any
}

function request<T = any>(url: string, options: RequestOptions = {}): Promise<T> {
  return new Promise((resolve, reject) => {
    uni.request({
      url: BASE_URL + url,
      method: options.method || 'GET',
      data: options.data,
      header: { 'Content-Type': 'application/json' },
      success: (res: any) => {
        const data = res.data as any
        if (data.code === 200) {
          resolve(data.data)
        } else {
          uni.showToast({ title: data.message || '请求失败', icon: 'none' })
          reject(new Error(data.message))
        }
      },
      fail: (err: any) => {
        uni.showToast({ title: '网络错误', icon: 'none' })
        reject(err)
      }
    })
  })
}

export const api = {
  // 分类
  getCategories: () => request('/categories'),
  // 菜品
  getDishes: (params?: { categoryId?: number; keyword?: string }) => {
    const query = params
      ? '?' + Object.entries(params).filter(([, v]) => v !== undefined && v !== '').map(([k, v]) => `${k}=${v}`).join('&')
      : ''
    return request('/dishes' + query)
  },
  getDish: (id: number) => request(`/dishes/${id}`),
  // 购物车
  getCart: () => request('/cart'),
  addToCart: (dishId: number, quantity = 1) =>
    request('/cart', { method: 'POST', data: { dishId, quantity } }),
  updateCart: (id: number, quantity: number) =>
    request(`/cart/${id}`, { method: 'PUT', data: { quantity } }),
  deleteCart: (id: number) => request(`/cart/${id}`, { method: 'DELETE' }),
  clearCart: () => request('/cart/clear', { method: 'DELETE' })
}

export default api
