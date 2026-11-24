package com.hmlab.ensp.simulation;

import jakarta.validation.Validator;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.concurrent.locks.ReentrantLock;
import static com.hmlab.ensp.simulation.SimulationTypes.*;

@Service
public class SimulationService {
    public record Snapshot(long revision, State state, boolean configured, String model, Result lastResult) {}
    private final AnalysisClient client;
    private final Validator validator;
    private final ReentrantLock lock = new ReentrantLock();
    private final LinkedHashMap<UUID, Attempt> attempts = new LinkedHashMap<>();
    private record Attempt(Event event, Result result, SimulationException failure) {}
    private volatile Snapshot current;
    public SimulationService(AnalysisClient client, Validator validator) {
        this.client = client; this.validator = validator;
        current = new Snapshot(0, initial(), client.configured(), client.model(), null);
    }
    public Snapshot snapshot() { return current; }
    public Result submit(Event event) {
        if (event == null || !validator.validate(event).isEmpty())
            throw new SimulationException("INVALID_EVENT","事件字段不完整或超出允许范围。",400);
        if (!lock.tryLock()) throw new SimulationException("BUSY","上一操作仍在分析，请稍后提交。",409);
        try {
            var prior = attempts.get(event.requestId());
            if (prior != null) {
                if (!prior.event().equals(event)) throw new SimulationException("REQUEST_ID_REUSED","请求标识已用于不同操作。",409);
                if (prior.failure() != null) throw prior.failure();
                return prior.result();
            }
            if (event.expectedRevision() != current.revision()) throw new SimulationException("STALE_STATE","状态已更新，请刷新后重新操作。",409);
            validateEvent(event);
            try {
                var analysis = client.analyze(current.state(),event);
                validateAnalysis(current.state(),event,analysis);
                var result = new Result(event.requestId(),current.revision()+1,analysis.accepted(),analysis.output(),analysis.explanation(),analysis.state());
                current = new Snapshot(result.revision(),result.state(),client.configured(),client.model(),result);
                remember(event,new Attempt(event,result,null));
                return result;
            } catch (SimulationException ex) { remember(event,new Attempt(event,null,ex)); throw ex; }
        } finally { lock.unlock(); }
    }
    private void remember(Event event, Attempt attempt) {
        attempts.put(event.requestId(),attempt);
        if (attempts.size() > 256) attempts.remove(attempts.keySet().iterator().next());
    }
    private void validateEvent(Event event) {
        boolean valid = switch(event.type()) {
            case COMMAND -> event.command() != null && !event.command().isBlank()
                && event.command().chars().noneMatch(c -> c < 32 || c == 127 || c == 0x2028 || c == 0x2029)
                && event.portId() == null && event.enabled() == null;
            case CABLE -> event.command() == null && event.enabled() != null
                && current.state().ports().stream().anyMatch(p -> p.id().equals(event.portId()));
            case POWER -> event.command() == null && event.portId() == null && event.enabled() != null;
        };
        if (!valid) throw new SimulationException("INVALID_EVENT","请提供单行命令或有效的端口/电源操作。",400);
    }
    private void validateAnalysis(State before, Event event, Analysis result) {
        if (result == null || !validator.validate(result).isEmpty()) invalid();
        var state = result.state();
        if (!state.ports().stream().map(Port::id).toList().equals(before.ports().stream().map(Port::id).toList())
            || !state.vlans().contains(1) || new HashSet<>(state.vlans()).size() != state.vlans().size()
            || state.ports().stream().anyMatch(p -> !state.vlans().contains(p.vlan()))) invalid();
        boolean contextValid = switch(state.view()) {
            case "USER", "SYSTEM" -> state.context().isEmpty();
            case "INTERFACE" -> state.ports().stream().anyMatch(p -> p.id().equals(state.context()));
            case "VLAN" -> state.vlans().stream().anyMatch(id -> id.toString().equals(state.context()));
            default -> false;
        };
        if (!contextValid || (!result.accepted() && !state.equals(before))) invalid();
        if (!result.accepted()) return;
        if (event.type() == Action.COMMAND && (!state.poweredOn().equals(before.poweredOn())
            || !state.ports().stream().map(Port::cableConnected).toList().equals(before.ports().stream().map(Port::cableConnected).toList()))) invalid();
        if (event.type() == Action.CABLE) {
            var expectedPorts = before.ports().stream().map(p -> p.id().equals(event.portId())
                ? new Port(p.id(),p.adminUp(),event.enabled(),p.mode(),p.vlan()) : p).toList();
            if (!state.equals(new State(before.hostname(),before.poweredOn(),before.view(),before.context(),before.vlans(),expectedPorts,before.pendingConfirmation(),before.configuration()))) invalid();
        }
        if (event.type() == Action.POWER && !state.equals(new State(before.hostname(),event.enabled(),"USER","",before.vlans(),before.ports(),"",before.configuration()))) invalid();
    }
    private static void invalid() { throw new SimulationException("AI_INVALID_STATE","模型返回的状态未通过一致性校验，本次操作没有应用。",502); }
}
