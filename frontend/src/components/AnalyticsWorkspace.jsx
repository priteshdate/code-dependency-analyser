import ConsolidationView from './ConsolidationView.jsx'
import { ArrowUpRight, ShieldAlert } from 'lucide-react'

export const card = 'rounded-xl border border-[#1e2740] bg-[#0d1220] p-4 shadow-lg shadow-black/20'

const Metric = ({ label, value, hint, color = 'text-white' }) => (
    <div className={card} title={hint}>
        <p className="text-xs text-zinc-400">{label}</p>
        <p className={`mt-1 break-all text-2xl font-semibold tabular-nums ${color}`}>{value}</p>
    </div>
)

const Empty = ({ children }) => <p className={`${card} text-center text-sm text-zinc-400`}>{children}</p>

function AnalyticsWorkspace({ view, projectData, setSelectedClass, consolidationState }) {
    const { cycles, rankings, topologicalSort: topo, dependencies, couplingScores } = projectData

    const chip = (name, style) => (
        <button key={name} onClick={() => setSelectedClass(name)}
                className={`rounded-md border px-2 py-1 font-mono text-xs transition hover:brightness-150 ${style}`}>
            {name}
        </button>
    )

    let title, help, body

    if (view === 'cycles') {
        const counts = {}
        cycles.forEach((c) => new Set(c).forEach((n) => { counts[n] = (counts[n] || 0) + 1 }))
        const affected = Object.entries(counts).sort((a, b) => b[1] - a[1])
        title = 'Circular Dependency Analysis'
        help = 'A cycle is a chain of dependencies that leads back to where it started.'
        body = (
            <>
                <div className="grid grid-cols-2 gap-3">
                    <Metric label="Cycles detected" value={cycles.length} color={cycles.length ? 'text-red-400' : 'text-green-400'} />
                    <Metric label="Affected classes" value={affected.length} hint="Classes that appear in at least one cycle" />
                </div>
                {!cycles.length && <Empty>No circular dependencies found.</Empty>}
                {affected.length > 0 && (
                    <div className={card}>
                        <h3 className="mb-3 text-xs font-semibold">Cycles per class</h3>
                        {affected.map(([name, n]) => (
                            <div key={name} className="mb-2 grid grid-cols-[minmax(0,12rem)_1fr_2rem] items-center gap-2 text-xs">
                                {chip(name, 'truncate border-red-500/30 text-red-300')}
                                <div className="grow-x h-1.5 rounded bg-red-500" style={{ width: `${(n / cycles.length) * 100}%` }} />
                                <span className="text-right tabular-nums">{n}</span>
                            </div>
                        ))}
                    </div>
                )}
                {cycles.map((cycle, i) => (
                    <div key={i} className={`${card} border-l-2 border-l-red-500`}>
                        <p className="mb-2 text-xs text-zinc-400">Cycle {i + 1}</p>
                        <div className="flex flex-wrap items-center gap-2">
                            {cycle.map((name, j) => (
                                <span key={j} className="flex items-center gap-2">
                                    {j > 0 && <span className="text-red-400">→</span>}
                                    {chip(name, 'border-red-500/40 bg-red-500/10 text-red-200')}
                                </span>
                            ))}
                        </div>
                    </div>
                ))}
            </>
        )
    } else if (view === 'impact') {
        const impactRankings = Object.entries(projectData.impactResults)
            .map(([className, impacted]) => ({ className, impacted }))
            .sort((a, b) => b.impacted.length - a.impacted.length)
        const maxImpact = impactRankings[0]?.impacted.length || 1
        const atRisk = impactRankings.filter(item => item.impacted.length > 0).length
        title = 'Impact Analysis'
        help = 'Shows the transitive reach of a class: the code that may be affected when it changes.'
        body = <>
            <div className="grid grid-cols-2 gap-3 xl:grid-cols-3">
                <Metric label="Classes with downstream impact" value={atRisk} hint="Classes that affect at least one other class" color="text-violet-300" />
                <Metric label="Highest impact radius" value={impactRankings[0]?.impacted.length ?? 0} hint="Largest number of downstream classes" color="text-amber-300" />
                <Metric label="Classes analyzed" value={impactRankings.length} />
            </div>
            {!impactRankings.length && <Empty>No impact results available.</Empty>}
            <div className={`${card} overflow-hidden p-0`}>
                <div className="flex items-center justify-between border-b border-slate-800 px-4 py-3"><div><h3 className="text-xs font-semibold text-slate-200">Change impact ranking</h3><p className="mt-0.5 text-[11px] text-slate-500">Select a class to inspect its complete impact set.</p></div><ShieldAlert size={16} className="text-amber-400" /></div>
                <div className="divide-y divide-slate-800/80">
                    {impactRankings.map((item, index) => <button key={item.className} onClick={() => setSelectedClass(item.className)} className="group grid w-full grid-cols-[2rem_minmax(0,1fr)_3rem] items-center gap-3 px-4 py-3 text-left transition hover:bg-slate-800/50"><span className="text-xs tabular-nums text-slate-600">{String(index + 1).padStart(2, '0')}</span><span><span className="block truncate font-mono text-xs text-slate-200 group-hover:text-blue-300">{item.className}</span><span className="mt-1 block h-1 overflow-hidden rounded-full bg-slate-800"><span className="block h-full rounded-full bg-violet-400/80" style={{ width: `${(item.impacted.length / maxImpact) * 100}%` }} /></span></span><span className="flex items-center justify-end gap-1 text-xs tabular-nums text-violet-300">{item.impacted.length}<ArrowUpRight size={12} /></span></button>)}
                </div>
            </div>
        </>
    } else if (view === 'coupling') {
        const total = Object.values(couplingScores).reduce((a, b) => a + b, 0)
        const max = rankings[0]?.couplingScore || 1
        title = 'Coupling Analysis'
        help = 'Coupling measures how strongly a class is connected to other classes.'
        body = (
            <>
                <div className="grid grid-cols-2 gap-3 xl:grid-cols-3">
                    <Metric label="Overall coupling" value={total} hint="Sum of all class coupling scores" />
                    <Metric label="Average per class" value={(total / (Object.keys(couplingScores).length || 1)).toFixed(1)} />
                    <Metric label="Highest score" value={rankings[0]?.couplingScore ?? 0} color="text-orange-400" />
                </div>
                {!rankings.length && <Empty>No coupling results available.</Empty>}
                <ol className={`${card} space-y-2`}>
                    {rankings.map((item, i) => (
                        <li key={item.className}>
                            <button onClick={() => setSelectedClass(item.className)}
                                    className={`w-full rounded-lg p-2 text-left transition hover:bg-white/5 ${item.couplingScore === max ? 'bg-orange-500/10 ring-1 ring-orange-500/40' : ''}`}>
                                <span className="mb-1 flex justify-between gap-2 font-mono text-xs">
                                    <span className="truncate">{i + 1}. {item.className}</span>
                                    <span className="text-orange-400">{item.couplingScore}{item.couplingScore === max && ', highest'}</span>
                                </span>
                                <span className="block h-2 rounded-full bg-zinc-800">
                                    <span className="grow-x block h-full rounded-full bg-orange-500" style={{ width: `${(item.couplingScore / max) * 100}%` }} />
                                </span>
                            </button>
                        </li>
                    ))}
                </ol>
            </>
        )
    } else if (view === 'topo') {
        const blocked = Object.keys(dependencies).filter((n) => !topo.order.includes(n))
        title = 'Topological Sort Analysis'
        help = 'A topological order lists classes so that dependency constraints are respected.'
        body = (
            <>
                <p className={`${card} text-sm ${topo.valid ? 'text-green-400' : 'text-red-400'}`}>
                    {topo.valid ? 'A valid topological order exists.'
                        : 'No complete order exists. Classes in a cycle wait on each other, so they, and any classes waiting on them, cannot be processed.'}
                </p>
                <div className={card}>
                    <h3 className="mb-3 text-xs font-semibold">Processed ({topo.order.length})</h3>
                    <div className="flex flex-wrap gap-2">
                        {topo.order.map((n, i) => <span key={n} className="flex items-center gap-1 text-xs text-zinc-500">{i + 1}{chip(n, 'border-green-500/40 text-green-300')}</span>)}
                    </div>
                    {!topo.order.length && <p className="text-xs text-zinc-500">No classes could be processed.</p>}
                </div>
                {blocked.length > 0 && (
                    <div className={card}>
                        <h3 className="mb-3 text-xs font-semibold">Blocked ({blocked.length})</h3>
                        <div className="flex flex-wrap gap-2">{blocked.map((n) => chip(n, 'border-dashed border-red-500/50 text-red-300'))}</div>
                    </div>
                )}
            </>
        )
    } else {
        title = 'Consolidation Analysis'
        help = 'Consolidation simulates merging several classes into one. Your code is not changed.'
        body = <ConsolidationView projectData={projectData} state={consolidationState} />
    }

    return (
        <main className="fade-in min-h-0 min-w-0 flex-1 space-y-3 overflow-y-auto p-4">
            <div>
                <h2 className="text-base font-semibold text-white">{title}</h2>
                <p className="text-xs text-zinc-400">{help}</p>
            </div>
            {body}
        </main>
    )
}

export default AnalyticsWorkspace
