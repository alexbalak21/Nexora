import { useEffect, useState, type ChangeEvent } from 'react'
import { api, fileRequest } from './auth'

type Attachment = { id: string; filename: string }

export function Attachments({ id, fail }: { id: string; fail: (e: Error) => void }) {
  const [list, setList] = useState<Attachment[]>([])
  const [busy, setBusy] = useState(false)
  useEffect(() => { api<Attachment[]>(`tickets/${id}/attachments`).then(setList).catch(fail) }, [id, fail])

  async function upload(e: ChangeEvent<HTMLInputElement>) {
    const input = e.currentTarget
    const file = input.files?.[0]
    if (!file) return
    const form = new FormData()
    form.append('file', file)
    setBusy(true)
    try {
      const saved = (await (await fileRequest(`tickets/${id}/attachments`, form)).json()).data as Attachment
      setList(l => [...l, saved])
    } catch (err) {
      fail(err as Error)
    } finally {
      setBusy(false)
      input.value = ''
    }
  }

  async function download(a: Attachment) {
    try {
      const url = URL.createObjectURL(await (await fileRequest(`attachments/${a.id}/download`)).blob())
      Object.assign(document.createElement('a'), { href: url, download: a.filename }).click()
      setTimeout(() => URL.revokeObjectURL(url), 1000)
    } catch (err) {
      fail(err as Error)
    }
  }

  return (
    <div className="mt-2 space-y-1">
      {list.map(a => <button key={a.id} onClick={() => download(a)} className="block break-all text-left text-indigo-600 dark:text-indigo-400">{a.filename}</button>)}
      <label className="block">{busy ? 'Uploading…' : 'Attach PNG, JPEG or PDF'}
        <input type="file" accept="image/png,image/jpeg,application/pdf" disabled={busy} onChange={upload} className="w-full" />
      </label>
    </div>
  )
}
