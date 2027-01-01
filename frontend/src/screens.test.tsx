import { cleanup, fireEvent, render, screen } from '@testing-library/react'
import { afterEach, expect, test, vi } from 'vitest'
import { AuthScreen } from './auth'
import { Board } from './board'
import { Members } from './members'
import { Settings } from './settings'

// Fake API: each call is answered by the handler and recorded
function api(handler: (url: string, method: string) => unknown, status = 200) {
  const fetch = vi.fn(async (url: string, init?: RequestInit) =>
    new Response(JSON.stringify(handler(url, init?.method ?? 'GET')), { status }))
  vi.stubGlobal('fetch', fetch)
  vi.stubGlobal('navigator', { locks: { request: (_: string, run: () => unknown) => run() } })
  return fetch
}
afterEach(() => { cleanup(); vi.unstubAllGlobals() })

test('sign-in screen switches to registration', () => {
  api(() => ({}), 401)
  render(<AuthScreen onUser={() => {}} />)
  fireEvent.click(screen.getByText('Create an account'))
  expect(screen.getByLabelText('Display name')).toBeTruthy()
})

test('board shows tickets and sends a status change', async () => {
  const ticket = { id: 't1', number: 1, title: 'Fix login', priority: 'HIGH', status: 'BACKLOG', version: 0 }
  const fetch = api((_, method) => ({ data: method === 'GET' ? [ticket] : { ...ticket, status: 'DONE', version: 1 } }))
  render(<Board projectId="p1" />)
  fireEvent.change(await screen.findByLabelText('Status of ticket 1'), { target: { value: 'DONE' } })
  await vi.waitFor(() => expect(fetch).toHaveBeenCalledWith('/api/tickets/t1', expect.objectContaining({ method: 'PATCH' })))
})

test('members can be removed', async () => {
  const fetch = api(() => ({ data: [{ user_id: 'u1', display_name: 'Ana', email: 'a@x.io', role: 'VIEWER' }] }))
  render(<Members projectId="p1" />)
  fireEvent.click(await screen.findByText('Remove'))
  await vi.waitFor(() => expect(fetch).toHaveBeenCalledWith('/api/projects/p1/members/u1', expect.objectContaining({ method: 'DELETE' })))
})

test('changing email asks for the password', () => {
  render(<Settings profile={{ display_name: 'Ana', email: 'a@x.io', theme: 'SYSTEM', has_avatar: false }} photo="" onSaved={() => {}} onPhoto={() => {}} />)
  expect(screen.queryByLabelText('Current password')).toBeNull()
  fireEvent.change(screen.getByLabelText('Email'), { target: { value: 'b@x.io' } })
  expect(screen.getByLabelText('Current password')).toBeTruthy()
})
