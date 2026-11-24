package com.hmlab.ensp.terminal;

import java.io.IOException;

/** A single device terminal stream, after transport negotiation has been removed. */
public interface TerminalConnection extends AutoCloseable {
    int read(byte[] buffer) throws IOException;
    void write(byte[] input) throws IOException;
    @Override void close() throws IOException;
}
