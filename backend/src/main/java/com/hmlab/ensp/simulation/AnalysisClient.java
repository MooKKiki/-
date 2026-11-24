package com.hmlab.ensp.simulation;

import static com.hmlab.ensp.simulation.SimulationTypes.*;

public interface AnalysisClient {
    boolean configured();
    String model();
    Analysis analyze(State state, Event event);
}
