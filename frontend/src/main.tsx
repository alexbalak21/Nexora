import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import '@fontsource-variable/inter'
import './assets/styles/main.css'
import { AppLayout } from './layouts/AppLayout'
import { Upcoming } from './features/Upcoming'
import { nav } from './router/nav'

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <BrowserRouter>
      <Routes>
        <Route path="/app" element={<AppLayout />}>
          {nav.map((n) => <Route key={n.path} path={n.path} element={<Upcoming title={n.label} step={n.step} />} />)}
        </Route>
        <Route path="*" element={<Navigate to="/app/overview" replace />} />
      </Routes>
    </BrowserRouter>
  </StrictMode>,
)
