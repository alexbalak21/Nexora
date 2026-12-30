export function Upcoming({ title, step }: { title: string; step: number }) {
  return (
    <section className="rounded-xl border border-line bg-surface p-6">
      <h1 className="text-2xl font-bold">{title}</h1>
      <p className="mt-2 text-sm text-muted">This screen is not built yet. It arrives in step {step}.</p>
    </section>
  )
}
