import { useState } from 'react'
import { Link } from 'react-router-dom'
import { User as UserIcon, Lock, Package, ChevronRight, Check } from 'lucide-react'
import { useQuery, useMutation } from '@tanstack/react-query'
import { Spinner } from '@components/atoms/Spinner'
import { Button } from '@components/atoms/Button'
import { Badge } from '@components/atoms/Badge'
import { FormField } from '@components/molecules/FormField'
import { PriceDisplay } from '@components/molecules/PriceDisplay'
import * as authService from '@services/authService'
import * as orderService from '@services/orderService'
import { useAuthStore } from '@store/authStore'
import { formatDate } from '@utils/formatDate'
import { ROUTES } from '@config/routes'
import type { OrderStatus } from '@app-types/order.types'

const STATUS_VARIANT: Record<OrderStatus, 'default' | 'success' | 'warning' | 'danger'> = {
  PENDING: 'warning',
  CONFIRMED: 'default',
  PAID: 'success',
  SHIPPED: 'default',
  DELIVERED: 'success',
  CANCELLED: 'danger',
}

export function ProfilePage() {
  const setUser = useAuthStore((s) => s.setUser)

  const { data: profile, isLoading } = useQuery({
    queryKey: ['profile'],
    queryFn: () => authService.getProfile(),
    select: (response) => response.data,
  })

  const { data: ordersData } = useQuery({
    queryKey: ['orders', 0],
    queryFn: () => orderService.getOrders(0, 5),
    select: (response) => response.data,
  })

  const recentOrders = ordersData?.content ?? []

  // --- Edit Profile ---
  const [editMode, setEditMode] = useState(false)
  const [firstName, setFirstName] = useState('')
  const [lastName, setLastName] = useState('')
  const [profileError, setProfileError] = useState<string | null>(null)
  const [profileSaved, setProfileSaved] = useState(false)

  const updateProfileMutation = useMutation({
    mutationFn: authService.updateProfile,
    onSuccess: (response) => {
      setUser(response.data)
      setEditMode(false)
      setProfileSaved(true)
      setTimeout(() => setProfileSaved(false), 3000)
    },
    onError: () => {
      setProfileError('Failed to update profile. Please try again.')
    },
  })

  function openEditMode() {
    if (!profile) return
    setFirstName(profile.firstName)
    setLastName(profile.lastName)
    setProfileError(null)
    setEditMode(true)
  }

  function handleProfileSubmit(e: React.FormEvent) {
    e.preventDefault()
    setProfileError(null)
    if (!firstName.trim() || !lastName.trim()) {
      setProfileError('First name and last name are required.')
      return
    }
    updateProfileMutation.mutate({ firstName: firstName.trim(), lastName: lastName.trim() })
  }

  // --- Change Password ---
  const [showPasswordForm, setShowPasswordForm] = useState(false)
  const [currentPassword, setCurrentPassword] = useState('')
  const [newPassword, setNewPassword] = useState('')
  const [confirmPassword, setConfirmPassword] = useState('')
  const [passwordError, setPasswordError] = useState<string | null>(null)
  const [passwordSaved, setPasswordSaved] = useState(false)

  const changePasswordMutation = useMutation({
    mutationFn: authService.changePassword,
    onSuccess: () => {
      setShowPasswordForm(false)
      setCurrentPassword('')
      setNewPassword('')
      setConfirmPassword('')
      setPasswordSaved(true)
      setTimeout(() => setPasswordSaved(false), 3000)
    },
    onError: () => {
      setPasswordError('Failed to change password. Please verify your current password.')
    },
  })

  function handlePasswordSubmit(e: React.FormEvent) {
    e.preventDefault()
    setPasswordError(null)
    if (newPassword.length < 6) {
      setPasswordError('New password must be at least 6 characters.')
      return
    }
    if (newPassword !== confirmPassword) {
      setPasswordError('Passwords do not match.')
      return
    }
    changePasswordMutation.mutate({ currentPassword, newPassword })
  }

  if (isLoading) {
    return <Spinner size="lg" className="py-20" />
  }

  if (!profile) {
    return (
      <div className="py-20 text-center text-gray-500">Could not load profile information.</div>
    )
  }

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-gray-900">My Profile</h1>

      {/* Personal Info */}
      <div className="rounded-lg border border-gray-200 bg-white">
        <div className="flex items-center justify-between border-b border-gray-100 px-6 py-4">
          <div className="flex items-center gap-2 text-sm font-medium text-gray-900">
            <UserIcon className="h-4 w-4" />
            <span>Personal Information</span>
          </div>
          {!editMode && (
            <button
              onClick={openEditMode}
              className="text-sm font-medium text-blue-600 hover:text-blue-700"
            >
              Edit
            </button>
          )}
        </div>

        <div className="px-6 py-5">
          {profileSaved && (
            <div className="mb-4 flex items-center gap-2 rounded-md bg-green-50 p-3 text-sm text-green-700">
              <Check className="h-4 w-4" />
              Profile updated successfully.
            </div>
          )}

          {!editMode ? (
            <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
              <div>
                <p className="text-xs text-gray-500">First Name</p>
                <p className="mt-1 text-sm font-medium text-gray-900">{profile.firstName}</p>
              </div>
              <div>
                <p className="text-xs text-gray-500">Last Name</p>
                <p className="mt-1 text-sm font-medium text-gray-900">{profile.lastName}</p>
              </div>
              <div>
                <p className="text-xs text-gray-500">Email</p>
                <p className="mt-1 text-sm font-medium text-gray-900">{profile.email}</p>
              </div>
              {profile.createdAt && (
                <div>
                  <p className="text-xs text-gray-500">Member Since</p>
                  <p className="mt-1 text-sm font-medium text-gray-900">
                    {formatDate(profile.createdAt)}
                  </p>
                </div>
              )}
            </div>
          ) : (
            <form onSubmit={handleProfileSubmit} className="space-y-4">
              {profileError && (
                <div className="rounded-md bg-red-50 p-3 text-sm text-red-700">{profileError}</div>
              )}
              <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
                <FormField
                  label="First Name"
                  value={firstName}
                  onChange={(e) => setFirstName(e.target.value)}
                  required
                />
                <FormField
                  label="Last Name"
                  value={lastName}
                  onChange={(e) => setLastName(e.target.value)}
                  required
                />
              </div>
              <div className="flex gap-3">
                <Button type="submit" isLoading={updateProfileMutation.isPending}>
                  Save Changes
                </Button>
                <Button
                  type="button"
                  variant="outline"
                  onClick={() => setEditMode(false)}
                  disabled={updateProfileMutation.isPending}
                >
                  Cancel
                </Button>
              </div>
            </form>
          )}
        </div>
      </div>

      {/* Change Password */}
      <div className="rounded-lg border border-gray-200 bg-white">
        <div className="flex items-center justify-between border-b border-gray-100 px-6 py-4">
          <div className="flex items-center gap-2 text-sm font-medium text-gray-900">
            <Lock className="h-4 w-4" />
            <span>Password</span>
          </div>
          {!showPasswordForm && (
            <button
              onClick={() => {
                setPasswordError(null)
                setShowPasswordForm(true)
              }}
              className="text-sm font-medium text-blue-600 hover:text-blue-700"
            >
              Change Password
            </button>
          )}
        </div>

        <div className="px-6 py-5">
          {passwordSaved && (
            <div className="flex items-center gap-2 rounded-md bg-green-50 p-3 text-sm text-green-700">
              <Check className="h-4 w-4" />
              Password changed successfully.
            </div>
          )}

          {!showPasswordForm ? (
            !passwordSaved && (
              <p className="text-sm text-gray-500">
                Use a strong password with at least 6 characters.
              </p>
            )
          ) : (
            <form onSubmit={handlePasswordSubmit} className="space-y-4">
              {passwordError && (
                <div className="rounded-md bg-red-50 p-3 text-sm text-red-700">{passwordError}</div>
              )}
              <FormField
                label="Current Password"
                type="password"
                value={currentPassword}
                onChange={(e) => setCurrentPassword(e.target.value)}
                required
              />
              <FormField
                label="New Password"
                type="password"
                value={newPassword}
                onChange={(e) => setNewPassword(e.target.value)}
                required
              />
              <FormField
                label="Confirm New Password"
                type="password"
                value={confirmPassword}
                onChange={(e) => setConfirmPassword(e.target.value)}
                required
              />
              <div className="flex gap-3">
                <Button type="submit" isLoading={changePasswordMutation.isPending}>
                  Update Password
                </Button>
                <Button
                  type="button"
                  variant="outline"
                  onClick={() => {
                    setShowPasswordForm(false)
                    setCurrentPassword('')
                    setNewPassword('')
                    setConfirmPassword('')
                  }}
                  disabled={changePasswordMutation.isPending}
                >
                  Cancel
                </Button>
              </div>
            </form>
          )}
        </div>
      </div>

      {/* Recent Orders */}
      <div className="rounded-lg border border-gray-200 bg-white">
        <div className="flex items-center justify-between border-b border-gray-100 px-6 py-4">
          <div className="flex items-center gap-2 text-sm font-medium text-gray-900">
            <Package className="h-4 w-4" />
            <span>Recent Orders</span>
          </div>
          <Link
            to={ROUTES.ORDER_HISTORY}
            className="text-sm font-medium text-blue-600 hover:text-blue-700"
          >
            View All
          </Link>
        </div>

        {recentOrders.length === 0 ? (
          <div className="px-6 py-8 text-center text-sm text-gray-500">
            You haven&apos;t placed any orders yet.
          </div>
        ) : (
          <div className="divide-y divide-gray-100">
            {recentOrders.map((order) => (
              <Link
                key={order.id}
                to={`/orders/${order.id}`}
                className="flex items-center justify-between px-6 py-4 transition-colors hover:bg-gray-50"
              >
                <div>
                  <p className="text-sm font-medium text-gray-900">
                    Order #{order.id.slice(0, 8)}
                  </p>
                  <p className="mt-0.5 text-xs text-gray-500">{formatDate(order.createdAt)}</p>
                </div>
                <div className="flex items-center gap-3">
                  <Badge variant={STATUS_VARIANT[order.status]}>{order.status}</Badge>
                  <PriceDisplay amount={order.totalAmount} size="sm" />
                  <ChevronRight className="h-4 w-4 text-gray-400" />
                </div>
              </Link>
            ))}
          </div>
        )}
      </div>
    </div>
  )
}
