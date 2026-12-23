
import { useEffect, useState } from 'react'
import Header from './components/Header'
import Sidebar from './components/Sidebar'
import GraphWorkspace from './components/GraphWorkspace'
import DetailsPanel from './components/DetailsPanel'
import AnalyticsWorkspace from './components/AnalyticsWorkspace'

function App() {
    const [projectData, setProjectData] = useState(null)
    const [error, setError] = useState(null)
    const [selectedClass, setSelectedClass] = useState(null)
    const [view, setView] = useState('graph')
    const [uploading, setUploading] = useState(false)
    const [uploadError, setUploadError] = useState(null)

    const consolidationState = useState({
        picked: [],
        result: null,
        error: null,
        busy: null
    })

    const handleFolderUpload = async (event) => {
        const files = Array.from(event.target.files)

        if (files.length === 0) {
            setUploadError('Please select a project folder.')
            return
        }

        const formData = new FormData()

        files.forEach((file) => {
            const relativePath = file.webkitRelativePath
                .split('/')
                .slice(1)
                .join('/')

            if (!relativePath.toLowerCase().endsWith('.java')) {
                return
            }

            formData.append('files', file)
            formData.append('paths', relativePath)
        })

        if (formData.getAll('files').length === 0) {
            setUploadError('No Java files found in the selected folder.')
            return
        }

        setUploading(true)
        setUploadError(null)

        try {
            const response = await fetch('/api/analysis/upload', {
                method: 'POST',
                body: formData,
            })

            if (!response.ok) {
                throw new Error('Project upload failed. Please try again.')
            }

            const data = await response.json()

            setProjectData(data)
            setSelectedClass(null)
            consolidationState[1]({
                picked: [],
                result: null,
                error: null,
                busy: null
            })
            setView('graph')

        } catch (err) {
            setUploadError(err.message)

        } finally {
            setUploading(false)
            event.target.value = ''
        }
    }

    useEffect(() => {
        fetch('/api/analysis')
            .then((response) => {
                if (!response.ok) {
                    throw new Error('Failed to load project data')
                }
                return response.json()
            })
            .then(setProjectData)
            .catch((err) => setError(err.message))
    }, [])

    if (error) {
        return (
            <div role="alert" className="grid h-screen place-items-center text-sm text-red-400">
                {error}
            </div>
        )
    }

    if (!projectData) {
        return (
            <div aria-label="Loading analysis" className="grid h-screen grid-rows-[3rem_1fr] gap-3 p-3 lg:grid-cols-[14rem_1fr_20rem]">
                <div className="skeleton lg:col-span-3" />
                <div className="skeleton" />
                <div className="skeleton" />
                <div className="skeleton" />
            </div>
        )
    }

    return (
        <div className="flex min-h-dvh flex-col bg-[#080b14] text-zinc-200 antialiased">

            <Header
                projectData={projectData}
                onFolderUpload={handleFolderUpload}
                uploading={uploading}
                uploadError={uploadError}
            />

            <div className="flex flex-col lg:h-[calc(100dvh-4.5rem)] lg:flex-row">

                <Sidebar
                    projectData={projectData}
                    view={view}
                    setView={setView}
                />

                <div className={view === 'graph'
                    ? 'fade-in flex min-h-0 min-w-0 flex-1 flex-col'
                    : 'hidden'}
                >
                    <GraphWorkspace
                        projectData={projectData}
                        selectedClass={selectedClass}
                        setSelectedClass={setSelectedClass}
                    />
                </div>

                {view !== 'graph' && (
                    <AnalyticsWorkspace
                        key={view}
                        view={view}
                        projectData={projectData}
                        setSelectedClass={setSelectedClass}
                        consolidationState={consolidationState}
                    />
                )}

                <DetailsPanel
                    projectData={projectData}
                    selectedClass={selectedClass}
                    setSelectedClass={setSelectedClass}
                />

            </div>
        </div>
    )
}

export default App
