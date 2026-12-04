package com.hmlab.ensp.simulation;

import com.hmlab.ensp.gateway.GatewayTypes.DeviceState;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** 三层命令状态引擎：视图切换、IP/掩码校验、undo 回退与视图门禁。 */
class DeviceStateEngineTest {
    private final DeviceStateEngine engine = new DeviceStateEngine();

    private static DeviceState view(String view) {
        return new DeviceState(view, List.of());
    }

    @Test void entersSystemInterfaceAndConfiguresIp() {
        var e = engine.execute(view("user"), "system-view");
        assertThat(e.recognized()).isTrue();
        assertThat(e.ok()).isTrue();
        assertThat(e.state().view()).isEqualTo("system");

        e = engine.execute(e.state(), "int Vlanif 10");
        assertThat(e.ok()).isTrue();
        assertThat(e.state().view()).isEqualTo("if:Vlanif10");

        e = engine.execute(e.state(), "ip address 192.168.1.14 255.255.255.240");
        assertThat(e.ok()).isTrue();
        assertThat(e.state().layer3()).hasSize(1);
        var layer3 = e.state().layer3().get(0);
        assertThat(layer3.name()).isEqualTo("Vlanif10");
        assertThat(layer3.ip()).isEqualTo("192.168.1.14");
        assertThat(layer3.mask()).isEqualTo("255.255.255.240");
        assertThat(layer3.up()).isTrue();
    }

    @Test void prefixMaskIsNormalizedToDotted() {
        var state = new DeviceState("if:Vlanif10", List.of());
        var e = engine.execute(state, "ip address 10.0.0.1 24");
        assertThat(e.ok()).isTrue();
        assertThat(e.state().layer3().get(0).mask()).isEqualTo("255.255.255.0");
    }

    @Test void repeatedIpAddressReplacesInsteadOfDuplicating() {
        var state = new DeviceState("if:Vlanif10", List.of());
        state = engine.execute(state, "ip address 10.0.0.1 24").state();
        state = engine.execute(state, "ip address 10.0.0.2 24").state();
        assertThat(state.layer3()).hasSize(1);
        assertThat(state.layer3().get(0).ip()).isEqualTo("10.0.0.2");
    }

    @Test void rejectsInvalidIpAndDiscontinuousMask() {
        var state = new DeviceState("if:Vlanif10", List.of());

        var badIp = engine.execute(state, "ip address 300.1.1.1 24");
        assertThat(badIp.recognized()).isTrue();
        assertThat(badIp.ok()).isFalse();
        assertThat(badIp.reason()).contains("IP");

        var badMask = engine.execute(state, "ip address 192.168.1.1 255.255.25.0");
        assertThat(badMask.ok()).isFalse();
        assertThat(badMask.reason()).contains("掩码");
    }

    @Test void ipAddressRequiresInterfaceView() {
        var e = engine.execute(view("system"), "ip address 192.168.1.1 24");
        assertThat(e.recognized()).isTrue();
        assertThat(e.ok()).isFalse();
        assertThat(e.state().view()).isEqualTo("system");
    }

    @Test void undoIpAddressClearsLayer3() {
        var state = new DeviceState("if:Vlanif10",
            List.of(new com.hmlab.ensp.gateway.GatewayTypes.Layer3State("Vlanif10", "192.168.1.14", "255.255.255.240", true)));
        var e = engine.execute(state, "undo ip address");
        assertThat(e.ok()).isTrue();
        assertThat(e.state().layer3()).isEmpty();
    }

    @Test void quitReturnsToParentView() {
        assertThat(engine.execute(view("if:Vlanif10"), "quit").state().view()).isEqualTo("system");
        assertThat(engine.execute(view("vlan:10"), "quit").state().view()).isEqualTo("system");
        assertThat(engine.execute(view("system"), "quit").state().view()).isEqualTo("user");
    }

    @Test void vlanCommandRequiresSystemViewAndUsesVlanPrompt() {
        var e = engine.execute(view("system"), "vlan 10");
        assertThat(e.ok()).isTrue();
        assertThat(e.state().view()).isEqualTo("vlan:10");
        assertThat(DeviceStateEngine.prompt("S2", "vlan:10")).isEqualTo("[S2-vlan10]");

        assertThat(engine.execute(view("user"), "vlan 10").ok()).isFalse();
    }

    @Test void unregisteredCommandsAreNotRecognized() {
        var e = engine.execute(view("system"), "display version");
        assertThat(e.recognized()).isFalse();
        assertThat(e.state()).isNull();
    }

    @Test void restoresViewFromPrompt() {
        assertThat(DeviceStateEngine.fromPrompt("<S2>").view()).isEqualTo("user");
        assertThat(DeviceStateEngine.fromPrompt("[S2]").view()).isEqualTo("system");
        assertThat(DeviceStateEngine.fromPrompt("[S2-Vlanif10]").view()).isEqualTo("if:Vlanif10");
        assertThat(DeviceStateEngine.fromPrompt("[S2-vlan10]").view()).isEqualTo("vlan:10");
    }
}
