import { useCallback, useEffect, useState, type FormEvent } from 'react'
import { api } from './auth'

type Named = { id: string; name: string }
type Message = { id: string; author: string; body: string }
type Notice = { id: string; text: string; read_at: string | null }
const box = 'rounded-lg border border-slate-200 bg-white px-3 py-2 dark:border-zinc-700 dark:bg-zinc-900'

export function Messages() {
  const [workspaces, setWorkspaces] = useState<Named[]>([])
  const [chats, setChats] = useState<Named[]>([])
  const [active, setActive] = useState('')
  const [messages, setMessages] = useState<Message[]>([])
  const [notices, setNotices] = useState<Notice[]>([])
  const [error, setError] = useState('')
  const fail = useCallback((e: Error) => setError(e.message), [])

  const refresh = useCallback(async () => {
    setChats(await api<Named[]>('conversations'))
    setNotices(await api<Notice[]>('notifications'))
    if (active) setMessages(await api<Message[]>(`conversations/${active}/messages`))
  }, [active])

  useEffect(() => { api<Named[]>('workspaces').then(setWorkspaces).catch(fail) }, [fail])
  useEffect(() => {
    setMessages([])
    refresh().catch(fail)
    const timer = setInterval(() => refresh().catch(fail), 5000)
    return () => clearInterval(timer)
  }, [refresh, fail])

  async function submit(e: FormEvent<HTMLFormElement>, path: string) {
    e.preventDefault()
    const form = e.currentTarget
    setError('')
    try {
      const result = await api<{ id?: string }>(path, Object.fromEntries(new FormData(form)))
      form.reset()
      if (result.id) setActive(result.id)
      await refresh()
    } catch (err) { fail(err as Error) }
  }

  return (
    <div className="space-y-3">
      {error && <p role="alert" className="text-red-600 dark:text-red-400">{error}</p>}
      <details>
        <summary>Notifications ({notices.filter(n => !n.read_at).length} unread)</summary>
        <button className={box} onClick={() => api('notifications/read-all', {}).then(refresh).catch(fail)}>Mark all read</button>
        {notices.map(n => <p key={n.id} className={n.read_at ? 'text-slate-500' : 'font-semibold'}>{n.text}</p>)}
      </details>
      <form onSubmit={e => submit(e, 'conversations')} className="flex flex-wrap gap-2">
        <select name="workspace_id" required aria-label="Workspace" className={box}>
          {workspaces.map(w => <option key={w.id} value={w.id}>{w.name}</option>)}
        </select>
        <input name="email" type="email" required aria-label="Member email" placeholder="Member’s email" className={box} />
        <button className={box}>Start chat</button>
      </form>
      <div className="flex flex-wrap gap-2">
        {chats.map(c => <button key={c.id} onClick={() => setActive(c.id)} aria-pressed={active === c.id} className={`${box} aria-pressed:border-indigo-600`}>{c.name}</button>)}
      </div>
      {active && <>
        {messages.map(m => <p key={m.id} className="break-words"><strong>{m.author}:</strong> {m.body}</p>)}
        <form key={active} onSubmit={e => submit(e, `conversations/${active}/messages`)} className="flex gap-2">
          <input name="body" required maxLength={5000} aria-label="Message" placeholder="Write a message" className={`${box} min-w-0 flex-1`} />
          <button className="rounded-lg bg-indigo-600 px-3 py-2 text-white">Send</button>
        </form>
      </>}
    </div>
  )
}
