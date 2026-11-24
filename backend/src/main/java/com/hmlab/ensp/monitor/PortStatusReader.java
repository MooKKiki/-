package com.hmlab.ensp.monitor;

import java.io.IOException;
import java.util.List;

/** Implement using an independent read-only management path, never the user's CLI. */
public interface PortStatusReader {
    boolean available();
    List<PortSnapshot.Port> readSnapshot() throws IOException;
}
