import { Link } from 'react-router-dom'
import { PriceDisplay } from '@components/molecules/PriceDisplay'
import { ROUTES } from '@config/routes'
import type { Cart } from '@app-types/cart.types'

interface CartSummaryProps {
  cart: Cart
  onClearCart: () => void
  isClearing: boolean
}

export function CartSummary({ cart, onClearCart, isClearing }: CartSummaryProps) {
  return (
    <div className="rounded-lg border border-gray-200 bg-gray-50 p-6">
      <h3 className="text-lg font-semibold text-gray-900">Order Summary</h3>

      <div className="mt-4 space-y-2">
        <div className="flex justify-between text-sm text-gray-600">
          <span>Items ({cart.totalItems})</span>
          <PriceDisplay amount={cart.totalAmount} size="sm" />
        </div>
        <div className="flex justify-between text-sm text-gray-600">
          <span>Shipping</span>
          <span className="text-green-600 font-medium">Free</span>
        </div>
      </div>

      <div className="mt-4 border-t border-gray-200 pt-4">
        <div className="flex justify-between text-base font-semibold text-gray-900">
          <span>Total</span>
          <PriceDisplay amount={cart.totalAmount} size="md" />
        </div>
      </div>

      <Link
        to={ROUTES.CHECKOUT}
        className="mt-6 block w-full rounded-md bg-blue-600 px-4 py-3 text-center text-sm font-medium text-white transition-colors hover:bg-blue-700"
      >
        Proceed to Checkout
      </Link>

      <button
        onClick={onClearCart}
        disabled={isClearing}
        className="mt-3 w-full rounded-md border border-gray-300 px-4 py-2 text-sm font-medium text-gray-700 transition-colors hover:bg-gray-100 disabled:opacity-50"
      >
        Clear Cart
      </button>
    </div>
  )
}
