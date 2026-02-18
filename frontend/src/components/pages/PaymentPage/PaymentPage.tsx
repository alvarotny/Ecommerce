import { useState } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { CreditCard, Lock } from 'lucide-react'
import { Button } from '@components/atoms/Button'
import { FormField } from '@components/molecules/FormField'
import * as paymentService from '@services/paymentService'
import type { PaymentMethod } from '@app-types/payment.types'

const PAYMENT_METHODS: { value: PaymentMethod; label: string }[] = [
  { value: 'CREDIT_CARD', label: 'Credit Card' },
  { value: 'DEBIT_CARD', label: 'Debit Card' },
  { value: 'BANK_TRANSFER', label: 'Bank Transfer' },
]

interface CardForm {
  cardNumber: string
  cardHolder: string
  expiryDate: string
  cvv: string
}

const INITIAL_CARD: CardForm = {
  cardNumber: '',
  cardHolder: '',
  expiryDate: '',
  cvv: '',
}

export function PaymentPage() {
  const { orderId } = useParams<{ orderId: string }>()
  const navigate = useNavigate()

  const [method, setMethod] = useState<PaymentMethod>('CREDIT_CARD')
  const [card, setCard] = useState<CardForm>(INITIAL_CARD)
  const [errors, setErrors] = useState<Partial<CardForm>>({})
  const [isSubmitting, setIsSubmitting] = useState(false)
  const [submitError, setSubmitError] = useState<string | null>(null)

  function updateCard(field: keyof CardForm) {
    return (e: React.ChangeEvent<HTMLInputElement>) => {
      let value = e.target.value
      if (field === 'cardNumber') {
        value = value.replace(/\D/g, '').slice(0, 16)
        value = value.replace(/(\d{4})(?=\d)/g, '$1 ')
      }
      if (field === 'expiryDate') {
        value = value.replace(/\D/g, '').slice(0, 4)
        if (value.length >= 3) value = value.slice(0, 2) + '/' + value.slice(2)
      }
      if (field === 'cvv') {
        value = value.replace(/\D/g, '').slice(0, 4)
      }
      setCard((prev) => ({ ...prev, [field]: value }))
      if (errors[field]) {
        setErrors((prev) => ({ ...prev, [field]: undefined }))
      }
    }
  }

  function validate(): boolean {
    const newErrors: Partial<CardForm> = {}
    const digits = card.cardNumber.replace(/\s/g, '')
    if (digits.length < 13 || digits.length > 16) newErrors.cardNumber = 'Enter a valid card number'
    if (!card.cardHolder.trim()) newErrors.cardHolder = 'Cardholder name is required'
    if (!/^\d{2}\/\d{2}$/.test(card.expiryDate)) newErrors.expiryDate = 'Use MM/YY format'
    if (card.cvv.length < 3) newErrors.cvv = 'Enter a valid CVV'
    setErrors(newErrors)
    return Object.keys(newErrors).length === 0
  }

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault()
    if (!validate() || !orderId) return

    setIsSubmitting(true)
    setSubmitError(null)
    try {
      await paymentService.processPayment({ orderId, method })
      navigate(`/order-confirmation/${orderId}`)
    } catch {
      setSubmitError('Payment failed. Please check your details and try again.')
    } finally {
      setIsSubmitting(false)
    }
  }

  const isCardMethod = method === 'CREDIT_CARD' || method === 'DEBIT_CARD'

  return (
    <div className="mx-auto max-w-lg">
      <h1 className="text-2xl font-bold text-gray-900">Payment</h1>
      <p className="mt-1 text-sm text-gray-500">
        Order: <span className="font-medium">{orderId}</span>
      </p>

      <form onSubmit={handleSubmit} className="mt-6 space-y-6">
        {submitError && (
          <div className="rounded-md bg-red-50 p-3 text-sm text-red-700">{submitError}</div>
        )}

        {/* Payment method selection */}
        <div>
          <label className="block text-sm font-medium text-gray-700">Payment Method</label>
          <div className="mt-2 grid grid-cols-3 gap-3">
            {PAYMENT_METHODS.map((pm) => (
              <button
                key={pm.value}
                type="button"
                onClick={() => setMethod(pm.value)}
                className={`rounded-lg border-2 p-3 text-center text-sm font-medium transition-colors ${
                  method === pm.value
                    ? 'border-blue-600 bg-blue-50 text-blue-700'
                    : 'border-gray-200 text-gray-600 hover:border-gray-300'
                }`}
              >
                {pm.label}
              </button>
            ))}
          </div>
        </div>

        {/* Card details */}
        {isCardMethod && (
          <div className="rounded-lg border border-gray-200 bg-white p-6">
            <div className="mb-4 flex items-center gap-2 text-sm text-gray-600">
              <CreditCard className="h-5 w-5" />
              <span>Card Details</span>
            </div>

            <div className="space-y-4">
              <FormField
                label="Card Number"
                value={card.cardNumber}
                onChange={updateCard('cardNumber')}
                error={errors.cardNumber}
                placeholder="1234 5678 9012 3456"
                inputMode="numeric"
                required
              />
              <FormField
                label="Cardholder Name"
                value={card.cardHolder}
                onChange={updateCard('cardHolder')}
                error={errors.cardHolder}
                placeholder="John Doe"
                required
              />
              <div className="grid grid-cols-2 gap-4">
                <FormField
                  label="Expiry Date"
                  value={card.expiryDate}
                  onChange={updateCard('expiryDate')}
                  error={errors.expiryDate}
                  placeholder="MM/YY"
                  inputMode="numeric"
                  required
                />
                <FormField
                  label="CVV"
                  value={card.cvv}
                  onChange={updateCard('cvv')}
                  error={errors.cvv}
                  placeholder="123"
                  inputMode="numeric"
                  type="password"
                  required
                />
              </div>
            </div>
          </div>
        )}

        {method === 'BANK_TRANSFER' && (
          <div className="rounded-lg border border-gray-200 bg-blue-50 p-6 text-sm text-blue-800">
            <p className="font-medium">Bank Transfer</p>
            <p className="mt-1">Your order will be confirmed once the transfer is processed.</p>
          </div>
        )}

        <Button type="submit" isLoading={isSubmitting} size="lg" className="w-full">
          <Lock className="mr-2 h-4 w-4" />
          Pay Now
        </Button>

        <p className="text-center text-xs text-gray-400">
          Your payment information is processed securely.
        </p>
      </form>
    </div>
  )
}
