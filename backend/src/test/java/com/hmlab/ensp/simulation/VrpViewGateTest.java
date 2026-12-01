package com.hmlab.ensp.simulation;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

/** 通用 VRP 视图顺序门禁：用户视图配置命令、系统视图接口命令、接口视图系统命令都必须先切换视图。 */
class VrpViewGateTest {
    private final VrpViewGate gate = new VrpViewGate();

    @Test void rejectsConfigCommandInUserView() {
        var d = gate.check("SWITCH", "SW1", "<SW1>", "int vlanif 10");
        assertThat(d.allowed()).isFalse();
        assertThat(d.classified()).isTrue();
        assertThat(d.reason()).contains("system-view");
        assertThat(d.output()).contains("Unrecognized command");
    }

    @Test void allowsSystemViewConfigAndInterfaceEntry() {
        assertThat(gate.check("SWITCH", "SW1", "[SW1]", "int vlanif 10").allowed()).isTrue();
        assertThat(gate.check("SWITCH", "SW1", "[SW1]", "vlan 10").allowed()).isTrue();
        assertThat(gate.check("SWITCH", "SW1", "[SW1]", "sysname NE1").allowed()).isTrue();
    }

    @Test void rejectsInterfaceCommandInSystemView() {
        var d = gate.check("SWITCH", "SW1", "[SW1]", "port default vlan 10");
        assertThat(d.allowed()).isFalse();
        assertThat(d.reason()).contains("interface");
    }

    @Test void allowsInterfaceCommandInInterfaceView() {
        assertThat(gate.check("SWITCH", "SW1", "[SW1-GigabitEthernet0/0/1]", "port default vlan 10").allowed()).isTrue();
        assertThat(gate.check("SWITCH", "SW1", "[SW1-GigabitEthernet0/0/1]", "ip address 192.168.1.1 24").allowed()).isTrue();
        assertThat(gate.check("SWITCH", "SW1", "[SW1-Vlanif10]", "vrrp vrid 10 virtual-ip 192.168.1.254").allowed()).isTrue();
    }

    @Test void rejectsSystemCommandInInterfaceView() {
        var d = gate.check("SWITCH", "SW1", "[SW1-GigabitEthernet0/0/1]", "vlan 10");
        assertThat(d.allowed()).isFalse();
        assertThat(d.reason()).contains("quit");
    }

    @Test void rejectsSystemViewInSystemOrInterfaceView() {
        assertThat(gate.check("SWITCH", "SW1", "[SW1]", "system-view").allowed()).isFalse();
        assertThat(gate.check("SWITCH", "SW1", "[SW1-Vlanif10]", "sys").allowed()).isFalse();
    }

    @Test void allowsViewAndQueryCommands() {
        assertThat(gate.check("SWITCH", "SW1", "<SW1>", "system-view").allowed()).isTrue();
        assertThat(gate.check("SWITCH", "SW1", "<SW1>", "display vlan").allowed()).isTrue();
        assertThat(gate.check("SWITCH", "SW1", "<SW1>", "ping 192.168.1.1").allowed()).isTrue();
        assertThat(gate.check("SWITCH", "SW1", "[SW1-Vlanif10]", "quit").allowed()).isTrue();
        assertThat(gate.check("SWITCH", "SW1", "[SW1-Vlanif10]", "return").allowed()).isTrue();
        assertThat(gate.check("SWITCH", "SW1", "[SW1-GigabitEthernet0/0/1]", "undo shutdown").allowed()).isTrue();
    }

    @Test void rejectsUnknownEnglishCommandInUserView() {
        assertThat(gate.check("SWITCH", "SW1", "<SW1>", "bad").allowed()).isFalse();
    }

    @Test void naturalLanguageAndHostsBypassViewGate() {
        var nl = gate.check("SWITCH", "SW1", "<SW1>", "给本机配置 IP 192.168.1.1 掩码 255.255.255.0");
        assertThat(nl.allowed()).isTrue();
        assertThat(nl.classified()).isFalse();
        var pc = gate.check("PC", "PC1", "C:\\>", "ipconfig");
        assertThat(pc.allowed()).isTrue();
        assertThat(pc.classified()).isFalse();
    }
}
