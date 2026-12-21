import { Network } from 'lucide-react'

function Header() {
    return (
        <header className="flex h-12 shrink-0 items-center gap-3 border-b border-[#232830] bg-[#12151a] px-4">
            <Network size={18} className="text-[#4c8dff]" />
            <h1 className="text-sm font-semibold text-white">Code Dependency Analyzer</h1>
            <span className="ml-auto text-xs text-zinc-500">Java static analysis</span>
        </header>
    )
}

export default Header
