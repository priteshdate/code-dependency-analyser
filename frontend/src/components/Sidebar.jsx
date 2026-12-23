import { Box, ArrowRightLeft, RefreshCw, Network, Gauge, ListOrdered, Combine, Radar } from 'lucide-react'

const views = [
    { id: 'graph', label: 'Dependency graph', icon: Network },
    { id: 'cycles', label: 'Circular Dependency Analysis', icon: RefreshCw },
    { id: 'impact', label: 'Impact Analysis', icon: Radar },
    { id: 'coupling', label: 'Coupling Analysis', icon: Gauge },
    { id: 'topo', label: 'Topological Sort Analysis', icon: ListOrdered },
    { id: 'merge', label: 'Consolidation Analysis', icon: Combine },
]

function Sidebar({ projectData, view, setView }) {
    const stats = [
        { label: 'Classes', value: projectData.totalClasses, icon: Box },
        { label: 'Dependencies', value: projectData.totalDependencies, icon: ArrowRightLeft },
        { label: 'Cycles', value: projectData.totalCycles, icon: RefreshCw },
    ]

    return (
        <aside className="shrink-0 border-b border-slate-800/90 bg-[#0d1422] lg:w-64 lg:border-r lg:border-b-0">
            <h2 className="px-5 pb-2 pt-5 text-[11px] font-semibold uppercase tracking-[0.13em] text-slate-500">
                Project overview
            </h2>

            <dl className="mx-3 grid grid-cols-3 overflow-hidden rounded-xl border border-slate-800 bg-slate-900/35 lg:grid-cols-1">
                {stats.map(({ label, value, icon: Icon }) => (
                    <div key={label} className="border-b border-slate-800/80 px-3 py-3 last:border-0 lg:px-4">
                        <dt className="flex items-center gap-2 text-[11px] text-slate-500">
                            <Icon size={13} /> {label}
                        </dt>
                        <dd className="mt-1 text-xl font-semibold tabular-nums tracking-tight text-slate-100">{value}</dd>
                    </div>
                ))}
            </dl>

            <nav aria-label="Analysis options" className="p-3 pt-4">
                <h2 className="px-2 pb-2 text-[11px] font-semibold uppercase tracking-[0.13em] text-slate-500">Analysis</h2>
                {views.map(({ id, label, icon: Icon }) => (
                    <button key={id} onClick={() => setView(id)} aria-current={view === id ? 'page' : undefined}
                            className={`relative flex w-full items-center gap-2.5 rounded-lg px-3 py-2.5 text-left text-xs transition active:scale-[.98] ${view === id ? 'bg-blue-500/15 font-medium text-blue-100 shadow-sm ring-1 ring-inset ring-blue-400/15' : 'text-slate-400 hover:bg-slate-800/70 hover:text-slate-100'}`}>
                        <span className={`absolute inset-y-2 left-0 w-0.5 rounded bg-blue-400 transition-transform duration-300 ${view === id ? 'scale-y-100' : 'scale-y-0'}`} />
                        <Icon size={14} className="shrink-0" /> {label}
                    </button>
                ))}
            </nav>
        </aside>
    )
}

export default Sidebar
