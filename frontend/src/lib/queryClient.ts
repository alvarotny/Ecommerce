import { QueryClient } from '@tanstack/react-query'

export const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      staleTime: 60 * 1000,       // 1 min – avoids serving stale pages after data migrations
      retry: 1,
      refetchOnWindowFocus: false,
    },
  },
})
