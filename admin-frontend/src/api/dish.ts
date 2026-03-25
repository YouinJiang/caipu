import request from '@/utils/request'

export interface Dish {
  id?: number
  categoryId?: number
  name: string
  description?: string
  price?: number
  imageUrl?: string
  ingredients?: string
  steps?: string
  tags?: string
  isAvailable?: boolean
  createdAt?: string
  updatedAt?: string
}

export const dishApi = {
  list: () => request.get('/admin/dishes'),
  detail: (id: number) => request.get(`/admin/dishes/${id}`),
  create: (data: Dish) => request.post('/admin/dishes', data),
  update: (id: number, data: Dish) => request.put(`/admin/dishes/${id}`, data),
  delete: (id: number) => request.delete(`/admin/dishes/${id}`)
}
