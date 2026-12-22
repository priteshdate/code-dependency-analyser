
package com.cda;

import java.util.*;
import java.nio.file.Path;
import java.io.IOException;

import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.github.javaparser.ast.body.Parameter;

public class Main {

    public static void main(String[] args) throws IOException {

        ArrayList<JavaClass> classes = new ArrayList<>();
        HashMap<String, Set<String>> dependencies = new HashMap<>();
        Set<String> classNames = new HashSet<>();
        List<ClassOrInterfaceDeclaration> allDeclarations = new ArrayList<>();
        HashMap<String, Set<String>> reverseDependencies = new HashMap<>();
        ImpactAnalyser impactAnalyser = new ImpactAnalyser();
        CycleDetector cycleDetector = new CycleDetector();
        TopologicalSorter topologicalSorter = new TopologicalSorter();
        ProjectMetrics projectMetrics = new ProjectMetrics();
        ConsolidationAnalyser consolidationAnalyser = new ConsolidationAnalyser();

        System.out.println("Code Dependency Analyzer Started");

        ProjectScanner ps = new ProjectScanner();
        Path root = Path.of("Sample_Project");
        List<Path> javaFiles = ps.findJavaFiles(root);

        JavaSourceParser jsp = new JavaSourceParser();

        for (Path file : javaFiles) {

            List<ClassOrInterfaceDeclaration> declarations =
                    jsp.extractClasses(file);

            allDeclarations.addAll(declarations);

            for (ClassOrInterfaceDeclaration declaration : declarations) {

                String className = declaration.getNameAsString();

                classNames.add(className);

                JavaClass obj = new JavaClass(className);
                classes.add(obj);
            }
        }

        for (ClassOrInterfaceDeclaration declaration : allDeclarations) {

            String className = declaration.getNameAsString();

            List<FieldDeclaration> fieldDeclarations =
                    jsp.extractFields(declaration);

            Set<String> dependenciesList = new HashSet<>();

            for (FieldDeclaration fieldDeclaration : fieldDeclarations) {

                String dependencyType =
                        fieldDeclaration.getElementType().toString();

                if (classNames.contains(dependencyType)) {
                    dependenciesList.add(dependencyType);

                    reverseDependencies
                            .computeIfAbsent(dependencyType, k -> new HashSet<>())
                            .add(className);
                }
            }
            List<ClassOrInterfaceType> classOrInterfaceTypes =
                    jsp.extractInheritance(declaration);

            for (ClassOrInterfaceType inheritedType : classOrInterfaceTypes) {

                String dependencyType = inheritedType.toString();

                if (classNames.contains(dependencyType)) {
                    dependenciesList.add(dependencyType);

                    reverseDependencies
                            .computeIfAbsent(dependencyType, k -> new HashSet<>())
                            .add(className);
                }
            }
            List<ClassOrInterfaceType> classOrInterfaceTypes2 =
                    jsp.extractImplementedTypes(declaration);

            for (ClassOrInterfaceType implementedType : classOrInterfaceTypes2) {

                String dependencyType = implementedType.toString();

                if (classNames.contains(dependencyType)) {
                    dependenciesList.add(dependencyType);

                    reverseDependencies
                            .computeIfAbsent(dependencyType, k -> new HashSet<>())
                            .add(className);
                }
            }
            List<MethodDeclaration> methodDeclarations = jsp.extractMethods(declaration);
            for (MethodDeclaration method : methodDeclarations) {

                String returnType = method.getType().toString();

                if (classNames.contains(returnType)) {
                    dependenciesList.add(returnType);

                    reverseDependencies
                            .computeIfAbsent(returnType, k -> new HashSet<>())
                            .add(className);
                }

                for (Parameter parameter : method.getParameters()) {

                    String dependencyType = parameter.getType().toString();

                    if (classNames.contains(dependencyType)) {
                        dependenciesList.add(dependencyType);

                        reverseDependencies
                                .computeIfAbsent(dependencyType, k -> new HashSet<>())
                                .add(className);
                    }
                }
            }

            dependencies.put(className, dependenciesList);
        }

        System.out.println("\nDependency Mapping:");
        System.out.println(dependencies);

        System.out.println("\nReverse Dependency Mapping:");
        System.out.println(reverseDependencies);

        System.out.println("\nTotal classes: " + classes.size());
        System.out.println("Total project class names: " + classNames.size());

        HashMap<String, List<String>> impactResults = new HashMap<>();

        for (String className : classNames) {
            Set<String> changedClasses = new HashSet<>();
            changedClasses.add(className);

            List<String> affectedClasses = impactAnalyser.findAffectedClasses(
                    reverseDependencies,
                    changedClasses
            );
            impactResults.put(className, affectedClasses);
        }
        System.out.println("\nImpact Analysis:");
        System.out.println(impactResults);

        List<List<String>> detectedCycles = cycleDetector.findCycles(dependencies);

        System.out.println("\nCircular Dependency Analysis:");

        if (detectedCycles.isEmpty()) {
            System.out.println("No circular dependencies found.");
        } else {
            System.out.println("Total cycles detected: " + detectedCycles.size());

            for (int i = 0; i < detectedCycles.size(); i++) {
                System.out.println("Cycle " + (i + 1) + ": " + detectedCycles.get(i));
            }
        }
        System.out.println("\nTopological Sorting:");

        List<String> sortedClasses = topologicalSorter.sortAlgo(
                reverseDependencies,
                classNames
        );

        if (sortedClasses.size() == classNames.size()) {
            System.out.println("Valid processing order: " + sortedClasses);
        }
        System.out.println("\nProject Metrics:");

        Map<String, Integer> dependencyCounts =
                projectMetrics.calculateDependencyCount(dependencies, classNames);

        Map<String, Integer> dependentCounts =
                projectMetrics.calculateDependentCount(reverseDependencies, classNames);

        System.out.println("Dependency Counts: " + dependencyCounts);
        System.out.println("Dependent Counts: " + dependentCounts);

        Map<String, Integer> couplingScores =
                projectMetrics.calculateCoupling(dependencyCounts, dependentCounts);

        System.out.println("Coupling Scores: " + couplingScores);

        List<Map.Entry<String, Integer>> rankedClasses =
                projectMetrics.rankByCoupling(couplingScores);

        System.out.println("\nClass Ranking (Highest Coupling First):");

        for (Map.Entry<String, Integer> entry : rankedClasses) {
            System.out.println(entry.getKey() + " = " + entry.getValue());
        }

        Scanner scanner = new Scanner(System.in);

        System.out.println("\nAvailable Classes:");
        for (String classname : classNames) {
            System.out.println(classname);
        }

        Set<String> selectedClasses = new HashSet<>();

        System.out.println("\nEnter class names to consolidate (type 'done' when finished):");

        while (true) {
            String classname = scanner.nextLine().trim();

            if (classname.equalsIgnoreCase("done")) {
                break;
            }

            if (classNames.contains(classname)) {
                selectedClasses.add(classname);
            } else {
                System.out.println("Class not found. Try again.");
            }
        }
        Map<String, Set<String>> simulatedGraph =
                consolidationAnalyser.simulateConsolidation(
                        dependencies,
                        classNames,
                        selectedClasses
                );

        System.out.println("\nSimulated Dependency Graph:");
        System.out.println(simulatedGraph);

        Set<String> simulatedClassNames = new HashSet<>(simulatedGraph.keySet());

        HashMap<String, Set<String>> simulatedReverseDependencies = new HashMap<>();

        for (String classname : simulatedClassNames) {
            simulatedReverseDependencies.put(classname, new HashSet<>());
        }

        for (Map.Entry<String, Set<String>> entry : simulatedGraph.entrySet()) {

            String classname = entry.getKey();

            for (String dependency : entry.getValue()) {
                simulatedReverseDependencies
                        .computeIfAbsent(dependency, k -> new HashSet<>())
                        .add(classname);
            }
        }

        Map<String, Integer> simulatedDependencyCounts =
                projectMetrics.calculateDependencyCount(
                        simulatedGraph,
                        simulatedClassNames
                );

        Map<String, Integer> simulatedDependentCounts =
                projectMetrics.calculateDependentCount(
                        simulatedReverseDependencies,
                        simulatedClassNames
                );

        Map<String, Integer> simulatedCouplingScores =
                projectMetrics.calculateCoupling(
                        simulatedDependencyCounts,
                        simulatedDependentCounts
                );

        int originalTotalCoupling = 0;

        for (int score : couplingScores.values()) {
            originalTotalCoupling += score;
        }

        int simulatedTotalCoupling = 0;

        for (int score : simulatedCouplingScores.values()) {
            simulatedTotalCoupling += score;
        }

        System.out.println("\nConsolidation Comparison:");

        System.out.println("Original Total Coupling: " + originalTotalCoupling);
        System.out.println("Simulated Total Coupling: " + simulatedTotalCoupling);

        if (simulatedTotalCoupling < originalTotalCoupling) {
            System.out.println("Overall coupling decreased.");
        } else if (simulatedTotalCoupling > originalTotalCoupling) {
            System.out.println("Overall coupling increased.");
        } else {
            System.out.println("Overall coupling remained the same.");
        }

        System.out.println("\nClass-wise Coupling Changes:");

        for (String classname : simulatedClassNames) {

            int newScore = simulatedCouplingScores.get(classname);

            System.out.println(classname + " = " + newScore);
        }

        System.out.println("\nIndividual Coupling Changes:");

        for (String classname : simulatedClassNames) {

            if (couplingScores.containsKey(classname)) {

                int oldScore = couplingScores.get(classname);
                int newScore = simulatedCouplingScores.get(classname);

                System.out.println(
                        classname + ": " + oldScore + " -> " + newScore
                );
            }
        }

        System.out.println("\nSimulated Project Metrics:");
        System.out.println("Dependency Counts: " + simulatedDependencyCounts);
        System.out.println("Dependent Counts: " + simulatedDependentCounts);
        System.out.println("Coupling Scores: " + simulatedCouplingScores);

        ProjectAnalysisExporter exporter = new ProjectAnalysisExporter();

        exporter.exportAnalysis(
                classNames,
                dependencies,
                reverseDependencies,
                impactResults,
                detectedCycles,
                dependencyCounts,
                dependentCounts,
                couplingScores,
                rankedClasses,
                sortedClasses,
                selectedClasses,
                simulatedGraph,
                simulatedDependencyCounts,
                simulatedDependentCounts,
                simulatedCouplingScores,
                originalTotalCoupling,
                simulatedTotalCoupling
        );

    }

}
