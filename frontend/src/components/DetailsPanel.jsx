import { MousePointerClick, GitFork, Network, Radio } from 'lucide-react'

function DetailsPanel({ projectData, selectedClass, setSelectedClass }) {
    const panel = 'shrink-0 border-t border-slate-800/90 bg-[#0d1422] lg:w-[21rem] lg:overflow-y-auto lg:border-t-0 lg:border-l'
    const title = 'border-b border-slate-800/90 px-5 py-4 text-[11px] font-semibold uppercase tracking-[0.13em] text-slate-500'

    if (!selectedClass) {
        return (
            <aside className={panel}>
                <h2 className={title}>Class details</h2>
                <div className="flex flex-col items-center gap-2 px-6 py-14 text-center">
                    <div className="grid size-11 place-items-center rounded-xl border border-slate-800 bg-slate-900/60"><MousePointerClick size={19} className="text-slate-500" /></div>
                    <p className="mt-1 text-sm font-medium text-slate-300">Select a class to inspect</p>
                    <p className="text-xs leading-5 text-slate-500">Choose any node in the dependency graph to view its connections and impact.</p>
                </div>
            </aside>
        )
    }

    const dependencies = projectData.dependencies[selectedClass] || []
    const dependents = projectData.reverseDependencies[selectedClass] || []
    const impact = projectData.impactResults[selectedClass] || []
    const couplingScore = projectData.couplingScores[selectedClass] ?? 0

    const renderClassList = (items) => (
        <div>
            {items.map((className) => (
                <button
                    key={className}
                    onClick={() => setSelectedClass(className)}
                    className="block w-full truncate rounded-md px-2 py-1.5 text-left font-mono text-xs text-slate-300 transition-colors hover:bg-slate-800 hover:text-white focus-visible:outline-2 focus-visible:outline-blue-400"
                >
                    {className}
                </button>
            ))}
            {items.length === 0 && (
                <p className="px-2 text-xs text-slate-600">None</p>
            )}
        </div>
    )

    const sections = [
        { label: 'Dependencies', items: dependencies, dot: 'bg-orange-400' },
        { label: 'Dependents', items: dependents, dot: 'bg-purple-400' },
        { label: 'Impact analysis', items: impact, dot: 'bg-zinc-500' },
    ]

    return (
        <aside className={panel}>
            <h2 className={title}>Class details</h2>

            <div className="border-b border-slate-800/90 px-5 py-5">
                <div className="flex items-start justify-between gap-3"><div><h3 className="break-all font-mono text-base font-semibold text-emerald-300">{selectedClass}</h3><p className="mt-1 text-xs text-slate-500">Java class</p></div><span className="rounded-full border border-emerald-400/20 bg-emerald-400/10 px-2 py-1 text-[10px] font-semibold uppercase tracking-wide text-emerald-300">Class</span></div>
                <div className="mt-5 grid grid-cols-3 gap-2">
                    <div className="rounded-lg border border-slate-800 bg-slate-900/50 p-2.5"><Network size={13} className="text-blue-400"/><p className="mt-2 text-lg font-semibold tabular-nums text-white">{couplingScore}</p><p className="text-[10px] text-slate-500">Coupling</p></div>
                    <div className="rounded-lg border border-slate-800 bg-slate-900/50 p-2.5"><GitFork size={13} className="text-amber-400"/><p className="mt-2 text-lg font-semibold tabular-nums text-white">{dependencies.length}</p><p className="text-[10px] text-slate-500">Depends on</p></div>
                    <div className="rounded-lg border border-slate-800 bg-slate-900/50 p-2.5"><Radio size={13} className="text-violet-400"/><p className="mt-2 text-lg font-semibold tabular-nums text-white">{dependents.length}</p><p className="text-[10px] text-slate-500">Used by</p></div>
                </div>
            </div>

            {sections.map(({ label, items, dot }) => (
                <section key={label} className="border-b border-slate-800/90 px-3 py-4">
                    <h4 className="mb-2 flex items-center gap-2 px-2 text-xs font-semibold text-slate-400">
                        <span className={`size-2 rounded-full ${dot}`} />
                        {label}
                        <span className="ml-auto tabular-nums text-slate-500">{items.length}</span>
                    </h4>
                    {renderClassList(items)}
                </section>
            ))}
        </aside>
    )
}

export default DetailsPanel
