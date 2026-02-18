import { useState } from 'react'
import { ImageOff } from 'lucide-react'

interface ProductGalleryProps {
  /** Primary / thumbnail image (always present as fallback) */
  imageUrl: string | null
  /** Full gallery from the API. When provided and has >1 entry, shows thumbnails. */
  images: string[] | null
  alt: string
}

export function ProductGallery({ imageUrl, images, alt }: ProductGalleryProps) {
  // Resolve the ordered list: prefer `images` array, fall back to single `imageUrl`
  const allImages: string[] =
    images && images.length > 0
      ? images
      : imageUrl
        ? [imageUrl]
        : []

  const [selectedIdx, setSelectedIdx] = useState(0)
  const [mainError, setMainError] = useState(false)

  if (allImages.length === 0) {
    return (
      <div className="flex aspect-square flex-col items-center justify-center gap-3 rounded-xl bg-gray-100 text-gray-400">
        <ImageOff className="h-20 w-20" />
        <span className="text-sm">Image not available</span>
      </div>
    )
  }

  const mainSrc = allImages[selectedIdx]
  const showThumbs = allImages.length > 1

  function selectImage(idx: number) {
    setSelectedIdx(idx)
    setMainError(false)
  }

  return (
    <div className="space-y-3">
      {/* Main image */}
      <div className="aspect-square overflow-hidden rounded-xl bg-gray-100">
        {!mainError ? (
          <img
            key={mainSrc}
            src={mainSrc}
            alt={alt}
            className="h-full w-full object-cover transition-opacity duration-200"
            onError={() => setMainError(true)}
          />
        ) : (
          <div className="flex h-full flex-col items-center justify-center gap-3 text-gray-400">
            <ImageOff className="h-20 w-20" />
            <span className="text-sm">Image not available</span>
          </div>
        )}
      </div>

      {/* Thumbnail strip — only when there are multiple images */}
      {showThumbs && (
        <div className="flex gap-2 overflow-x-auto pb-1 [scrollbar-width:none] [&::-webkit-scrollbar]:hidden">
          {allImages.map((src, i) => (
            <button
              key={i}
              onClick={() => selectImage(i)}
              aria-label={`View image ${i + 1}`}
              className={[
                'h-16 w-16 shrink-0 overflow-hidden rounded-lg border-2 transition-all',
                i === selectedIdx
                  ? 'border-blue-600 ring-1 ring-blue-300'
                  : 'border-gray-200 hover:border-gray-400',
              ].join(' ')}
            >
              <img
                src={src}
                alt={`${alt} — view ${i + 1}`}
                className="h-full w-full object-cover"
              />
            </button>
          ))}
        </div>
      )}
    </div>
  )
}
