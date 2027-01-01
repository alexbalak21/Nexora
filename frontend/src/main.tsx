import { StrictMode, useEffect, useState } from 'react'
import { createRoot } from 'react-dom/client'
import { Settings as Cog, LayoutDashboard, CircleCheck, Folder, Calendar, MessageSquare, Users, Moon, Sun } from 'lucide-react'
import './main.css'
import { Settings, type Profile } from './settings'
import { api as request, fileRequest } from './auth'
import { Messages } from './messages'
import { Projects } from './projects'
import { AuthScreen, logout, type User } from './auth'

const nav = [
  ['Overview', LayoutDashboard], ['My issues', CircleCheck], ['Projects', Folder],
  ['Calendar', Calendar], ['Messages', MessageSquare], ['People & teams', Users], ['Settings', Cog],
] as const

function Shell({ user, onLogout }: { user: User; onLogout: () => void }) {
  const [dark, setDark] = useState(() => matchMedia('(prefers-color-scheme: dark)').matches)
  const [page, setPage] = useState<string>('Overview')
  const [api, setApi] = useState('Checking…')

  useEffect(() => { document.documentElement.classList.toggle('dark', dark) }, [dark])
  const [profile, setProfile] = useState<Profile>()
  const [photo, setPhoto] = useState('')
  const [photoVersion, setPhotoVersion] = useState(0)

  function applyProfile(p: Profile) {
    setProfile(p)
    setDark(p.theme === 'SYSTEM' ? matchMedia('(prefers-color-scheme: dark)').matches : p.theme === 'DARK')
  }
  useEffect(() => { request<Profile>('users/me').then(applyProfile).catch(() => {}) }, [])
  useEffect(() => {
    let url = ''
    let current = true
    fileRequest('users/me/avatar').then(r => r.blob()).then(b => {
      if (current) setPhoto(url = URL.createObjectURL(b))
    }).catch(() => {})
    return () => { current = false; URL.revokeObjectURL(url) }
  }, [photoVersion])
  useEffect(() => {
    fetch('/api/health/ready')
      .then(r => setApi(r.ok ? 'API and database connected' : 'API not ready'))
      .catch(() => setApi('API unreachable'))
  }, [])

  return (
    <div className="flex min-h-screen flex-col bg-[#f7f8fc] text-sm text-slate-900 md:flex-row dark:bg-zinc-950 dark:text-zinc-100">
      <aside className="border-slate-200 bg-white p-3 md:w-[248px] md:shrink-0 md:border-r dark:border-zinc-800 dark:bg-zinc-900">
        <div className="mb-4 flex items-center gap-3 px-2 text-lg font-bold">
          <span className="grid size-9 place-items-center rounded-xl bg-linear-to-br from-indigo-500 to-violet-600 text-white">N</span>Nexora
        </div>
        <nav className="flex gap-1 overflow-x-auto md:flex-col">
          {nav.map(([label, Icon]) => (
            <button key={label} onClick={() => setPage(label)} aria-current={page === label ? 'page' : undefined}
              className="flex shrink-0 items-center gap-2 rounded-lg transition-all aria-[current=page]:font-semibold px-3 py-2 hover:bg-slate-100 aria-[current=page]:bg-indigo-50 aria-[current=page]:text-indigo-600 dark:hover:bg-zinc-800 dark:aria-[current=page]:bg-indigo-950 dark:aria-[current=page]:text-indigo-300">
              <Icon size={18} />{label}
            </button>
          ))}
        </nav>
      </aside>
      <main className="min-w-0 flex-1 p-4 md:p-6">
        <header className="mb-6 flex items-center justify-between">
          <h1 className="text-2xl font-semibold">{page}</h1>
          <button onClick={() => logout().then(onLogout)} className="mr-2 ml-auto">Sign out {profile?.display_name ?? user.display_name}</button>
          {photo && <img src={photo} alt="" className="mr-2 size-8 rounded-full object-cover" />}
          <button onClick={() => setDark(!dark)} aria-label="Toggle theme" className="rounded-lg border border-slate-200 p-2 dark:border-zinc-800">
            {dark ? <Sun size={16} /> : <Moon size={16} />}
          </button>
        </header>
        <section className="rounded-xl border border-slate-200 bg-white p-4 dark:border-zinc-800 dark:bg-zinc-900">
          {page === 'Settings' ? (profile ? <Settings profile={profile} photo={photo} onSaved={applyProfile} onPhoto={() => setPhotoVersion(v => v + 1)} /> : <p>Loading…</p>) : page === 'Messages' ? <Messages /> : page === 'Projects' ? <Projects /> : <p>This screen isn’t built yet.</p>}
          <p role="status" className="mt-2 text-slate-500">{api}</p>
        </section>
      </main>
    </div>
  )
}

function App() {
  const [user, setUser] = useState<User | null>(null)
  useEffect(() => { document.documentElement.classList.toggle('dark', matchMedia('(prefers-color-scheme: dark)').matches) }, [])
  return user ? <Shell user={user} onLogout={() => setUser(null)} /> : <AuthScreen onUser={setUser} />
}

createRoot(document.getElementById('root')!).render(<StrictMode><App /></StrictMode>)
