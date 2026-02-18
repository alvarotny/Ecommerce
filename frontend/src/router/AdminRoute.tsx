import { Navigate, Outlet } from 'react-router-dom'
import { useAuthStore } from '@store/authStore'
import { ROUTES } from '@config/routes'

export function AdminRoute() {
  const isAuthenticated = useAuthStore((state) => state.isAuthenticated)
  const user = useAuthStore((state) => state.user)

  if (!isAuthenticated) {
    return <Navigate to={ROUTES.LOGIN} replace />
  }

  if (user?.role !== 'ADMIN') {
    return <Navigate to={ROUTES.HOME} replace />
  }

  return <Outlet />
}
