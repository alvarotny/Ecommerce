import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuthStore } from '@store/authStore'
import * as authService from '@services/authService'
import { ROUTES } from '@config/routes'
import { TOKEN_KEYS } from '@config/constants'
import type { LoginCredentials, RegisterData } from '@app-types/auth.types'

export function useAuth() {
  const [isLoading, setIsLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const navigate = useNavigate()

  const { setAuthData, clearAuth, user, isAuthenticated } = useAuthStore()

  async function handleLogin(credentials: LoginCredentials) {
    setIsLoading(true)
    setError(null)
    try {
      const tokenResponse = await authService.login(credentials)

      // Save tokens to localStorage BEFORE calling getProfile,
      // so the axios interceptor can attach the Authorization header
      localStorage.setItem(TOKEN_KEYS.ACCESS_TOKEN, tokenResponse.data.accessToken)
      localStorage.setItem(TOKEN_KEYS.REFRESH_TOKEN, tokenResponse.data.refreshToken)

      const profileResponse = await authService.getProfile()
      setAuthData(
        tokenResponse.data.accessToken,
        tokenResponse.data.refreshToken,
        profileResponse.data,
      )
      navigate(ROUTES.HOME)
    } catch {
      // Clean up tokens if profile fetch failed
      localStorage.removeItem(TOKEN_KEYS.ACCESS_TOKEN)
      localStorage.removeItem(TOKEN_KEYS.REFRESH_TOKEN)
      setError('Invalid email or password')
    } finally {
      setIsLoading(false)
    }
  }

  async function handleRegister(registerData: RegisterData) {
    setIsLoading(true)
    setError(null)
    try {
      await authService.register(registerData)
      await handleLogin({ email: registerData.email, password: registerData.password })
    } catch {
      setError('Registration failed. Email may already be in use.')
    } finally {
      setIsLoading(false)
    }
  }

  async function handleLogout() {
    const refreshToken = useAuthStore.getState().refreshToken
    try {
      if (refreshToken) {
        await authService.logout(refreshToken)
      }
    } finally {
      clearAuth()
      navigate(ROUTES.LOGIN)
    }
  }

  async function fetchProfile() {
    try {
      const response = await authService.getProfile()
      useAuthStore.getState().setUser(response.data)
    } catch {
      clearAuth()
    }
  }

  return {
    user,
    isAuthenticated,
    isLoading,
    error,
    login: handleLogin,
    register: handleRegister,
    logout: handleLogout,
    fetchProfile,
    clearError: () => setError(null),
  }
}
