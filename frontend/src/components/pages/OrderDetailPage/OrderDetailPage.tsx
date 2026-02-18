import { useState } from 'react'
import { useParams, Link } from 'react-router-dom'
import { ArrowLeft, MapPin, Package, XCircle } from 'lucide-react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { Spinner } from '@components/atoms/Spinner'
import { Badge } from '@components/atoms/Badge'
import { Button } from '@components/atoms/Button'
import { PriceDisplay } from '@components/molecules/PriceDisplay'
import * as orderService from '@services/orderService'
import { formatDate } from '@utils/formatDate'
import { ROUTES } from '@config/routes'
import type { OrderStatus } from '@app-types/order.types'

const STATUS_VARIANT: Record<OrderStatus, 'default' | 'success' | 'warning' | 'danger'> = {
  PENDING: 'warning',
  CONFIRMED: 'default',
  PAID: 'success',
  SHIPPED: 'default',
  DELIVERED: 'success',
  CANCELLED: 'danger',
}

export function OrderDetailPage() {
  const { id } = useParams<{ id: string }>()
  const queryClient = useQueryClient()

  const [showCancelConfirm, setShowCancelConfirm] = useState(false)

  const { data: order, isLoading, error } = useQuery({
    queryKey: ['order', id],
    queryFn: () => orderService.getOrderById(id!),
    select: (response) => response.data,
    enabled: !!id,
  })

  const cancelMutation = useMutation({
    mutationFn: () => orderService.cancelOrder(id!),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['order', id] })
      queryClient.invalidateQueries({ queryKey: ['orders'] })
      setShowCancelConfirm(false)
    },
  })

  if (isLoading) {
    return <Spinner size="lg" className="py-20" />
  }

  if (error || !order) {
    return (
      <div className="flex flex-col items-center justify-center py-20 text-center">
        <h2 className="text-2xl font-bold text-gray-900">Order not found</h2>
        <p className="mt-2 text-sm text-gray-500">
          The order you are looking for does not exist or you don&apos;t have access to it.
        </p>
        <Link
          to={ROUTES.ORDER_HISTORY}
          className="mt-6 rounded-md bg-blue-600 px-6 py-2 text-sm font-medium text-white hover:bg-blue-700"
        >
          Back to Orders
        </Link>
      </div>
    )
  }

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-3">
          <Link
            to={ROUTES.ORDER_HISTORY}
            className="rounded-md p-1 text-gray-400 hover:bg-gray-100 hover:text-gray-600"
          >
            <ArrowLeft className="h-5 w-5" />
          </Link>
          <div>
            <h1 className="text-2xl font-bold text-gray-900">Order #{order.id.slice(0, 8)}</h1>
            <p className="text-sm text-gray-500">Placed on {formatDate(order.createdAt)}</p>
          </div>
        </div>
        <Badge variant={STATUS_VARIANT[order.status]}>{order.status}</Badge>
      </div>

      {/* Items */}
      <div className="rounded-lg border border-gray-200 bg-white">
        <div className="border-b border-gray-100 px-6 py-4">
          <div className="flex items-center gap-2 text-sm font-medium text-gray-900">
            <Package className="h-4 w-4" />
            <span>Items ({order.items.length})</span>
          </div>
        </div>
        <div className="divide-y divide-gray-100">
          {order.items.map((item) => (
            <div key={item.id} className="flex items-center justify-between px-6 py-4">
              <div>
                <p className="text-sm font-medium text-gray-900">{item.productName}</p>
                <p className="mt-1 text-xs text-gray-500">
                  <PriceDisplay amount={item.unitPrice} size="sm" /> x {item.quantity}
                </p>
              </div>
              <PriceDisplay amount={item.subtotal} size="sm" />
            </div>
          ))}
        </div>
        <div className="border-t border-gray-200 px-6 py-4">
          <div className="flex items-center justify-between text-base font-semibold text-gray-900">
            <span>Total</span>
            <PriceDisplay amount={order.totalAmount} size="md" />
          </div>
        </div>
      </div>

      {/* Shipping Address */}
      {order.shippingAddress && (
        <div className="rounded-lg border border-gray-200 bg-white px-6 py-5">
          <div className="flex items-center gap-2 text-sm font-medium text-gray-900">
            <MapPin className="h-4 w-4" />
            <span>Shipping Address</span>
          </div>
          <p className="mt-3 text-sm text-gray-600">
            {order.shippingAddress.street}
          </p>
          <p className="text-sm text-gray-600">
            {order.shippingAddress.city}, {order.shippingAddress.state} {order.shippingAddress.zipCode}
          </p>
          <p className="text-sm text-gray-600">{order.shippingAddress.country}</p>
        </div>
      )}

      {/* Cancel Order */}
      {order.status === 'PENDING' && (
        <div className="rounded-lg border border-gray-200 bg-white px-6 py-5">
          {!showCancelConfirm ? (
            <Button
              variant="danger"
              onClick={() => setShowCancelConfirm(true)}
              className="w-full sm:w-auto"
            >
              <XCircle className="mr-2 h-4 w-4" />
              Cancel Order
            </Button>
          ) : (
            <div className="space-y-3">
              <p className="text-sm text-gray-700">
                Are you sure you want to cancel this order? This action cannot be undone.
              </p>
              {cancelMutation.isError && (
                <p className="text-sm text-red-600">
                  Failed to cancel the order. Please try again.
                </p>
              )}
              <div className="flex gap-3">
                <Button
                  variant="danger"
                  onClick={() => cancelMutation.mutate()}
                  isLoading={cancelMutation.isPending}
                >
                  Yes, Cancel Order
                </Button>
                <Button
                  variant="secondary"
                  onClick={() => setShowCancelConfirm(false)}
                  disabled={cancelMutation.isPending}
                >
                  Keep Order
                </Button>
              </div>
            </div>
          )}
        </div>
      )}
    </div>
  )
}
