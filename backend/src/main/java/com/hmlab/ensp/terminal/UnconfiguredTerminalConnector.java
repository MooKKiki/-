package com.hmlab.ensp.terminal;

import java.io.IOException;

/** Explicitly unavailable; never fabricates a VRP prompt or a connection. */
public final class UnconfiguredTerminalConnector implements TerminalConnector {
    @Override public boolean available() { return false; }
    @Override public TerminalConnection open() throws IOException {
        throw new IOException("No verified device terminal adapter is installed");
    }
}
