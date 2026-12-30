import { useState } from 'react'
import { NavLink, Outlet, useLocation } from 'react-router-dom'
import { Hexagon, Menu, Monitor, Moon, PanelLeft, Sun } from 'lucide-react'
import { nav } from '../router/nav'
import { useUi, type Theme } from '../stores/ui.store'

const themes: Record<Theme, { next: Theme; icon: typeof Sun }> = {
  light: { next: 'dark', icon: Sun },
  dark: { next: 'system', icon: Moon },
  system: { next: 'light', icon: Monitor },
}

export function AppLayout() {
  const [open, setOpen] = useState(false)
  const [collapsed, setCollapsed] = useState(false)
  const { theme, setTheme } = useUi()
  const { pathname } = useLocation()
  const ThemeIcon = themes[theme].icon
  const title = nav.find((n) => pathname.endsWith(n.path))?.label ?? 'Not found'
  const hide = collapsed ? 'md:hidden' : ''

  return (
    <div className="flex min-h-screen">
      {open && <button aria-label="Close menu" className="fixed inset-0 z-30 bg-slate-900/40 md:hidden" onClick={() => setOpen(false)} />}
      <aside className={`fixed inset-y-0 left-0 z-40 w-62 flex-col border-r border-line bg-surface md:static md:flex ${collapsed ? 'md:w-16' : ''} ${open ? 'flex' : 'hidden'}`}>
        <div className="flex h-17 items-center gap-3 border-b border-line px-4">
          <span className="grid size-9 shrink-0 place-items-center rounded-xl bg-indigo-600 text-white"><Hexagon className="size-5" /></span>
          <span className={`text-[17px] font-extrabold tracking-tight ${hide}`}>nexora<span className="text-primary">.</span></span>
        </div>
        <nav className="space-y-1 p-3">
          {nav.map(({ path, label, icon: Icon }) => (
            <NavLink key={path} to={`/app/${path}`} title={label} onClick={() => setOpen(false)}
              className={({ isActive }) => `flex min-h-10 items-center gap-3 rounded-lg px-3 text-[13px] ${isActive ? 'bg-tint font-semibold text-primary' : 'text-muted hover:bg-bg'}`}>
              <Icon className="size-[17px] shrink-0" /><span className={hide}>{label}</span>
            </NavLink>
          ))}
        </nav>
      </aside>
      <div className="min-w-0 flex-1">
        <header className="sticky top-0 z-20 flex h-17 items-center gap-3 border-b border-line bg-surface px-4">
          <button aria-label="Open menu" className="p-2 md:hidden" onClick={() => setOpen(true)}><Menu className="size-5" /></button>
          <button aria-label="Toggle sidebar" className="hidden p-2 text-muted md:block" onClick={() => setCollapsed(!collapsed)}><PanelLeft className="size-5" /></button>
          <span className="text-sm font-semibold">{title}</span>
          <button aria-label={`Theme: ${theme}. Change theme`} title={`Theme: ${theme}`} className="ml-auto rounded-lg p-2 text-muted hover:bg-bg" onClick={() => setTheme(themes[theme].next)}>
            <ThemeIcon className="size-[18px]" />
          </button>
        </header>
        <main className="p-6"><Outlet /></main>
      </div>
    </div>
  )
}
