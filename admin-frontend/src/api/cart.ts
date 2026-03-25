import request from '@/utils/request'

export const cartApi = {
  list: () => request.get('/cart'),
  add: (dishId: number, quantity: number) => request.post('/cart', { dishId, quantity }),
  update: (id: number, quantity: number) => request.put(`/cart/${id}`, { quantity }),
  delete: (id: number) => request.delete(`/cart/${id}`),
  clear: () => request.delete('/cart/clear')
}
