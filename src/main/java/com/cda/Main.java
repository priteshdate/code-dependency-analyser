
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
    }

}
