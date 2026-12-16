
package com.cda;

import java.util.*;

public class CycleDetector {

    public List<List<String>> findCycles(
            Map<String, Set<String>> dependencies
    ) {
        Set<String> visited = new HashSet<>();
        Set<String> recursionStack = new HashSet<>();

        List<String> currentPath = new ArrayList<>();
        List<List<String>> cycles = new ArrayList<>();

        for (String className : dependencies.keySet()) {
            if (!visited.contains(className)) {
                detectCycles(
                        className,
                        dependencies,
                        visited,
                        recursionStack,
                        currentPath,
                        cycles
                );
            }
        }

        return cycles;
    }

    private void detectCycles(
            String currentClass,
            Map<String, Set<String>> dependencies,
            Set<String> visited,
            Set<String> recursionStack,
            List<String> currentPath,
            List<List<String>> cycles
    ) {
        visited.add(currentClass);
        recursionStack.add(currentClass);
        currentPath.add(currentClass);

        Set<String> dependents = dependencies.get(currentClass);

        if (dependents != null) {
            for (String dependent : dependents) {

                if (!visited.contains(dependent)) {
                    detectCycles(
                            dependent,
                            dependencies,
                            visited,
                            recursionStack,
                            currentPath,
                            cycles
                    );
                }
                else if (recursionStack.contains(dependent)) {

                    int cycleStart = currentPath.indexOf(dependent);

                    List<String> cycle = new ArrayList<>(
                            currentPath.subList(cycleStart, currentPath.size())
                    );

                    cycle.add(dependent);

                    if (!cycles.contains(cycle)) {
                        cycles.add(cycle);
                    }
                }
            }
        }

        recursionStack.remove(currentClass);
        currentPath.removeLast();
    }
}
