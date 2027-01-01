import { useEffect, useState, type FormEvent } from 'react'
import { api } from './auth'

type Data = {
  ticket: { title: string; description: string; priority: string; assignee_id: string | null; due_date: string | null; version: number }
  people: { id: string; display_name: string }[]
}
const box = 'mt-1 block w-full rounded-lg border border-slate-200 bg-white px-2 py-1 dark:border-zinc-700 dark:bg-zinc-900'

export function TicketDetails({ id, version, fail, onChanged }: {
  id: string; version: number; fail: (e: Error) => void; onChanged: () => void
}) {
  const [data, setData] = useState<Data>()
  const [confirming, setConfirming] = useState(false)
  useEffect(() => { api<Data>(`tickets/${id}`).then(setData).catch(fail) }, [id, version, fail])
  if (!data) return <p>Loading…</p>
  const t = data.ticket

  async function save(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()
    const values = Object.fromEntries(new FormData(e.currentTarget))
    try {
      await api(`tickets/${id}/details`, {
        ...values, assignee_id: values.assignee_id || null, due_date: values.due_date || null, version: t.version,
      }, 'PUT')
      onChanged()
    } catch (err) { fail(err as Error) }
  }

  return (
    <form key={t.version} onSubmit={save} className="mt-2 space-y-2">
      <label className="block">Title<input name="title" required maxLength={200} defaultValue={t.title} className={box} /></label>
      <label className="block">Description<textarea name="description" maxLength={10000} rows={3} defaultValue={t.description} className={box} /></label>
      <label className="block">Priority
        <select name="priority" defaultValue={t.priority} className={box}>
          {['LOW', 'MEDIUM', 'HIGH', 'URGENT'].map(p => <option key={p}>{p}</option>)}
        </select>
      </label>
      <label className="block">Assignee
        <select name="assignee_id" defaultValue={t.assignee_id ?? ''} className={box}>
          <option value="">Unassigned</option>
          {data.people.map(p => <option key={p.id} value={p.id}>{p.display_name}</option>)}
        </select>
      </label>
      <label className="block">Due date<input type="date" name="due_date" defaultValue={t.due_date ?? ''} className={box} /></label>
      <div className="flex flex-wrap gap-2">
        <button className="rounded-lg bg-indigo-600 px-3 py-1 text-white">Save</button>
        <button type="button" className="text-red-600 dark:text-red-400"
          onClick={() => confirming ? api(`tickets/${id}`, undefined, 'DELETE').then(onChanged).catch(fail) : setConfirming(true)}>
          {confirming ? 'Confirm permanent delete' : 'Delete ticket'}
        </button>
      </div>
    </form>
  )
}
