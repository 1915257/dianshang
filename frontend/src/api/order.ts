import apiClient from '../utils/api'

export interface Order {
  id: number
  orderNo: string
  userId: number
  totalAmount: number
  status: string
  statusText: string
  receiverName: string
  receiverPhone: string
  receiverAddress: string
  remark?: string
  createdAt: string
  updatedAt: string
  orderItems?: OrderItem[]
}

export interface OrderItem {
  id: number
  orderId: number
  productId: number
  productName: string
  productPrice: number
  quantity: number
  subtotal: number
}

export interface CreateOrderDTO {
  receiverName: string
  receiverPhone: string
  receiverAddress: string
  remark?: string
  orderItems: string
  totalAmount: number
}

export interface PageInfo<T> {
  list: T[]
  total: number
  pageNum: number
  pageSize: number
  pages: number
}

export const orderApi = {
  createOrder(data: CreateOrderDTO) {
    return apiClient.post<any, any>('/orders/create', data)
  },

  getUserOrders(params: {
    pageNum?: number
    pageSize?: number
    status?: string
  }) {
    return apiClient.get<any, any>('/orders/list', { params })
  },

  getOrderById(id: number) {
    return apiClient.get<any, any>(`/orders/${id}`)
  },

  cancelOrder(id: number) {
    return apiClient.put<any, any>(`/orders/${id}/cancel`)
  }
}