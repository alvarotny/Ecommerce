export interface Order {
  id: string
  status: OrderStatus
  items: OrderItem[]
  totalAmount: number
  shippingAddress: ShippingAddress
  createdAt: string
  updatedAt: string
}

export type OrderStatus = 'PENDING' | 'CONFIRMED' | 'PAID' | 'SHIPPED' | 'DELIVERED' | 'CANCELLED'

export interface OrderItem {
  id: string
  productId: string
  productName: string
  unitPrice: number
  quantity: number
  subtotal: number
}

export interface ShippingAddress {
  street: string
  city: string
  state: string
  zipCode: string
  country: string
}

export interface PlaceOrderPayload {
  shippingStreet: string
  shippingCity: string
  shippingState: string
  shippingZipCode: string
  shippingCountry: string
}
