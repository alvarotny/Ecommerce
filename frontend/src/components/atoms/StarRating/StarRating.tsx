import { Star } from 'lucide-react'

interface StarRatingProps {
  rating: number
  maxStars?: number
  size?: number
  className?: string
}

export function StarRating({ rating, maxStars = 5, size = 16, className = '' }: StarRatingProps) {
  const filled = Math.round(rating)

  return (
    <div className={`flex items-center gap-0.5 ${className}`}>
      {Array.from({ length: maxStars }).map((_, i) => (
        <Star
          key={i}
          style={{ width: size, height: size }}
          className={i < filled ? 'fill-amber-400 text-amber-400' : 'fill-gray-200 text-gray-200'}
        />
      ))}
    </div>
  )
}
