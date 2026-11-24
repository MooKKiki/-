package com.hmlab.ensp.session;

import com.hmlab.ensp.terminal.TerminalConnector;
import org.springframework.stereotype.Service;

@Service
public class DeviceSessionService {
    private final TerminalConnector connector;
    public DeviceSessionService(TerminalConnector connector) { this.connector = connector; }
    public String unavailableCode() {
        return connector.available() ? "SESSION_BRIDGE_NOT_IMPLEMENTED" : "ADAPTER_NOT_CONFIGURED";
    }
    public String unavailableMessage() {
        return connector.available()
            ? "终端适配器已注册，会话转发尚未接入。"
            : "真实 eNSP 终端适配器尚未接入，当前不会连接设备或执行命令。";
    }
}
