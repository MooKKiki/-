package com.hmlab.ensp.simulation;

import java.util.Arrays;
import java.util.Locale;
import java.util.Set;

/**
 * 与关卡无关的 VRP 视图顺序门禁：命令交给模型前，先按当前提示符判断命令所需视图是否满足。
 * 用户视图采用白名单（只放行 system-view 与查看/维护类命令）；系统/接口视图按命令前缀校验；
 * 非英文命令文本（如中文自然语言意图）不参与视图判定，原样交给模型解析。
 */
public final class VrpViewGate {
    public static final String USER = "USER";
    public static final String SYSTEM = "SYSTEM";
    public static final String INTERFACE = "INTERFACE";

    /**
     * @param allowed    是否允许进入模型执行
     * @param classified 是否识别为设备命令行（false 表示按自然语言放行）
     * @param reason     拒绝原因（判定行使用）
     * @param output     拒绝时的终端回显正文
     */
    public record Decision(boolean allowed, boolean classified, String reason, String output) {
        static Decision allow() { return new Decision(true, true, "", ""); }
        static Decision naturalLanguage() { return new Decision(true, false, "", ""); }
        static Decision reject(String reason) {
            return new Decision(false, true, reason,
                "Error: Unrecognized command found at '^' position.\n提示：" + reason);
        }
    }

    /** 任意视图都可执行的查看/维护类命令（含常见缩写）。 */
    private static final Set<String> ANY_VIEW = Set.of(
        "display", "dis", "disp", "ping", "tracert", "traceroute", "save", "reset", "reboot",
        "dir", "more", "pwd", "clock", "language-mode", "screen-length", "telnet", "ssh",
        "ftp", "tftp", "super", "lock", "quit", "return");

    /** 系统视图下的全局配置命令。 */
    private static final Set<String> SYSTEM_COMMANDS = Set.of(
        "interface", "int", "vlan", "sysname", "aaa", "acl", "user-interface", "port-group",
        "qos", "snmp-agent", "ntp-service", "info-center", "header", "startup", "backup", "http");

    public Decision check(String deviceType, String deviceId, String prompt, String command) {
        String cmd = normalize(command);
        if (cmd.isEmpty() || isHost(deviceType, deviceId, prompt)) return Decision.naturalLanguage();
        String[] tokens = cmd.split(" ");
        String head = tokens[0];
        if (head.equals("undo")) {
            if (tokens.length < 2) {
                return Decision.reject("用户视图下不支持 undo 命令，请先执行 system-view 进入系统视图。");
            }
            tokens = Arrays.copyOfRange(tokens, 1, tokens.length);
            head = tokens[0];
        }
        // 视图切换：system-view 只能在用户视图执行；quit/return 任意视图可执行。
        if (head.equals("quit") || head.equals("return")) return Decision.allow();
        if (head.equals("system-view") || head.equals("system") || head.equals("sys")) {
            return viewOf(prompt).equals(USER) ? Decision.allow()
                : Decision.reject("当前已处于" + viewLabel(prompt) + "，不能执行 system-view；请先执行 return 返回用户视图。");
        }
        // 服务端/用户管理类命令必须先在系统视图执行。
        if (isServiceCommand(tokens)) return require(tokens, prompt, SYSTEM);
        if (ANY_VIEW.contains(head)) return Decision.allow();

        String view = viewOf(prompt);
        if (isInterfaceCommand(tokens)) return require(tokens, prompt, INTERFACE);
        if (isSystemCommand(tokens)) return require(tokens, prompt, SYSTEM);
        // 未识别的英文命令行：用户视图只放行白名单，系统/接口视图交给模型判定。
        if (looksLikeCommand(head)) {
            return view.equals(USER)
                ? Decision.reject("当前处于用户视图，配置类命令需先执行 system-view 进入系统视图。")
                : Decision.allow();
        }
        return Decision.naturalLanguage();
    }

    private static Decision require(String[] tokens, String prompt, String needed) {
        String view = viewOf(prompt);
        if (view.equals(needed)) return Decision.allow();
        String cmd = String.join(" ", tokens);
        if (needed.equals(INTERFACE)) {
            return Decision.reject(view.equals(USER)
                ? "当前处于用户视图，接口类命令 \"" + cmd + "\" 需先执行 system-view，再执行 interface <接口名> 进入接口视图。"
                : "当前处于系统视图，接口类命令 \"" + cmd + "\" 需先执行 interface <接口名> 进入接口视图。");
        }
        return Decision.reject(view.equals(INTERFACE)
            ? "当前处于接口视图，系统级命令 \"" + cmd + "\" 需先执行 quit 返回系统视图。"
            : "当前处于用户视图，配置类命令 \"" + cmd + "\" 需先执行 system-view 进入系统视图。");
    }

    private static boolean isServiceCommand(String[] tokens) {
        String head = tokens[0];
        if (!Set.of("telnet", "ssh", "ftp", "http").contains(head)) return false;
        for (int i = 1; i < tokens.length; i++) {
            if (tokens[i].equals("server") || tokens[i].equals("user") || tokens[i].equals("enable")) return true;
        }
        return false;
    }

    private static boolean isInterfaceCommand(String[] tokens) {
        String head = tokens[0];
        switch (head) {
            case "ip": return tokens.length > 1 && tokens[1].equals("address");
            case "port": return tokens.length > 1 && (tokens[1].equals("link-type") || tokens[1].equals("default")
                || tokens[1].equals("trunk") || tokens[1].equals("hybrid"));
            case "ospf": return tokens.length > 1 && Set.of("cost", "network-type", "dr-priority", "timer", "authentication").contains(tokens[1]);
            case "dhcp": return tokens.length > 1 && tokens[1].equals("select");
            case "stp": return tokens.length > 1 && Set.of("cost", "edged-port", "bpdu-filter", "root-guard",
                "loop-protect", "point-to-point").contains(tokens[1]);
            case "vrrp": case "shutdown": case "description": case "traffic-filter": return true;
            default: return false;
        }
    }

    private static boolean isSystemCommand(String[] tokens) {
        String head = tokens[0];
        switch (head) {
            case "ip": case "ospf": case "dhcp": case "stp": return true;
            default: return SYSTEM_COMMANDS.contains(head);
        }
    }

    /** 由提示符解析当前视图：<...>=USER，[X]=SYSTEM，[X-...]=INTERFACE；供补全等复用。 */
    public static String viewOf(String prompt) {
        if (prompt == null || prompt.isBlank()) return USER;
        String p = prompt.trim();
        if (p.startsWith("[~")) p = "[" + p.substring(2);
        else if (p.startsWith("~[")) p = p.substring(1);
        if (p.startsWith("<") && p.endsWith(">")) return USER;
        if (p.startsWith("[") && p.endsWith("]")) {
            return p.substring(1, p.length() - 1).contains("-") ? INTERFACE : SYSTEM;
        }
        return USER;
    }

    private static String viewLabel(String prompt) {
        return switch (viewOf(prompt)) {
            case INTERFACE -> "接口视图";
            case SYSTEM -> "系统视图";
            default -> "用户视图";
        };
    }

    /** PC/服务器等主机不参与 VRP 视图判定，供补全等复用。 */
    public static boolean isHost(String deviceType, String deviceId, String prompt) {
        String type = deviceType == null ? "" : deviceType.trim().toUpperCase(Locale.ROOT);
        if (type.equals("PC") || type.equals("SERVER") || type.equals("HOST")) return true;
        String id = deviceId == null ? "" : deviceId.trim().toUpperCase(Locale.ROOT);
        if (id.startsWith("PC") || id.startsWith("SERVER") || id.startsWith("HOST")) return true;
        return prompt != null && prompt.trim().matches("(?i)^[a-z]:\\\\?.*>$");
    }

    private static boolean looksLikeCommand(String head) {
        return head.matches("[a-z][a-z0-9_-]*");
    }

    private static String normalize(String command) {
        return command == null ? "" : command.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }
}
