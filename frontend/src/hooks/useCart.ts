import { useEffect } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import * as cartService from '@services/cartService'
import { useCartStore } from '@store/cartStore'
import { useAuthStore } from '@store/authStore'
import type { AddToCartPayload, UpdateCartItemPayload } from '@app-types/cart.types'

const CART_KEY = ['cart']

export function useCart() {
  const isAuthenticated = useAuthStore((s) => s.isAuthenticated)
  const setCart = useCartStore((s) => s.setCart)

  const query = useQuery({
    queryKey: CART_KEY,
    queryFn: async () => {
      const response = await cartService.getCart()
      return response.data
    },
    enabled: isAuthenticated,
  })

  useEffect(() => {
    if (query.data) {
      setCart(query.data)
    }
  }, [query.data, setCart])

  return query
}

export function useAddToCart() {
  const queryClient = useQueryClient()

  return useMutation({
    mutationFn: (payload: AddToCartPayload) => cartService.addItem(payload),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: CART_KEY })
    },
  })
}

export function useUpdateCartItem() {
  const queryClient = useQueryClient()

  return useMutation({
    mutationFn: ({ itemId, payload }: { itemId: string; payload: UpdateCartItemPayload }) =>
      cartService.updateItemQuantity(itemId, payload),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: CART_KEY })
    },
  })
}

export function useRemoveCartItem() {
  const queryClient = useQueryClient()

  return useMutation({
    mutationFn: (itemId: string) => cartService.removeItem(itemId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: CART_KEY })
    },
  })
}

export function useClearCart() {
  const queryClient = useQueryClient()
  const clearCartStore = useCartStore((s) => s.clearCart)

  return useMutation({
    mutationFn: () => cartService.clearCart(),
    onSuccess: () => {
      clearCartStore()
      queryClient.invalidateQueries({ queryKey: CART_KEY })
    },
  })
}
