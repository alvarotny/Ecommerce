import { Link } from 'react-router-dom'
import { SearchBar } from '@components/molecules/SearchBar'
import { useAuthStore } from '@store/authStore'
import { useCartStore } from '@store/cartStore'
import { useAuth } from '@hooks/useAuth'
import { useCart } from '@hooks/useCart'
import { ShoppingCart, User, LogOut } from 'lucide-react'
import { ROUTES } from '@config/routes'

export function Navbar() {
  const isAuthenticated = useAuthStore((s) => s.isAuthenticated)
  const user = useAuthStore((s) => s.user)

  return (
    <header className="sticky top-0 z-50 border-b border-gray-200 bg-white">
      <div className="mx-auto flex max-w-7xl items-center justify-between px-4 py-3">
        <Logo />
        <SearchBar />
        <nav className="flex items-center gap-4">
          <CartLink />
          {isAuthenticated ? <AuthenticatedMenu userName={user?.firstName} /> : <GuestMenu />}
        </nav>
      </div>
    </header>
  )
}

function Logo() {
  return (
    <Link to={ROUTES.HOME} className="text-xl font-bold text-blue-600">
      EShop
    </Link>
  )
}

function CartLink() {
  const cart = useCartStore((s) => s.cart)
  useCart() // keeps cart synced while authenticated

  const totalItems = cart?.totalItems ?? 0

  return (
    <Link to={ROUTES.CART} className="relative text-gray-600 hover:text-gray-900">
      <ShoppingCart className="h-6 w-6" />
      {totalItems > 0 && (
        <span className="absolute -right-2 -top-2 flex h-5 w-5 items-center justify-center rounded-full bg-blue-600 text-[10px] font-bold text-white">
          {totalItems > 99 ? '99+' : totalItems}
        </span>
      )}
    </Link>
  )
}

function AuthenticatedMenu({ userName }: { userName?: string }) {
  const { logout } = useAuth()

  return (
    <div className="flex items-center gap-3">
      <Link to={ROUTES.PROFILE} className="flex items-center gap-1 text-sm text-gray-700 hover:text-gray-900">
        <User className="h-5 w-5" />
        <span>{userName ?? 'Profile'}</span>
      </Link>
      <button onClick={logout} className="text-gray-500 hover:text-gray-700" title="Logout">
        <LogOut className="h-5 w-5" />
      </button>
    </div>
  )
}

function GuestMenu() {
  return (
    <div className="flex items-center gap-2">
      <Link
        to={ROUTES.LOGIN}
        className="rounded-md px-3 py-2 text-sm font-medium text-gray-700 hover:bg-gray-100"
      >
        Sign In
      </Link>
      <Link
        to={ROUTES.REGISTER}
        className="rounded-md bg-blue-600 px-3 py-2 text-sm font-medium text-white hover:bg-blue-700"
      >
        Register
      </Link>
    </div>
  )
}
