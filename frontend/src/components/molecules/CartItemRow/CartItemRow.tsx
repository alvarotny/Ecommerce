import { useState } from 'react'
import { Minus, Plus, Trash2, ImageOff } from 'lucide-react'
import { PriceDisplay } from '@components/molecules/PriceDisplay'
import type { CartItem } from '@app-types/cart.types'

interface CartItemRowProps {
  item: CartItem
  onUpdateQuantity: (itemId: string, quantity: number) => void
  onRemove: (itemId: string) => void
  isUpdating: boolean
}

export function CartItemRow({ item, onUpdateQuantity, onRemove, isUpdating }: CartItemRowProps) {
  const [imgError, setImgError] = useState(false)

  return (
    <div className="flex items-center gap-4 border-b border-gray-100 py-4 last:border-b-0">
      <div className="h-20 w-20 flex-shrink-0 overflow-hidden rounded-md bg-gray-100">
        {item.productImageUrl && !imgError ? (
          <img
            src={item.productImageUrl}
            alt={item.productName}
            className="h-full w-full object-cover"
            onError={() => setImgError(true)}
          />
        ) : (
          <div className="flex h-full items-center justify-center text-gray-400">
            <ImageOff className="h-8 w-8" />
          </div>
        )}
      </div>

      <div className="flex flex-1 flex-col gap-1">
        <h4 className="text-sm font-medium text-gray-900">{item.productName}</h4>
        <PriceDisplay amount={item.unitPrice} size="sm" />
      </div>

      <div className="flex items-center gap-2">
        <button
          onClick={() => onUpdateQuantity(item.itemId, item.quantity - 1)}
          disabled={isUpdating || item.quantity <= 1}
          className="rounded-md border border-gray-300 p-1 text-gray-600 hover:bg-gray-50 disabled:cursor-not-allowed disabled:opacity-50"
        >
          <Minus className="h-4 w-4" />
        </button>
        <span className="w-8 text-center text-sm font-medium">{item.quantity}</span>
        <button
          onClick={() => onUpdateQuantity(item.itemId, item.quantity + 1)}
          disabled={isUpdating}
          className="rounded-md border border-gray-300 p-1 text-gray-600 hover:bg-gray-50 disabled:cursor-not-allowed disabled:opacity-50"
        >
          <Plus className="h-4 w-4" />
        </button>
      </div>

      <div className="w-24 text-right">
        <PriceDisplay amount={item.subtotal} size="sm" />
      </div>

      <button
        onClick={() => onRemove(item.itemId)}
        disabled={isUpdating}
        className="text-red-500 hover:text-red-700 disabled:opacity-50"
        title="Remove item"
      >
        <Trash2 className="h-5 w-5" />
      </button>
    </div>
  )
}
