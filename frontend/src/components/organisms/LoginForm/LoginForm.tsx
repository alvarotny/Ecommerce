import { useState } from 'react'
import { Link } from 'react-router-dom'
import { FormField } from '@components/molecules/FormField'
import { Button } from '@components/atoms/Button'
import { useAuth } from '@hooks/useAuth'
import { ROUTES } from '@config/routes'

export function LoginForm() {
  const { login, isLoading, error, clearError } = useAuth()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')

  function handleSubmit(e: React.FormEvent) {
    e.preventDefault()
    clearError()
    login({ email, password })
  }

  return (
    <form onSubmit={handleSubmit} className="space-y-4">
      <h2 className="text-2xl font-bold text-gray-900">Sign In</h2>

      {error && <ErrorAlert message={error} />}

      <FormField
        label="Email"
        type="email"
        value={email}
        onChange={(e) => setEmail(e.target.value)}
        required
        autoComplete="email"
      />
      <FormField
        label="Password"
        type="password"
        value={password}
        onChange={(e) => setPassword(e.target.value)}
        required
        autoComplete="current-password"
      />

      <Button type="submit" isLoading={isLoading} className="w-full">
        Sign In
      </Button>

      <p className="text-center text-sm text-gray-600">
        Don&apos;t have an account?{' '}
        <Link to={ROUTES.REGISTER} className="font-medium text-blue-600 hover:underline">
          Register
        </Link>
      </p>
    </form>
  )
}

function ErrorAlert({ message }: { message: string }) {
  return (
    <div className="rounded-md bg-red-50 p-3 text-sm text-red-700">{message}</div>
  )
}
