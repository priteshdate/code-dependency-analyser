import { useEffect, useRef, useState } from 'react'
import cytoscape from 'cytoscape'
import { Search, X, LoaderCircle } from 'lucide-react'
import { card } from './AnalyticsWorkspace'

function SimulatedGraph({ graph, originals }) {
    const ref = useRef(null)
    useEffect(() => {
        const ids = new Set([...Object.keys(graph), ...Object.values(graph).flat()])
        const cy = cytoscape({
            container: ref.current,
            elements: [
                ...[...ids].map((id) => ({ data: { id }, classes: originals.includes(id) ? '' : 'merged' })),
                ...Object.entries(graph).flatMap(([source, targets]) =>
                    targets.map((target) => ({ data: { source, target } }))),
            ],
            layout: { name: 'cose' },
            style: [
                { selector: 'node', style: { label: 'data(id)', color: '#e4e4e7', 'font-size': 11, 'text-valign': 'center', width: 'label', height: 'label', padding: '10px', shape: 'round-rectangle', 'background-color': '#161c26', 'border-width': 1, 'border-color': '#4c8dff' } },
                { selector: 'node.merged', style: { 'background-color': '#6d28d9', 'border-width': 3, 'border-color': '#c4b5fd' } },
                { selector: 'edge', style: { width: 1.25, 'line-color': '#3f4a5a', 'target-arrow-color': '#64748b', 'target-arrow-shape': 'triangle', 'curve-style': 'bezier' } },
            ],
        })
        return () => cy.destroy()
    }, [graph, originals])
    return <div ref={ref} className="h-80" />
}

function Result({ data, originals }) {
    const color = { decreased: 'text-green-400', increased: 'text-orange-400' }[data.couplingStatus] || 'text-zinc-300'
    return (
        <div className="fade-in space-y-3" role="status">
            <div className="grid grid-cols-1 gap-3 sm:grid-cols-3">
                {[['Original coupling', data.originalTotalCoupling], ['Simulated coupling', data.simulatedTotalCoupling], ['Difference', data.couplingDifference]].map(([label, value]) => (
                    <div key={label} className={card}>
                        <p className="text-xs text-zinc-400">{label}</p>
                        <p className="mt-1 text-2xl font-semibold tabular-nums">{value}</p>
                    </div>
                ))}
            </div>
            <p className={`text-sm font-semibold ${color}`}>Coupling {data.couplingStatus}</p>
            <div className={card}>
                <p className="mb-2 text-xs text-zinc-400">Simulated dependency graph. Purple marks a class that is new in the simulation.</p>
                <SimulatedGraph graph={data.simulatedGraph} originals={originals} />
            </div>
        </div>
    )
}

function ConsolidationView({ projectData, state: [state, setState] }) {
    const [query, setQuery] = useState('')
    const [open, setOpen] = useState(false)
    const originals = useRef(Object.keys(projectData.dependencies)).current
    const { picked, result, error, busy } = state
    const key = JSON.stringify(picked)
    const matches = originals.filter((n) => !picked.includes(n) && n.toLowerCase().includes(query.toLowerCase()))

    // Changing the selection always discards the previous result and error
    const pick = (next) => setState((s) => ({ ...s, picked: next, result: null, error: null, busy: null }))
    const add = (name) => { pick([...picked, name]); setQuery('') }

    const highlight = (name) => {
        const i = name.toLowerCase().indexOf(query.toLowerCase())
        return <>{name.slice(0, i)}<mark className="bg-blue-500/30 text-white">{name.slice(i, i + query.length)}</mark>{name.slice(i + query.length)}</>
    }

    async function simulate() {
        setState((s) => ({ ...s, busy: key, result: null, error: null }))
        // Apply a response only if the selection has not changed since the request
        const finish = (patch) => setState((s) => JSON.stringify(s.picked) === key ? { ...s, busy: null, ...patch } : s)
        try {
            const response = await fetch('/api/consolidation', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ classes: picked }),
            })
            if (!response.ok) throw new Error(`Java service returned status ${response.status}. Check that the consolidation endpoint is running.`)
            const data = await response.json()
            const echoed = data.selectedClasses || []
            if (echoed.length !== picked.length || !picked.every((n) => echoed.includes(n))) {
                throw new Error('The response was for a different set of classes, so it was not shown.')
            }
            finish({ result: data })
        } catch (err) {
            finish({ error: err.message })
        }
    }

    const saved = projectData.consolidation

    return (
        <>
            <div className={`${card} space-y-3`}>
                <div onBlur={(e) => { if (!e.currentTarget.contains(e.relatedTarget)) setOpen(false) }}>
                    <label className="flex items-center gap-2 rounded-lg border border-[#1e2740] px-3 py-2 focus-within:border-blue-400">
                        <Search size={14} className="text-zinc-500" />
                        <input value={query} aria-label="Search classes" placeholder="Search classes to merge"
                            onFocus={() => setOpen(true)}
                            onChange={(e) => { setQuery(e.target.value); setOpen(true) }}
                            onKeyDown={(e) => {
                                if (e.key === 'Enter' && open && matches[0]) add(matches[0])
                                if (e.key === 'Escape') setOpen(false)
                            }}
                            className="w-full bg-transparent text-sm outline-none" />
                    </label>
                    {open && (
                        <ul className="fade-in mt-1 max-h-48 overflow-y-auto rounded-lg border border-[#1e2740]">
                            {matches.map((n) => (
                                <li key={n}>
                                    <button onClick={() => add(n)} className="w-full px-3 py-1.5 text-left font-mono text-xs hover:bg-blue-500/10">{highlight(n)}</button>
                                </li>
                            ))}
                            {!matches.length && <li className="px-3 py-2 text-xs text-zinc-500">No matching classes</li>}
                        </ul>
                    )}
                </div>
                <div className="flex flex-wrap gap-2">
                    {picked.map((n) => (
                        <button key={n} onClick={() => pick(picked.filter((p) => p !== n))} aria-label={`Remove ${n}`}
                            className="fade-in flex items-center gap-1 rounded-full border border-purple-500/40 bg-purple-500/15 px-3 py-1 font-mono text-xs text-purple-200 hover:bg-purple-500/30">
                            {n} <X size={12} />
                        </button>
                    ))}
                    {!picked.length && <p className="text-xs text-zinc-500">Choose at least two classes.</p>}
                </div>
                <button onClick={simulate} disabled={picked.length < 2 || busy === key}
                    className="flex items-center gap-2 rounded-lg bg-blue-600 px-4 py-2 text-xs font-semibold text-white transition hover:bg-blue-500 active:scale-95 disabled:cursor-not-allowed disabled:opacity-40">
                    {busy === key && <LoaderCircle size={14} className="animate-spin" />}
                    {busy === key ? 'Simulating' : 'Simulate Consolidation'}
                </button>
            </div>
            {busy === key && <div className="skeleton h-40" />}
            {error && <p role="alert" className="fade-in rounded-lg border border-red-500/40 bg-red-500/10 p-3 text-xs text-red-300">Simulation failed. {error}</p>}
            {result && <Result data={result} originals={originals} />}
            {saved && !result && (
                <details className="text-xs text-zinc-400">
                    <summary className="cursor-pointer py-2">Saved result from the last Java export (not your selection): {saved.selectedClasses.join(', ')}</summary>
                    <Result data={saved} originals={originals} />
                </details>
            )}
        </>
    )
}

export default ConsolidationView
