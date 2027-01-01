import { useCallback, useEffect, useState, type FormEvent } from 'react'
import { api } from './auth'
import { Attachments } from './attachments'
import { TicketDetails } from './ticket-details'

type Ticket = { id: string; number: number; title: string; priority: string; status: string; version: number }
type Comment = { id: string; author: string; body: string }
const statuses = ['BACKLOG', 'TODO', 'IN_PROGRESS', 'IN_REVIEW', 'DONE']
const box = 'rounded-lg border border-slate-200 bg-white px-2 py-1 dark:border-zinc-700 dark:bg-zinc-900'
const label = (s: string) => s.replace('_', ' ').toLowerCase()

function Comments({ id, fail }: { id: string; fail: (e: Error) => void }) {
  const [list, setList] = useState<Comment[]>([])
  useEffect(() => { api<Comment[]>(`tickets/${id}/comments`).then(setList).catch(fail) }, [id, fail])

  async function add(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()
    const form = e.currentTarget
    try {
      const c = await api<Comment>(`tickets/${id}/comments`, { body: new FormData(form).get('body') })
      setList(l => [...l, c]); form.reset()
    } catch (err) { fail(err as Error) }
  }

  return (
    <div className="mt-2 space-y-2">
      {list.map(c => <p key={c.id} className="break-words"><strong>{c.author}:</strong> {c.body}</p>)}
      <form onSubmit={add} className="flex gap-1">
        <input name="body" required maxLength={5000} aria-label="Comment" placeholder="Add a comment" className={`${box} min-w-0 flex-1`} />
        <button className={box}>Send</button>
      </form>
    </div>
  )
}

export function Board({ projectId }: { projectId: string }) {
  const [tickets, setTickets] = useState<Ticket[]>([])
  const [open, setOpen] = useState('')
  const [error, setError] = useState('')
  const fail = useCallback((e: Error) => setError(e.message), [])
  const load = useCallback(() => api<Ticket[]>(`projects/${projectId}/tickets`).then(setTickets).catch(fail), [projectId, fail])
  useEffect(() => { load() }, [load])

  async function create(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()
    const form = e.currentTarget
    setError('')
    try {
      const t = await api<Ticket>(`projects/${projectId}/tickets`, Object.fromEntries(new FormData(form)))
      setTickets(l => [...l, t]); form.reset()
    } catch (err) { fail(err as Error) }
  }

  async function move(t: Ticket, status: string) {
    setError('')
    try {
      const saved = await api<Ticket>(`tickets/${t.id}`, { status, version: t.version }, 'PATCH')
      setTickets(l => l.map(x => x.id === saved.id ? saved : x))
    } catch (err) { fail(err as Error); load() }
  }

  return (
    <div className="space-y-3">
      {error && <p role="alert" className="text-red-600 dark:text-red-400">{error}</p>}
      <form onSubmit={create} className="flex flex-wrap gap-2">
        <input name="title" required maxLength={200} aria-label="Ticket title" placeholder="New ticket title" className={box} />
        <select name="priority" aria-label="Priority" defaultValue="MEDIUM" className={box}>
          {['LOW', 'MEDIUM', 'HIGH', 'URGENT'].map(p => <option key={p}>{p}</option>)}
        </select>
        <button className="rounded-lg bg-indigo-600 px-3 py-1 text-white">Create ticket</button>
      </form>
      <div className="flex gap-3 overflow-x-auto">
        {statuses.map(s => (
          <section key={s} className="w-64 shrink-0 space-y-2 rounded-xl bg-slate-100 p-2 dark:bg-zinc-800">
            <h3 className="font-semibold capitalize">{label(s)}</h3>
            {tickets.filter(t => t.status === s).map(t => (
              <article key={t.id} className="rounded-xl border border-slate-200 bg-white p-3 transition hover:-translate-y-0.5 hover:shadow-lg motion-reduce:transform-none dark:border-zinc-700 dark:bg-zinc-900">
                <p className="break-words">#{t.number} {t.title}</p>
                <p className="mb-2 text-slate-500">{t.priority}</p>
                <select value={t.status} aria-label={`Status of ticket ${t.number}`} onChange={e => move(t, e.target.value)} className={box}>
                  {statuses.map(x => <option key={x} value={x}>{label(x)}</option>)}
                </select>
                <button onClick={() => setOpen(open === t.id ? '' : t.id)} aria-expanded={open === t.id} className="ml-2 text-indigo-600 dark:text-indigo-400">Details</button>
                {open === t.id && <><TicketDetails id={t.id} version={t.version} fail={fail} onChanged={load} /><Attachments id={t.id} fail={fail} /><Comments id={t.id} fail={fail} /></>}
              </article>
            ))}
          </section>
        ))}
      </div>
    </div>
  )
}
