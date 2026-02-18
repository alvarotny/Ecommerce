import { useParams, Link } from 'react-router-dom'
import { CheckCircle } from 'lucide-react'
import { Spinner } from '@components/atoms/Spinner'
import { PriceDisplay } from '@components/molecules/PriceDisplay'
import { Badge } from '@components/atoms/Badge'
import { useQuery } from '@tanstack/react-query'
import * as orderService from '@services/orderService'
import { ROUTES } from '@config/routes'

export function OrderConfirmationPage() {
  const { orderId } = useParams<{ orderId: string }>()

  const { data: order, isLoading } = useQuery({
    queryKey: ['order', orderId],
    queryFn: () => orderService.getOrderById(orderId!),
    select: (response) => response.data,
    enabled: !!orderId,
  })

  if (isLoading) {
    return <Spinner size="lg" className="py-20" />
  }

  return (
    <div className="mx-auto max-w-2xl text-center">
      <CheckCircle className="mx-auto h-16 w-16 text-green-500" />
      <h1 className="mt-4 text-3xl font-bold text-gray-900">Order Confirmed!</h1>
      <p className="mt-2 text-gray-600">
        Thank you for your purchase. Your order has been placed successfully.
      </p>

      {order && (
        <div className="mt-8 rounded-lg border border-gray-200 bg-white p-6 text-left">
          <div className="flex items-center justify-between border-b border-gray-100 pb-4">
            <div>
              <p className="text-sm text-gray-500">Order ID</p>
              <p className="font-mono text-sm font-medium text-gray-900">{order.id}</p>
            </div>
            <Badge variant="success">{order.status}</Badge>
          </div>

          <div className="mt-4 divide-y divide-gray-100">
            {order.items.map((item) => (
              <div key={item.id} className="flex justify-between py-3 text-sm">
                <div>
                  <p className="font-medium text-gray-900">{item.productName}</p>
                  <p className="text-gray-500">Qty: {item.quantity}</p>
                </div>
                <PriceDisplay amount={item.subtotal} size="sm" />
              </div>
            ))}
          </div>

          <div className="mt-4 border-t border-gray-200 pt-4">
            <div className="flex justify-between text-base font-semibold text-gray-900">
              <span>Total</span>
              <PriceDisplay amount={order.totalAmount} size="md" />
            </div>
          </div>

          {order.shippingAddress && (
            <div className="mt-4 border-t border-gray-200 pt-4">
              <p className="text-sm font-medium text-gray-900">Shipping to</p>
              <p className="mt-1 text-sm text-gray-600">
                {order.shippingAddress.street}, {order.shippingAddress.city},{' '}
                {order.shippingAddress.state} {order.shippingAddress.zipCode},{' '}
                {order.shippingAddress.country}
              </p>
            </div>
          )}
        </div>
      )}

      <div className="mt-8 flex flex-col gap-3 sm:flex-row sm:justify-center">
        {orderId && (
          <Link
            to={`/orders/${orderId}`}
            className="rounded-md border border-gray-300 px-6 py-3 text-sm font-medium text-gray-700 transition-colors hover:bg-gray-50"
          >
            View Order Details
          </Link>
        )}
        <Link
          to={ROUTES.HOME}
          className="rounded-md bg-blue-600 px-6 py-3 text-sm font-medium text-white transition-colors hover:bg-blue-700"
        >
          Continue Shopping
        </Link>
      </div>
    </div>
  )
}
