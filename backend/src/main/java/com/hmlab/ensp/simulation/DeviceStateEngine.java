package com.hmlab.ensp.simulation;

import com.hmlab.ensp.gateway.GatewayTypes.DeviceState;
import com.hmlab.ensp.gateway.GatewayTypes.Layer3State;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 第四关三层命令的确定性执行引擎：只维护规范视图与三层配置（view + layer3），
 * 让网关不依赖大模型也能给出可信 verdict。
 * 覆盖命令：system-view / quit / interface Vlanif N / interface GigabitEthernet...
 * / ip address X M / undo ip address / vlan N；其余命令一律返回未识别，交给原有判定链路。
 */
public final class DeviceStateEngine {
    /** 一次确定性执行结果；recognized=false 表示不在本引擎覆盖范围内。 */
    public record Execution(boolean recognized, boolean ok, String reason, DeviceState state) {}

    public static final Execution UNRECOGNIZED = new Execution(false, false, "", null);

    private static final String USER = "user";
    private static final String SYSTEM = "system";
    private static final String IF_PREFIX = "if:";
    private static final String VLAN_PREFIX = "vlan:";

    private static final Pattern IFACE = Pattern.compile("(?i)^interface\\s+(.+)$");
    private static final Pattern IP = Pattern.compile("(?i)^ip\\s+address\\s+(\\S+)(?:\\s+(\\S+))?$");
    private static final Pattern UNDO_IP = Pattern.compile("(?i)^undo\\s+ip\\s+address(?:\\s+.*)?$");
    private static final Pattern VLAN = Pattern.compile("(?i)^vlan\\s+(\\d{1,4})$");
    private static final Pattern VLANIF = Pattern.compile("(?i)^vlanif\\s*(\\d{1,4})$");
    private static final Pattern GIGABIT = Pattern.compile("(?i)^gigabitethernet\\s*([0-9/]+)$");

    /**
     * 执行一条命令：识别范围外的命令返回 {@link #UNRECOGNIZED}；
     * 识别但视图/参数非法时返回 recognized=true、ok=false，状态保持不变。
     */
    public Execution execute(DeviceState current, String command) {
        DeviceState state = current == null ? new DeviceState(USER, List.of()) : current;
        String view = state.view() == null || state.view().isBlank() ? USER : state.view();
        String cmd = SimulationRetriever.normalizeAliases(command == null ? "" : command)
            .trim().replaceAll("\\s+", " ");
        if (cmd.isEmpty()) return UNRECOGNIZED;

        if (cmd.equalsIgnoreCase("system-view")) {
            if (!USER.equals(view)) return error(state, "system-view 只能在用户视图执行。");
            return ok(state, SYSTEM);
        }
        if (cmd.equalsIgnoreCase("quit")) {
            String next = SYSTEM.equals(view) || USER.equals(view) ? USER : SYSTEM;
            return ok(state, next);
        }
        if (cmd.equalsIgnoreCase("return")) {
            if (USER.equals(view)) return error(state, "return 只能在系统视图或子视图执行。");
            return ok(state, USER);
        }

        Matcher iface = IFACE.matcher(cmd);
        if (iface.matches()) {
            String name = canonicalInterface(iface.group(1).trim());
            if (name == null) return UNRECOGNIZED;   // 未覆盖的接口类型交给原链路
            if (!SYSTEM.equals(view)) return error(state, "interface 命令只能在系统视图执行。");
            return ok(state, IF_PREFIX + name);
        }

        if (UNDO_IP.matcher(cmd).matches()) {
            if (!isInterfaceView(view)) return error(state, "undo ip address 只能在接口视图执行。");
            String name = view.substring(IF_PREFIX.length());
            List<Layer3State> layer3 = new ArrayList<>();
            for (var e : state.layer3()) if (!e.name().equalsIgnoreCase(name)) layer3.add(e);
            return ok(new DeviceState(view, List.copyOf(layer3)), view);
        }

        Matcher ip = IP.matcher(cmd);
        if (ip.matches()) {
            if (!isInterfaceView(view)) return error(state, "ip address 只能在接口视图执行。");
            String ipValue = ip.group(1);
            String maskArg = ip.group(2);
            if (maskArg == null || maskArg.isBlank()) return error(state, "ip address 缺少子网掩码。");
            if (!isIp(ipValue)) return error(state, "IP 地址非法：" + ipValue);
            String mask = dottedMask(maskArg);
            if (mask == null) return error(state, "子网掩码非法：" + maskArg);
            String name = view.substring(IF_PREFIX.length());
            List<Layer3State> layer3 = new ArrayList<>();
            boolean replaced = false;
            for (var e : state.layer3()) {
                if (e.name().equalsIgnoreCase(name)) {
                    layer3.add(new Layer3State(name, ipValue, mask, true));
                    replaced = true;
                } else {
                    layer3.add(e);
                }
            }
            if (!replaced) layer3.add(new Layer3State(name, ipValue, mask, true));
            return ok(new DeviceState(view, List.copyOf(layer3)), view);
        }

        Matcher vlan = VLAN.matcher(cmd);
        if (vlan.matches()) {
            int id = Integer.parseInt(vlan.group(1));
            if (id < 1 || id > 4094) return error(state, "VLAN 编号超出范围：" + id);
            if (!SYSTEM.equals(view)) return error(state, "vlan 命令只能在系统视图执行。");
            return ok(state, VLAN_PREFIX + id);
        }
        return UNRECOGNIZED;
    }

    /** 由提示符还原初始视图（用于旧会话尚未持久化状态时的兜底）。 */
    public static DeviceState fromPrompt(String prompt) {
        if (prompt == null) return new DeviceState(USER, List.of());
        String p = prompt.trim();
        if (p.startsWith("<")) return new DeviceState(USER, List.of());
        if (p.startsWith("[") && p.endsWith("]")) {
            String inner = p.substring(1, p.length() - 1);
            int dash = inner.indexOf('-');
            if (dash < 0) return new DeviceState(SYSTEM, List.of());
            String suffix = inner.substring(dash + 1);
            if (suffix.matches("(?i)^vlan\\d+$"))
                return new DeviceState(VLAN_PREFIX + suffix.substring(4), List.of());
            return new DeviceState(IF_PREFIX + suffix, List.of());
        }
        return new DeviceState(USER, List.of());
    }

    /** 规范视图 → 屏幕提示符；设备名取会话里登记的原始写法。 */
    public static String prompt(String deviceId, String view) {
        String id = deviceId == null || deviceId.isBlank() ? "Huawei" : deviceId;
        String v = view == null ? USER : view;
        if (USER.equals(v)) return "<" + id + ">";
        if (SYSTEM.equals(v)) return "[" + id + "]";
        if (v.startsWith(IF_PREFIX)) return "[" + id + "-" + v.substring(IF_PREFIX.length()) + "]";
        if (v.startsWith(VLAN_PREFIX)) return "[" + id + "-vlan" + v.substring(VLAN_PREFIX.length()) + "]";
        return "<" + id + ">";
    }

    private static Execution ok(DeviceState state, String view) {
        return new Execution(true, true, "", new DeviceState(view, state.layer3()));
    }

    private static Execution error(DeviceState state, String reason) {
        return new Execution(true, false, reason, state);
    }

    private static boolean isInterfaceView(String view) {
        return view != null && view.startsWith(IF_PREFIX);
    }

    /** 接口名归一化：VlanifN / GigabitEthernetX；未覆盖类型返回 null。 */
    private static String canonicalInterface(String raw) {
        Matcher vlanif = VLANIF.matcher(raw);
        if (vlanif.matches()) {
            int id = Integer.parseInt(vlanif.group(1));
            return id >= 1 && id <= 4094 ? "Vlanif" + id : null;
        }
        Matcher gigabit = GIGABIT.matcher(raw);
        if (gigabit.matches()) return "GigabitEthernet" + gigabit.group(1);
        return null;
    }

    /** 点分十进制 IPv4 合法性校验。 */
    private static boolean isIp(String value) {
        String[] parts = value.split("\\.", -1);
        if (parts.length != 4) return false;
        for (String part : parts) {
            if (part.isEmpty() || part.length() > 3 || !part.chars().allMatch(Character::isDigit)) return false;
            if (Integer.parseInt(part) > 255) return false;
        }
        return true;
    }

    /** 掩码归一化：支持前缀长度（如 24）与点分十进制；非法或 1 不连续时返回 null。 */
    private static String dottedMask(String value) {
        if (value.matches("\\d{1,2}")) {
            int prefix = Integer.parseInt(value);
            if (prefix > 32) return null;
            long bits = prefix == 0 ? 0 : (0xFFFFFFFFL << (32 - prefix)) & 0xFFFFFFFFL;
            return formatIp(bits);
        }
        if (!isIp(value)) return null;
        long bits = toLong(value);
        long inverse = (~bits) & 0xFFFFFFFFL;
        if ((inverse & (inverse + 1)) != 0) return null;   // 二进制中 1 不连续
        return formatIp(bits);
    }

    private static long toLong(String ip) {
        String[] parts = ip.split("\\.");
        long value = 0;
        for (String part : parts) value = (value << 8) | (Integer.parseInt(part) & 0xFF);
        return value & 0xFFFFFFFFL;
    }

    private static String formatIp(long value) {
        return ((value >>> 24) & 0xFF) + "." + ((value >>> 16) & 0xFF) + "."
            + ((value >>> 8) & 0xFF) + "." + (value & 0xFF);
    }
}
