import {useEffect, useState} from 'react'
import Header from './components/Header'
import Sidebar from './components/Sidebar'
import GraphWorkspace from './components/GraphWorkspace'
import DetailsPanel from './components/DetailsPanel'

function App() {

    const [projectData, setProjectData] = useState(null)
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState(null)
    const [selectedClass, setSelectedClass] = useState(null)

    useEffect(() => {

        fetch('/project-data.json')
            .then((response) => {
                if (!response.ok) {
                    throw new Error('Failed to load project data')
                }

                return response.json()
            })
            .then((data) => {
                setProjectData(data)
                setLoading(false)
            })
            .catch((err) => {
                setError(err.message)
                setLoading(false)
            })
    }, [])

    if (loading) {
        return <div className="grid h-screen place-items-center text-sm text-zinc-400">Loading analysis...</div>
    }

    if (error) {
        return <div className="grid h-screen place-items-center text-sm text-red-400">{error}</div>
    }

    return (
        <div className="flex min-h-dvh flex-col bg-[#0b0d10] text-zinc-200 antialiased lg:h-dvh">
            <Header />

            <div className="flex min-h-0 flex-1 flex-col lg:flex-row">
                <Sidebar  projectData={projectData}/>
                <GraphWorkspace
                    projectData={projectData}
                    selectedClass={selectedClass}
                    setSelectedClass={setSelectedClass}
                />
                <DetailsPanel  projectData={projectData}
                               selectedClass={selectedClass}
                               setSelectedClass={setSelectedClass}
                />
            </div>
        </div>
    )
}

export default App
