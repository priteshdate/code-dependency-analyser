import { Network, Settings } from 'lucide-react'

function Header({ projectData }) {
    const cycles = projectData.totalCycles
    return (
        <header className="flex h-12 shrink-0 items-center gap-3 border-b border-[#1e2740] bg-[#0d1220] px-4">
            <Network size={18} className="text-blue-400" />
            <h1 className="truncate text-sm font-semibold text-white">Code Dependency Analyzer</h1>
            <span className="ml-auto flex shrink-0 items-center gap-2 text-xs text-zinc-400">
                <span className={`size-2 rounded-full ${cycles ? 'bg-red-400' : 'bg-green-400'}`} />
                Analysis loaded, {cycles} {cycles === 1 ? 'cycle' : 'cycles'}
            </span>
            <button disabled aria-label="Settings" title="No settings available yet" className="text-zinc-500">
                <Settings size={16} />
            </button>
        </header>
    )
}

export default Header
