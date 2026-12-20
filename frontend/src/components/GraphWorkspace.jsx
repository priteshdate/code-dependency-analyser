function GraphWorkspace({ projectData }) {
    return (
        <main className="flex-1 min-w-0 p-5">
            <div className="flex items-center justify-between mb-4">
                <div>
                    <h2 className="text-lg font-semibold">Dependency Graph</h2>
                    <p className="text-xs text-zinc-500 mt-1">
                        Visual representation of project dependencies
                    </p>
                </div>

                <button className="px-3 py-2 text-xs bg-zinc-800 rounded-md hover:bg-zinc-700">
                    Reset View
                </button>
            </div>

            <div className="h-[calc(100vh-150px)] min-h-[400px] border border-zinc-800 rounded-xl bg-zinc-900/40 flex items-center justify-center">
                <div className="text-center">
                    <p className="text-zinc-400 text-sm">
                        Dependency graph will appear here
                    </p>
                    <p className="text-zinc-600 text-xs mt-2">
                        Powered by Cytoscape.js
                    </p>
                </div>
            </div>
        </main>
    )
}

export default GraphWorkspace