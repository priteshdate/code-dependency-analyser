import { Box, ArrowRightLeft, RefreshCw, Network, Gauge, ListOrdered, Combine } from 'lucide-react'

const views = [
    { id: 'graph', label: 'Dependency graph', icon: Network },
    { id: 'cycles', label: 'Circular Dependency Analysis', icon: RefreshCw },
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
        <aside className="shrink-0 border-b border-[#232830] bg-[#12151a] lg:w-56 lg:border-r lg:border-b-0">
            <h2 className="border-b border-[#232830] px-4 py-3 text-xs font-semibold text-zinc-400">
                Project overview
            </h2>

            <dl className="grid grid-cols-3 lg:grid-cols-1">
                {stats.map(({ label, value, icon: Icon }) => (
                    <div key={label} className="border-b border-[#232830] px-4 py-3">
                        <dt className="flex items-center gap-2 text-xs text-zinc-500">
                            <Icon size={13} /> {label}
                        </dt>
                        <dd className="mt-1 text-2xl font-semibold tabular-nums text-white">{value}</dd>
                    </div>
                ))}
            </dl>

            <nav aria-label="Analysis options" className="p-2">
                <h2 className="px-2 py-2 text-xs font-semibold text-zinc-400">Analysis options</h2>
                {views.map(({ id, label, icon: Icon }) => (
                    <button key={id} onClick={() => setView(id)} aria-current={view === id ? 'page' : undefined}
                            className={`relative flex w-full items-center gap-2 rounded-md px-3 py-2 text-left text-xs transition active:scale-[.98] ${view === id ? 'bg-blue-500/15 text-white' : 'text-zinc-400 hover:translate-x-0.5 hover:bg-white/5 hover:text-white'}`}>
                        <span className={`absolute inset-y-1.5 left-0 w-0.5 rounded bg-blue-400 transition-transform duration-300 ${view === id ? 'scale-y-100' : 'scale-y-0'}`} />
                        <Icon size={14} className="shrink-0" /> {label}
                    </button>
                ))}
            </nav>
        </aside>
    )
}

export default Sidebar
