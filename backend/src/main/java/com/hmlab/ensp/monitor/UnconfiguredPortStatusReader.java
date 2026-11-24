package com.hmlab.ensp.monitor;

import java.io.IOException;
import java.util.List;

public final class UnconfiguredPortStatusReader implements PortStatusReader {
    @Override public boolean available() { return false; }
    @Override public List<PortSnapshot.Port> readSnapshot() throws IOException {
        throw new IOException("No verified read-only management adapter is installed");
    }
}
