function Header() {
    return (
        <header className="h-14 border-b border-zinc-800 flex items-center justify-between px-5">
            <h1 className="text-lg font-bold text-emerald-400">
                CODE ANALYZER
            </h1>

            <div className="text-sm text-zinc-400">
                Code Dependency Analyzer
            </div>
        </header>
    )
}

export default Header