package com.hmlab.ensp.workbench;

import org.springframework.stereotype.Component;
import java.util.*;
import static com.hmlab.ensp.workbench.LabTypes.*;

/** PC/服务器命令行：无视图栈，命令集极小；ping/tracert 按本机 IP+掩码/网关做确定性判定，不模拟真实流量；telnet 仅校验语法，连接由 LabService 会话层处理。 */
@Component
public class SimpleHostEngine {
    private static final List<String> COMMANDS=List.of("ping","tracert","display","arp","help","telnet");

    public Outcome execute(State s,String raw){
        if(raw==null||raw.isBlank()||raw.length()>500||raw.chars().anyMatch(c->c<32||c==127))return fail(s,"INVALID_INPUT","请输入一条完整命令。");
        if(!s.poweredOn())return fail(s,"POWER_OFF","设备电源已关闭。");
        String command=raw.trim().replaceAll("\\s+"," ");
        String lower=command.toLowerCase(Locale.ROOT);
        String[] parts=lower.split(" ",2);
        String verb=parts[0],args=parts.length>1?parts[1].trim():"";
        if(!COMMANDS.contains(verb))return fail(s,"UNKNOWN_COMMAND","Unrecognized command. PC/服务器仅支持 ping、tracert、display ip-address、arp、telnet、help。");
        return switch(verb){
            case "help" -> ok(s,"支持的命令：ping <IP>、tracert <IP>、display ip-address、arp、telnet <IP>");
            case "display" -> display(s,parts.length>1?parts[1]:"");
            case "arp" -> ok(s,s.ports().isEmpty()?"No interface.":"Interface Ethernet0/0/0\nIP: "+setting(s,"ip")+"  Mask: "+setting(s,"mask")+"\nMAC: "+setting(s,"mac"));
            case "ping" -> ping(s,args);
            case "telnet" -> telnet(s,args);
            default -> tracert(s,args);
        };
    }

    /** 仅校验参数并给出连接中回显；目标查找、密码认证与命令路由由 LabService 完成。 */
    private Outcome telnet(State s,String target){
        long dest=parseOrZero(target);
        if(target.isEmpty()||dest<0)return fail(s,"INVALID_PARAMETERS","telnet 需要目标 IPv4 地址（telnet <IP>）。");
        return new Outcome(true,"TELNET_CONNECT","Trying "+target+" ...\n","telnet 连接由会话层处理，本机状态不变。",s);
    }

    private Outcome display(State s,String what){
        if(!what.isBlank()&&!what.equals("ip-address")&&!what.equals("ip address"))return fail(s,"INVALID_PARAMETERS","仅支持 display ip-address。");
        var b=new StringBuilder().append("Interface Ethernet0/0/0\n").append("  IP Address  : ").append(setting(s,"ip")).append('\n')
            .append("  Subnet Mask : ").append(setting(s,"mask")).append('\n').append("  Gateway     : ").append(setting(s,"gateway")).append('\n')
            .append("  MAC Address : ").append(setting(s,"mac"));
        if(!setting(s,"webServer").isEmpty())b.append("\n  Web Server  : on");
        return ok(s,b.toString());
    }

    private Outcome ping(State s,String target){
        long dest=parseOrZero(target);
        if(target.isEmpty()||dest<0)return fail(s,"INVALID_PARAMETERS","需要目标 IPv4 地址（ping <IP>）。");
        if(!connected(s))return fail(s,"NO_CABLE","网线未连接，无法发送报文。");
        boolean reach=reachable(s,dest);
        var b=new StringBuilder("  PING ").append(target).append(": 56 DATA packets\r\n");
        for(int i=0;i<4;i++)b.append(reach?"Reply from "+target+": bytes=56 time<1ms\r\n":"Request time out.\r\n");
        b.append(reach?"Ping statistics: 4 transmitted, 4 received (100% success).":"Ping statistics: 4 transmitted, 0 received (0% success).");
        return reach?ok(s,b.toString()):new Outcome(true,"UNREACHABLE",b.toString(),"目标不在本机可达范围（同网段或已配置网关），不修改设备状态。",s);
    }

    private Outcome tracert(State s,String target){
        long dest=parseOrZero(target);
        if(target.isEmpty()||dest<0)return fail(s,"INVALID_PARAMETERS","需要目标 IPv4 地址（tracert <IP>）。");
        if(!connected(s))return fail(s,"NO_CABLE","网线未连接，无法跟踪路由。");
        long self=parseOrZero(setting(s,"ip")),bits=maskBits(setting(s,"mask")),gw=parseOrZero(setting(s,"gateway"));
        var b=new StringBuilder("traceroute to ").append(target).append('\n');
        boolean sameSubnet=bits!=0&&self!=0&&(dest&bits)==(self&bits);
        int hop=1;
        if(!sameSubnet){
            if(gw==0){b.append("  1  *").append("\nRequest time out. Target unreachable: gateway not configured.");return new Outcome(true,"UNREACHABLE",b.toString(),"未配置网关且目标不在同网段，跟踪失败。",s);}
            b.append("  ").append(hop++).append("  ").append(setting(s,"gateway")).append("\n");
        }
        b.append("  ").append(hop).append("  ").append(target).append("\nDone.");
        return ok(s,b.toString());
    }

    private static boolean connected(State s){return !s.ports().isEmpty()&&s.ports().get(0).cableConnected();}
    private static boolean reachable(State s,long dest){
        long self=parseOrZero(setting(s,"ip")),bits=maskBits(setting(s,"mask")),gw=parseOrZero(setting(s,"gateway"));
        if(bits==0||self==0)return false;
        return dest==self||(dest&bits)==(self&bits)||gw!=0;
    }

    private static long parseOrZero(String v){if(v==null||v.isEmpty())return 0;try{return CommandEngine.ip(v);}catch(Exception e){return -1;}}
    private static long maskBits(String v){if(v.isEmpty())return 0;try{return CommandEngine.ip(CommandEngine.mask(v));}catch(Exception e){return 0;}}
    private static String setting(State s,String key){return s.settings().getOrDefault(key,"");}
    private static Outcome ok(State s,String output){return new Outcome(true,"OK",output,"主机命令已按本机配置处理。",s);}
    private static Outcome fail(State s,String code,String message){return new Outcome(false,code,"Error: "+message,message,s);}

    public Completion complete(State s,String line){
        if(line==null||!s.poweredOn())return new Completion(line==null?"":line,List.of());
        String prefix=line.stripLeading().split("\\s+",2)[0].toLowerCase(Locale.ROOT);
        boolean single=!line.contains(" ");
        var candidates=new ArrayList<String>();
        for(String c:COMMANDS)if(c.startsWith(prefix))candidates.add(c);
        if(!single&&prefix.equals("display")&&"ip-address".startsWith(line.split("\\s+",2)[1].toLowerCase(Locale.ROOT)))candidates.add("ip-address");
        return new Completion(candidates.size()==1&&single?candidates.get(0)+" ":line,candidates);
    }
}
