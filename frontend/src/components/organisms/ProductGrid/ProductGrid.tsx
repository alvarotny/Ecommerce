import { ProductCard } from '@components/molecules/ProductCard'
import { EmptyState } from '@components/molecules/EmptyState'
import type { Product } from '@app-types/product.types'

interface ProductGridProps {
  products: Product[] | undefined
  isLoading: boolean
}

const GRID = 'grid grid-cols-1 gap-6 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4'

export function ProductGrid({ products, isLoading }: ProductGridProps) {
  if (isLoading) {
    return (
      <div className={GRID}>
        {Array.from({ length: 12 }).map((_, i) => (
          <ProductCardSkeleton key={i} />
        ))}
      </div>
    )
  }

  if (!products || products.length === 0) {
    return (
      <EmptyState
        title="No products found"
        description="Try adjusting your search or filters."
      />
    )
  }

  return (
    <div className={GRID}>
      {products.map((product) => (
        <ProductCard key={product.id} product={product} />
      ))}
    </div>
  )
}

/** Skeleton card – mirrors ProductCard's exact DOM structure to prevent layout shift. */
export function ProductCardSkeleton() {
  return (
    <div className="overflow-hidden rounded-lg border border-gray-200 bg-white shadow-sm">
      {/* Image – same aspect-square as ProductImage */}
      <div className="aspect-square animate-pulse bg-gray-200" />
      <div className="p-4">
        {/* Title – line-clamp-2 so two lines */}
        <div className="h-4 w-3/4 animate-pulse rounded bg-gray-200" />
        <div className="mt-1.5 h-4 w-1/2 animate-pulse rounded bg-gray-200" />
        {/* Price row – matches PriceDisplay text-sm */}
        <div className="mt-3 h-4 w-1/3 animate-pulse rounded bg-gray-200" />
        {/* Add-to-cart button – h-9 matches py-2 + text */}
        <div className="mt-3 h-9 w-full animate-pulse rounded-md bg-gray-200" />
      </div>
    </div>
  )
}
