import { useQuery } from '@tanstack/react-query'
import * as categoryService from '@services/categoryService'

export function useCategories() {
  return useQuery({
    queryKey: ['categories'],
    queryFn: () => categoryService.getCategories(),
    select: (response) => response.data,
  })
}

export function useCategoryTree() {
  return useQuery({
    queryKey: ['categories', 'tree'],
    queryFn: () => categoryService.getCategoryTree(),
    select: (response) => response.data,
  })
}
