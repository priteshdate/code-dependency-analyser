
package com.cda;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class ProjectAnalysisExporter {

    public void exportAnalysis(
            Set<String> classNames,
            Map<String, Set<String>> dependencies,
            Map<String, Set<String>> reverseDependencies,
            Map<String, List<String>> impactResults,
            List<List<String>> detectedCycles,
            Map<String, Integer> dependencyCounts,
            Map<String, Integer> dependentCounts,
            Map<String, Integer> couplingScores,
            List<Map.Entry<String, Integer>> rankedClasses,
            List<String> sortedClasses,
            Set<String> selectedClasses,
            Map<String, Set<String>> simulatedGraph,
            Map<String, Integer> simulatedDependencyCounts,
            Map<String, Integer> simulatedDependentCounts,
            Map<String, Integer> simulatedCouplingScores,
            int originalTotalCoupling,
            int simulatedTotalCoupling
    ) throws IOException {

        Map<String, Object> projectData = new LinkedHashMap<>();

        // Basic project information
        projectData.put("totalClasses", classNames.size());

        int totalDependencies = 0;

        for (Set<String> classDependencies : dependencies.values()) {
            totalDependencies += classDependencies.size();
        }

        projectData.put("totalDependencies", totalDependencies);
        projectData.put("totalCycles", detectedCycles.size());

        // Dependency analysis
        projectData.put("classNames", classNames);
        projectData.put("dependencies", dependencies);
        projectData.put("reverseDependencies", reverseDependencies);
        projectData.put("impactResults", impactResults);
        projectData.put("cycles", detectedCycles);

        // Project metrics
        projectData.put("dependencyCounts", dependencyCounts);
        projectData.put("dependentCounts", dependentCounts);
        projectData.put("couplingScores", couplingScores);

        // Class rankings
        List<Map<String, Object>> rankings = new ArrayList<>();

        for (Map.Entry<String, Integer> entry : rankedClasses) {
            Map<String, Object> ranking = new LinkedHashMap<>();

            ranking.put("className", entry.getKey());
            ranking.put("couplingScore", entry.getValue());

            rankings.add(ranking);
        }

        projectData.put("rankings", rankings);

        // Topological sorting
        Map<String, Object> topologicalSort = new LinkedHashMap<>();

        topologicalSort.put("order", sortedClasses);
        topologicalSort.put(
                "valid",
                sortedClasses.size() == classNames.size()
        );

        projectData.put("topologicalSort", topologicalSort);

        // Consolidation analysis
        Map<String, Object> consolidation = new LinkedHashMap<>();

        consolidation.put("selectedClasses", selectedClasses);
        consolidation.put("simulatedGraph", simulatedGraph);

        consolidation.put(
                "simulatedDependencyCounts",
                simulatedDependencyCounts
        );

        consolidation.put(
                "simulatedDependentCounts",
                simulatedDependentCounts
        );

        consolidation.put(
                "simulatedCouplingScores",
                simulatedCouplingScores
        );

        consolidation.put("originalTotalCoupling", originalTotalCoupling);
        consolidation.put("simulatedTotalCoupling", simulatedTotalCoupling);

        consolidation.put(
                "couplingDifference",
                simulatedTotalCoupling - originalTotalCoupling
        );

        String couplingStatus;

        if (simulatedTotalCoupling < originalTotalCoupling) {
            couplingStatus = "decreased";
        } else if (simulatedTotalCoupling > originalTotalCoupling) {
            couplingStatus = "increased";
        } else {
            couplingStatus = "unchanged";
        }

        consolidation.put("couplingStatus", couplingStatus);

        projectData.put("consolidation", consolidation);

        // Export JSON
        ObjectMapper mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);

        Path outputPath = Path.of(
                "frontend", "public", "project-data.json"
        );

        Files.createDirectories(outputPath.getParent());

        mapper.writeValue(outputPath.toFile(), projectData);

        System.out.println("\nAnalysis exported to: " + outputPath);
    }
}
