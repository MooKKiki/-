package com.hmlab.ensp.simulation;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * VRP 命令 Tab 补全：按设备当前视图给出关键字候选，支持行首缩写（int/sys/dis）展开。
 * 纯函数、无副作用，供 gateway 的补全接口使用；不参与命令判定。
 */
public final class VrpCompletion {
    /**
     * @param line       补全后的整行（唯一候选时追加补全内容与空格；无候选时原样返回）
     * @param candidates 当前视图下与该行前缀匹配的命令（空前缀时为该视图全部可用命令）
     */
    public record Result(String line, List<String> candidates) {}

    private static final List<String> USER = List.of(
        "system-view", "display", "display current-configuration", "display version", "display vlan",
        "display ip interface brief", "display ip routing-table", "display interface brief",
        "ping", "tracert", "save", "reset", "reboot", "dir", "more", "telnet", "ssh", "ftp", "tftp",
        "language-mode", "screen-length", "clock", "quit", "return");
    private static final List<String> SYSTEM = List.of(
        "interface", "interface Vlanif", "interface GigabitEthernet", "interface LoopBack",
        "vlan", "vlan batch", "sysname", "stp", "aaa", "acl", "ospf", "ip route-static", "ip pool",
        "dhcp", "user-interface", "port-group", "qos", "snmp-agent", "ntp-service", "info-center",
        "undo vlan", "undo sysname", "display", "ping", "save", "quit", "return");
    private static final List<String> INTERFACE = List.of(
        "ip address", "port link-type", "port default vlan", "port trunk allow-pass vlan", "port hybrid",
        "shutdown", "undo shutdown", "description", "vrrp", "ospf cost", "dhcp select", "traffic-filter",
        "undo port default vlan", "undo ip address", "undo vrrp", "undo description",
        "display", "ping", "save", "quit", "return");
    private static final List<String> HOST = List.of("ipconfig", "ping", "tracert", "arp");

    /** 行首缩写 → 标准命令：与 VrpViewGate 识别的常见缩写保持一致。 */
    private static final Map<String, String> ALIASES = Map.of(
        "int", "interface", "sys", "system-view", "dis", "display", "disp", "display");

    public Result complete(String deviceType, String deviceId, String prompt, String line,
                           List<String> interfaces) {
        String input = line == null ? "" : line;
        List<String> vocab = vocabulary(deviceType, deviceId, prompt, interfaces);

        // 1) 行首缩写展开：只有当前视图允许该标准命令时才改写。
        int ws = 0;
        while (ws < input.length() && !Character.isWhitespace(input.charAt(ws))) ws++;
        String canonical = ALIASES.get(input.substring(0, ws).toLowerCase(Locale.ROOT));
        if (canonical != null && allows(vocab, canonical)) input = canonical + input.substring(ws);

        // 2) 空行：不补全，只列出当前视图可用命令。
        if (input.trim().isEmpty()) return new Result(input, vocab);

        // 3) 整行前缀匹配：唯一命中直接补全，多个命中补到最长公共前缀并返回候选。
        String lower = input.toLowerCase(Locale.ROOT);
        List<String> matches = new ArrayList<>();
        for (String candidate : vocab)
            if (candidate.toLowerCase(Locale.ROOT).startsWith(lower)) matches.add(candidate);
        if (matches.isEmpty()) return new Result(input, List.of());
        if (matches.size() == 1) {
            String only = matches.get(0);
            return new Result(only + (only.endsWith(" ") ? "" : " "), List.of(only));
        }
        String common = longestCommonPrefix(matches);
        String completed = common.length() > input.length() ? common : input;
        return new Result(completed, List.copyOf(matches));
    }

    /** 当前设备当前视图可用的命令词表；结构化场景会把真实接口名并入系统视图候选。 */
    public List<String> vocabulary(String deviceType, String deviceId, String prompt, List<String> interfaces) {
        if (VrpViewGate.isHost(deviceType, deviceId, prompt)) return HOST;
        var out = new LinkedHashSet<String>();
        switch (VrpViewGate.viewOf(prompt)) {
            case VrpViewGate.SYSTEM -> {
                out.addAll(SYSTEM);
                if (interfaces != null) for (String name : interfaces)
                    if (name != null && !name.isBlank()) out.add("interface " + name);
            }
            case VrpViewGate.INTERFACE -> out.addAll(INTERFACE);
            default -> out.addAll(USER);
        }
        return List.copyOf(out);
    }

    private static boolean allows(List<String> vocab, String command) {
        for (String c : vocab) {
            String lc = c.toLowerCase(Locale.ROOT);
            if (lc.equals(command) || lc.startsWith(command + " ")) return true;
        }
        return false;
    }

    private static String longestCommonPrefix(List<String> list) {
        if (list.isEmpty()) return "";
        String prefix = list.get(0);
        for (int i = 1; i < list.size() && !prefix.isEmpty(); i++) {
            String other = list.get(i);
            int j = 0;
            while (j < prefix.length() && j < other.length()
                && Character.toLowerCase(prefix.charAt(j)) == Character.toLowerCase(other.charAt(j))) j++;
            prefix = prefix.substring(0, j);
        }
        return prefix;
    }
}
