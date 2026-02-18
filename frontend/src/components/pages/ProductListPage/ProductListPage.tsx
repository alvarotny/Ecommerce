import { useEffect } from 'react'
import { useSearchParams } from 'react-router-dom'
import { useInView } from 'react-intersection-observer'
import { ProductGrid, ProductCardSkeleton } from '@components/organisms/ProductGrid'
import { useInfiniteProducts, useInfiniteProductsByCategory } from '@hooks/useProducts'

export function ProductListPage() {
  const [searchParams] = useSearchParams()
  const query = searchParams.get('q') ?? undefined
  const category = searchParams.get('category') ?? undefined

  const productsQuery = useInfiniteProducts({ query }, !category)
  const categoryQuery = useInfiniteProductsByCategory(category ?? '')

  const active = category ? categoryQuery : productsQuery
  const { data, isLoading, hasNextPage, isFetchingNextPage, fetchNextPage } = active

  const { ref: triggerRef, inView } = useInView({ threshold: 0, rootMargin: '400px' })

  useEffect(() => {
    if (inView && hasNextPage && !isFetchingNextPage) {
      fetchNextPage()
    }
  }, [inView, hasNextPage, isFetchingNextPage, fetchNextPage])

  const displayTitle = category
    ? category.charAt(0).toUpperCase() + category.slice(1)
    : query
      ? `Results for "${query}"`
      : 'All Products'

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-3xl font-bold text-gray-900">{displayTitle}</h1>
        {data && (
          <p className="mt-1 text-sm text-gray-500">
            {data.totalElements} product{data.totalElements !== 1 ? 's' : ''} found
          </p>
        )}
      </div>

      <div className="min-h-[600px]">
        {/* ProductGrid renders 12 skeleton cards internally when isLoading=true */}
        <ProductGrid products={data?.products} isLoading={isLoading} />

        {/* Append 4 skeletons while fetching the next page */}
        {isFetchingNextPage && (
          <div className="mt-6 grid grid-cols-1 gap-6 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4">
            {Array.from({ length: 4 }).map((_, i) => (
              <ProductCardSkeleton key={i} />
            ))}
          </div>
        )}

        {/* Infinite scroll trigger + visible Load More button as fallback */}
        {hasNextPage && !isFetchingNextPage && (
          <div ref={triggerRef} className="flex justify-center py-4">
            <button
              onClick={() => fetchNextPage()}
              className="rounded-lg border border-gray-300 bg-white px-6 py-2 text-sm font-medium text-gray-700 shadow-sm transition hover:bg-gray-50"
            >
              Load More ({data ? data.totalElements - data.products.length : 0} remaining)
            </button>
          </div>
        )}

        {/* End of results message */}
        {!isLoading && data && !hasNextPage && data.products.length > 0 && (
          <p className="py-4 text-center text-sm text-gray-400">
            You've reached the end of the list
          </p>
        )}
      </div>
    </div>
  )
}
