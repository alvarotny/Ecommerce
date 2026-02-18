import apiClient from '../lib/axios'
import type { ApiResponse } from '../types/api.types'
import type { Category, CategoryTree } from '../types/category.types'

export async function getCategories(): Promise<ApiResponse<Category[]>> {
  const { data } = await apiClient.get<ApiResponse<Category[]>>('/categories')
  return data
}

export async function getCategoryTree(): Promise<ApiResponse<CategoryTree[]>> {
  const { data } = await apiClient.get<ApiResponse<CategoryTree[]>>('/categories/tree')
  return data
}

export async function getCategoryBySlug(slug: string): Promise<ApiResponse<Category>> {
  const { data } = await apiClient.get<ApiResponse<Category>>(`/categories/${slug}`)
  return data
}
