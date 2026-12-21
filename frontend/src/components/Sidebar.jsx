import { Box, ArrowRightLeft, RefreshCw } from 'lucide-react'

function Sidebar({ projectData }) {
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
        </aside>
    )
}

export default Sidebar
