import { useState } from 'react'
import { Link } from 'react-router-dom'
import { FormField } from '@components/molecules/FormField'
import { Button } from '@components/atoms/Button'
import { useAuth } from '@hooks/useAuth'
import { ROUTES } from '@config/routes'

export function RegisterForm() {
  const { register, isLoading, error, clearError } = useAuth()
  const [form, setForm] = useState({
    firstName: '',
    lastName: '',
    email: '',
    password: '',
  })

  function handleSubmit(e: React.FormEvent) {
    e.preventDefault()
    clearError()
    register(form)
  }

  function updateField(field: keyof typeof form) {
    return (e: React.ChangeEvent<HTMLInputElement>) =>
      setForm((prev) => ({ ...prev, [field]: e.target.value }))
  }

  return (
    <form onSubmit={handleSubmit} className="space-y-4">
      <h2 className="text-2xl font-bold text-gray-900">Create Account</h2>

      {error && <div className="rounded-md bg-red-50 p-3 text-sm text-red-700">{error}</div>}

      <div className="grid grid-cols-2 gap-3">
        <FormField label="First Name" value={form.firstName} onChange={updateField('firstName')} required />
        <FormField label="Last Name" value={form.lastName} onChange={updateField('lastName')} required />
      </div>
      <FormField label="Email" type="email" value={form.email} onChange={updateField('email')} required autoComplete="email" />
      <FormField label="Password" type="password" value={form.password} onChange={updateField('password')} required minLength={6} autoComplete="new-password" />

      <Button type="submit" isLoading={isLoading} className="w-full">
        Create Account
      </Button>

      <p className="text-center text-sm text-gray-600">
        Already have an account?{' '}
        <Link to={ROUTES.LOGIN} className="font-medium text-blue-600 hover:underline">
          Sign In
        </Link>
      </p>
    </form>
  )
}
