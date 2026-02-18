import apiClient from '../lib/axios'
import type { ApiResponse, PaginatedResponse } from '../types/api.types'
import type { Order, PlaceOrderPayload } from '../types/order.types'
import { PAGINATION } from '../config/constants'

export async function placeOrder(payload: PlaceOrderPayload): Promise<ApiResponse<Order>> {
  const { data } = await apiClient.post<ApiResponse<Order>>('/orders', payload)
  return data
}

export async function getOrders(
  page: number = PAGINATION.DEFAULT_PAGE,
  size: number = PAGINATION.DEFAULT_SIZE,
): Promise<PaginatedResponse<Order>> {
  const { data } = await apiClient.get<PaginatedResponse<Order>>('/orders', {
    params: { page, size },
  })
  return data
}

export async function getOrderById(id: string): Promise<ApiResponse<Order>> {
  const { data } = await apiClient.get<ApiResponse<Order>>(`/orders/${id}`)
  return data
}

export async function cancelOrder(id: string): Promise<ApiResponse<Order>> {
  const { data } = await apiClient.put<ApiResponse<Order>>(`/orders/${id}/cancel`)
  return data
}
