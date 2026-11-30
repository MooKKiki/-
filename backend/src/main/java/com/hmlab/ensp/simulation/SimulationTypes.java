package com.hmlab.ensp.simulation;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import java.util.UUID;

public final class SimulationTypes {
    private SimulationTypes() {}
    public enum Action { COMMAND, CABLE, POWER }
    public record Event(@NotNull UUID requestId, @Min(0) long expectedRevision,
                        @NotNull Action type, @Size(max=2000) String command,
                        @Size(max=64) String portId, Boolean enabled, @Size(max=4000) String data,
                        @Size(max=32) String levelId, @Size(max=32) String focusDevice) {}
    public record Port(@NotBlank @Size(max=64) String id, @NotNull Boolean adminUp,
                       @NotNull Boolean cableConnected,
                       @NotNull @Pattern(regexp="ACCESS|TRUNK|HYBRID") String mode,
                       @Min(1) @Max(4094) int vlan) {}
    public record State(@NotBlank @Pattern(regexp="[A-Za-z0-9_-]{1,32}") String hostname,
                        @NotNull Boolean poweredOn,
                        @NotNull @Pattern(regexp="USER|SYSTEM|INTERFACE|VLAN") String view,
                        @NotNull @Size(max=64) String context,
                        @NotNull @Size(min=1,max=128) List<@Min(1) @Max(4094) Integer> vlans,
                        @NotNull @Size(min=4,max=4) List<@NotNull @Valid Port> ports,
                        @NotNull @Size(max=500) String pendingConfirmation,
                        @NotNull @Size(max=12000) String configuration) {
        public State {
            if (vlans != null) vlans = List.copyOf(vlans);
            if (ports != null) ports = List.copyOf(ports);
        }
    }
    public record Analysis(@NotNull Boolean accepted, @NotNull @Size(max=16000) String output,
                           @NotBlank @Size(max=4000) String explanation, @NotNull @Valid State state,
                           @Valid @Size(max=6) List<String> citations) {}
    public record Result(UUID requestId, long revision, boolean accepted, String output,
                         String explanation, State state, List<SimulationRetriever.Evidence> evidence, List<String> citations) {}
    public static State initial() {
        return new State("Huawei", true, "USER", "", List.of(1),
            List.of(new Port("GigabitEthernet0/0/1", true, false, "HYBRID", 1),
                    new Port("GigabitEthernet0/0/2", true, false, "HYBRID", 1),
                    new Port("GigabitEthernet0/0/3", true, false, "HYBRID", 1),
                    new Port("GigabitEthernet0/0/4", true, false, "HYBRID", 1)), "", "");
    }
}
