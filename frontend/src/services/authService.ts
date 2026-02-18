import apiClient from '../lib/axios'
import type { ApiResponse } from '../types/api.types'
import type {
  AuthTokens,
  ChangePasswordPayload,
  LoginCredentials,
  RegisterData,
  UpdateProfilePayload,
  User,
} from '../types/auth.types'

export async function login(credentials: LoginCredentials): Promise<ApiResponse<AuthTokens>> {
  const { data } = await apiClient.post<ApiResponse<AuthTokens>>('/auth/login', credentials)
  return data
}

export async function register(registerData: RegisterData): Promise<ApiResponse<User>> {
  const { data } = await apiClient.post<ApiResponse<User>>('/auth/register', registerData)
  return data
}

export async function refreshToken(token: string): Promise<ApiResponse<AuthTokens>> {
  const { data } = await apiClient.post<ApiResponse<AuthTokens>>('/auth/refresh', {
    refreshToken: token,
  })
  return data
}

export async function logout(refreshTokenValue: string): Promise<void> {
  await apiClient.post('/auth/logout', { refreshToken: refreshTokenValue })
}

export async function getProfile(): Promise<ApiResponse<User>> {
  const { data } = await apiClient.get<ApiResponse<User>>('/users/me')
  return data
}

export async function updateProfile(payload: UpdateProfilePayload): Promise<ApiResponse<User>> {
  const { data } = await apiClient.put<ApiResponse<User>>('/users/me', payload)
  return data
}

export async function changePassword(payload: ChangePasswordPayload): Promise<void> {
  await apiClient.put('/users/me/password', payload)
}
