import { Link } from 'react-router-dom'
import { ShoppingCart } from 'lucide-react'
import { Spinner } from '@components/atoms/Spinner'
import { CartItemRow } from '@components/molecules/CartItemRow'
import { CartSummary } from '@components/organisms/CartSummary'
import { useCart, useUpdateCartItem, useRemoveCartItem, useClearCart } from '@hooks/useCart'
import { ROUTES } from '@config/routes'

export function CartPage() {
  const { data: cart, isLoading } = useCart()
  const updateItem = useUpdateCartItem()
  const removeItem = useRemoveCartItem()
  const clearCart = useClearCart()

  const isMutating = updateItem.isPending || removeItem.isPending

  function handleUpdateQuantity(itemId: string, quantity: number) {
    if (quantity < 1) return
    updateItem.mutate({ itemId, payload: { quantity } })
  }

  function handleRemove(itemId: string) {
    removeItem.mutate(itemId)
  }

  function handleClearCart() {
    clearCart.mutate()
  }

  if (isLoading) {
    return <Spinner size="lg" className="py-12" />
  }

  if (!cart || cart.items.length === 0) {
    return (
      <div className="flex flex-col items-center justify-center py-16 text-center">
        <ShoppingCart className="h-16 w-16 text-gray-300" />
        <h2 className="mt-4 text-xl font-semibold text-gray-900">Your cart is empty</h2>
        <p className="mt-2 text-sm text-gray-500">Browse our products and add items to your cart.</p>
        <Link
          to={ROUTES.PRODUCTS}
          className="mt-6 rounded-md bg-blue-600 px-6 py-2 text-sm font-medium text-white hover:bg-blue-700"
        >
          Continue Shopping
        </Link>
      </div>
    )
  }

  return (
    <div>
      <h1 className="text-2xl font-bold text-gray-900">Shopping Cart</h1>
      <div className="mt-6 grid grid-cols-1 gap-8 lg:grid-cols-3">
        <div className="lg:col-span-2">
          <div className="rounded-lg border border-gray-200 bg-white p-4">
            {cart.items.map((item) => (
              <CartItemRow
                key={item.itemId}
                item={item}
                onUpdateQuantity={handleUpdateQuantity}
                onRemove={handleRemove}
                isUpdating={isMutating}
              />
            ))}
          </div>
        </div>
        <div>
          <CartSummary
            cart={cart}
            onClearCart={handleClearCart}
            isClearing={clearCart.isPending}
          />
        </div>
      </div>
    </div>
  )
}
