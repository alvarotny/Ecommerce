import { useState, useRef, useEffect } from 'react'
import { Link } from 'react-router-dom'
import { ChevronLeft, ChevronRight } from 'lucide-react'
import { useInView } from 'react-intersection-observer'
import { ProductGrid, ProductCardSkeleton } from '@components/organisms/ProductGrid'
import { Button } from '@components/atoms/Button'
import { useCategories } from '@hooks/useCategories'
import { useInfiniteProducts, useInfiniteProductsByCategory } from '@hooks/useProducts'
import { ROUTES } from '@config/routes'
import type { Category } from '@app-types/category.types'

// ── HeroBanner ────────────────────────────────────────────────────────────────

function HeroBanner() {
  return (
    <section className="rounded-2xl bg-gradient-to-r from-blue-600 to-indigo-700 px-8 py-16 text-white">
      <h1 className="text-4xl font-bold">Discover Amazing Products</h1>
      <p className="mt-4 max-w-xl text-lg text-blue-100">
        Browse our curated collection of high-quality products at great prices.
      </p>
      <Link to={ROUTES.PRODUCTS} className="mt-6 inline-block">
        <Button variant="secondary" size="lg">
          Shop Now
        </Button>
      </Link>
    </section>
  )
}

// ── CategoryTabs ──────────────────────────────────────────────────────────────

interface CategoryTabsProps {
  selectedCategory: string | null
  onSelect: (slug: string | null) => void
}

function CategoryTabs({ selectedCategory, onSelect }: CategoryTabsProps) {
  const { data: categories } = useCategories()
  const scrollRef = useRef<HTMLDivElement>(null)

  function scroll(dir: 'left' | 'right') {
    scrollRef.current?.scrollBy({ left: dir === 'left' ? -220 : 220, behavior: 'smooth' })
  }

  const chipBase =
    'flex-shrink-0 cursor-pointer rounded-full px-4 py-2 text-sm font-medium whitespace-nowrap transition-colors'
  const chipActive = 'bg-blue-600 text-white shadow-sm'
  const chipInactive = 'border border-gray-300 bg-white text-gray-700 hover:bg-gray-50'

  return (
    <div className="flex items-center gap-1">
      {/* Left arrow – desktop only */}
      <button
        onClick={() => scroll('left')}
        aria-label="Scroll categories left"
        className="hidden shrink-0 rounded-full border border-gray-200 bg-white p-1.5 shadow-sm transition hover:bg-gray-50 sm:flex"
      >
        <ChevronLeft className="h-4 w-4 text-gray-600" />
      </button>

      {/* Scrollable chip strip – scrollbar hidden cross-browser */}
      <div
        ref={scrollRef}
        className="flex flex-1 gap-3 overflow-x-auto px-2 py-4 [scrollbar-width:none] [&::-webkit-scrollbar]:hidden"
      >
        <button
          onClick={() => onSelect(null)}
          className={`${chipBase} ${selectedCategory === null ? chipActive : chipInactive}`}
        >
          All
        </button>

        {categories?.map((cat: Category) => (
          <button
            key={cat.id}
            onClick={() => onSelect(cat.slug)}
            className={`${chipBase} ${selectedCategory === cat.slug ? chipActive : chipInactive}`}
          >
            {cat.name}
          </button>
        ))}
      </div>

      {/* Right arrow – desktop only */}
      <button
        onClick={() => scroll('right')}
        aria-label="Scroll categories right"
        className="hidden shrink-0 rounded-full border border-gray-200 bg-white p-1.5 shadow-sm transition hover:bg-gray-50 sm:flex"
      >
        <ChevronRight className="h-4 w-4 text-gray-600" />
      </button>
    </div>
  )
}

// ── FilteredProducts ──────────────────────────────────────────────────────────

interface FilteredProductsProps {
  selectedCategory: string | null
}

function FilteredProducts({ selectedCategory }: FilteredProductsProps) {
  // Re-use categories (already cached) to resolve the heading name
  const { data: categories } = useCategories()

  // Only one query is enabled at a time; the other is idle/cached
  const allQuery = useInfiniteProducts({}, selectedCategory === null)
  const catQuery = useInfiniteProductsByCategory(selectedCategory ?? '')

  const { data, isLoading, hasNextPage, isFetchingNextPage, fetchNextPage } =
    selectedCategory ? catQuery : allQuery

  const { ref: triggerRef, inView } = useInView({ threshold: 0, rootMargin: '400px' })

  useEffect(() => {
    if (inView && hasNextPage && !isFetchingNextPage) {
      fetchNextPage()
    }
  }, [inView, hasNextPage, isFetchingNextPage, fetchNextPage])

  const heading = selectedCategory
    ? (categories?.find((c) => c.slug === selectedCategory)?.name ?? selectedCategory)
    : 'All Products'

  return (
    <section className="space-y-6">
      {/* Section header */}
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-2xl font-bold text-gray-900">{heading}</h2>
          {data && (
            <p className="mt-1 text-sm text-gray-500">
              {data.totalElements} product{data.totalElements !== 1 ? 's' : ''} found
            </p>
          )}
        </div>
        <Link to={ROUTES.PRODUCTS} className="text-sm font-medium text-blue-600 hover:underline">
          View All
        </Link>
      </div>

      {/*
        min-h keeps the container tall while ProductGrid renders its skeleton
        cards, so the footer never jumps up during a category switch.
      */}
      <div className="min-h-[600px]">
        {/* ProductGrid shows 12 skeleton cards internally when isLoading=true */}
        <ProductGrid products={data?.products} isLoading={isLoading} />

        {/* Append 4 skeletons below existing rows while fetching the next page */}
        {isFetchingNextPage && (
          <div className="mt-6 grid grid-cols-1 gap-6 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4">
            {Array.from({ length: 4 }).map((_, i) => (
              <ProductCardSkeleton key={i} />
            ))}
          </div>
        )}

        {/* Infinite-scroll sentinel + visible "Load More" fallback */}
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

        {/* End-of-list message */}
        {!isLoading && data && !hasNextPage && data.products.length > 0 && (
          <p className="py-4 text-center text-sm text-gray-400">
            You've reached the end of the list
          </p>
        )}
      </div>
    </section>
  )
}

// ── Page root ─────────────────────────────────────────────────────────────────

export function HomePage() {
  const [selectedCategory, setSelectedCategory] = useState<string | null>(null)

  return (
    <div className="space-y-10">
      <HeroBanner />
      <CategoryTabs selectedCategory={selectedCategory} onSelect={setSelectedCategory} />
      <FilteredProducts selectedCategory={selectedCategory} />
    </div>
  )
}
