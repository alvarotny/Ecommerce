export interface ProductDimensions {
  width: number
  height: number
  depth: number
}

export interface ProductReview {
  rating: number
  comment: string
  date: string
  reviewerName: string
  reviewerEmail: string
}

export interface Product {
  id: string
  categoryId: string
  name: string
  slug: string
  description: string
  price: number
  stockQuantity: number
  imageUrl: string | null
  status: ProductStatus
  createdAt: string
  updatedAt: string
  // Enrichment fields
  brand: string | null
  sku: string | null
  weight: number | null
  dimensions: ProductDimensions | null
  warrantyInformation: string | null
  shippingInformation: string | null
  returnPolicy: string | null
  rating: number | null
  reviews: ProductReview[] | null
  barcode: string | null
  images: string[] | null
}

export type ProductStatus = 'ACTIVE' | 'INACTIVE' | 'OUT_OF_STOCK'

export interface ProductSummary {
  id: string
  name: string
  slug: string
  price: number
  imageUrl: string | null
  status: ProductStatus
}

export interface ProductSearchParams {
  query?: string
  categoryId?: string
  minPrice?: number
  maxPrice?: number
  status?: ProductStatus
  page?: number
  size?: number
  sortBy?: string
  sortDirection?: 'asc' | 'desc'
}
