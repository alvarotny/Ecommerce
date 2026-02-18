import apiClient from '../lib/axios'
import type { ApiResponse, PaginatedResponse } from '../types/api.types'
import type { Product, ProductSearchParams } from '../types/product.types'
import { PAGINATION } from '../config/constants'

export async function getProducts(params?: ProductSearchParams): Promise<PaginatedResponse<Product>> {
  const { data } = await apiClient.get<PaginatedResponse<Product>>('/products', { params })
  return data
}

export async function getProductBySlug(slug: string): Promise<ApiResponse<Product>> {
  const { data } = await apiClient.get<ApiResponse<Product>>(`/products/${slug}`)
  return data
}

export async function getProductsByCategory(
  slug: string,
  page: number = PAGINATION.DEFAULT_PAGE,
  size: number = PAGINATION.DEFAULT_SIZE,
): Promise<PaginatedResponse<Product>> {
  const { data } = await apiClient.get<PaginatedResponse<Product>>(`/categories/${slug}/products`, {
    params: { page, size },
  })
  return data
}

export async function importFromMercadoLibre(
  mlId: string,
  categoryId: string,
): Promise<ApiResponse<Product>> {
  const { data } = await apiClient.post<ApiResponse<Product>>(
    '/admin/products/import/mercadolibre',
    { mlId, categoryId },
  )
  return data
}

export async function searchProducts(
  query: string,
  page: number = PAGINATION.DEFAULT_PAGE,
  size: number = PAGINATION.DEFAULT_SIZE,
): Promise<PaginatedResponse<Product>> {
  const { data } = await apiClient.get<PaginatedResponse<Product>>('/products/search', {
    params: { query, page, size },
  })
  return data
}
