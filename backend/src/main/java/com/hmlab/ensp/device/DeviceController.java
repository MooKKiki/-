package com.hmlab.ensp.device;

import com.hmlab.ensp.config.DeviceProperties;
import com.hmlab.ensp.monitor.PortSnapshot;
import com.hmlab.ensp.monitor.PortStateStore;
import com.hmlab.ensp.monitor.PortStatusReader;
import com.hmlab.ensp.terminal.TerminalConnector;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/device")
public class DeviceController {
    private final DeviceProperties properties;
    private final TerminalConnector terminal;
    private final PortStatusReader monitor;
    private final PortStateStore ports;

    public DeviceController(DeviceProperties properties, TerminalConnector terminal, PortStatusReader monitor, PortStateStore ports) {
        this.properties = properties; this.terminal = terminal; this.monitor = monitor; this.ports = ports;
    }
    public record Endpoint(String protocol, String host, int port, boolean available) {}
    public record DeviceInfo(String id, String name, String charset, Endpoint terminal, Endpoint monitor) {}

    @GetMapping
    public DeviceInfo device() {
        var t = properties.terminal(); var m = properties.monitor();
        return new DeviceInfo(properties.id(), properties.name(), t.charset(),
            new Endpoint(t.protocol(), t.host(), t.port(), terminal.available()),
            new Endpoint(m.protocol(), m.host(), m.port(), monitor.available()));
    }
    @GetMapping("/ports")
    public PortSnapshot ports() { return ports.snapshot(); }
}
