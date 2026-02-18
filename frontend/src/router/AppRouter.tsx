import { Routes, Route } from 'react-router-dom'
import { MainLayout } from '@components/templates/MainLayout'
import { AuthLayout } from '@components/templates/AuthLayout'
import { ProtectedRoute } from './ProtectedRoute'
import { HomePage } from '@components/pages/HomePage'
import { ProductListPage } from '@components/pages/ProductListPage'
import { ProductDetailPage } from '@components/pages/ProductDetailPage'
import { LoginPage } from '@components/pages/LoginPage'
import { RegisterPage } from '@components/pages/RegisterPage'
import { CartPage } from '@components/pages/CartPage'
import { CheckoutPage } from '@components/pages/CheckoutPage'
import { PaymentPage } from '@components/pages/PaymentPage'
import { OrderConfirmationPage } from '@components/pages/OrderConfirmationPage'
import { ProfilePage } from '@components/pages/ProfilePage'
import { OrderHistoryPage } from '@components/pages/OrderHistoryPage'
import { OrderDetailPage } from '@components/pages/OrderDetailPage'
import { NotFoundPage } from '@components/pages/NotFoundPage'
import { ImportProductPage } from '@components/pages/ImportProductPage'
import { AdminRoute } from './AdminRoute'

export function AppRouter() {
  return (
    <Routes>
      {/* Public routes with MainLayout */}
      <Route element={<MainLayout />}>
        <Route index element={<HomePage />} />
        <Route path="products" element={<ProductListPage />} />
        <Route path="products/:slug" element={<ProductDetailPage />} />
        <Route path="categories/:slug" element={<ProductListPage />} />

        {/* Protected routes (require authentication) */}
        <Route element={<ProtectedRoute />}>
          <Route path="cart" element={<CartPage />} />
          <Route path="checkout" element={<CheckoutPage />} />
          <Route path="payment/:orderId" element={<PaymentPage />} />
          <Route path="order-confirmation/:orderId" element={<OrderConfirmationPage />} />
          <Route path="profile" element={<ProfilePage />} />
          <Route path="orders" element={<OrderHistoryPage />} />
          <Route path="orders/:id" element={<OrderDetailPage />} />
        </Route>

        {/* Admin-only routes */}
        <Route element={<AdminRoute />}>
          <Route path="import" element={<ImportProductPage />} />
          <Route path="import/:mlId" element={<ImportProductPage />} />
        </Route>

        {/* Catch-all */}
        <Route path="*" element={<NotFoundPage />} />
      </Route>

      {/* Auth routes with AuthLayout */}
      <Route element={<AuthLayout />}>
        <Route path="login" element={<LoginPage />} />
        <Route path="register" element={<RegisterPage />} />
      </Route>
    </Routes>
  )
}
