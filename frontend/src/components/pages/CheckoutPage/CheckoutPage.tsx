import { useState } from 'react'
import { useNavigate, Link } from 'react-router-dom'
import { ShoppingCart } from 'lucide-react'
import { Spinner } from '@components/atoms/Spinner'
import { Button } from '@components/atoms/Button'
import { FormField } from '@components/molecules/FormField'
import { PriceDisplay } from '@components/molecules/PriceDisplay'
import { useCart } from '@hooks/useCart'
import * as orderService from '@services/orderService'
import { ROUTES } from '@config/routes'
import type { ShippingAddress } from '@app-types/order.types'

interface ShippingForm extends ShippingAddress {
  [key: string]: string
}

const INITIAL_FORM: ShippingForm = {
  street: '',
  city: '',
  state: '',
  zipCode: '',
  country: '',
}

export function CheckoutPage() {
  const navigate = useNavigate()
  const { data: cart, isLoading: cartLoading } = useCart()

  const [form, setForm] = useState<ShippingForm>(INITIAL_FORM)
  const [errors, setErrors] = useState<Partial<ShippingForm>>({})
  const [isSubmitting, setIsSubmitting] = useState(false)
  const [submitError, setSubmitError] = useState<string | null>(null)

  function updateField(field: keyof ShippingForm) {
    return (e: React.ChangeEvent<HTMLInputElement>) => {
      setForm((prev) => ({ ...prev, [field]: e.target.value }))
      if (errors[field]) {
        setErrors((prev) => ({ ...prev, [field]: undefined }))
      }
    }
  }

  function validate(): boolean {
    const newErrors: Partial<ShippingForm> = {}
    if (!form.street.trim()) newErrors.street = 'Street is required'
    if (!form.city.trim()) newErrors.city = 'City is required'
    if (!form.state.trim()) newErrors.state = 'State is required'
    if (!form.zipCode.trim()) newErrors.zipCode = 'Zip code is required'
    if (!form.country.trim()) newErrors.country = 'Country is required'
    setErrors(newErrors)
    return Object.keys(newErrors).length === 0
  }

  async function handlePlaceOrder(e: React.FormEvent) {
    e.preventDefault()
    if (!validate()) return

    setIsSubmitting(true)
    setSubmitError(null)
    try {
      const response = await orderService.placeOrder({
        shippingStreet: form.street,
        shippingCity: form.city,
        shippingState: form.state,
        shippingZipCode: form.zipCode,
        shippingCountry: form.country,
      })
      navigate(`/payment/${response.data.id}`)
    } catch {
      setSubmitError('Failed to place order. Please try again.')
    } finally {
      setIsSubmitting(false)
    }
  }

  if (cartLoading) {
    return <Spinner size="lg" className="py-20" />
  }

  if (!cart || cart.items.length === 0) {
    return (
      <div className="flex flex-col items-center justify-center py-16 text-center">
        <ShoppingCart className="h-16 w-16 text-gray-300" />
        <h2 className="mt-4 text-xl font-semibold text-gray-900">Your cart is empty</h2>
        <p className="mt-2 text-sm text-gray-500">Add items to your cart before checking out.</p>
        <Link
          to={ROUTES.PRODUCTS}
          className="mt-6 rounded-md bg-blue-600 px-6 py-2 text-sm font-medium text-white hover:bg-blue-700"
        >
          Browse Products
        </Link>
      </div>
    )
  }

  return (
    <div>
      <h1 className="text-2xl font-bold text-gray-900">Checkout</h1>

      <div className="mt-6 grid grid-cols-1 gap-8 lg:grid-cols-3">
        {/* Shipping form */}
        <div className="lg:col-span-2">
          <form onSubmit={handlePlaceOrder} className="space-y-6">
            <div className="rounded-lg border border-gray-200 bg-white p-6">
              <h2 className="text-lg font-semibold text-gray-900">Shipping Address</h2>

              {submitError && (
                <div className="mt-4 rounded-md bg-red-50 p-3 text-sm text-red-700">{submitError}</div>
              )}

              <div className="mt-4 space-y-4">
                <FormField
                  label="Street Address"
                  value={form.street}
                  onChange={updateField('street')}
                  error={errors.street}
                  placeholder="123 Main St, Apt 4"
                  required
                />
                <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
                  <FormField
                    label="City"
                    value={form.city}
                    onChange={updateField('city')}
                    error={errors.city}
                    placeholder="New York"
                    required
                  />
                  <FormField
                    label="State / Province"
                    value={form.state}
                    onChange={updateField('state')}
                    error={errors.state}
                    placeholder="NY"
                    required
                  />
                </div>
                <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
                  <FormField
                    label="Zip Code"
                    value={form.zipCode}
                    onChange={updateField('zipCode')}
                    error={errors.zipCode}
                    placeholder="10001"
                    required
                  />
                  <FormField
                    label="Country"
                    value={form.country}
                    onChange={updateField('country')}
                    error={errors.country}
                    placeholder="United States"
                    required
                  />
                </div>
              </div>
            </div>

            <Button type="submit" isLoading={isSubmitting} size="lg" className="w-full">
              Place Order
            </Button>
          </form>
        </div>

        {/* Order summary */}
        <div>
          <div className="rounded-lg border border-gray-200 bg-gray-50 p-6">
            <h3 className="text-lg font-semibold text-gray-900">Order Summary</h3>

            <div className="mt-4 divide-y divide-gray-200">
              {cart.items.map((item) => (
                <div key={item.itemId} className="flex justify-between py-3 text-sm">
                  <div>
                    <p className="font-medium text-gray-900">{item.productName}</p>
                    <p className="text-gray-500">Qty: {item.quantity}</p>
                  </div>
                  <PriceDisplay amount={item.subtotal} size="sm" />
                </div>
              ))}
            </div>

            <div className="mt-4 space-y-2 border-t border-gray-200 pt-4">
              <div className="flex justify-between text-sm text-gray-600">
                <span>Subtotal ({cart.totalItems} items)</span>
                <PriceDisplay amount={cart.totalAmount} size="sm" />
              </div>
              <div className="flex justify-between text-sm text-gray-600">
                <span>Shipping</span>
                <span className="font-medium text-green-600">Free</span>
              </div>
            </div>

            <div className="mt-4 border-t border-gray-200 pt-4">
              <div className="flex justify-between text-base font-semibold text-gray-900">
                <span>Total</span>
                <PriceDisplay amount={cart.totalAmount} size="md" />
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}
