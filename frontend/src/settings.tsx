import { useEffect, useState, type ChangeEvent, type FormEvent } from 'react'
import { api, fileRequest } from './auth'

export type Profile = { display_name: string; email: string; theme: 'SYSTEM' | 'LIGHT' | 'DARK'; has_avatar: boolean }
const box = 'mt-1 block w-full rounded-lg border border-slate-200 bg-white px-3 py-2 dark:border-zinc-700 dark:bg-zinc-900'

export function Settings({ profile, photo, onSaved, onPhoto }: {
  profile: Profile; photo: string; onSaved: (p: Profile) => void; onPhoto: () => void
}) {
  const [message, setMessage] = useState('')
  const [email, setEmail] = useState(profile.email)
  useEffect(() => setEmail(profile.email), [profile.email])

  async function save(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()
    try {
      onSaved(await api<Profile>('users/me', Object.fromEntries(new FormData(e.currentTarget)), 'PATCH'))
      setMessage('Saved.')
    } catch (err) { setMessage((err as Error).message) }
  }

  async function upload(e: ChangeEvent<HTMLInputElement>) {
    const file = e.currentTarget.files?.[0]
    if (!file) return
    const form = new FormData()
    form.append('file', file)
    try {
      await fileRequest('users/me/avatar', form)
      onPhoto()
      setMessage('Picture updated.')
    } catch (err) { setMessage((err as Error).message) }
  }

  return (
    <div className="max-w-md space-y-4">
      {photo && <img src={photo} alt="Your profile picture" className="size-20 rounded-full object-cover" />}
      <label className="block">Profile picture (PNG or JPEG, up to 2 MB)
        <input type="file" accept="image/png,image/jpeg" onChange={upload} className={box} />
      </label>
      <form onSubmit={save} className="space-y-3">
        <label className="block">Name<input name="display_name" required maxLength={120} defaultValue={profile.display_name} className={box} /></label>
        <label className="block">Email<input name="email" type="email" required value={email} onChange={e => setEmail(e.target.value)} className={box} /></label>
        {email !== profile.email && <label className="block">Current password<input name="current_password" type="password" required className={box} /></label>}
        <label className="block">Theme
          <select name="theme" defaultValue={profile.theme} className={box}>
            <option value="SYSTEM">Match system</option><option value="LIGHT">Light</option><option value="DARK">Dark</option>
          </select>
        </label>
        <button className="rounded-lg bg-indigo-600 px-4 py-2 text-white">Save changes</button>
      </form>
      {message && <p role="status">{message}</p>}
    </div>
  )
}
