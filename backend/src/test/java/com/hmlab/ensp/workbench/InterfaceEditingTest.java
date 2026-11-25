package com.hmlab.ensp.workbench;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hmlab.ensp.simulation.AiProperties;
import org.junit.jupiter.api.Test;
import java.util.*;
import static com.hmlab.ensp.workbench.LabTypes.*;
import static org.assertj.core.api.Assertions.*;

class InterfaceEditingTest {
    final ObjectMapper mapper = new ObjectMapper().disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    final CommandEngine engine = new CommandEngine();
    final LabService service = new LabService(new KnowledgeCatalog(mapper), engine, new SimpleHostEngine(),
        new LabAiClient(new AiProperties("", "", "", 5), mapper) {
            public Feedback analyze(State s, Event e, Outcome p, List<KnowledgeCatalog.Chunk> c) {
                assertThat(e.type()).isEqualTo("COMMAND");
                return new Feedback("test", List.of());
            }
        });
    LabService.Snapshot snapshot() { return service.snapshot("p03-l01", "R1"); }
    Event event(String type, String id, Map<String, Object> config) {
        var values = new HashMap<String, Object>();
        values.put("requestId", UUID.randomUUID().toString()); values.put("expectedRevision", snapshot().revision());
        values.put("levelId", "p03-l01"); values.put("deviceId", "R1"); values.put("type", type);
        values.put("portId", id); if (config != null) values.put("interfaceConfig", config);
        return mapper.convertValue(values, Event.class);
    }
    Map<String, Object> config(String ip, String mask) {
        return Map.of("ipAddress", ip, "mask", mask, "adminUp", true, "mode", "HYBRID", "vlan", 1);
    }
    LabService.Result command(String line) {
        return service.submit(new Event(UUID.randomUUID(), snapshot().revision(), "p03-l01", "R1", "COMMAND", line, null, null, ""));
    }
    void cycle() {
        for (boolean on : List.of(false, true)) service.submit(new Event(UUID.randomUUID(), snapshot().revision(), "p03-l01", "R1", "POWER", null, null, on, ""));
    }
    @Test void createsEveryDocumentInterfaceAndSharesConfigurationWithTerminalWithoutAi() {
        for (String id : List.of("GigabitEthernet0/0/8", "Ethernet0/0/8", "Vlanif20", "LoopBack0", "Eth-Trunk0")) {
            var result = service.submit(event("INTERFACE_ADD", id, config("10.1.1.1", "24")));
            assertThat(result.accepted()).isTrue();
            assertThat(result.snapshot().prompt()).isEqualTo("<HUAWEI>");
            assertThat(result.snapshot().state().ports()).anyMatch(p -> p.id().equals(id) && p.mask().equals("255.255.255.0"));
        }
        assertThat(snapshot().state().vlans()).contains(20);
        assertThat(engine.execute(snapshot().state(), "display current-configuration").output()).contains("interface Vlanif20", "ip address 10.1.1.1 255.255.255.0");
    }
    @Test void invalidAndDuplicateEditsAreAtomicAndRetriesAreIdempotent() {
        var request = event("INTERFACE_ADD", "LoopBack7", config("1.1.1.1", "32"));
        var first = service.submit(request);
        assertThat(service.submit(request)).isEqualTo(first);
        var before = snapshot();
        assertThatThrownBy(() -> service.submit(event("INTERFACE_ADD", "loopback07", config("", "")))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.submit(event("INTERFACE_ADD", "Vlanif30", config("999.1.1.1", "24")))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.submit(event("INTERFACE_UPDATE", "LoopBack7", config("1.1.1.2", "255.0.255.0")))).isInstanceOf(IllegalArgumentException.class);
        assertThat(snapshot()).isEqualTo(before);
    }
    @Test void hardwarePersistsButUnsavedInterfaceConfigurationDoesNot() {
        service.submit(event("INTERFACE_ADD", "Ethernet0/0/8", config("10.8.0.1", "24")));
        service.submit(event("INTERFACE_ADD", "LoopBack7", config("1.1.1.1", "32")));
        cycle();
        assertThat(snapshot().state().ports()).anyMatch(p -> p.id().equals("Ethernet0/0/8") && p.ipAddress().isEmpty());
        assertThat(snapshot().state().ports()).noneMatch(p -> p.id().equals("LoopBack7"));
        service.submit(event("INTERFACE_UPDATE", "Ethernet0/0/8", config("10.8.0.2", "24")));
        command("save"); command("y"); cycle();
        assertThat(snapshot().state().ports()).anyMatch(p -> p.id().equals("Ethernet0/0/8") && p.ipAddress().equals("10.8.0.2"));
        service.submit(event("INTERFACE_DELETE", "Ethernet0/0/8", null)); cycle();
        assertThat(snapshot().state().ports()).noneMatch(p -> p.id().equals("Ethernet0/0/8"));
    }
    @Test void deleteProtectsRouteReferencesAndReturnsFromDeletedInterfaceView() {
        service.submit(event("INTERFACE_ADD", "LoopBack7", config("1.1.1.1", "32")));
        command("system-view"); command("ip route-static 10.0.0.0 24 LoopBack7 1.1.1.2");
        assertThatThrownBy(() -> service.submit(event("INTERFACE_DELETE", "LoopBack7", null))).isInstanceOf(IllegalArgumentException.class);
        command("undo ip route-static 10.0.0.0 24 LoopBack7 1.1.1.2"); command("interface LoopBack7");
        service.submit(event("INTERFACE_DELETE", "LoopBack7", null));
        assertThat(snapshot().state().view()).isEqualTo("SYSTEM");
    }
    @Test void configurationIsBlockedDuringPowerOffAndSaveConfirmation() {
        command("save");
        assertThatThrownBy(() -> service.submit(event("INTERFACE_ADD", "LoopBack7", config("", "")))).isInstanceOf(IllegalArgumentException.class);
        command("n");
        service.submit(new Event(UUID.randomUUID(), snapshot().revision(), "p03-l01", "R1", "POWER", null, null, false, ""));
        assertThatThrownBy(() -> service.submit(event("INTERFACE_ADD", "LoopBack7", config("", "")))).isInstanceOf(IllegalArgumentException.class);
    }
    @Test void accessVlanIsCreatedAndSwitchingFieldsAndCablesAreRejectedForLayerThreeInterfaces() {
        service.submit(event("INTERFACE_ADD", "Ethernet0/0/9", Map.of("ipAddress","","mask","","adminUp",false,"mode","ACCESS","vlan",30)));
        assertThat(snapshot().state().vlans()).contains(30);
        assertThat(snapshot().state().ports()).anyMatch(p -> p.id().equals("Ethernet0/0/9") && !p.adminUp() && p.mode().equals("ACCESS") && p.vlan()==30);
        service.submit(event("INTERFACE_ADD", "LoopBack7", config("", "")));
        var before = snapshot();
        assertThatThrownBy(() -> service.submit(event("INTERFACE_UPDATE", "LoopBack7", Map.of("ipAddress","","mask","","adminUp",true,"mode","ACCESS","vlan",40)))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.submit(new Event(UUID.randomUUID(), snapshot().revision(), "p03-l01", "R1", "CABLE", null, "LoopBack7", true, ""))).isInstanceOf(IllegalArgumentException.class);
        assertThat(snapshot()).isEqualTo(before);
    }
    @Test void savedRouteReferencesProtectPhysicalHardwareEvenAfterRunningRouteRemoval() {
        service.submit(event("INTERFACE_ADD", "Ethernet0/0/9", config("", "")));
        command("system-view"); command("ip route-static 10.0.0.0 24 Ethernet0/0/9 1.1.1.2");
        command("return"); command("save"); command("y"); command("system-view");
        command("undo ip route-static 10.0.0.0 24 Ethernet0/0/9 1.1.1.2");
        assertThatThrownBy(() -> service.submit(event("INTERFACE_DELETE", "Ethernet0/0/9", null))).isInstanceOf(IllegalArgumentException.class);
    }
}
