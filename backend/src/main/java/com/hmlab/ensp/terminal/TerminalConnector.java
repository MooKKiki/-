package com.hmlab.ensp.terminal;

import java.io.IOException;

public interface TerminalConnector {
    boolean available();
    TerminalConnection open() throws IOException;
}
