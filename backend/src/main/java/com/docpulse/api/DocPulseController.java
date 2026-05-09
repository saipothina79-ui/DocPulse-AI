package com.docpulse.api;

import com.docpulse.model.GenerateRequest;
import com.docpulse.model.GenerateResponse;
import com.docpulse.service.DocPulseAiClient;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class DocPulseController {

    private final DocPulseAiClient ai;

    public DocPulseController(DocPulseAiClient ai) {
        this.ai = ai;
    }

    @PostMapping("/generate")
    public ResponseEntity<?> generate(@Valid @RequestBody GenerateRequest request) {
        long start = System.currentTimeMillis();
        try {
            Map<String, Object> r = ai.generate(request);
            long ms = System.currentTimeMillis() - start;

            GenerateResponse resp = new GenerateResponse();
            resp.setReleaseNotes((String) r.getOrDefault("release_notes", ""));
            resp.setBreakingChanges((List<String>) r.getOrDefault("breaking_changes", List.of()));
            resp.setApiSummary((List<Map<String, String>>) r.getOrDefault("api_summary", List.of()));
            resp.setLatencyMs(ms);

            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            long ms = System.currentTimeMillis() - start;
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of("error", "ai_unavailable",
                            "message", "AI service not reachable or returned an error.",
                            "latencyMs", ms,
                            "details", e.getMessage()));
        }
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of("status", "ok");
    }
}
