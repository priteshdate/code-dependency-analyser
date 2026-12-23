package com.cda;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.HashSet;
import java.util.Map;

@RestController
public class AnalysisController {

    @GetMapping("/api/analysis")
    public Map<String, Object> getAnalysis() throws IOException {

        return Main.analyzeProject(new HashSet<>());
    }
}