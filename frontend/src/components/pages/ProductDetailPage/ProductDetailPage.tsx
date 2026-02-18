import { useState } from 'react'
import { useParams, Link, useNavigate } from 'react-router-dom'
import {
  ChevronRight,
  ShoppingCart,
  Check,
  Minus,
  Plus,
  ShieldCheck,
  Truck,
  RotateCcw,
} from 'lucide-react'
import { Spinner } from '@components/atoms/Spinner'
import { Button } from '@components/atoms/Button'
import { Badge } from '@components/atoms/Badge'
import { StarRating } from '@components/atoms/StarRating'
import { ProductGallery } from '@components/organisms/ProductGallery'
import { PriceDisplay } from '@components/molecules/PriceDisplay'
import { useProductBySlug } from '@hooks/useProducts'
import { useAddToCart } from '@hooks/useCart'
import { useAuthStore } from '@store/authStore'
import { ROUTES } from '@config/routes'
import type { Product, ProductReview } from '@app-types/product.types'

// ── Trust badges ──────────────────────────────────────────────────────────────

interface TrustBadgesProps {
  warranty: string | null
  shipping: string | null
  returnPolicy: string | null
}

function TrustBadges({ warranty, shipping, returnPolicy }: TrustBadgesProps) {
  const items = [
    { icon: ShieldCheck, label: warranty ?? 'Warranty included', color: 'text-green-600' },
    { icon: Truck,        label: shipping ?? 'Fast shipping',     color: 'text-blue-600' },
    { icon: RotateCcw,   label: returnPolicy ?? 'Easy returns',  color: 'text-purple-600' },
  ]

  return (
    <div className="grid grid-cols-1 gap-3 sm:grid-cols-3">
      {items.map(({ icon: Icon, label, color }) => (
        <div key={label} className="flex items-start gap-2 rounded-lg border border-gray-100 bg-gray-50 p-3">
          <Icon className={`mt-0.5 h-5 w-5 shrink-0 ${color}`} />
          <span className="text-xs leading-snug text-gray-700">{label}</span>
        </div>
      ))}
    </div>
  )
}

// ── Specifications tab ────────────────────────────────────────────────────────

function SpecificationsTab({ product }: { product: Product }) {
  const rows: [string, string | null | undefined][] = [
    ['Brand',      product.brand],
    ['SKU',        product.sku],
    ['Barcode',    product.barcode],
    ['Weight',     product.weight != null ? `${product.weight} g` : null],
    ['Width',      product.dimensions?.width  != null ? `${product.dimensions.width} cm`  : null],
    ['Height',     product.dimensions?.height != null ? `${product.dimensions.height} cm` : null],
    ['Depth',      product.dimensions?.depth  != null ? `${product.dimensions.depth} cm`  : null],
  ]

  const visible = rows.filter(([, v]) => v != null)

  if (visible.length === 0) {
    return <p className="text-sm text-gray-500">No specifications available.</p>
  }

  return (
    <table className="w-full text-sm">
      <tbody>
        {visible.map(([label, value]) => (
          <tr key={label} className="border-b border-gray-100 last:border-0">
            <td className="py-2.5 pr-4 font-medium text-gray-500 w-32">{label}</td>
            <td className="py-2.5 text-gray-900">{value}</td>
          </tr>
        ))}
      </tbody>
    </table>
  )
}

// ── Reviews tab ───────────────────────────────────────────────────────────────

function ReviewCard({ review }: { review: ProductReview }) {
  const initials = review.reviewerName
    .split(' ')
    .map((w) => w[0])
    .join('')
    .slice(0, 2)
    .toUpperCase()

  const date = new Date(review.date).toLocaleDateString(undefined, {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
  })

  return (
    <div className="rounded-lg border border-gray-100 p-4">
      <div className="flex items-start gap-3">
        <div className="flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-blue-100 text-xs font-bold text-blue-700">
          {initials}
        </div>
        <div className="flex-1 min-w-0">
          <div className="flex items-center justify-between gap-2 flex-wrap">
            <span className="font-medium text-gray-900 text-sm">{review.reviewerName}</span>
            <span className="text-xs text-gray-400">{date}</span>
          </div>
          <StarRating rating={review.rating} size={14} className="mt-0.5" />
          <p className="mt-1.5 text-sm text-gray-600 leading-relaxed">{review.comment}</p>
        </div>
      </div>
    </div>
  )
}

function ReviewsTab({ product }: { product: Product }) {
  if (!product.reviews || product.reviews.length === 0) {
    return <p className="text-sm text-gray-500">No reviews yet.</p>
  }

  return (
    <div className="space-y-3">
      {product.reviews.map((r, i) => (
        <ReviewCard key={i} review={r} />
      ))}
    </div>
  )
}

// ── Tab navigation ────────────────────────────────────────────────────────────

type TabId = 'description' | 'specs' | 'reviews'

const TABS: { id: TabId; label: string }[] = [
  { id: 'description', label: 'Description' },
  { id: 'specs',       label: 'Specifications' },
  { id: 'reviews',     label: 'Reviews' },
]

// ── Page root ─────────────────────────────────────────────────────────────────

export function ProductDetailPage() {
  const { slug } = useParams<{ slug: string }>()
  const navigate = useNavigate()
  const { data: product, isLoading, error } = useProductBySlug(slug ?? '')
  const addToCart = useAddToCart()
  const isAuthenticated = useAuthStore((s) => s.isAuthenticated)

  const [quantity, setQuantity] = useState(1)
  const [justAdded, setJustAdded] = useState(false)
  const [activeTab, setActiveTab] = useState<TabId>('description')

  if (isLoading) {
    return <Spinner size="lg" className="py-20" />
  }

  if (error || !product) {
    return (
      <div className="flex flex-col items-center justify-center py-20 text-center">
        <h2 className="text-2xl font-bold text-gray-900">Product not found</h2>
        <p className="mt-2 text-sm text-gray-500">The product you are looking for does not exist.</p>
        <Link
          to={ROUTES.PRODUCTS}
          className="mt-6 rounded-md bg-blue-600 px-6 py-2 text-sm font-medium text-white hover:bg-blue-700"
        >
          Browse Products
        </Link>
      </div>
    )
  }

  const isOutOfStock = product.status === 'OUT_OF_STOCK' || product.stockQuantity === 0

  function handleAddToCart() {
    if (!product) return
    if (!isAuthenticated) {
      navigate(ROUTES.LOGIN)
      return
    }
    addToCart.mutate(
      { productId: product.id, quantity },
      {
        onSuccess: () => {
          setJustAdded(true)
          setTimeout(() => setJustAdded(false), 2000)
        },
      },
    )
  }

  const reviewCount = product.reviews?.length ?? 0

  return (
    <div className="space-y-8">
      {/* Breadcrumbs */}
      <nav className="flex items-center gap-1 text-sm text-gray-500">
        <Link to={ROUTES.HOME} className="hover:text-gray-700">Home</Link>
        <ChevronRight className="h-4 w-4" />
        <Link to={ROUTES.PRODUCTS} className="hover:text-gray-700">Products</Link>
        <ChevronRight className="h-4 w-4" />
        <span className="text-gray-900">{product.name}</span>
      </nav>

      {/* Main grid */}
      <div className="grid grid-cols-1 gap-10 lg:grid-cols-2">

        {/* ── Image gallery ── */}
        <ProductGallery
          imageUrl={product.imageUrl}
          images={product.images}
          alt={product.name}
        />

        {/* ── Details ── */}
        <div className="flex flex-col gap-5">

          {/* Brand */}
          {product.brand && (
            <p className="text-sm font-semibold uppercase tracking-widest text-blue-600">
              {product.brand}
            </p>
          )}

          {/* Title */}
          <div>
            <h1 className="text-3xl font-bold text-gray-900">{product.name}</h1>

            {/* Rating row */}
            {product.rating != null && (
              <div className="mt-2 flex items-center gap-2">
                <StarRating rating={product.rating} size={18} />
                <span className="text-sm text-gray-500">
                  {product.rating.toFixed(1)}
                  {reviewCount > 0 && (
                    <span className="ml-1">({reviewCount} review{reviewCount !== 1 ? 's' : ''})</span>
                  )}
                </span>
              </div>
            )}

            {/* Price + stock badge */}
            <div className="mt-3 flex items-center gap-3">
              <PriceDisplay amount={product.price} size="lg" />
              {isOutOfStock ? (
                <Badge variant="danger">Out of Stock</Badge>
              ) : (
                <Badge variant="success">In Stock ({product.stockQuantity})</Badge>
              )}
            </div>
          </div>

          {/* Trust badges */}
          <TrustBadges
            warranty={product.warrantyInformation}
            shipping={product.shippingInformation}
            returnPolicy={product.returnPolicy}
          />

          {/* Quantity + add to cart */}
          {!isOutOfStock && (
            <div className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700">Quantity</label>
                <div className="mt-2 flex items-center gap-3">
                  <button
                    onClick={() => setQuantity((q) => Math.max(1, q - 1))}
                    disabled={quantity <= 1}
                    className="rounded-md border border-gray-300 p-2 text-gray-600 hover:bg-gray-50 disabled:cursor-not-allowed disabled:opacity-50"
                  >
                    <Minus className="h-4 w-4" />
                  </button>
                  <span className="w-12 text-center text-lg font-medium">{quantity}</span>
                  <button
                    onClick={() => setQuantity((q) => Math.min(product.stockQuantity, q + 1))}
                    disabled={quantity >= product.stockQuantity}
                    className="rounded-md border border-gray-300 p-2 text-gray-600 hover:bg-gray-50 disabled:cursor-not-allowed disabled:opacity-50"
                  >
                    <Plus className="h-4 w-4" />
                  </button>
                </div>
              </div>

              <Button
                onClick={handleAddToCart}
                isLoading={addToCart.isPending}
                size="lg"
                className="w-full"
                variant={justAdded ? undefined : 'primary'}
              >
                {justAdded ? (
                  <><Check className="mr-2 h-5 w-5" />Added to Cart!</>
                ) : (
                  <><ShoppingCart className="mr-2 h-5 w-5" />Add to Cart</>
                )}
              </Button>
            </div>
          )}

          {/* SKU / barcode meta */}
          {(product.sku || product.barcode) && (
            <div className="border-t border-gray-100 pt-4 text-xs text-gray-400 space-y-1">
              {product.sku     && <p>SKU: {product.sku}</p>}
              {product.barcode && <p>Barcode: {product.barcode}</p>}
            </div>
          )}
        </div>
      </div>

      {/* ── Tabs section ── */}
      <div className="border-t border-gray-200 pt-6">
        {/* Tab bar */}
        <div className="flex gap-6 border-b border-gray-200">
          {TABS.map((tab) => (
            <button
              key={tab.id}
              onClick={() => setActiveTab(tab.id)}
              className={[
                'pb-3 text-sm font-medium transition-colors',
                activeTab === tab.id
                  ? 'border-b-2 border-blue-600 text-blue-600'
                  : 'text-gray-500 hover:text-gray-700',
              ].join(' ')}
            >
              {tab.label}
              {tab.id === 'reviews' && reviewCount > 0 && (
                <span className="ml-1.5 rounded-full bg-gray-100 px-1.5 py-0.5 text-xs text-gray-600">
                  {reviewCount}
                </span>
              )}
            </button>
          ))}
        </div>

        {/* Tab body */}
        <div className="pt-6">
          {activeTab === 'description' && (
            <p className="text-sm leading-relaxed text-gray-600">
              {product.description || 'No description available.'}
            </p>
          )}
          {activeTab === 'specs' && <SpecificationsTab product={product} />}
          {activeTab === 'reviews' && <ReviewsTab product={product} />}
        </div>
      </div>
    </div>
  )
}
