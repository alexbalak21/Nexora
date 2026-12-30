import { create } from 'zustand'

export type Theme = 'light' | 'dark' | 'system'
const dark = window.matchMedia('(prefers-color-scheme: dark)')

function read(): Theme {
  try { return (localStorage.getItem('nexora-theme') as Theme) || 'system' } catch { return 'system' }
}
function apply(theme: Theme) {
  document.documentElement.classList.toggle('dark', theme === 'dark' || (theme === 'system' && dark.matches))
}

export const useUi = create<{ theme: Theme; setTheme: (t: Theme) => void }>((set) => ({
  theme: read(),
  setTheme: (theme) => {
    try { localStorage.setItem('nexora-theme', theme) } catch { /* storage unavailable */ }
    apply(theme)
    set({ theme })
  },
}))

dark.addEventListener('change', () => apply(useUi.getState().theme))
apply(read())
