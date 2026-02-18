import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { PriceDisplay } from '@components/molecules/PriceDisplay'
import { Badge } from '@components/atoms/Badge'
import { ProductImage } from '@components/atoms/ProductImage'
import { ShoppingCart, Check } from 'lucide-react'
import { useAddToCart } from '@hooks/useCart'
import { useAuthStore } from '@store/authStore'
import { ROUTES } from '@config/routes'
import type { Product } from '@app-types/product.types'

interface ProductCardProps {
  product: Product
}

export function ProductCard({ product }: ProductCardProps) {
  const isOutOfStock = product.status === 'OUT_OF_STOCK' || product.stockQuantity === 0
  const addToCart = useAddToCart()
  const isAuthenticated = useAuthStore((s) => s.isAuthenticated)
  const navigate = useNavigate()
  const [justAdded, setJustAdded] = useState(false)

  function handleAddToCart() {
    if (!isAuthenticated) {
      navigate(ROUTES.LOGIN)
      return
    }
    addToCart.mutate(
      { productId: product.id, quantity: 1 },
      {
        onSuccess: () => {
          setJustAdded(true)
          setTimeout(() => setJustAdded(false), 1500)
        },
      },
    )
  }

  return (
    <div className="group overflow-hidden rounded-lg border border-gray-200 bg-white shadow-sm transition-shadow hover:shadow-md">
      <ProductImage src={product.imageUrl} alt={product.name} className="aspect-square group-hover:scale-105 transition-transform" />
      <div className="p-4">
        <Link to={`/products/${product.slug}`} className="hover:underline">
          <h3 className="text-sm font-medium text-gray-900 line-clamp-2">{product.name}</h3>
        </Link>
        <div className="mt-2 flex items-center justify-between">
          <PriceDisplay amount={product.price} size="sm" />
          {isOutOfStock && <Badge variant="danger">Out of Stock</Badge>}
        </div>
        <AddToCartButton
          disabled={isOutOfStock || addToCart.isPending}
          onClick={handleAddToCart}
          justAdded={justAdded}
        />
      </div>
    </div>
  )
}

function AddToCartButton({
  disabled,
  onClick,
  justAdded,
}: {
  disabled: boolean
  onClick: () => void
  justAdded: boolean
}) {
  return (
    <button
      onClick={onClick}
      disabled={disabled}
      className={`mt-3 flex w-full items-center justify-center gap-2 rounded-md px-3 py-2 text-sm font-medium text-white transition-colors disabled:cursor-not-allowed disabled:bg-gray-300 ${
        justAdded ? 'bg-green-600 hover:bg-green-700' : 'bg-blue-600 hover:bg-blue-700'
      }`}
    >
      {justAdded ? (
        <>
          <Check className="h-4 w-4" />
          Added!
        </>
      ) : (
        <>
          <ShoppingCart className="h-4 w-4" />
          Add to Cart
        </>
      )}
    </button>
  )
}
