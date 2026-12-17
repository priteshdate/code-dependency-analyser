package com.cda;

import java.util.*;

public class TopologicalSorter {


    public List<String> sortAlgo(
            Map<String, Set<String>> reverseDependencies,
            Set<String> classNames
    ) {

        HashMap<String, Integer> indegree = new HashMap<>();
        Queue<String> queue= new ArrayDeque<>();
        List<String> list = new ArrayList<>();



        for (String className : classNames) {
            indegree.put(className, 0);

        }
        for (String className : reverseDependencies.keySet()) {
            for (String dependency : reverseDependencies.get(className)) {
                indegree.put(dependency, indegree.get(dependency)+1);
            }
        }
        for (String className : classNames) {
            if (indegree.get(className) == 0) {
                queue.add(className);
            }
        }
        while(!queue.isEmpty()){

            String currentClass = queue.poll();
            list.add(currentClass);

            Set<String> dependents = reverseDependencies.get(currentClass);

            if(dependents!=null){
                for(String dependent : dependents){
                    indegree.put(dependent,indegree.get(dependent)-1);

                    if (indegree.get(dependent) == 0) {
                        queue.add(dependent);
                    }
                }

            }

        }
        if (list.size() != classNames.size()) {
            System.out.println("Circular dependency detected. No valid topological order.");
        }

        return list;

    }
}
