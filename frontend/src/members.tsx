import { useCallback, useEffect, useState, type FormEvent } from 'react'
import { api } from './auth'

type Member = { user_id: string; display_name: string; email: string; role: string }
const box = 'rounded-lg border border-slate-200 bg-white px-3 py-2 dark:border-zinc-700 dark:bg-zinc-900'

export function Members({ projectId }: { projectId: string }) {
  const [list, setList] = useState<Member[]>([])
  const [message, setMessage] = useState('')
  const path = `projects/${projectId}/members`
  const load = useCallback(() => api<Member[]>(path).then(setList), [path])
  useEffect(() => { load().catch(e => setMessage(e.message)) }, [load])

  async function run(action: () => Promise<unknown>) {
    setMessage('')
    try { await action(); await load() } catch (e) { setMessage((e as Error).message) }
  }

  function add(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()
    const values = Object.fromEntries(new FormData(e.currentTarget))
    run(() => api(path, values))
  }

  return (
    <details className="rounded-xl border border-slate-200 p-3 dark:border-zinc-800">
      <summary>Project members</summary>
      <ul className="my-2 space-y-1">
        {list.map(m => <li key={m.user_id} className="flex flex-wrap gap-2">
          <span className="break-all">{m.display_name} ({m.email}) · {m.role.replace('_', ' ').toLowerCase()}</span>
          <button onClick={() => run(() => api(`${path}/${m.user_id}`, undefined, 'DELETE'))} className="text-red-600 dark:text-red-400">Remove</button>
        </li>)}
      </ul>
      <form onSubmit={add} className="flex flex-wrap gap-2">
        <input name="email" type="email" required aria-label="Member email" placeholder="Workspace member’s email" className={box} />
        <select name="role" aria-label="Project role" defaultValue="DEVELOPER" className={box}>
          <option value="PROJECT_ADMIN">Admin</option><option value="PROJECT_MANAGER">Manager</option>
          <option value="DEVELOPER">Developer</option><option value="VIEWER">Viewer</option>
        </select>
        <button className={box}>Add or update</button>
      </form>
      {message && <p role="alert" className="text-red-600 dark:text-red-400">{message}</p>}
    </details>
  )
}
