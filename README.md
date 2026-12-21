# Code Dependency Analyzer

A Java-based static analysis tool that scans Java projects, maps relationships between classes, and analyzes code dependencies to help developers understand project architecture, identify circular dependencies, and evaluate the impact of code changes.

## Tech Stack

**Backend**
- Java 25
- Maven
- JavaParser
- Jackson

**Frontend**
- React
- Vite
- Tailwind CSS
- Cytoscape.js
- Lucide React

## Current Features

### Java Static Analysis
- Recursively scans Java project directories.
- Extracts classes and interfaces.
- Identifies field-level dependencies.
- Detects inheritance and interface relationships.
- Analyzes method parameter and return types.
- Builds dependency and reverse-dependency maps.

### Dependency Analysis
- Performs change impact analysis using Breadth-First Search (BFS).
- Detects circular dependencies using Depth-First Search (DFS).
- Performs topological sorting using Kahn's Algorithm.
- Calculates dependency and dependent counts.
- Measures class coupling and ranks classes by coupling score.
- Simulates class consolidation and analyzes the resulting dependency structure.

### Interactive Dashboard
- Visualizes class relationships through an interactive dependency graph.
- Supports class selection and dependency highlighting.
- Displays class-level dependency information.
- Shows project statistics and analysis results.
- Exports Java analysis results to JSON for frontend integration.

## How It Works

Java Project → Project Scanner → Java Parser → Dependency Extraction → Dependency Mapping → Static Analysis → JSON Export → React Dashboard

## Project Architecture

- **Java:** Scans and analyzes the source code.
- **React:** Displays project metrics, class details, and dependency visualizations.
- **JSON:** Transfers analysis results from the Java engine to the frontend.

## Planned Features

- Complete Analytics Workspace integration.
- Spring Boot REST API for backend and frontend communication.
- Enhanced graph filtering and interaction.
- Testing with larger real-world Java projects.
- Deployment and documentation improvements.

## Project Status

Currently under active development.

The Java analysis engine and core React dashboard are implemented. Analytics integration, Spring Boot API development, testing, and deployment are the upcoming milestones.

**Author:** Pritesh Date

**GitHub:** [Code Dependency Analyzer](https://github.com/priteshdate/code-dependency-analyser)
