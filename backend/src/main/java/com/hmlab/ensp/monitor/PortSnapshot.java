package com.hmlab.ensp.monitor;

import java.time.Instant;
import java.util.List;

public record PortSnapshot(long revision, Monitoring monitoring, Instant observedAt, List<Port> ports) {
    public PortSnapshot { ports = List.copyOf(ports); }
    public enum Monitoring { NOT_CONFIGURED, UNKNOWN, FRESH, STALE }
    public enum State { UP, DOWN, UNKNOWN }
    public record Port(String id, State admin, State link, State protocol) {}
}
