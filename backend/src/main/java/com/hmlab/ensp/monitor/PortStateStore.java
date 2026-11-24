package com.hmlab.ensp.monitor;

import org.springframework.stereotype.Component;
import java.util.List;

/** Initial state only. Polling and calibrated state transitions belong to the next integration milestone. */
@Component
public class PortStateStore {
    public PortSnapshot snapshot() {
        return new PortSnapshot(0, PortSnapshot.Monitoring.NOT_CONFIGURED, null, List.of());
    }
}
