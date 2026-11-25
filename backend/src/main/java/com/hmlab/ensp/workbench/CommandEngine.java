package com.hmlab.ensp.workbench;

import org.springframework.stereotype.Component;
import java.util.*;
import java.util.regex.*;
import static com.hmlab.ensp.workbench.LabTypes.*;

/** Deterministic grammar and state boundary. Model output never chooses a different command. */
@Component
public class CommandEngine {
    private record Grammar(String words,Set<String> views,String arguments) {}
    private static final List<Grammar> GRAMMAR=List.of(
        g("system-view","USER",""),g("quit","*",""),g("return","*",""),g("sysname","SYSTEM","name"),
        g("interface","SYSTEM INTERFACE VLAN","interface"),g("vlan batch","SYSTEM","vlans"),g("vlan","SYSTEM","vlan"),
        g("undo vlan","SYSTEM","vlan"),g("shutdown","INTERFACE",""),g("undo shutdown","INTERFACE",""),
        g("ip address","INTERFACE","ip mask"),g("undo ip address","INTERFACE",""),
        g("ip route-static","SYSTEM","route"),g("undo ip route-static","SYSTEM","route"),
        g("port link-type","INTERFACE","mode"),g("port default vlan","INTERFACE","vlan"),
        g("user-interface console","SYSTEM","console"),g("user-interface vty","SYSTEM","vty"),g("aaa","SYSTEM",""),
        g("authentication-mode","CONSOLE VTY","authentication"),g("set authentication password cipher","CONSOLE VTY","password"),
        g("set authentication password simple","CONSOLE VTY","password"),g("user privilege level","CONSOLE VTY","privilege"),
        g("save","USER",""),g("display current-configuration","*",""),g("display interface","*","optional-interface"),
        g("display vlan","*",""),g("display ip routing-table","*",""),g("display this","*",""),
        g("ping","*","ip"),g("ospf","SYSTEM","process"),g("acl","SYSTEM","acl"));
    private static Grammar g(String w,String v,String a){return new Grammar(w,Set.of(v.split(" ")),a);}
    private static boolean allowed(Grammar g,State s){return g.views.contains("*")||g.views.contains(s.view());}
    private static State copy(State s,String host,String view,String context,List<Port> ports,List<Integer> vlans,List<Route> routes,Map<String,String> settings,String pending,Saved saved){
        return new State(host,s.poweredOn(),view,context,ports,vlans,routes,settings,pending,saved);
    }
    private static State view(State s,String v,String c){return copy(s,s.hostname(),v,c,s.ports(),s.vlans(),s.routes(),s.settings(),s.pendingConfirmation(),s.startup());}
    private static Outcome ok(State s,String output){return new Outcome(true,"OK",output,"命令已按当前视图和状态处理。",s);}
    private static Outcome fail(State s,String code,String message){return new Outcome(false,code,"Error: "+message,message,s);}
    public Outcome execute(State s,String raw){
        if(raw==null||raw.isBlank()||raw.length()>2000||raw.chars().anyMatch(c->c<32||c==127||c==0x2028||c==0x2029))return fail(s,"INVALID_INPUT","请输入一条完整命令。");
        if(!s.poweredOn())return fail(s,"POWER_OFF","设备电源已关闭。");
        String command=raw.trim().replaceAll("\\s+"," ");
        if(!s.pendingConfirmation().isEmpty()){
            if(command.equalsIgnoreCase("n"))return ok(copy(s,s.hostname(),s.view(),s.context(),s.ports(),s.vlans(),s.routes(),s.settings(),"",s.startup()),"Info: Save cancelled.");
            if(!command.equalsIgnoreCase("y"))return fail(s,"CONFIRMATION_REQUIRED","请回答 y 或 n。");
            var saved=new Saved(s.hostname(),s.ports(),s.vlans(),s.routes(),s.settings());
            return ok(copy(s,s.hostname(),s.view(),s.context(),s.ports(),s.vlans(),s.routes(),s.settings(),"",saved),"Info: Configuration saved in this simulation session.");
        }
        String lower=command.toLowerCase(Locale.ROOT);
        var grammar=GRAMMAR.stream().filter(g->lower.equals(g.words)||lower.startsWith(g.words+" ")).max(Comparator.comparingInt(g->g.words.length())).orElse(null);
        if(grammar==null){
            boolean prefix=GRAMMAR.stream().anyMatch(g->allowed(g,s)&&g.words.startsWith(lower));
            return fail(s,prefix?"INCOMPLETE_COMMAND":"UNKNOWN_COMMAND",prefix?"命令未补全，请先按 Tab 或输入完整关键字。":"Unrecognized command.");
        }
        if(!allowed(grammar,s))return fail(s,"WRONG_VIEW","当前视图不允许执行该命令。");
        String args=command.substring(grammar.words.length()).trim();
        String[] a=args.isEmpty()?new String[0]:args.split(" ");
        try {
            switch(grammar.arguments){
                case "" -> require(a.length==0,"Too many parameters.");
                case "name" -> require(a.length==1&&a[0].matches("[A-Za-z0-9_-]{1,32}"),"设备名须为1-32位字母、数字、下划线或连字符。");
                case "vlan" -> {require(a.length==1,"需要一个 VLAN 编号。"); range(a[0],1,4094);}
                case "vlans" -> {require(a.length>0&&a.length<=128,"需要 VLAN 编号列表。"); for(var n:a)range(n,1,4094);}
                case "ip mask" -> {require(a.length==2,"需要 IP 地址和掩码。"); ip(a[0]);mask(a[1]);}
                case "ip" -> {require(a.length==1,"需要一个 IPv4 地址。");ip(a[0]);}
                case "interface" -> interfaceName(args);
                case "optional-interface" -> {if(!args.isEmpty())interfaceName(args);}
                case "mode" -> require(a.length==1&&Set.of("access","trunk","hybrid").contains(a[0].toLowerCase(Locale.ROOT)),"端口模式应为 access、trunk 或 hybrid。");
                case "console" -> require(args.equals("0"),"仅支持 console 0。");
                case "vty" -> {require(a.length==2,"需要 VTY 起止编号。");require(range(a[0],0,15)<=range(a[1],0,15),"VTY范围无效。");}
                case "authentication" -> require(a.length==1&&Set.of("password","aaa").contains(args),"认证模式应为 password 或 aaa。");
                case "password" -> require(a.length==1&&args.length()<=128,"需要一个不含空格的密码参数。");
                case "privilege" -> {require(a.length==1,"需要权限级别。");range(args,0,15);}
                case "route" -> {require(a.length==3||a.length==4,"需要目标网络、掩码、可选出接口和下一跳。"); long dst=ip(a[0]);long bits=ip(mask(a[1]));require((dst&~bits)==0,"目标必须为网络地址。");ip(a[a.length-1]);if(a.length==4)interfaceName(a[2]);}
                case "process" -> {require(a.length==1,"需要 OSPF 进程编号。");range(args,1,65535);}
                case "acl" -> {require(a.length==1,"需要 ACL 编号。");range(args,2000,3999);}
                default -> throw new IllegalArgumentException("Unsupported grammar");
            }
            switch(grammar.words){
                case "system-view": return ok(view(s,"SYSTEM",""),"Enter system view, return user view with Ctrl+Z.");
                case "quit": return s.view().equals("USER")?fail(s,"UNSUPPORTED","用户视图退出会话尚未模拟。"):ok(view(s,s.view().equals("SYSTEM")?"USER":"SYSTEM",""),"");
                case "return": return ok(view(s,"USER",""),"");
                case "sysname": return ok(copy(s,args,s.view(),s.context(),s.ports(),s.vlans(),s.routes(),s.settings(),"",s.startup()),"");
                case "aaa": return ok(view(s,"AAA","aaa"),"");
                case "user-interface console": return ok(view(s,"CONSOLE","ui-console0"),"");
                case "user-interface vty": return ok(view(s,"VTY","ui-vty"+a[0]+"-"+a[1]),"");
                case "interface": {
                    String id=interfaceName(args);var ports=new ArrayList<>(s.ports());
                    if(ports.stream().noneMatch(p->p.id().equals(id))){
                        require(id.startsWith("Vlanif")||id.startsWith("LoopBack")||id.startsWith("Eth-Trunk"),"接口不存在于当前设备。");
                        if(id.startsWith("Vlanif"))require(s.vlans().contains(Integer.parseInt(id.substring(6))),"请先创建对应 VLAN。");
                        ports.add(new Port(id,true,false,"HYBRID",1,"",""));
                    }
                    return ok(copy(s,s.hostname(),"INTERFACE",id,ports,s.vlans(),s.routes(),s.settings(),"",s.startup()),"");
                }
                case "vlan": case "vlan batch": {
                    var vlans=new TreeSet<>(s.vlans()); for(var n:a)vlans.add(Integer.parseInt(n));require(vlans.size()<=128,"当前仿真最多128个VLAN。");
                    boolean enter=grammar.words.equals("vlan");
                    return ok(copy(s,s.hostname(),enter?"VLAN":s.view(),enter?"vlan"+args:s.context(),s.ports(),new ArrayList<>(vlans),s.routes(),s.settings(),"",s.startup()),"");
                }
                case "undo vlan": {
                    int id=Integer.parseInt(args);require(id!=1,"不能删除默认VLAN 1。");
                    require(s.ports().stream().noneMatch(p->p.vlan()==id||p.id().equals("Vlanif"+id)),"VLAN仍被接口使用。");
                    return ok(copy(s,s.hostname(),s.view(),s.context(),s.ports(),s.vlans().stream().filter(v->v!=id).toList(),s.routes(),s.settings(),"",s.startup()),"");
                }
                case "shutdown": case "undo shutdown": case "ip address": case "undo ip address": case "port link-type": case "port default vlan": {
                    var target=s.ports().stream().filter(p->p.id().equals(s.context())).findFirst().orElseThrow();
                    if(grammar.words.startsWith("port"))require(!target.id().startsWith("LoopBack")&&!target.id().startsWith("Vlanif"),"逻辑三层接口不支持交换端口配置。");
                    if(grammar.words.equals("port default vlan")){require(s.vlans().contains(Integer.parseInt(args)),"VLAN尚未创建。");require(target.mode().equals("ACCESS"),"请先配置 access 模式。");}
                    var changed=new Port(target.id(),grammar.words.equals("shutdown")?false:grammar.words.equals("undo shutdown")?true:target.adminUp(),target.cableConnected(),
                        grammar.words.equals("port link-type")?args.toUpperCase(Locale.ROOT):target.mode(),grammar.words.equals("port default vlan")?Integer.parseInt(args):target.vlan(),
                        grammar.words.equals("ip address")?a[0]:grammar.words.equals("undo ip address")?"":target.ipAddress(),grammar.words.equals("ip address")?mask(a[1]):grammar.words.equals("undo ip address")?"":target.mask());
                    return ok(copy(s,s.hostname(),s.view(),s.context(),s.ports().stream().map(p->p.id().equals(target.id())?changed:p).toList(),s.vlans(),s.routes(),s.settings(),"",s.startup()),"");
                }
                case "ip route-static": case "undo ip route-static": {
                    String iface=a.length==4?interfaceName(a[2]):"";
                    require(iface.isEmpty()||s.ports().stream().anyMatch(p->p.id().equals(iface)),"出接口不存在。");
                    var route=new Route(a[0],mask(a[1]),a[a.length-1],iface);var routes=new ArrayList<>(s.routes());
                    if(grammar.words.startsWith("undo"))routes.remove(route);else if(!routes.contains(route))routes.add(route);
                    require(routes.size()<=256,"静态路由数量超出仿真上限。");
                    return ok(copy(s,s.hostname(),s.view(),s.context(),s.ports(),s.vlans(),routes,s.settings(),"",s.startup()),"");
                }
                case "save": return ok(copy(s,s.hostname(),s.view(),s.context(),s.ports(),s.vlans(),s.routes(),s.settings(),"save",s.startup()),"The current configuration will be written to the device.");
                case "display current-configuration": return ok(s,configuration(s,false));
                case "display this": return s.view().equals("USER")?fail(s,"WRONG_VIEW","请在配置视图查看当前配置。"):ok(s,configuration(s,true));
                case "display vlan": return ok(s,"VLAN: "+s.vlans());
                case "display interface": {
                    String id=args.isEmpty()?"":interfaceName(args);require(id.isEmpty()||s.ports().stream().anyMatch(p->p.id().equals(id)),"接口不存在。");
                    return ok(s,s.ports().stream().filter(p->id.isEmpty()||p.id().equals(id)).map(p->p.id()+" admin="+(p.adminUp()?"UP":"DOWN")+" cable="+p.cableConnected()+" IP="+p.ipAddress()+" "+p.mask()).reduce((x,y)->x+"\n"+y).orElse("No interfaces."));
                }
                case "display ip routing-table": return ok(s,"Configured static routes (forwarding/convergence not simulated):\n"+s.routes().stream().map(r->r.destination()+" "+r.mask()+" via "+r.nextHop()+" "+r.interfaceId()).reduce((x,y)->x+"\n"+y).orElse("No static routes configured."));
                case "authentication-mode": case "set authentication password cipher": case "set authentication password simple": case "user privilege level": {
                    var settings=new TreeMap<>(s.settings());settings.put(s.context()+"/"+grammar.words,args);
                    return ok(copy(s,s.hostname(),s.view(),s.context(),s.ports(),s.vlans(),s.routes(),settings,"",s.startup()),"");
                }
                default: return fail(s,"UNSUPPORTED","命令已识别，但当前尚未实现该协议或流量行为。");
            }
        }catch(IllegalArgumentException|NoSuchElementException ex){return fail(s,"INVALID_PARAMETERS",ex.getMessage()==null?"Invalid parameters.":ex.getMessage());}
    }
    public Completion complete(State s,String line){
        if(line==null||line.length()>2000||!s.poweredOn()||!s.pendingConfirmation().isEmpty())return new Completion(line==null?"":line,List.of());
        String[] words=line.stripLeading().split("\\s+",-1);int pos=words.length-1;String prefix=words[pos];
        var paths=new ArrayList<String>();
        for(var g:GRAMMAR)if(allowed(g,s)){
            paths.add(g.words);
            if(g.arguments.equals("interface")||g.arguments.equals("optional-interface"))for(var p:s.ports())paths.add(g.words+" "+p.id());
            if(g.arguments.equals("mode"))for(var mode:List.of("access","trunk","hybrid"))paths.add(g.words+" "+mode);
            if(g.arguments.equals("authentication"))for(var mode:List.of("password","aaa"))paths.add(g.words+" "+mode);
        }
        var candidates=new TreeSet<String>();
        for(var path:paths){String[] tokens=path.split(" ");if(tokens.length<=pos)continue;boolean matches=true;
            for(int i=0;i<pos;i++)if(!tokens[i].equalsIgnoreCase(words[i]))matches=false;
            if(matches&&tokens[pos].toLowerCase(Locale.ROOT).startsWith(prefix.toLowerCase(Locale.ROOT)))candidates.add(tokens[pos]);}
        return new Completion(candidates.size()==1?line.substring(0,line.length()-prefix.length())+candidates.first()+" ":line,new ArrayList<>(candidates));
    }
    public State power(State s,boolean enabled){
        if(enabled==s.poweredOn())return s;
        if(!enabled)return new State(s.hostname(),false,"USER","",s.ports(),s.vlans(),s.routes(),s.settings(),"",s.startup());
        var saved=s.startup();var ports=saved.ports().stream().map(p->new Port(p.id(),p.adminUp(),s.ports().stream().anyMatch(l->l.id().equals(p.id())&&l.cableConnected()),p.mode(),p.vlan(),p.ipAddress(),p.mask())).toList();
        return new State(saved.hostname(),true,"USER","",ports,saved.vlans(),saved.routes(),saved.settings(),"",saved);
    }
    public State cable(State s,String id,boolean enabled){require(s.ports().stream().anyMatch(p->p.id().equals(id)&&id.matches("(?:GigabitEthernet|Ethernet)\\d+/\\d+/\\d+")),"物理接口不存在。");return copy(s,s.hostname(),s.view(),s.context(),s.ports().stream().map(p->p.id().equals(id)?new Port(p.id(),p.adminUp(),enabled,p.mode(),p.vlan(),p.ipAddress(),p.mask()):p).toList(),s.vlans(),s.routes(),s.settings(),s.pendingConfirmation(),s.startup());}
    private static String configuration(State s,boolean scoped){
        var b=new StringBuilder("#\n");
        boolean system=!scoped||s.view().equals("SYSTEM");
        if(system){
            b.append("sysname ").append(s.hostname()).append("\n");
            var vlans=s.vlans().stream().filter(v->v!=1).map(String::valueOf).toList();
            if(!vlans.isEmpty())b.append("vlan batch ").append(String.join(" ",vlans)).append("\n");
            for(var r:s.routes())b.append("ip route-static ").append(r.destination()).append(" ").append(r.mask()).append(" ").append(r.interfaceId().isEmpty()?"":r.interfaceId()+" ").append(r.nextHop()).append("\n");
        }
        for(var p:s.ports()){
            if(scoped&&(!s.view().equals("INTERFACE")||!p.id().equals(s.context())))continue;
            b.append("interface ").append(p.id()).append("\n");
            if(!p.ipAddress().isEmpty())b.append(" ip address ").append(p.ipAddress()).append(" ").append(p.mask()).append("\n");
            if(!p.adminUp())b.append(" shutdown\n");
            if(!p.id().startsWith("Vlanif")&&!p.id().startsWith("LoopBack")){
                if(!p.mode().equals("HYBRID"))b.append(" port link-type ").append(p.mode().toLowerCase(Locale.ROOT)).append("\n");
                if(p.mode().equals("ACCESS")&&p.vlan()!=1)b.append(" port default vlan ").append(p.vlan()).append("\n");
            }
            b.append("#\n");
        }
        if(scoped&&s.view().equals("VLAN"))b.append("vlan ").append(s.context().substring(4)).append("\n");
        if(scoped&&s.view().equals("AAA"))b.append("aaa\n");
        String previous="";
        for(var e:new TreeMap<>(s.settings()).entrySet()){
            int slash=e.getKey().indexOf('/');String context=e.getKey().substring(0,slash),command=e.getKey().substring(slash+1);
            if(scoped&&!context.equals(s.context()))continue;
            if(!context.equals(previous)){
                b.append(context.startsWith("ui-console")?"user-interface console "+context.substring(10):"user-interface vty "+context.substring(6).replace('-',' ')).append("\n");previous=context;
            }
            b.append(" ").append(command).append(" ").append(command.contains("password")?"******":e.getValue()).append("\n");
        }
        return b.append("#").toString();
    }
    private static void require(boolean condition,String message){if(!condition)throw new IllegalArgumentException(message);}
    private static int range(String text,int min,int max){try{int n=Integer.parseInt(text);require(n>=min&&n<=max,"参数范围应为 "+min+".."+max);return n;}catch(NumberFormatException ex){throw new IllegalArgumentException("需要整数参数。");}}
    static long ip(String value){String[] parts=value.split("\\.",-1);require(parts.length==4,"IPv4格式无效。");long n=0;for(String p:parts){require(p.matches("0|[1-9][0-9]{0,2}"),"IPv4格式无效。");n=(n<<8)|range(p,0,255);}return n;}
    static String mask(String value){long n;if(value.contains(".")){n=ip(value);long inverse=(~n)&0xffffffffL;require((inverse&(inverse+1))==0,"子网掩码必须连续。");}else{int bits=range(value,0,32);n=bits==0?0:(0xffffffffL<<(32-bits))&0xffffffffL;}return ((n>>>24)&255)+"."+((n>>>16)&255)+"."+((n>>>8)&255)+"."+(n&255);}
    static String interfaceName(String text){var m=Pattern.compile("(?i)^(GigabitEthernet|Ethernet|Vlanif|LoopBack|Eth-Trunk) ?(\\d+(?:/\\d+){0,2})$").matcher(text);require(m.matches(),"需要完整接口名（可先按Tab补全）。");String family=m.group(1).toLowerCase(Locale.ROOT);String number=Arrays.stream(m.group(2).split("/")).map(n->String.valueOf(range(n,0,65535))).collect(java.util.stream.Collectors.joining("/"));if(family.endsWith("ethernet"))require(number.matches("\\d+/\\d+/\\d+"),"物理接口编号无效。");else range(number, family.equals("vlanif")?1:0,family.equals("vlanif")?4094:1023);return switch(family){case "gigabitethernet"->"GigabitEthernet";case "ethernet"->"Ethernet";case "vlanif"->"Vlanif";case "loopback"->"LoopBack";default->"Eth-Trunk";}+number;}
}
