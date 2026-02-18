import apiClient from '../lib/axios'
import type { ApiResponse } from '../types/api.types'
import type { AddToCartPayload, Cart, UpdateCartItemPayload } from '../types/cart.types'

export async function getCart(): Promise<ApiResponse<Cart>> {
  const { data } = await apiClient.get<ApiResponse<Cart>>('/cart')
  return data
}

export async function addItem(payload: AddToCartPayload): Promise<ApiResponse<Cart>> {
  const { data } = await apiClient.post<ApiResponse<Cart>>('/cart/items', payload)
  return data
}

export async function updateItemQuantity(
  itemId: string,
  payload: UpdateCartItemPayload,
): Promise<ApiResponse<Cart>> {
  const { data } = await apiClient.put<ApiResponse<Cart>>(`/cart/items/${itemId}`, payload)
  return data
}

export async function removeItem(itemId: string): Promise<ApiResponse<Cart>> {
  const { data } = await apiClient.delete<ApiResponse<Cart>>(`/cart/items/${itemId}`)
  return data
}

export async function clearCart(): Promise<void> {
  await apiClient.delete('/cart')
}
