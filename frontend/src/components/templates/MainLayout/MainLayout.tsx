import { Outlet } from 'react-router-dom'
import { Navbar } from '@components/organisms/Navbar'
import { Footer } from '@components/organisms/Footer'

export function MainLayout() {
  return (
    <div className="flex min-h-screen flex-col bg-gray-50">
      <Navbar />
      <main className="flex-1">
        <div className="mx-auto max-w-7xl px-4 py-8">
          <Outlet />
        </div>
      </main>
      <Footer />
    </div>
  )
}
