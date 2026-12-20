
function Sidebar({ projectData }) {
    return (
        <aside className="w-64 border-r border-zinc-800 p-4">
            <h2 className="text-sm font-semibold text-zinc-400 mb-4">
                PROJECT OVERVIEW
            </h2>

            <div className="space-y-3">
                <div className="bg-zinc-900 border border-zinc-800 rounded-lg p-3">
                    <p className="text-xs text-zinc-500">Total Classes</p>
                    <p className="text-2xl font-semibold">
                        {projectData.totalClasses}
                    </p>
                </div>

                <div className="bg-zinc-900 border border-zinc-800 rounded-lg p-3">
                    <p className="text-xs text-zinc-500">Total Dependencies</p>
                    <p className="text-2xl font-semibold">
                        {projectData.totalDependencies}
                    </p>
                </div>

                <div className="bg-zinc-900 border border-zinc-800 rounded-lg p-3">
                    <p className="text-xs text-zinc-500">Circular Dependencies</p>
                    <p className="text-2xl font-semibold">
                        {projectData.totalCycles}
                    </p>
                </div>
            </div>
        </aside>
    )
}

export default Sidebar
