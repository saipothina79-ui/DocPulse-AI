package com.docpulse.model;

import java.util.List;
import java.util.Map;

public class GenerateResponse {
    private String releaseNotes;
    private List<String> breakingChanges;
    private List<Map<String, String>> apiSummary;
    private long latencyMs;

    public String getReleaseNotes() { return releaseNotes; }
    public void setReleaseNotes(String releaseNotes) { this.releaseNotes = releaseNotes; }

    public List<String> getBreakingChanges() { return breakingChanges; }
    public void setBreakingChanges(List<String> breakingChanges) { this.breakingChanges = breakingChanges; }

    public List<Map<String, String>> getApiSummary() { return apiSummary; }
    public void setApiSummary(List<Map<String, String>> apiSummary) { this.apiSummary = apiSummary; }

    public long getLatencyMs() { return latencyMs; }
    public void setLatencyMs(long latencyMs) { this.latencyMs = latencyMs; }
}
