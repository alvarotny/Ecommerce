export interface User {
  userId: string
  email: string
  firstName: string
  lastName: string
  role: UserRole
  createdAt?: string
}

export interface UpdateProfilePayload {
  firstName: string
  lastName: string
}

export interface ChangePasswordPayload {
  currentPassword: string
  newPassword: string
}

export type UserRole = 'CUSTOMER' | 'ADMIN'

export interface LoginCredentials {
  email: string
  password: string
}

export interface RegisterData {
  email: string
  password: string
  firstName: string
  lastName: string
}

export interface AuthTokens {
  accessToken: string
  refreshToken: string
  expiresIn: number
  tokenType: string
}
