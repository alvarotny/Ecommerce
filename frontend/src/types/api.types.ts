export interface ApiResponse<T> {
  success: boolean
  data: T
  error: ApiError | null
  timestamp: string
}

export interface ApiError {
  code: string
  message: string
  details: string[] | null
}

export interface PaginatedData<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
  last: boolean
}

export type PaginatedResponse<T> = ApiResponse<PaginatedData<T>>
