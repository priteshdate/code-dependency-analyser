import {useEffect, useState} from 'react'
import Header from './components/Header'
import Sidebar from './components/Sidebar'
import GraphWorkspace from './components/GraphWorkspace'
import DetailsPanel from './components/DetailsPanel'

function App() {

    const [projectData, setProjectData] = useState(null)
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState(null)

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
        return <div>Loading analysis...</div>
    }

    if (error) {
        return <div>{error}</div>
    }

    return (
        <div className="min-h-screen bg-zinc-950 text-white">
            <Header />

            <div className="flex">
                <Sidebar  projectData={projectData}/>
                <GraphWorkspace  projectData={projectData}/>
                <DetailsPanel  projectData={projectData}/>
            </div>
        </div>
    )
}

export default App


