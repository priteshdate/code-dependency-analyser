function DetailsPanel({ projectData }) {
    return (
        <aside className="w-72 shrink-0 border-l border-zinc-800 p-4">
            <h2 className="text-sm font-semibold text-zinc-400 mb-5">
                CLASS DETAILS
            </h2>

            <div className="text-center py-10">
                <p className="text-sm text-zinc-500">
                    Select a class from the graph
                </p>
                <p className="text-xs text-zinc-600 mt-2">
                    Class information will appear here
                </p>
            </div>
        </aside>
    )
}

export default DetailsPanel