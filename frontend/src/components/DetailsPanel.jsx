import { MousePointerClick } from 'lucide-react'

function DetailsPanel({ projectData, selectedClass, setSelectedClass }) {
    const panel = 'shrink-0 border-t border-[#232830] bg-[#12151a] lg:w-80 lg:overflow-y-auto lg:border-t-0 lg:border-l'
    const title = 'border-b border-[#232830] px-4 py-3 text-xs font-semibold text-zinc-400'

    if (!selectedClass) {
        return (
            <aside className={panel}>
                <h2 className={title}>Class details</h2>
                <div className="flex flex-col items-center gap-2 px-4 py-12 text-center">
                    <MousePointerClick size={22} className="text-zinc-600" />
                    <p className="text-sm text-zinc-400">Select a class from the graph</p>
                    <p className="text-xs text-zinc-600">Class information will appear here</p>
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
                    className="block w-full truncate rounded px-2 py-1.5 text-left font-mono text-xs text-zinc-300 transition-colors hover:bg-white/5 hover:text-white focus-visible:outline-2 focus-visible:outline-[#4c8dff]"
                >
                    {className}
                </button>
            ))}
            {items.length === 0 && (
                <p className="px-2 text-xs text-zinc-600">None</p>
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

            <div className="border-b border-[#232830] px-4 py-4">
                <h3 className="break-all font-mono text-base font-semibold text-emerald-400">{selectedClass}</h3>
                <p className="mt-1 text-xs text-zinc-500">Java class</p>
                <div className="mt-4 flex items-baseline justify-between">
                    <span className="text-xs text-zinc-400">Coupling score</span>
                    <span className="text-2xl font-semibold tabular-nums text-white">{couplingScore}</span>
                </div>
            </div>

            {sections.map(({ label, items, dot }) => (
                <section key={label} className="border-b border-[#232830] px-2 py-3">
                    <h4 className="mb-2 flex items-center gap-2 px-2 text-xs font-semibold text-zinc-400">
                        <span className={`size-2 rounded-full ${dot}`} />
                        {label}
                        <span className="ml-auto tabular-nums text-zinc-500">{items.length}</span>
                    </h4>
                    {renderClassList(items)}
                </section>
            ))}
        </aside>
    )
}

export default DetailsPanel
