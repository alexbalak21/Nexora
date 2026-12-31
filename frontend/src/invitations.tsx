import { useState, type FormEvent } from 'react'
import { api } from './auth'

const box = 'rounded-lg border border-slate-200 bg-white px-3 py-2 dark:border-zinc-700 dark:bg-zinc-900'

export function Invitations({ workspaceId, onJoined }: { workspaceId: string; onJoined: () => void }) {
  const [message, setMessage] = useState('')

  async function invite(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()
    try {
      const r = await api<{ token: string }>(`workspaces/${workspaceId}/invitations`, Object.fromEntries(new FormData(e.currentTarget)))
      setMessage(`Send this one-time code to that person: ${r.token}`)
    } catch (err) { setMessage((err as Error).message) }
  }

  async function accept(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()
    const code = String(new FormData(e.currentTarget).get('code')).trim()
    try {
      await api(`invitations/${encodeURIComponent(code)}/accept`, {})
      onJoined()
    } catch (err) { setMessage((err as Error).message) }
  }

  return (
    <div className="space-y-2">
      {workspaceId && <form onSubmit={invite} className="flex flex-wrap gap-2">
        <input name="email" type="email" required aria-label="Invitee email" placeholder="Invite by email" className={box} />
        <select name="role" aria-label="Role" className={box}><option>MEMBER</option><option>GUEST</option><option>ADMIN</option></select>
        <button className={box}>Invite</button>
      </form>}
      <form onSubmit={accept} className="flex flex-wrap gap-2">
        <input name="code" required aria-label="Invitation code" placeholder="Have an invitation code?" className={box} />
        <button className={box}>Join workspace</button>
      </form>
      {message && <p role="status" className="break-all">{message}</p>}
    </div>
  )
}
