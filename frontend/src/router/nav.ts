import { Bell, Calendar, FolderKanban, Inbox, LayoutDashboard, MessageCircle, Settings, Users } from 'lucide-react'

export const nav = [
  { path: 'overview', label: 'Overview', icon: LayoutDashboard, step: 6 },
  { path: 'my-issues', label: 'My issues', icon: Inbox, step: 4 },
  { path: 'projects', label: 'Projects', icon: FolderKanban, step: 3 },
  { path: 'calendar', label: 'Calendar', icon: Calendar, step: 4 },
  { path: 'people', label: 'People & teams', icon: Users, step: 3 },
  { path: 'messages', label: 'Messages', icon: MessageCircle, step: 6 },
  { path: 'notifications', label: 'Notifications', icon: Bell, step: 7 },
  { path: 'settings', label: 'Settings', icon: Settings, step: 2 },
]
