package com.cda;

import java.util.*;

public class ConsolidationAnalyser {

    public Map<String, Set<String>> simulateConsolidation(
            Map<String, Set<String>> dependencies,
            Set<String> classNames,
            Set<String> selectedClasses
    ) {

        if (selectedClasses.size() < 2) {
            throw new IllegalArgumentException(
                    "Select at least two classes for consolidation."
            );
        }

        for (String classname : selectedClasses) {
            if (!classNames.contains(classname)) {
                throw new IllegalArgumentException(
                        "Class does not exist: " + classname
                );
            }
        }

        HashMap<String, Set<String>> simulatedGraph = new HashMap<>();

        for (String classname : classNames) {
            simulatedGraph.put(
                    classname,
                    new HashSet<>(
                            dependencies.getOrDefault(classname, Collections.emptySet())
                    )
            );
        }

        String mergedClass = generateUniqueName(
                "HypotheticalMergedClass",
                classNames
        );

        for (String classname : selectedClasses) {
            simulatedGraph.remove(classname);
        }

        HashSet<String> mergedDependencies = new HashSet<>();

        for (String classname : selectedClasses) {
            Set<String> classDependencies = dependencies.get(classname);

            if (classDependencies != null) {
                mergedDependencies.addAll(classDependencies);
            }
        }

        mergedDependencies.removeAll(selectedClasses);

        for (Map.Entry<String, Set<String>> entry : simulatedGraph.entrySet()) {
            Set<String> classDependencies = entry.getValue();

            if (classDependencies.removeAll(selectedClasses)) {
                classDependencies.add(mergedClass);
            }
        }

        simulatedGraph.put(mergedClass, mergedDependencies);

        return simulatedGraph;
    }
    private String generateUniqueName(
            String baseName,
            Set<String> classNames
    ) {
        String newName = baseName;
        int counter = 2;

        while (classNames.contains(newName)) {
            newName = baseName + "_" + counter;
            counter++;
        }

        return newName;
    }
}