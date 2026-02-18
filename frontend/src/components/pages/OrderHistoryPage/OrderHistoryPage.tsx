import { useState } from 'react'
import { Link } from 'react-router-dom'
import { Package, ChevronRight } from 'lucide-react'
import { useQuery } from '@tanstack/react-query'
import { Spinner } from '@components/atoms/Spinner'
import { Badge } from '@components/atoms/Badge'
import { PriceDisplay } from '@components/molecules/PriceDisplay'
import { EmptyState } from '@components/molecules/EmptyState'
import * as orderService from '@services/orderService'
import { formatDate } from '@utils/formatDate'
import { ROUTES } from '@config/routes'
import type { OrderStatus } from '@app-types/order.types'

const STATUS_FILTERS: { value: OrderStatus | 'ALL'; label: string }[] = [
  { value: 'ALL', label: 'All' },
  { value: 'PENDING', label: 'Pending' },
  { value: 'PAID', label: 'Paid' },
  { value: 'SHIPPED', label: 'Shipped' },
  { value: 'DELIVERED', label: 'Delivered' },
  { value: 'CANCELLED', label: 'Cancelled' },
]

const STATUS_VARIANT: Record<OrderStatus, 'default' | 'success' | 'warning' | 'danger'> = {
  PENDING: 'warning',
  CONFIRMED: 'default',
  PAID: 'success',
  SHIPPED: 'default',
  DELIVERED: 'success',
  CANCELLED: 'danger',
}

export function OrderHistoryPage() {
  const [page, setPage] = useState(0)
  const [statusFilter, setStatusFilter] = useState<OrderStatus | 'ALL'>('ALL')

  const { data, isLoading } = useQuery({
    queryKey: ['orders', page],
    queryFn: () => orderService.getOrders(page, 10),
    select: (response) => response.data,
  })

  const orders = data?.content ?? []
  const filtered = statusFilter === 'ALL'
    ? orders
    : orders.filter((o) => o.status === statusFilter)

  if (isLoading) {
    return <Spinner size="lg" className="py-20" />
  }

  return (
    <div>
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-gray-900">Order History</h1>
      </div>

      {/* Status filter */}
      <div className="mt-4 flex flex-wrap gap-2">
        {STATUS_FILTERS.map((sf) => (
          <button
            key={sf.value}
            onClick={() => setStatusFilter(sf.value)}
            className={`rounded-full px-3 py-1 text-sm font-medium transition-colors ${
              statusFilter === sf.value
                ? 'bg-blue-600 text-white'
                : 'bg-gray-100 text-gray-600 hover:bg-gray-200'
            }`}
          >
            {sf.label}
          </button>
        ))}
      </div>

      {/* Order list */}
      {filtered.length === 0 ? (
        <div className="mt-8">
          <EmptyState
            title="No orders found"
            description={
              statusFilter === 'ALL'
                ? "You haven't placed any orders yet."
                : `No orders with status "${statusFilter}".`
            }
          />
          {statusFilter === 'ALL' && (
            <div className="mt-4 text-center">
              <Link
                to={ROUTES.PRODUCTS}
                className="rounded-md bg-blue-600 px-6 py-2 text-sm font-medium text-white hover:bg-blue-700"
              >
                Start Shopping
              </Link>
            </div>
          )}
        </div>
      ) : (
        <div className="mt-6 space-y-4">
          {filtered.map((order) => (
            <Link
              key={order.id}
              to={`/orders/${order.id}`}
              className="block rounded-lg border border-gray-200 bg-white p-5 transition-shadow hover:shadow-md"
            >
              <div className="flex items-center justify-between">
                <div className="flex items-center gap-3">
                  <Package className="h-5 w-5 text-gray-400" />
                  <div>
                    <p className="text-sm font-medium text-gray-900">
                      Order #{order.id.slice(0, 8)}
                    </p>
                    <p className="text-xs text-gray-500">{formatDate(order.createdAt)}</p>
                  </div>
                </div>

                <div className="flex items-center gap-4">
                  <Badge variant={STATUS_VARIANT[order.status]}>{order.status}</Badge>
                  <PriceDisplay amount={order.totalAmount} size="sm" />
                  <ChevronRight className="h-5 w-5 text-gray-400" />
                </div>
              </div>

              <div className="mt-3 text-xs text-gray-500">
                {order.items.length} item{order.items.length !== 1 ? 's' : ''}
                {order.items.length > 0 && (
                  <span>
                    {' '}&middot; {order.items.map((i) => i.productName).join(', ')}
                  </span>
                )}
              </div>
            </Link>
          ))}
        </div>
      )}

      {/* Pagination */}
      {data && data.totalPages > 1 && (
        <div className="mt-6 flex items-center justify-center gap-3">
          <button
            onClick={() => setPage((p) => Math.max(0, p - 1))}
            disabled={page === 0}
            className="rounded-md border border-gray-300 px-4 py-2 text-sm font-medium text-gray-700 hover:bg-gray-50 disabled:cursor-not-allowed disabled:opacity-50"
          >
            Previous
          </button>
          <span className="text-sm text-gray-600">
            Page {page + 1} of {data.totalPages}
          </span>
          <button
            onClick={() => setPage((p) => p + 1)}
            disabled={data.last}
            className="rounded-md border border-gray-300 px-4 py-2 text-sm font-medium text-gray-700 hover:bg-gray-50 disabled:cursor-not-allowed disabled:opacity-50"
          >
            Next
          </button>
        </div>
      )}
    </div>
  )
}
