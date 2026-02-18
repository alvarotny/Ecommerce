import { useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { useMutation } from '@tanstack/react-query'
import { Package, ExternalLink, AlertCircle, CheckCircle2 } from 'lucide-react'
import { Button } from '@components/atoms/Button'
import { useCategories } from '@hooks/useCategories'
import { importFromMercadoLibre } from '@services/productService'
import type { Product } from '@app-types/product.types'

export function ImportProductPage() {
  const { mlId: mlIdParam } = useParams<{ mlId?: string }>()
  const { data: categories } = useCategories()

  const [mlId, setMlId]           = useState(mlIdParam ?? '')
  const [categoryId, setCategoryId] = useState('')

  const importMutation = useMutation({
    mutationFn: () => importFromMercadoLibre(mlId.trim(), categoryId),
  })

  const canSubmit = mlId.trim().length > 0 && categoryId.length > 0

  function handleSubmit(e: React.FormEvent) {
    e.preventDefault()
    if (!canSubmit) return
    importMutation.mutate()
  }

  const importedProduct: Product | null = importMutation.data?.data ?? null

  return (
    <div className="mx-auto max-w-xl space-y-8 py-4">
      {/* Header */}
      <div>
        <div className="flex items-center gap-3">
          <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-yellow-100">
            <Package className="h-5 w-5 text-yellow-600" />
          </div>
          <h1 className="text-2xl font-bold text-gray-900">Import from MercadoLibre</h1>
        </div>
        <p className="mt-2 text-sm text-gray-500">
          Paste a MercadoLibre Peru item ID (e.g.&nbsp;<code className="rounded bg-gray-100 px-1 font-mono text-xs">MPE123456789</code>),
          choose a category, and the product will appear in your store immediately.
        </p>
      </div>

      {/* Form */}
      <form onSubmit={handleSubmit} className="space-y-5">
        {/* ML ID */}
        <div>
          <label htmlFor="ml-id" className="block text-sm font-medium text-gray-700">
            MercadoLibre Item ID
          </label>
          <input
            id="ml-id"
            type="text"
            value={mlId}
            onChange={(e) => {
              setMlId(e.target.value)
              importMutation.reset()
            }}
            placeholder="MPE123456789"
            className="mt-1.5 block w-full rounded-md border border-gray-300 px-3 py-2 text-sm shadow-sm placeholder:text-gray-400 focus:border-blue-500 focus:outline-none focus:ring-1 focus:ring-blue-500"
            autoComplete="off"
            spellCheck={false}
          />
          <p className="mt-1 text-xs text-gray-400">
            Find it in the product URL:&nbsp;
            <span className="font-mono">mercadolibre.com.pe/…-<strong>MPE…</strong></span>
          </p>
        </div>

        {/* Category selector */}
        <div>
          <label htmlFor="category" className="block text-sm font-medium text-gray-700">
            Target Category
          </label>
          <select
            id="category"
            value={categoryId}
            onChange={(e) => {
              setCategoryId(e.target.value)
              importMutation.reset()
            }}
            className="mt-1.5 block w-full rounded-md border border-gray-300 bg-white px-3 py-2 text-sm shadow-sm focus:border-blue-500 focus:outline-none focus:ring-1 focus:ring-blue-500"
          >
            <option value="">— Select a category —</option>
            {categories?.map((cat) => (
              <option key={cat.id} value={cat.id}>
                {cat.name}
              </option>
            ))}
          </select>
        </div>

        {/* Submit */}
        <Button
          type="submit"
          size="lg"
          className="w-full"
          disabled={!canSubmit}
          isLoading={importMutation.isPending}
        >
          {importMutation.isPending ? 'Importing…' : 'Import Product'}
        </Button>
      </form>

      {/* Success */}
      {importMutation.isSuccess && importedProduct && (
        <div className="rounded-lg border border-green-200 bg-green-50 p-4">
          <div className="flex items-start gap-3">
            <CheckCircle2 className="mt-0.5 h-5 w-5 shrink-0 text-green-600" />
            <div className="min-w-0 flex-1">
              <p className="text-sm font-medium text-green-800">Product imported successfully!</p>
              <p className="mt-0.5 truncate text-sm text-green-700">{importedProduct.name}</p>
              <div className="mt-3 flex flex-wrap gap-2">
                <Link
                  to={`/products/${importedProduct.slug}`}
                  className="inline-flex items-center gap-1 rounded-md bg-green-600 px-3 py-1.5 text-xs font-medium text-white hover:bg-green-700"
                >
                  <ExternalLink className="h-3.5 w-3.5" />
                  View Product
                </Link>
                <button
                  onClick={() => {
                    setMlId('')
                    setCategoryId('')
                    importMutation.reset()
                  }}
                  className="rounded-md border border-green-300 bg-white px-3 py-1.5 text-xs font-medium text-green-700 hover:bg-green-50"
                >
                  Import Another
                </button>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* Error */}
      {importMutation.isError && (
        <div className="rounded-lg border border-red-200 bg-red-50 p-4">
          <div className="flex items-start gap-3">
            <AlertCircle className="mt-0.5 h-5 w-5 shrink-0 text-red-500" />
            <div>
              <p className="text-sm font-medium text-red-800">Import failed</p>
              <p className="mt-0.5 text-sm text-red-700">
                {(importMutation.error as any)?.response?.data?.error?.message
                  ?? 'Could not reach MercadoLibre or the item was not found.'}
              </p>
            </div>
          </div>
        </div>
      )}

      {/* Help footer */}
      <div className="rounded-lg border border-gray-100 bg-gray-50 p-4 text-xs text-gray-500 space-y-1">
        <p className="font-medium text-gray-700">How to find the item ID</p>
        <p>Open any MercadoLibre Peru listing. The ID appears in the URL after the last dash:</p>
        <p className="font-mono text-gray-600">
          mercadolibre.com.pe/MPE-PRODUCT-NAME-<strong className="text-gray-800">MPE123456789</strong>
        </p>
        <p className="pt-1">
          Only PEN (Peruvian Sol) listings from{' '}
          <span className="font-medium">mercadolibre.com.pe</span> are supported.
        </p>
      </div>
    </div>
  )
}
