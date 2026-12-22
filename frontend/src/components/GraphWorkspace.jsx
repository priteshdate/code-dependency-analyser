
import { useEffect, useRef } from 'react'
import cytoscape from 'cytoscape'
import { Maximize } from 'lucide-react'

function GraphWorkspace({ projectData, selectedClass, setSelectedClass }) {

    const graphContainer = useRef(null)
    const cyRef = useRef(null)

    useEffect(() => {
        if (!graphContainer.current || !projectData) {
            return
        }

        const nodes = Object.keys(projectData.dependencies).map((className) => ({
            data: {
                id: className
            }
        }))

        const entries = Object.entries(projectData.dependencies)

        const edges = entries.flatMap(([source, targets]) =>
            targets.map((target) => ({
                data: {
                    id: `${source}-${target}`,
                    source: source,
                    target: target
                }
            }))
        )

        const cy = cytoscape({
            container: graphContainer.current,
            elements: [...nodes, ...edges],
            layout: {
                name: 'cose'
            },
            style: [
                {
                    selector: 'node',
                    style: {
                        'background-color': '#161c26',
                        'label': 'data(id)',
                        'color': '#e4e4e7',
                        'font-family': 'ui-monospace, Consolas, monospace',
                        'font-size': '11px',
                        'text-valign': 'center',
                        'text-halign': 'center',
                        'width': 'label',
                        'height': 'label',
                        'padding': '10px',
                        'shape': 'round-rectangle',
                        'text-wrap': 'wrap',
                        'border-width': 1,
                        'border-color': '#4c8dff',
                        'transition-property': 'background-color, border-color, border-width, opacity',
                        'transition-duration': window.matchMedia('(prefers-reduced-motion: reduce)').matches ? '0s' : '0.25s'
                    }
                },
                {
                    selector: 'node.selected',
                    style: {
                        'background-color': '#064e3b',
                        'border-width': 3,
                        'border-color': '#34d399'
                    }
                },
                {
                    selector: 'node.dependency',
                    style: {
                        'background-color': '#d97706',
                        'border-color': '#fbbf24'
                    }
                },
                {
                    selector: 'node.dependent',
                    style: {
                        'background-color': '#7c3aed',
                        'border-color': '#c4b5fd'
                    }
                },
                {
                    selector: 'node.faded',
                    style: {
                        'opacity': 0.2
                    }
                },
                {
                    selector: 'edge',
                    style: {
                        'width': 1.25,
                        'line-color': '#3f4a5a',
                        'target-arrow-color': '#64748b',
                        'target-arrow-shape': 'triangle',
                        'arrow-scale': 0.9,
                        'curve-style': 'bezier'
                    }
                }
            ]
        })

        cyRef.current = cy

        cy.on('tap', 'node', (event) => {
            const className = event.target.id()
            setSelectedClass(className)
        })

        return () => {
            cy.destroy()
            cyRef.current = null
        }

    }, [projectData, setSelectedClass])

    useEffect(() => {
        const cy = cyRef.current

        if (!cy) {
            return
        }

        cy.nodes().removeClass('selected dependency dependent faded')

        if (!selectedClass) {
            return
        }

        const selectedNode = cy.getElementById(selectedClass)

        if (selectedNode.empty()) {
            return
        }

        selectedNode.addClass('selected')

        const dependencies = selectedNode.outgoers('node')
        dependencies.addClass('dependency')

        const dependents = selectedNode.incomers('node')
        dependents.addClass('dependent')

        cy.nodes()
            .not(selectedNode)
            .not(dependencies)
            .not(dependents)
            .addClass('faded')

    }, [selectedClass, projectData])

    return (
        <main className="flex min-h-0 min-w-0 flex-1 flex-col">

            <div className="flex items-center justify-between border-b border-[#232830] px-4 py-2">
                <h2 className="text-xs font-semibold text-zinc-300">
                    Dependency graph
                </h2>

                <button
                    onClick={() => cyRef.current?.fit(undefined, 40)}
                    className="flex items-center gap-1.5 rounded border border-[#232830] bg-[#12151a] px-2.5 py-1.5 text-xs text-zinc-300 transition-colors hover:border-[#4c8dff] hover:text-white"
                >
                    <Maximize size={13} /> Reset view
                </button>
            </div>

            <div
                ref={graphContainer}
                className="h-[60vh] bg-[radial-gradient(#1c212a_1px,transparent_1px)] bg-[size:20px_20px] lg:h-auto lg:min-h-0 lg:flex-1"
            >
            </div>

        </main>
    )
}

export default GraphWorkspace
