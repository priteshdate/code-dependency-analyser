import { useEffect, useMemo, useRef, useState } from 'react'
import cytoscape from 'cytoscape'
import dagre from 'cytoscape-dagre'
import {
    Focus,
    Minus,
    Plus,
    RotateCcw,
    Search,
    SlidersHorizontal
} from 'lucide-react'

cytoscape.use(dagre)

const FIT_PADDING = 30

const layoutOptions = {
    name: 'dagre',
    rankDir: 'LR', // left to right
    nodeSep: 25, // vertical gap between nodes
    rankSep: 110, // horizontal gap between columns
    edgeSep: 15,
    padding: FIT_PADDING
}

const graphStyle = [
    {
        selector: 'node',
        style: {
            'background-color': '#172033',
            label: 'data(label)',
            color: '#dbeafe',
            'font-family': 'ui-monospace, SFMono-Regular, Consolas, monospace',
            'font-size': '14px',
            'font-weight': 600,
            'text-valign': 'center',
            'text-halign': 'center',
            width: 190,
            height: 46,
            padding: '8px',
            shape: 'round-rectangle',
            'text-wrap': 'wrap',
            'text-max-width': 180,
            'border-width': 1,
            'border-color': '#334155',
            'overlay-opacity': 0,
            'transition-property': 'background-color, border-color, border-width, opacity',
            'transition-duration': '0.2s'
        }
    },
    {
        selector: 'node.in-cycle',
        style: {
            'background-color': '#2b1b2c',
            'border-color': '#fb7185',
            color: '#fecdd3'
        }
    },
    {
        selector: 'node.selected',
        style: {
            'background-color': '#073e3a',
            'border-width': 3,
            'border-color': '#2dd4bf',
            color: '#ecfdf5'
        }
    },
    {
        selector: 'node.dependency',
        style: {
            'background-color': '#432207',
            'border-color': '#fbbf24',
            color: '#fef3c7'
        }
    },
    {
        selector: 'node.dependent',
        style: {
            'background-color': '#312060',
            'border-color': '#a78bfa',
            color: '#ede9fe'
        }
    },
    {
        selector: '.faded',
        style: { opacity: 0.16 }
    },
    {
        selector: 'edge',
        style: {
            width: 1.5,
            'line-color': '#475569',
            'target-arrow-color': '#64748b',
            'target-arrow-shape': 'triangle',
            'arrow-scale': 0.85,
            'curve-style': 'bezier',
            opacity: 0.8
        }
    },
    {
        selector: 'edge.connected',
        style: {
            width: 2.5,
            'line-color': '#60a5fa',
            'target-arrow-color': '#60a5fa',
            opacity: 1
        }
    },
    {
        selector: 'edge.faded',
        style: { opacity: 0.1 }
    }
]

const fitGraph = cy => {
    if (cy && !cy.destroyed()) {
        cy.resize()
        cy.fit(cy.elements(), FIT_PADDING)
    }
}

function GraphWorkspace({ projectData, selectedClass, setSelectedClass }) {
    const graphContainer = useRef(null)
    const cyRef = useRef(null)

    const [query, setQuery] = useState('')
    const [highlightConnections, setHighlightConnections] = useState(true)

    const dependencies = projectData?.dependencies ?? {}

    const classCount = Object.keys(dependencies).length

    const cycleClasses = useMemo(
        () => new Set((projectData?.cycles ?? []).flat()),
        [projectData?.cycles]
    )

    // Create and manage the Cytoscape graph.
    useEffect(() => {
        const container = graphContainer.current

        if (!container || !projectData) return

        let cy = null
        let frameId = null

        const createGraph = () => {
            if (cy || !container.isConnected) return

            // Do not initialize Cytoscape until the container has dimensions.
            if (container.clientWidth === 0 || container.clientHeight === 0) return

            const nodeNames = new Set(Object.keys(dependencies))

            // Include any dependency targets missing from the original keys.
            Object.values(dependencies).forEach(targets => {
                targets.forEach(target => nodeNames.add(target))
            })

            const nodes = Array.from(nodeNames).map(className => ({
                data: { id: className, label: className },
                classes: cycleClasses.has(className) ? 'in-cycle' : ''
            }))

            const edges = Object.entries(dependencies).flatMap(
                ([source, targets]) =>
                    targets.map(target => ({
                        data: {
                            id: `edge-${source}-${target}`,
                            source,
                            target
                        }
                    }))
            )

            if (nodes.length === 0) return

            cy = cytoscape({
                container,
                elements: [...nodes, ...edges],
                style: graphStyle,
                minZoom: 0.2,
                maxZoom: 3
            })

            cyRef.current = cy

            // Clicking a class selects it.
            cy.on('tap', 'node', event => {
                setSelectedClass(event.target.id())
            })

            // Clicking the graph background clears selection.
            cy.on('tap', event => {
                if (event.target === cy) {
                    setSelectedClass(null)
                }
            })

            // Run layout and fit only after the layout has finished.
            const layout = cy.layout({ ...layoutOptions, animate: false })
            layout.one('layoutstop', () => fitGraph(cy))
            layout.run()
        }

        // Initialize when the container becomes visible and gets dimensions.
        const resizeObserver = new ResizeObserver(() => {
            if (!cy) {
                createGraph()
            } else {
                cy.resize()
            }
        })

        resizeObserver.observe(container)

        // Also attempt initialization immediately.
        createGraph()

        frameId = requestAnimationFrame(() => fitGraph(cy))

        return () => {
            resizeObserver.disconnect()
            cancelAnimationFrame(frameId)

            if (cy && !cy.destroyed()) {
                cy.destroy()
            }

            if (cyRef.current === cy) {
                cyRef.current = null
            }
        }
    }, [projectData, setSelectedClass, cycleClasses])

    // Highlight the selected class and its connections.
    useEffect(() => {
        const cy = cyRef.current

        if (!cy || cy.destroyed()) return

        cy.elements().removeClass(
            'selected dependency dependent faded connected'
        )

        if (!selectedClass) return

        const selectedNode = cy.getElementById(selectedClass)

        if (selectedNode.empty()) return

        selectedNode.addClass('selected')

        if (!highlightConnections) return

        const dependenciesOfSelected = selectedNode.outgoers('node')
        const dependentsOfSelected = selectedNode.incomers('node')

        dependenciesOfSelected.addClass('dependency')
        dependentsOfSelected.addClass('dependent')

        selectedNode.connectedEdges().addClass('connected')

        cy.elements()
            .not(selectedNode)
            .not(dependenciesOfSelected)
            .not(dependentsOfSelected)
            .not(selectedNode.connectedEdges())
            .addClass('faded')

    }, [selectedClass, projectData, highlightConnections])

    // Search for a class.
    useEffect(() => {
        const cy = cyRef.current

        if (!cy || cy.destroyed() || !query.trim()) return

        const matches = cy.nodes().filter(node =>
            node.id().toLowerCase().includes(query.trim().toLowerCase())
        )

        if (matches.length) {
            cy.animate({
                fit: { eles: matches, padding: 120 },
                duration: 220
            })
        }
    }, [query, projectData])

    // Zoom controls.
    const zoom = amount => {
        const cy = cyRef.current

        if (!cy || cy.destroyed()) return

        cy.zoom({
            level: Math.max(0.25, Math.min(2.5, cy.zoom() + amount)),
            renderedPosition: {
                x: cy.width() / 2,
                y: cy.height() / 2
            }
        })
    }

    // Recalculate graph layout.
    const resetLayout = () => {
        const cy = cyRef.current

        if (!cy || cy.destroyed()) return

        const layout = cy.layout({ ...layoutOptions, animate: true })
        layout.one('layoutstop', () => fitGraph(cy))
        layout.run()
    }

    return (
        <main className="flex min-h-0 min-w-0 flex-1 flex-col bg-[#080d18]">

            {/* Graph toolbar */}
            <div className="flex flex-wrap items-center gap-3 border-b border-slate-800/90 px-4 py-3 sm:px-5">

                <div className="mr-auto">
                    <h2 className="text-sm font-semibold text-slate-100">
                        Dependency graph
                    </h2>

                    <p className="mt-0.5 text-[11px] text-slate-500">
                        {classCount} classes · {projectData?.totalDependencies ?? 0} relationships
                    </p>
                </div>

                {/* Search */}
                <label className="order-last flex w-full items-center gap-2 rounded-lg border border-slate-700/80 bg-slate-900/70 px-2.5 py-2 text-slate-400 focus-within:border-blue-400 sm:order-none sm:w-48">
                    <Search size={14} />

                    <input
                        value={query}
                        onChange={event => setQuery(event.target.value)}
                        placeholder="Find class"
                        className="w-full bg-transparent text-xs text-slate-200 outline-none placeholder:text-slate-600"
                    />
                </label>

                {/* Connection highlighting */}
                <button
                    onClick={() => setHighlightConnections(value => !value)}
                    aria-pressed={highlightConnections}
                    className={`flex items-center gap-1.5 rounded-lg border px-2.5 py-2 text-xs transition ${
                        highlightConnections
                            ? 'border-blue-400/30 bg-blue-500/10 text-blue-200'
                            : 'border-slate-700 text-slate-400 hover:text-white'
                    }`}
                >
                    <SlidersHorizontal size={14} />
                    Connections
                </button>

                {/* Zoom controls */}
                <div className="flex overflow-hidden rounded-lg border border-slate-700/80 bg-slate-900/70">
                    <button
                        aria-label="Zoom out"
                        onClick={() => zoom(-0.15)}
                        className="p-2 text-slate-400 hover:bg-slate-800 hover:text-white"
                    >
                        <Minus size={14} />
                    </button>

                    <button
                        aria-label="Zoom in"
                        onClick={() => zoom(0.15)}
                        className="border-l border-slate-700/80 p-2 text-slate-400 hover:bg-slate-800 hover:text-white"
                    >
                        <Plus size={14} />
                    </button>
                </div>

                {/* Fit graph */}
                <button
                    onClick={() => fitGraph(cyRef.current)}
                    className="flex items-center gap-1.5 rounded-lg border border-slate-700/80 bg-slate-900/70 px-2.5 py-2 text-xs text-slate-300 transition hover:border-slate-600 hover:text-white"
                >
                    <Focus size={14} />
                    Fit
                </button>

                {/* Reset layout */}
                <button
                    onClick={resetLayout}
                    className="flex items-center gap-1.5 rounded-lg border border-slate-700/80 bg-slate-900/70 px-2.5 py-2 text-xs text-slate-300 transition hover:border-slate-600 hover:text-white"
                >
                    <RotateCcw size={14} />
                    Layout
                </button>

            </div>

            {/* Graph area */}
            <div className="relative min-h-[60vh] min-w-0 flex-1 bg-[radial-gradient(#1c2940_1px,transparent_1px)] bg-[size:24px_24px]">

                {/* Inline style so Cytoscape's own CSS cannot override the position. */}
                <div
                    ref={graphContainer}
                    style={{ position: 'absolute', inset: 0 }}
                />

                {/* Empty state */}
                {classCount === 0 && (
                    <div className="pointer-events-none absolute inset-0 flex items-center justify-center">
                        <div className="text-center">
                            <p className="text-sm font-medium text-slate-300">
                                No classes to display
                            </p>
                            <p className="mt-1 text-xs text-slate-500">
                                Load a Java project to generate its dependency graph.
                            </p>
                        </div>
                    </div>
                )}

                {/* Graph legend */}
                <div className="pointer-events-none absolute bottom-4 left-4 flex flex-wrap gap-3 rounded-lg border border-slate-800/90 bg-[#0b1120]/90 px-3 py-2 text-[10px] text-slate-400 shadow-xl">

                    <span className="flex items-center gap-1.5">
                        <i className="size-2 rounded-sm bg-slate-600" />
                        Class
                    </span>

                    <span className="flex items-center gap-1.5">
                        <i className="size-2 rounded-sm bg-rose-400" />
                        In cycle
                    </span>

                    <span className="flex items-center gap-1.5">
                        <i className="size-2 rounded-sm bg-amber-400" />
                        Dependency
                    </span>

                    <span className="flex items-center gap-1.5">
                        <i className="size-2 rounded-sm bg-violet-400" />
                        Dependent
                    </span>

                </div>
            </div>

        </main>
    )
}

export default GraphWorkspace