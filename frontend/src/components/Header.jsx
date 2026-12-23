
import { useRef } from 'react'
import { Network, Settings, FolderUp, LoaderCircle } from 'lucide-react'

function Header({ projectData, onFolderUpload, uploading, uploadError }) {
    const cycles = projectData.totalCycles
    const folderInput = useRef(null)

    return (
        <header className="flex min-h-12 shrink-0 items-center gap-3 border-b border-[#1e2740] bg-[#0d1220] px-4">

            <Network size={18} className="shrink-0 text-blue-400" />

            <h1 className="truncate text-sm font-semibold text-white">
                Code Dependency Analyzer
            </h1>

            <span className="ml-auto flex shrink-0 items-center gap-2 text-xs text-zinc-400">
                <span className={`size-2 rounded-full ${cycles ? 'bg-red-400' : 'bg-green-400'}`} />
                Analysis loaded, {cycles} {cycles === 1 ? 'cycle' : 'cycles'}
            </span>

            <input
                ref={folderInput}
                type="file"
                webkitdirectory=""
                multiple
                onChange={onFolderUpload}
                className="hidden"
            />

            <button
                onClick={() => folderInput.current?.click()}
                disabled={uploading}
                className="flex shrink-0 items-center gap-2 rounded-md border border-blue-500/40 bg-blue-500/10 px-3 py-1.5 text-xs font-medium text-blue-300 hover:bg-blue-500/20 disabled:cursor-not-allowed disabled:opacity-50"
            >
                {uploading ? (
                    <LoaderCircle size={14} className="animate-spin" />
                ) : (
                    <FolderUp size={14} />
                )}

                {uploading ? 'Uploading...' : 'Upload Folder'}
            </button>

            {uploadError && (
                <span role="alert" className="text-xs text-red-400">
                    {uploadError}
                </span>
            )}

        </header>
    )
}

export default Header
