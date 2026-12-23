package com.cda;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.util.UUID;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Map;

@RestController
public class AnalysisController {

    @GetMapping("/api/analysis")
    public Map<String, Object> getAnalysis() throws IOException {

        Map<String, Object> result = Main.analyzeProject(
                new HashSet<>(),
                Path.of("Sample_Project")
        );

        result.put("projectId", "00000000-0000-0000-0000-000000000001");

        return result;
    }

    @PostMapping("/api/analysis/upload")
    public Map<String, Object> uploadProject(
            @RequestParam("files") MultipartFile[] files,
            @RequestParam("paths") String[] paths
    ) throws IOException {
        String projectId = UUID.randomUUID().toString();

        Path uploadRoot = Path.of("uploads", projectId);

        Files.createDirectories(uploadRoot);

        if (files.length != paths.length) {
            throw new IllegalArgumentException("Files and paths count mismatch.");
        }

        for (int i = 0; i < files.length; i++) {

            String relativePath = paths[i];
            Path destination = uploadRoot.resolve(relativePath).normalize();

            if (!destination.startsWith(uploadRoot)) {
                throw new IllegalArgumentException("Invalid file path.");
            }
            Files.createDirectories(destination.getParent());

            Files.write(destination, files[i].getBytes());

        }
        Map<String, Object> result = Main.analyzeProject(
                new HashSet<>(),
                uploadRoot
        );

        result.put("projectId", projectId);

        return result;



    }
}