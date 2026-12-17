package com.cda;

import java.util.*;

public class ProjectMetrics {
    public Map<String, Integer> calculateDependencyCount(
            Map<String, Set<String>> dependencies,
            Set<String> classNames
    ) {
        HashMap<String, Integer> dependencyCount = new HashMap<>();

        for(String classname: classNames){
            dependencyCount.put(classname, 0);
        }

        for(String dependent : dependencies.keySet()){
            dependencyCount.put(dependent, dependencies.get(dependent).size());
        }

    return dependencyCount;
    }

    public Map<String, Integer> calculateDependentCount(
            Map<String, Set<String>> reverseDependencies,
            Set<String> classNames
    ){
        HashMap<String, Integer> dependentCount = new HashMap<>();

        for(String classname: classNames){
            dependentCount.put(classname, 0);
        }

        for(String classname : reverseDependencies.keySet()){
            dependentCount.put(classname , reverseDependencies.get(classname).size());
        }

        return dependentCount;
    }
    public Map<String, Integer> calculateCoupling(
            Map<String, Integer> dependencyCount,
            Map<String, Integer> dependentCount
    ){
        HashMap<String, Integer> coupling = new HashMap<>();

        for(String className : dependentCount.keySet()){
            coupling.put(className, dependencyCount.get(className)+dependentCount.get(className));
        }
        return coupling;
    }
    public List<Map.Entry<String, Integer>> rankByCoupling(
            Map<String, Integer> couplingScores
    ){
        ArrayList<Map.Entry<String, Integer>> couplingArrayList = new ArrayList<>();

        couplingArrayList.addAll(couplingScores.entrySet());

        couplingArrayList.sort(
                (a, b) -> b.getValue().compareTo(a.getValue())
        );

        return  couplingArrayList;

    }
}
