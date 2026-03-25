import request from '@/utils/request'

export interface Category {
  id?: number
  name: string
  icon?: string
  sort: number
  createdAt?: string
}

export const categoryApi = {
  list: () => request.get('/admin/categories'),
  create: (data: Category) => request.post('/admin/categories', data),
  update: (id: number, data: Category) => request.put(`/admin/categories/${id}`, data),
  delete: (id: number) => request.delete(`/admin/categories/${id}`)
}
