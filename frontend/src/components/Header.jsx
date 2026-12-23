
import { useRef } from 'react'
import { Braces, ChevronRight, CircleCheck, CircleAlert, FolderUp, LoaderCircle } from 'lucide-react'

function Header({ projectData, onFolderUpload, uploading, uploadError }) {
    const cycles = projectData.totalCycles
    const folderInput = useRef(null)

    return (
        <header className="flex min-h-[4.5rem] shrink-0 items-center gap-3 border-b border-slate-800/90 bg-[#0b1120] px-4 sm:px-6">
            <div className="grid size-9 shrink-0 place-items-center rounded-xl border border-blue-400/25 bg-blue-500/10 text-blue-300 shadow-lg shadow-blue-950/30">
                <Braces size={19} strokeWidth={2.2} />
            </div>
            <div className="min-w-0">
                <h1 className="truncate text-sm font-semibold tracking-tight text-slate-100">Code Dependency Analyzer</h1>
                <div className="mt-0.5 hidden items-center gap-1 text-[11px] text-slate-500 sm:flex">
                    <span>Workspace</span><ChevronRight size={11} /><span className="font-medium text-slate-400">Java project</span>
                </div>
            </div>

            <span className="ml-auto hidden shrink-0 items-center gap-2 rounded-full border border-slate-800 bg-slate-900/60 px-3 py-1.5 text-xs text-slate-400 md:flex">
                {cycles ? <CircleAlert size={13} className="text-amber-400" /> : <CircleCheck size={13} className="text-emerald-400" />}
                Analysis ready · {cycles} {cycles === 1 ? 'cycle' : 'cycles'}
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
                className="flex shrink-0 items-center gap-2 rounded-lg border border-blue-400/30 bg-blue-500 px-3 py-2 text-xs font-semibold text-white shadow-lg shadow-blue-950/30 transition hover:bg-blue-400 disabled:cursor-not-allowed disabled:opacity-50"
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
