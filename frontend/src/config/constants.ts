export const API_BASE_URL = '/api/v1'

export const TOKEN_KEYS = {
  ACCESS_TOKEN: 'ecommerce_access_token',
  REFRESH_TOKEN: 'ecommerce_refresh_token',
  USER: 'ecommerce_user',
} as const

export const PAGINATION = {
  DEFAULT_PAGE: 0,
  DEFAULT_SIZE: 20,
} as const
