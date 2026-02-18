import axios from 'axios'
import type { AxiosRequestConfig, InternalAxiosRequestConfig } from 'axios'
import { API_BASE_URL, TOKEN_KEYS } from '../config/constants'
import type { ApiResponse } from '../types/api.types'
import type { AuthTokens } from '../types/auth.types'

const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
})

// ---------------------------------------------------------------------------
// Request interceptor: attach access token from localStorage
// ---------------------------------------------------------------------------
apiClient.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const accessToken = localStorage.getItem(TOKEN_KEYS.ACCESS_TOKEN)
    if (accessToken && config.headers) {
      config.headers.Authorization = `Bearer ${accessToken}`
    }
    return config
  },
  (error: unknown) => Promise.reject(error),
)

// ---------------------------------------------------------------------------
// Response interceptor: handle 401 with token refresh + request queue
// ---------------------------------------------------------------------------
let isRefreshing = false
let pendingRequests: Array<{
  resolve: (token: string) => void
  reject: (error: unknown) => void
}> = []

function processQueue(error: unknown, token: string | null): void {
  for (const pending of pendingRequests) {
    if (error) {
      pending.reject(error)
    } else if (token) {
      pending.resolve(token)
    }
  }
  pendingRequests = []
}

apiClient.interceptors.response.use(
  (response) => response,
  async (error: unknown) => {
    if (!axios.isAxiosError(error) || !error.config) {
      return Promise.reject(error)
    }

    const originalRequest = error.config as AxiosRequestConfig & { _retried?: boolean }

    // Only attempt refresh on 401 and if we haven't already retried
    if (error.response?.status !== 401 || originalRequest._retried) {
      return Promise.reject(error)
    }

    const refreshToken = localStorage.getItem(TOKEN_KEYS.REFRESH_TOKEN)
    if (!refreshToken) {
      return Promise.reject(error)
    }

    // If a refresh is already in flight, queue this request
    if (isRefreshing) {
      return new Promise<string>((resolve, reject) => {
        pendingRequests.push({ resolve, reject })
      }).then((newToken) => {
        if (originalRequest.headers) {
          originalRequest.headers.Authorization = `Bearer ${newToken}`
        }
        return apiClient(originalRequest)
      })
    }

    originalRequest._retried = true
    isRefreshing = true

    try {
      const { data } = await axios.post<ApiResponse<AuthTokens>>(
        `${API_BASE_URL}/auth/refresh`,
        { refreshToken },
      )

      const newAccessToken = data.data.accessToken
      const newRefreshToken = data.data.refreshToken

      localStorage.setItem(TOKEN_KEYS.ACCESS_TOKEN, newAccessToken)
      localStorage.setItem(TOKEN_KEYS.REFRESH_TOKEN, newRefreshToken)

      processQueue(null, newAccessToken)

      if (originalRequest.headers) {
        originalRequest.headers.Authorization = `Bearer ${newAccessToken}`
      }

      return apiClient(originalRequest)
    } catch (refreshError: unknown) {
      processQueue(refreshError, null)
      localStorage.removeItem(TOKEN_KEYS.ACCESS_TOKEN)
      localStorage.removeItem(TOKEN_KEYS.REFRESH_TOKEN)
      return Promise.reject(refreshError)
    } finally {
      isRefreshing = false
    }
  },
)

export default apiClient
