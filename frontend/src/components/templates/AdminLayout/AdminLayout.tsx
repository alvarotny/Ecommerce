import { Link, Outlet } from 'react-router-dom'

export function AdminLayout() {
  return (
    <div className="flex min-h-screen">
      <aside className="w-64 border-r bg-gray-900 text-white">
        <div className="p-6">
          <h2 className="text-lg font-semibold">Admin Panel</h2>
        </div>
        <nav className="space-y-1 px-3">
          <Link
            to="/admin"
            className="block rounded-md px-3 py-2 text-sm hover:bg-gray-800"
          >
            Dashboard
          </Link>
          <Link
            to="/admin/products"
            className="block rounded-md px-3 py-2 text-sm hover:bg-gray-800"
          >
            Products
          </Link>
          <Link
            to="/admin/orders"
            className="block rounded-md px-3 py-2 text-sm hover:bg-gray-800"
          >
            Orders
          </Link>
          <Link
            to="/admin/categories"
            className="block rounded-md px-3 py-2 text-sm hover:bg-gray-800"
          >
            Categories
          </Link>
        </nav>
      </aside>

      <div className="flex-1">
        <header className="border-b bg-white px-6 py-4 shadow-sm">
          <p className="text-lg font-semibold">Administration</p>
        </header>
        <main className="p-6">
          <Outlet />
        </main>
      </div>
    </div>
  )
}
