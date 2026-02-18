import { create } from 'zustand'
import type { User } from '../types/auth.types'
import { TOKEN_KEYS } from '../config/constants'

interface AuthState {
  user: User | null
  accessToken: string | null
  refreshToken: string | null
  isAuthenticated: boolean
}

interface AuthActions {
  setAuthData: (accessToken: string, refreshToken: string, user: User) => void
  clearAuth: () => void
  setUser: (user: User) => void
}

type AuthStore = AuthState & AuthActions

function getStoredUser(): User | null {
  try {
    const raw = localStorage.getItem(TOKEN_KEYS.USER)
    return raw ? (JSON.parse(raw) as User) : null
  } catch {
    return null
  }
}

export const useAuthStore = create<AuthStore>((set) => ({
  // ---------------------------------------------------------------------------
  // Initial state: rehydrate tokens and user from localStorage
  // ---------------------------------------------------------------------------
  user: getStoredUser(),
  accessToken: localStorage.getItem(TOKEN_KEYS.ACCESS_TOKEN),
  refreshToken: localStorage.getItem(TOKEN_KEYS.REFRESH_TOKEN),
  isAuthenticated: localStorage.getItem(TOKEN_KEYS.ACCESS_TOKEN) !== null,

  // ---------------------------------------------------------------------------
  // Actions
  // ---------------------------------------------------------------------------
  setAuthData: (accessToken, refreshToken, user) => {
    localStorage.setItem(TOKEN_KEYS.ACCESS_TOKEN, accessToken)
    localStorage.setItem(TOKEN_KEYS.REFRESH_TOKEN, refreshToken)
    localStorage.setItem(TOKEN_KEYS.USER, JSON.stringify(user))
    set({
      accessToken,
      refreshToken,
      user,
      isAuthenticated: true,
    })
  },

  clearAuth: () => {
    localStorage.removeItem(TOKEN_KEYS.ACCESS_TOKEN)
    localStorage.removeItem(TOKEN_KEYS.REFRESH_TOKEN)
    localStorage.removeItem(TOKEN_KEYS.USER)
    set({
      accessToken: null,
      refreshToken: null,
      user: null,
      isAuthenticated: false,
    })
  },

  setUser: (user) => {
    localStorage.setItem(TOKEN_KEYS.USER, JSON.stringify(user))
    set({ user })
  },
}))
