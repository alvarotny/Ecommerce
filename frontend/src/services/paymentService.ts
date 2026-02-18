import apiClient from '../lib/axios'
import type { ApiResponse } from '../types/api.types'
import type { Payment, ProcessPaymentPayload } from '../types/payment.types'

export async function processPayment(payload: ProcessPaymentPayload): Promise<ApiResponse<Payment>> {
  const { data } = await apiClient.post<ApiResponse<Payment>>('/payments', payload)
  return data
}

export async function getPaymentByOrder(orderId: string): Promise<ApiResponse<Payment>> {
  const { data } = await apiClient.get<ApiResponse<Payment>>(`/payments/order/${orderId}`)
  return data
}
