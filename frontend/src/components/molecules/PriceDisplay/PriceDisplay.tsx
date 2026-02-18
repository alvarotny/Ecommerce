import { formatCurrency } from '@utils/formatCurrency'
import { cn } from '@utils/classNames'

interface PriceDisplayProps {
  amount: number
  size?: 'sm' | 'md' | 'lg'
  className?: string
}

const SIZE_CLASSES = {
  sm: 'text-sm',
  md: 'text-lg',
  lg: 'text-2xl',
} as const

export function PriceDisplay({ amount, size = 'md', className }: PriceDisplayProps) {
  return (
    <span className={cn('font-semibold text-gray-900', SIZE_CLASSES[size], className)}>
      {formatCurrency(amount)}
    </span>
  )
}
