export interface Cart {
  cartId: string
  items: CartItem[]
  totalAmount: number
  totalItems: number
}

export interface CartItem {
  itemId: string
  productId: string
  productName: string
  productImageUrl: string | null
  unitPrice: number
  quantity: number
  subtotal: number
}

export interface AddToCartPayload {
  productId: string
  quantity: number
}

export interface UpdateCartItemPayload {
  quantity: number
}
