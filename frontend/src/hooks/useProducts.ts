import { useQuery, useInfiniteQuery } from '@tanstack/react-query'
import * as productService from '@services/productService'
import type { ProductSearchParams } from '@app-types/product.types'

export function useProducts(params?: ProductSearchParams) {
  return useQuery({
    queryKey: ['products', params],
    queryFn: () => productService.getProducts(params),
    select: (response) => response.data,
  })
}

export function useProductBySlug(slug: string) {
  return useQuery({
    queryKey: ['product', slug],
    queryFn: () => productService.getProductBySlug(slug),
    select: (response) => response.data,
    enabled: !!slug,
  })
}

export function useProductsByCategory(slug: string, page = 0, size = 20) {
  return useQuery({
    queryKey: ['products', 'category', slug, page, size],
    queryFn: () => productService.getProductsByCategory(slug, page, size),
    select: (response) => response.data,
    enabled: !!slug,
  })
}

export function useProductSearch(query: string, page = 0, size = 20) {
  return useQuery({
    queryKey: ['products', 'search', query, page, size],
    queryFn: () => productService.searchProducts(query, page, size),
    select: (response) => response.data,
    enabled: query.length > 0,
  })
}

const INFINITE_PAGE_SIZE = 12

export function useInfiniteProducts(params?: Omit<ProductSearchParams, 'page' | 'size'>, enabled = true) {
  return useInfiniteQuery({
    queryKey: ['products', 'infinite', params],
    queryFn: ({ pageParam = 0 }) =>
      productService.getProducts({ ...params, page: pageParam, size: INFINITE_PAGE_SIZE }),
    initialPageParam: 0,
    getNextPageParam: (lastPage) => {
      const data = lastPage.data
      return data.last ? undefined : data.page + 1
    },
    select: (data) => ({
      products: data.pages.flatMap((page) => page.data.content),
      totalElements: data.pages[0]?.data.totalElements ?? 0,
    }),
    enabled,
  })
}

export function useInfiniteProductsByCategory(slug: string) {
  return useInfiniteQuery({
    queryKey: ['products', 'infinite', 'category', slug],
    queryFn: ({ pageParam = 0 }) =>
      productService.getProductsByCategory(slug, pageParam, INFINITE_PAGE_SIZE),
    initialPageParam: 0,
    getNextPageParam: (lastPage) => {
      const data = lastPage.data
      return data.last ? undefined : data.page + 1
    },
    select: (data) => ({
      products: data.pages.flatMap((page) => page.data.content),
      totalElements: data.pages[0]?.data.totalElements ?? 0,
    }),
    enabled: !!slug,
  })
}
