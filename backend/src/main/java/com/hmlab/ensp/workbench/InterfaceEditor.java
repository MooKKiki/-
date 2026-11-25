package com.hmlab.ensp.workbench;

import java.util.*;
import static com.hmlab.ensp.workbench.LabTypes.*;

/** Form transactions reuse command validation, committing only the final state. */
final class InterfaceEditor {
    private final CommandEngine engine;
    InterfaceEditor(CommandEngine engine) { this.engine = engine; }
    static boolean physical(String id) { return id.matches("(?:GigabitEthernet|Ethernet)\\d+/\\d+/\\d+"); }
    private static void require(boolean value, String message) { if (!value) throw new IllegalArgumentException(message); }
    private State command(State s, String line) {
        var outcome = engine.execute(s, line);
        require(outcome.accepted(), outcome.explanation());
        return outcome.state();
    }
    private State state(State s, String view, String context, List<Port> ports, Saved startup) {
        return new State(s.hostname(),s.poweredOn(),view,context,ports,s.vlans(),s.routes(),s.settings(),s.pendingConfirmation(),startup);
    }
    State apply(State original, Event event) {
        require(original.poweredOn(), "请先开启电源再配置接口。");
        require(original.pendingConfirmation().isEmpty(), "请先在终端完成 save 确认。");
        require(event.command() == null && event.enabled() == null, "接口事件不能包含命令或电源参数。");
        require(event.portId() != null && event.portId().length() <= 64, "需要完整接口编号。");
        String id = CommandEngine.interfaceName(event.portId().trim());
        boolean exists = original.ports().stream().anyMatch(p -> p.id().equals(id));
        if (event.type().equals("INTERFACE_DELETE")) {
            require(event.interfaceConfig() == null, "删除接口不需要配置字段。");
            require(exists, "接口不存在。");
            require(original.routes().stream().noneMatch(r -> r.interfaceId().equals(id)), "接口被静态路由引用，请先删除对应路由。");
            var saved = original.startup();
            if (physical(id)) {
                require(saved.routes().stream().noneMatch(r -> r.interfaceId().equals(id)), "启动配置中的静态路由仍引用该接口，请修改路由并 save 后再删除。");
                saved = new Saved(saved.hostname(), saved.ports().stream().filter(p -> !p.id().equals(id)).toList(), saved.vlans(), saved.routes(), saved.settings());
            }
            boolean current = original.view().equals("INTERFACE") && original.context().equals(id);
            return state(original,current ? "SYSTEM" : original.view(),current ? "" : original.context(),
                original.ports().stream().filter(p -> !p.id().equals(id)).toList(),saved);
        }
        boolean add = event.type().equals("INTERFACE_ADD");
        require(add || event.type().equals("INTERFACE_UPDATE"), "未知接口操作。");
        require(add != exists, add ? "接口已存在，请使用编辑。" : "接口不存在，请先新增。");
        require(!add || original.ports().size() < 128, "当前仿真最多支持128个接口。");
        var c = event.interfaceConfig();
        require(c != null && c.adminUp() != null && c.vlan() != null && c.mode() != null && c.ipAddress() != null && c.mask() != null, "接口配置字段不完整。");
        require(Set.of("ACCESS","TRUNK","HYBRID").contains(c.mode()), "端口模式无效。");
        require(c.vlan() >= 1 && c.vlan() <= 4094, "VLAN 编号必须为1–4094。");
        boolean switching = physical(id) || id.startsWith("Eth-Trunk");
        require(switching || c.mode().equals("HYBRID") && c.vlan() == 1, "Vlanif/LoopBack 不支持交换端口配置。");
        require(c.mode().equals("ACCESS") || c.vlan() == 1, "仅 Access 模式可以配置默认 VLAN。");
        String ip = c.ipAddress().trim(), mask = c.mask().trim();
        require(ip.isEmpty() == mask.isEmpty(), "IP 地址和掩码必须同时填写或同时留空。");
        if (!ip.isEmpty()) { CommandEngine.ip(ip); CommandEngine.mask(mask); }

        // Work on immutable temporary states. Neither hardware nor VLAN creation leaks on failure.
        var ports = new ArrayList<>(original.ports());
        var saved = original.startup();
        if (add && physical(id)) {
            var empty = new Port(id,true,false,"HYBRID",1,"",""); ports.add(empty);
            var hardware = new ArrayList<>(saved.ports()); hardware.add(empty);
            saved = new Saved(saved.hostname(),List.copyOf(hardware),saved.vlans(),saved.routes(),saved.settings());
        }
        var updated = state(original,"SYSTEM","",ports,saved);
        if (id.startsWith("Vlanif")) updated = command(updated,"vlan batch " + id.substring(6));
        if (switching && c.mode().equals("ACCESS")) updated = command(updated,"vlan batch " + c.vlan());
        updated = command(updated,"interface " + id);
        updated = command(updated, ip.isEmpty() ? "undo ip address" : "ip address " + ip + " " + mask);
        updated = command(updated,c.adminUp() ? "undo shutdown" : "shutdown");
        if (switching) {
            updated = command(updated,"port link-type access");
            updated = command(updated,"port default vlan " + c.vlan());
            updated = command(updated,"port link-type " + c.mode().toLowerCase(Locale.ROOT));
        }
        return state(updated,original.view(),original.context(),updated.ports(),updated.startup());
    }
}
