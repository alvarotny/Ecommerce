import { create } from 'zustand'

interface Toast {
  id: string
  message: string
  type: 'success' | 'error' | 'info'
}

interface UiState {
  isSidebarOpen: boolean
  toasts: Toast[]
}

interface UiActions {
  toggleSidebar: () => void
  addToast: (toast: Toast) => void
  removeToast: (id: string) => void
}

type UiStore = UiState & UiActions

export const useUiStore = create<UiStore>((set) => ({
  isSidebarOpen: false,
  toasts: [],

  toggleSidebar: () => {
    set((state) => ({ isSidebarOpen: !state.isSidebarOpen }))
  },

  addToast: (toast) => {
    set((state) => ({ toasts: [...state.toasts, toast] }))
  },

  removeToast: (id) => {
    set((state) => ({
      toasts: state.toasts.filter((toast) => toast.id !== id),
    }))
  },
}))
