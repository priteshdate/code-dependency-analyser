# Code Dependency Analyzer

A Java codebase analysis tool that scans Java projects, extracts class-level dependencies, identifies architectural issues, and visualizes relationships through an interactive dashboard.

## Overview

Understanding dependencies in a large Java codebase can be difficult. Classes may depend on one another in ways that are not immediately obvious, making maintenance, debugging and architectural improvements challenging.

**Code Dependency Analyzer** automates this process by scanning Java source files, extracting relationships between classes, and presenting the results through an interactive visualization dashboard.

## Features

### 1. Dependency Analysis
- Recursively scans Java source files.
- Extracts class-level dependencies.
- Identifies inheritance and interface implementation relationships.
- Builds forward and reverse dependency graphs.

### 2. Impact Analysis
- Identifies classes affected by changes.
- Uses graph traversal to calculate dependency impact.

### 3. Circular Dependency Detection
- Detects dependency cycles.
- Displays circular relationships between classes.

### 4. Dependency Metrics
- Calculates dependency and dependent counts.
- Measures class coupling.
- Ranks classes based on coupling.

### 5. Interactive Dependency Graph
- Visualizes class relationships using Cytoscape.js.
- Highlights selected classes, dependencies and dependents.
- Supports interactive graph exploration.

### 6. Consolidation Simulation
- Selects multiple classes for hypothetical consolidation.
- Simulates changes to the dependency graph.
- Displays the resulting graph and analysis.

### 7. Project Folder Upload (Experimental)
- Allows users to select a local project folder.
- Preserves relative paths for uploaded Java files.
- Analyzes the uploaded project using the existing analysis engine.

**Note:** Large folder uploads may exceed configured server limits. Only Java source files are currently processed.

## Technology Stack

| Layer | Technologies |
|---|---|
| Backend | Java 25, Spring Boot |
| Code Parsing | JavaParser |
| JSON Processing | Jackson |
| Frontend | React, Vite |
| Styling | Tailwind CSS |
| Graph Visualization | Cytoscape.js |
| Icons | Lucide React |
| Build Tool | Maven |

## Architecture

The application follows a frontend-backend architecture.

**Backend workflow**

1. Scan Java source files.
2. Parse source code using JavaParser.
3. Extract classes and their relationships.
4. Construct dependency and reverse-dependency graphs.
5. Perform impact analysis, cycle detection and metrics calculation.
6. Generate analysis results.

**Frontend workflow**

1. Fetch analysis results from the backend.
2. Display class relationships as an interactive graph.
3. Present class-specific details and analytics.
4. Allow users to explore consolidation simulations.

## Project Structure

```text
code-dependency-analyser/
│
├── src/
│   └── main/
│       ├── java/
│       │   └── com/cda/
│       │       ├── Main.java
│       │       ├── ProjectScanner.java
│       │       ├── JavaSourceParser.java
│       │       ├── JavaClass.java
│       │       ├── ImpactAnalyser.java
│       │       ├── CycleDetector.java
│       │       ├── TopologicalSorter.java
│       │       ├── ProjectMetrics.java
│       │       ├── ConsolidationAnalyser.java
│       │       ├── ProjectAnalysisExporter.java
│       │       └── controllers/
│       │           ├── AnalysisController.java
│       │           ├── ConsolidationController.java
│       │           └── HealthController.java
│       │
│       └── resources/
│
├── frontend/
│   ├── public/
│   ├── src/
│   │   ├── components/
│   │   ├── App.jsx
│   │   └── App.css
│   ├── package.json
│   └── vite.config.js
│
├── Sample_Project/
├── .gitignore
├── pom.xml
└── README.md
```

## 📸 Screenshots

### 1. Project Dashboard

The main dashboard provides an overview of the analysed codebase, including class information and dependency statistics.

![Project Dashboard](screenshots/Dashboard.png)

![Dashboard with Selected Class](screenshots/Dashboard_class_selected.png)

### 2. Dependency Analysis

Visualise relationships between classes and understand how changes to one class can affect other parts of the project.

**Impact Analysis**

![Impact Analysis](screenshots/Impact_analysis.png)

**Circular Dependency Detection**

![Circular Dependency](screenshots/Circular_dependency.png)

**Coupling Score**

![Coupling Score](screenshots/Coupling_score.png)

### 3. Graph Algorithms

Analyse the dependency structure using topological sorting to understand class ordering and dependency relationships.

![Topological Sort](screenshots/Topological_Sort.png)

### 4. Consolidation Simulation

Experiment with merging selected classes and examine the resulting dependency structure and coupling changes without modifying the original project.

**Consolidation Analysis**

![Consolidation Analysis](screenshots/Consolidation_Analysis.png)

**Consolidated Dependency Graph**

![Consolidation Analysis Graph](screenshots/Consolidation_Analysis_Graph.png)

## Installation & Setup

### Prerequisites

Make sure the following are installed:

- Java Development Kit (JDK) 25
- Maven
- Node.js and npm

### 1. Clone the Repository

```bash
git clone https://github.com/priteshdate/code-dependency-analyser.git
cd code-dependency-analyser
```

### 2. Start the Backend

From the project root directory:

```bash
mvn spring-boot:run
```

The Spring Boot backend starts on port `8080`.

### 3. Start the Frontend

Open a separate terminal:

```bash
cd frontend
npm install
npm run dev
```

Open the local URL displayed in the terminal by Vite to access the dashboard.

## API Endpoints

The backend exposes the following REST API endpoints:

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/health` | Checks backend availability. |
| GET | `/api/analysis` | Analyzes the sample Java project. |
| POST | `/api/analysis/upload` | Uploads and analyzes a Java project. |
| POST | `/api/consolidation` | Simulates consolidation of selected classes. |

### Request Details

**POST `/api/analysis/upload`**
- Accepts project files through multipart form data.
- Preserves relative file paths.
- Processes Java source files.
- Returns analysis results and a project ID.

**POST `/api/consolidation`**
- Accepts selected class names and the project ID.
- Returns the simulated dependency analysis.

## Known Limitations

- Currently supports Java source code analysis.
- Does not analyze other programming languages.
- Folder upload is experimental and may encounter server upload-size limits.
- Analysis is based on statically extracted class-level relationships; it does not perform complete runtime or semantic program analysis.
- The application is designed for local execution and is not currently deployed.

## Future Improvements

- Support for additional programming languages.
- Improved dependency extraction and analysis.
- More advanced architectural insights.
- Better handling of large project uploads.
- Enhanced visualization and project comparison.

## Project Goals

The project explores how static code analysis, graph algorithms and interactive visualization can help developers understand complex codebases, identify dependency relationships, assess the impact of changes and evaluate potential architectural improvements.
