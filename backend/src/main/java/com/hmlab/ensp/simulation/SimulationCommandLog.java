package com.hmlab.ensp.simulation;

/** Shared perf-log rendering: redact before truncation so even password prefixes cannot leak. */
public final class SimulationCommandLog {
    private SimulationCommandLog() {}

    public static String command(String raw) {
        if (raw == null || raw.isBlank()) return "(非命令事件)";
        String safe = raw.replaceAll("(?U)\\s+", " ").trim()
            .replaceFirst("(?i)(password (?:cipher|simple)) .*$", "$1 [REDACTED]");
        return safe.length() > 100 ? safe.substring(0, 100) + "..." : safe;
    }
}
