import { create } from 'zustand'
import type { Cart } from '../types/cart.types'

interface CartState {
  cart: Cart | null
  isLoading: boolean
}

interface CartActions {
  setCart: (cart: Cart) => void
  clearCart: () => void
  setLoading: (isLoading: boolean) => void
}

type CartStore = CartState & CartActions

export const useCartStore = create<CartStore>((set) => ({
  cart: null,
  isLoading: false,

  setCart: (cart) => {
    set({ cart })
  },

  clearCart: () => {
    set({ cart: null })
  },

  setLoading: (isLoading) => {
    set({ isLoading })
  },
}))
