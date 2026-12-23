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

        Set<String> selectedClasses = new HashSet<>();

        Scanner scanner = new Scanner(System.in);

        System.out.println("Enter class names to consolidate (type 'done' when finished):");

        while (true) {

            String classname = scanner.nextLine().trim();

            if (classname.equalsIgnoreCase("done")) {
                break;
            }

            selectedClasses.add(classname);
        }

        analyzeProject(selectedClasses,  Path.of("Sample_Project"));

        System.out.println("Analysis completed successfully.");
    }

    public static Map<String, Object> analyzeProject(
            Set<String> selectedClasses,
            Path root
    ) throws IOException {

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

            List<MethodDeclaration> methodDeclarations =
                    jsp.extractMethods(declaration);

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


        List<List<String>> detectedCycles =
                cycleDetector.findCycles(dependencies);


        List<String> sortedClasses = topologicalSorter.sortAlgo(
                reverseDependencies,
                classNames
        );

        Map<String, Integer> dependencyCounts =
                projectMetrics.calculateDependencyCount(
                        dependencies,
                        classNames
                );

        Map<String, Integer> dependentCounts =
                projectMetrics.calculateDependentCount(
                        reverseDependencies,
                        classNames
                );

        Map<String, Integer> couplingScores =
                projectMetrics.calculateCoupling(
                        dependencyCounts,
                        dependentCounts
                );

        List<Map.Entry<String, Integer>> rankedClasses =
                projectMetrics.rankByCoupling(couplingScores);

        Map<String, Set<String>> simulatedGraph = new HashMap<>();

        Map<String, Integer> simulatedDependencyCounts = new HashMap<>();
        Map<String, Integer> simulatedDependentCounts = new HashMap<>();
        Map<String, Integer> simulatedCouplingScores = new HashMap<>();

        int originalTotalCoupling = 0;
        int simulatedTotalCoupling = 0;

        for (int score : couplingScores.values()) {
            originalTotalCoupling += score;
        }

        if (selectedClasses != null && !selectedClasses.isEmpty()) {

            simulatedGraph = consolidationAnalyser.simulateConsolidation(
                    dependencies,
                    classNames,
                    selectedClasses
            );

            Set<String> simulatedClassNames =
                    new HashSet<>(simulatedGraph.keySet());

            HashMap<String, Set<String>> simulatedReverseDependencies =
                    new HashMap<>();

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

            simulatedDependencyCounts =
                    projectMetrics.calculateDependencyCount(
                            simulatedGraph,
                            simulatedClassNames
                    );

            simulatedDependentCounts =
                    projectMetrics.calculateDependentCount(
                            simulatedReverseDependencies,
                            simulatedClassNames
                    );

            simulatedCouplingScores =
                    projectMetrics.calculateCoupling(
                            simulatedDependencyCounts,
                            simulatedDependentCounts
                    );

            for (int score : simulatedCouplingScores.values()) {
                simulatedTotalCoupling += score;
            }
        }

        // Export analysis

        ProjectAnalysisExporter exporter = new ProjectAnalysisExporter();

        return exporter.exportAnalysis(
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
