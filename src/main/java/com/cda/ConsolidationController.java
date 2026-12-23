
package com.cda;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.HashSet;
import java.util.UUID;

@RestController
public class ConsolidationController {

    @PostMapping("/api/consolidation")
    public Map<String, Object> consolidate(
            @RequestBody ConsolidationRequest request
    ) throws IOException {

        UUID projectUUID;

        try {
            projectUUID = UUID.fromString(request.getProjectId());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("Invalid project ID.");
        }

        Path uploadRoot = Path.of("uploads").resolve(projectUUID.toString()).normalize();

        if (!Files.isDirectory(uploadRoot)) {
            throw new IllegalArgumentException("Uploaded project not found.");
        }

        return Main.analyzeProject(
                new HashSet<>(request.getSelectedClasses()),
                uploadRoot
        );
    }
}
