import { useCallback, useEffect, useState, type FormEvent } from 'react'
import { api } from './auth'
import { Board } from './board'
import { Members } from './members'
import { Invitations } from './invitations'

type Workspace = { id: string; name: string }
type Project = { id: string; name: string; key: string; visibility: string }
const box = 'rounded-lg border border-slate-200 bg-transparent px-3 py-2 dark:border-zinc-700'
const primary = 'rounded-lg bg-indigo-600 px-3 py-2 text-white'

export function Projects() {
  const [workspaces, setWorkspaces] = useState<Workspace[]>()
  const [active, setActive] = useState('')
  const [projects, setProjects] = useState<Project[]>([])
  const [error, setError] = useState('')
  const [board, setBoard] = useState('')
  const fail = useCallback((e: Error) => setError(e.message), [])

  useEffect(() => {
    api<Workspace[]>('workspaces').then(w => { setWorkspaces(w); setActive(w[0]?.id ?? '') }).catch(fail)
  }, [fail])

  useEffect(() => {
    let current = true
    setProjects([])
    setBoard('')
    if (active) api<Project[]>(`workspaces/${active}/projects`).then(p => { if (current) setProjects(p) }).catch(fail)
    return () => { current = false }
  }, [active, fail])

  async function submit(e: FormEvent<HTMLFormElement>, save: (values: object) => Promise<void>) {
    e.preventDefault()
    const form = e.currentTarget
    setError('')
    try {
      await save(Object.fromEntries(new FormData(form)))
      form.reset()
    } catch (err) {
      fail(err as Error)
    }
  }

  return (
    <div className="space-y-4">
      {error && <p role="alert" className="text-red-600 dark:text-red-400">{error}</p>}
      {!workspaces && !error && <p>Loading…</p>}
      {!!workspaces?.length && (
        <label className="block">Workspace{' '}
          <select value={active} onChange={e => setActive(e.target.value)} className={`${box} bg-white dark:bg-zinc-900`}>
            {workspaces.map(w => <option key={w.id} value={w.id}>{w.name}</option>)}
          </select>
        </label>
      )}
      <form className="flex flex-wrap gap-2" onSubmit={e => submit(e, async v => {
        const w = await api<Workspace>('workspaces', v)
        setWorkspaces(list => [...(list ?? []), w]); setActive(w.id)
      })}>
        <input name="name" required maxLength={120} aria-label="Workspace name" placeholder="New workspace name" className={box} />
        <button className={primary}>Create workspace</button>
      </form>
      <Invitations key={active} workspaceId={active} onJoined={() => {
        api<Workspace[]>('workspaces').then(w => { setWorkspaces(w); setActive(w.at(-1)?.id ?? '') }).catch(fail)
      }} />
      {active && <>
        <form className="flex flex-wrap gap-2" onSubmit={e => submit(e, async v => {
          const p = await api<Project>(`workspaces/${active}/projects`, v)
          setProjects(list => [...list, p])
        })}>
          <input name="name" required maxLength={120} aria-label="Project name" placeholder="Project name" className={box} />
          <input name="key" required pattern="[A-Z][A-Z0-9]{1,9}" aria-label="Project key" placeholder="Key, e.g. ORB" className={box} />
          <select name="visibility" aria-label="Visibility" className={`${box} bg-white dark:bg-zinc-900`}>
            <option value="WORKSPACE">Workspace</option><option value="PRIVATE">Private</option>
          </select>
          <button className={primary}>Create project</button>
        </form>
        {!projects.length && <p>No projects yet.</p>}
        <ul className="grid gap-3 sm:grid-cols-2">
          {projects.map(p => <li key={p.id} className="rounded-xl border border-slate-200 p-4 dark:border-zinc-800">
            <button onClick={() => setBoard(p.id)} aria-pressed={board === p.id} className="font-bold text-indigo-600 dark:text-indigo-400">{p.name}</button><div className="text-slate-500">{p.key} · {p.visibility.toLowerCase()}</div>
          </li>)}
        </ul>
        {board && <><Members key={`members-${board}`} projectId={board} /><Board key={board} projectId={board} /></>}
      </>}
    </div>
  )
}
