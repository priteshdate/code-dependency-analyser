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
            List<Map.Entry<String, Integer>> rankedClasses
    ) throws IOException {

        Map<String, Object> projectData = new LinkedHashMap<>();

        projectData.put("totalClasses", classNames.size());

        int totalDependencies = 0;

        for (Set<String> classDependencies : dependencies.values()) {
            totalDependencies += classDependencies.size();
        }

        projectData.put("totalDependencies", totalDependencies);
        projectData.put("totalCycles", detectedCycles.size());

        projectData.put("classNames", classNames);
        projectData.put("dependencies", dependencies);
        projectData.put("reverseDependencies", reverseDependencies);
        projectData.put("impactResults", impactResults);
        projectData.put("cycles", detectedCycles);
        projectData.put("dependencyCounts", dependencyCounts);
        projectData.put("dependentCounts", dependentCounts);
        projectData.put("couplingScores", couplingScores);

        List<Map<String, Object>> rankings = new ArrayList<>();

        for (Map.Entry<String, Integer> entry : rankedClasses) {
            Map<String, Object> ranking = new LinkedHashMap<>();
            ranking.put("className", entry.getKey());
            ranking.put("couplingScore", entry.getValue());
            rankings.add(ranking);
        }

        projectData.put("rankings", rankings);

        ObjectMapper mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);

        Path outputPath = Path.of("frontend", "public", "project-data.json");

        Files.createDirectories(outputPath.getParent());

        mapper.writeValue(outputPath.toFile(), projectData);

        System.out.println("\nAnalysis exported to: " + outputPath);
    }
}
