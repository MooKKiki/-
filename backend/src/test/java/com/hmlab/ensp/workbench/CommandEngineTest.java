package com.hmlab.ensp.workbench;

import org.junit.jupiter.api.Test;
import java.util.List;
import static com.hmlab.ensp.workbench.LabTypes.*;
import static org.assertj.core.api.Assertions.*;

class CommandEngineTest {
    final CommandEngine engine = new CommandEngine();
    State initial() { return State.initial(List.of("GigabitEthernet0/0/0", "GigabitEthernet0/0/1")); }
    State run(State s,String command) { var result=engine.execute(s,command); assertThat(result.accepted()).as(command).isTrue(); return result.state(); }
    @Test void abbreviationRequiresTabAndInvalidSpellingNeverExecutes() {
        var s=initial();
        assertThat(engine.execute(s,"sys").accepted()).isFalse();
        assertThat(engine.complete(s,"sys").line()).isEqualTo("system-view ");
        assertThat(engine.complete(s,"syy").candidates()).isEmpty();
        assertThat(engine.execute(s,"syy").state()).isEqualTo(s);
        assertThat(engine.execute(s,"system-view trailing").accepted()).isFalse();
    }
    @Test void promptFollowsViewsNameAndParent() {
        var s=initial(); assertThat(s.prompt()).isEqualTo("<HUAWEI>");
        s=run(s,"system-view"); assertThat(s.prompt()).isEqualTo("[HUAWEI]");
        s=run(s,"sysname SW1"); assertThat(s.prompt()).isEqualTo("[SW1]");
        s=run(s,"interface GigabitEthernet0/0/1"); assertThat(s.prompt()).isEqualTo("[SW1-GigabitEthernet0/0/1]");
        s=run(s,"quit"); assertThat(s.prompt()).isEqualTo("[SW1]");
        s=run(s,"aaa"); assertThat(s.prompt()).isEqualTo("[SW1-aaa]");
        s=run(s,"quit"); s=run(s,"user-interface vty 0 4"); assertThat(s.prompt()).isEqualTo("[SW1-ui-vty0-4]");
        s=run(s,"return"); assertThat(s.prompt()).isEqualTo("<SW1>");
    }
    @Test void parametersAndViewsAreCheckedAndQueriesUseCurrentState() {
        var s=initial(); assertThat(engine.execute(s,"sysname demo").accepted()).isFalse();
        s=run(s,"system-view"); s=run(s,"interface GigabitEthernet0/0/1");
        assertThat(engine.execute(s,"ip address 999.1.1.1 24").accepted()).isFalse();
        assertThat(engine.execute(s,"ip address 10.1.1.1 255.0.255.0").accepted()).isFalse();
        s=run(s,"ip address 10.1.1.1 24");
        assertThat(engine.execute(s,"display current-configuration").output()).contains("10.1.1.1","255.255.255.0");
        assertThat(engine.execute(s,"ping 10.1.1.2").code()).isEqualTo("UNSUPPORTED");
        assertThat(engine.execute(s,"ip address 10.1.1.2 24 injected").accepted()).isFalse();
    }
    @Test void cablePowerAndSaveAreSeparateFromRunningConfiguration() {
        var s=run(initial(),"system-view"); s=run(s,"sysname Saved"); s=run(s,"return");
        s=run(s,"save"); assertThat(s.prompt()).contains("[Y/N]");
        assertThat(engine.execute(s,"system-view").accepted()).isFalse();
        s=run(s,"y"); s=run(s,"system-view"); s=run(s,"sysname Lost");
        s=engine.power(s,false); s=engine.power(s,true);
        assertThat(s.hostname()).isEqualTo("Saved"); assertThat(s.prompt()).isEqualTo("<Saved>");
    }
    @Test void displayThisIsScopedAndLogicalInterfacesDoNotEmitSwitchPortCommands() {
        var s=run(initial(),"system-view"); s=run(s,"vlan batch 10 20");
        s=run(s,"interface Vlanif10"); s=run(s,"ip address 10.1.1.1 24");
        assertThat(engine.execute(s,"display this").output())
            .contains("interface Vlanif10", "ip address 10.1.1.1 255.255.255.0")
            .doesNotContain("GigabitEthernet", "sysname", "port link-type", "port default vlan");
        assertThat(engine.execute(s,"display current-configuration").output())
            .contains("vlan batch 10 20").doesNotContain("[1, 10, 20]");
    }
}
