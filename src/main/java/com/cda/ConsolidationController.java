
package com.cda;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;

import java.io.IOException;
import java.util.Map;

@RestController
public class ConsolidationController {

    @PostMapping("/api/consolidation")
    public Map<String, Object> consolidate(
            @RequestBody ConsolidationRequest request
    ) throws IOException {

        return Main.analyzeProject(
                new java.util.HashSet<>(request.getSelectedClasses())
        );
    }
}
