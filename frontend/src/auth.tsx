import { useEffect, useState, type FormEvent } from 'react'

export type User = { id: string; email: string; display_name: string }

let token = ''

async function call(path: string, body?: object) {
  const res = await fetch(`/api/auth/${path}`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', 'X-Nexora-Client': 'web' },
    body: body && JSON.stringify(body),
  })
  const json = res.status === 204 ? null : await res.json().catch(() => null)
  if (!res.ok) {
    const details = Object.entries(json?.error?.details ?? {}).map(([k, v]) => `${k}: ${v}`)
    throw new Error(details.join('; ') || json?.error?.message || 'Request failed')
  }
  if (json?.data?.access_token) token = json.data.access_token
  return json?.data
}

// The lock stops two tabs or effects from reusing one refresh token
const restore = async () => await navigator.locks.request('refresh', () => call('refresh'))
export async function api<T>(path: string, body?: object, method = body ? 'POST' : 'GET', retry = true): Promise<T> {
  const res = await fetch(`/api/${path}`, {
    method,
    headers: { Authorization: `Bearer ${token}`, 'Content-Type': 'application/json' },
    body: body && JSON.stringify(body),
  })
  if (res.status === 401 && retry) {
    await restore()
    return api(path, body, method, false)
  }
  const json = await res.json().catch(() => null)
  if (!res.ok) throw new Error(json?.error?.message ?? 'Request failed')
  return json.data
}

// Uploads and downloads need the bearer token but are not JSON
export async function fileRequest(path: string, form?: FormData, retry = true): Promise<Response> {
  const res = await fetch(`/api/${path}`, {
    method: form ? 'POST' : 'GET',
    headers: { Authorization: `Bearer ${token}` },
    body: form,
  })
  if (res.status === 401 && retry) {
    await restore()
    return fileRequest(path, form, false)
  }
  if (!res.ok) throw new Error((await res.json().catch(() => null))?.error?.message ?? 'File request failed')
  return res
}

export const logout = () => call('logout')

export function AuthScreen({ onUser }: { onUser: (u: User) => void }) {
  const [register, setRegister] = useState(false)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  useEffect(() => { restore().then(d => onUser(d.user)).catch(() => {}) }, [onUser])

  async function submit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()
    setBusy(true); setError('')
    try {
      const data = await call(register ? 'register' : 'login', Object.fromEntries(new FormData(e.currentTarget)))
      onUser(data.user)
    } catch (err) {
      setError((err as Error).message)
    } finally {
      setBusy(false)
    }
  }

  const field = (name: string, label: string, type: string) => (
    <label className="block">{label}
      <input name={name} type={type} required minLength={register && type === 'password' ? 12 : undefined}
        className="mt-1 w-full rounded-lg border border-slate-200 bg-transparent px-3 py-2 dark:border-zinc-700" />
    </label>
  )

  return (
    <main className="grid min-h-screen place-items-center bg-slate-50 p-4 text-sm text-slate-900 dark:bg-zinc-950 dark:text-zinc-100">
      <form onSubmit={submit} className="w-full max-w-sm space-y-4 rounded-2xl border border-slate-200 bg-white p-6 dark:border-zinc-800 dark:bg-zinc-900">
        <h1 className="text-2xl font-semibold">{register ? 'Create your account' : 'Sign in to Nexora'}</h1>
        {register && field('display_name', 'Display name', 'text')}
        {field('email', 'Email', 'email')}
        {field('password', 'Password', 'password')}
        {error && <p role="alert" className="text-red-600 dark:text-red-400">{error}</p>}
        <button disabled={busy} className="w-full rounded-lg bg-indigo-600 py-2 font-medium text-white disabled:opacity-50">
          {busy ? 'Please wait…' : register ? 'Register' : 'Sign in'}
        </button>
        <button type="button" onClick={() => { setRegister(!register); setError('') }} className="text-indigo-600 dark:text-indigo-400">
          {register ? 'I already have an account' : 'Create an account'}
        </button>
      </form>
    </main>
  )
}
