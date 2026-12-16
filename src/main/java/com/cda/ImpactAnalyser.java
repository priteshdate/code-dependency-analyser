package com.cda;

import java.util.Map;
import java.util.Set;
import java.util.Queue;
import java.util.HashSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

public class ImpactAnalyser {
    public List<String> findAffectedClasses(
            Map<String, Set<String>> reverseDependencies,
            Set<String> changedClasses
    ) {
        Queue<String> queue = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();
        List<String> affectedClasses = new ArrayList<>();

        for (String changedClass : changedClasses) {
            queue.add(changedClass);
            visited.add(changedClass);
        }

        while(!queue.isEmpty()){
            String currentClass = queue.poll();
            Set<String> dependents = reverseDependencies.get(currentClass);

            if(dependents != null){
                for (String dependent : dependents) {
                    if(visited.add(dependent)){
                        affectedClasses.add(dependent);
                        queue.add(dependent);
                    }
                }

            }
        }
        return affectedClasses;
    }

}
