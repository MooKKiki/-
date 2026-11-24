package com.hmlab.ensp.simulation;

import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import static com.hmlab.ensp.simulation.SimulationTypes.*;
import static org.assertj.core.api.Assertions.*;

class SimulationServiceTest {
    private SimulationService service(AnalysisClient client) {
        return new SimulationService(client, Validation.buildDefaultValidatorFactory().getValidator());
    }
    private Event event(long revision, String command) {
        return new Event(UUID.randomUUID(), revision, Action.COMMAND, command, null, null, "实验一");
    }
    private AnalysisClient client(java.util.function.BiFunction<State, Event, Analysis> fn) {
        return new AnalysisClient() {
            public boolean configured() { return true; }
            public String model() { return "test-model"; }
            public Analysis analyze(State s, Event e) { return fn.apply(s,e); }
        };
    }
    @Test void sendsCurrentStateAndEventThenCommitsAndDeduplicates() {
        var calls = new AtomicInteger();
        var service = service(client((s,e) -> {
            calls.incrementAndGet();
            assertThat(s.view()).isEqualTo("USER");
            assertThat(e.command()).isEqualTo("system-view");
            assertThat(e.data()).isEqualTo("实验一");
            return new Analysis(true,"Enter system view.","进入系统视图",new State(s.hostname(),true,"SYSTEM","",s.vlans(),s.ports(),"",s.configuration()));
        }));
        var event = event(0,"system-view");
        var result = service.submit(event);
        assertThat(result.revision()).isEqualTo(1);
        assertThat(service.snapshot().state().view()).isEqualTo("SYSTEM");
        assertThat(service.submit(event)).isEqualTo(result);
        assertThat(calls).hasValue(1);
        assertThatThrownBy(() -> service.submit(event(0,"quit"))).isInstanceOf(SimulationException.class);
    }
    @Test void rejectedCommandDoesNotChangeState() {
        var service = service(client((s,e) -> new Analysis(false,"Error: Unrecognized command.","当前视图不支持",s)));
        assertThat(service.submit(event(0,"sysname demo")).accepted()).isFalse();
        assertThat(service.snapshot().state()).isEqualTo(initial());
    }
    @Test void rejectedCommandCannotSneakInStateChanges() {
        var service = service(client((s,e) -> new Analysis(false,"Error","拒绝",new State("Changed",true,"USER","",s.vlans(),s.ports(),"",""))));
        assertThatThrownBy(() -> service.submit(event(0,"bad"))).isInstanceOf(SimulationException.class);
        assertThat(service.snapshot().revision()).isZero();
        assertThat(service.snapshot().state()).isEqualTo(initial());
    }
    @Test void invalidModelStateIsNotCommitted() {
        var service = service(client((s,e) -> new Analysis(true,"ok","说明",new State("invalid name",true,"SYSTEM","",s.vlans(),s.ports(),"",""))));
        assertThatThrownBy(() -> service.submit(event(0,"system-view"))).isInstanceOf(SimulationException.class);
        assertThat(service.snapshot().revision()).isZero();
    }
    @Test void modelFailureLeavesStateUntouchedAndRetryIdCannotRepeatCall() {
        var calls = new AtomicInteger();
        var service = service(client((s,e) -> { calls.incrementAndGet(); throw new SimulationException("AI_TIMEOUT","超时",504); }));
        var event = event(0,"system-view");
        assertThatThrownBy(() -> service.submit(event)).isInstanceOf(SimulationException.class);
        assertThatThrownBy(() -> service.submit(event)).isInstanceOf(SimulationException.class);
        assertThat(calls).hasValue(1);
        assertThat(service.snapshot().revision()).isZero();
    }
    @Test void cableOperationIsAnalyzedAndUpdatesTargetPort() {
        var service = service(client((s,e) -> {
            assertThat(e.type()).isEqualTo(Action.CABLE);
            var ports = s.ports().stream().map(p -> p.id().equals(e.portId()) ? new Port(p.id(),p.adminUp(),true,p.mode(),p.vlan()) : p).toList();
            return new Analysis(true,"","已连接虚拟对端",new State(s.hostname(),true,s.view(),s.context(),s.vlans(),ports,"",s.configuration()));
        }));
        var result = service.submit(new Event(UUID.randomUUID(),0,Action.CABLE,null,"GigabitEthernet0/0/1",true,""));
        assertThat(result.state().ports().getFirst().cableConnected()).isTrue();
    }
}
