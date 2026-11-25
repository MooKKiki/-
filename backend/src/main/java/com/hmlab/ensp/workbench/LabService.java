package com.hmlab.ensp.workbench;

import org.springframework.stereotype.Service;
import com.hmlab.ensp.simulation.SimulationException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;
import static com.hmlab.ensp.workbench.LabTypes.*;

@Service
public class LabService {
    public record Last(boolean accepted,String code,String explanation){}
    public record Snapshot(String kbVersion,String levelId,String deviceId,long revision,boolean configured,String model,State state,String prompt,Last lastResult){}
    public record Result(UUID requestId,boolean accepted,String code,String output,String explanation,Snapshot snapshot,List<KnowledgeCatalog.Chunk> evidence){}
    private record Attempt(Event event,Result result,SimulationException failure){}
    public record UserDevice(KnowledgeCatalog.Device device,State initial){}
    /** 新增设备请求：VRP 设备用 interfaceCount，PC/服务器用 mac/ipAddress/mask/gateway/webServer。 */
    public record DeviceRequest(String levelId,String kind,String name,Integer interfaceCount,String mac,String ipAddress,String mask,String gateway,Boolean webServer){}
    private static class Session { final ReentrantLock lock=new ReentrantLock();volatile State state;volatile long revision;volatile Last last;final LinkedHashMap<UUID,Attempt> attempts=new LinkedHashMap<>();Session(State s){state=s;} }
    private final Map<String,Session> sessions=new ConcurrentHashMap<>();
    private final Map<String,UserDevice> userDevices=new ConcurrentHashMap<>();
    /** Telnet 远程会话：PC 通过管理 IP 发起，连接同关卡内 VRP 设备，共享目标设备会话状态；key 为 PC 的 levelId:deviceId。 */
    public enum TelnetPhase { AWAITING_PASSWORD, CONNECTED }
    public record TelnetSession(String targetLevelId,String targetDeviceId,String targetIp,TelnetPhase phase){}
    private record VtyAuth(String mode,String password){}
    private final Map<String,TelnetSession> telnetSessions=new ConcurrentHashMap<>();
    private final KnowledgeCatalog catalog;private final CommandEngine engine;private final SimpleHostEngine hostEngine;private final LabAiClient ai;
    public LabService(KnowledgeCatalog catalog,CommandEngine engine,SimpleHostEngine hostEngine,LabAiClient ai){this.catalog=catalog;this.engine=engine;this.hostEngine=hostEngine;this.ai=ai;}
    private boolean known(String level,String device){return userDevices.containsKey(level+":"+device)||isCatalogDevice(level,device);}
    private boolean isCatalogDevice(String level,String device){try{catalog.device(level,device);return true;}catch(Exception e){return false;}}
    private Session session(String level,String device){return sessions.computeIfAbsent(level+":"+device,key->{
        var user=userDevices.get(key);if(user!=null)return new Session(user.initial());
        return new Session(State.initial(catalog.device(level,device).interfaces()));});}
    private Snapshot snapshot(String level,String device,Session s){
        var t=telnetSessions.get(level+":"+device);
        if(t!=null&&DeviceKinds.isHost(s.state)&&known(t.targetLevelId(),t.targetDeviceId())){
            var remote=session(t.targetLevelId(),t.targetDeviceId()).state;
            String prompt=t.phase()==TelnetPhase.AWAITING_PASSWORD?"Password: ":remote.prompt();
            return new Snapshot(catalog.version(),level,device,s.revision,ai.configured(),ai.model(),remote,prompt,s.last);
        }
        return new Snapshot(catalog.version(),level,device,s.revision,ai.configured(),ai.model(),s.state,s.state.prompt(),s.last);
    }
    private Snapshot telnetSnapshot(String level,String device,Session pc,State remote,String prompt){
        return new Snapshot(catalog.version(),level,device,pc.revision,ai.configured(),ai.model(),remote,prompt,pc.last);
    }
    public Snapshot snapshot(String level,String device){var s=session(level,device);if(!s.lock.tryLock())throw new SimulationException("BUSY","当前设备仍在处理命令。",409);try{return snapshot(level,device,s);}finally{s.lock.unlock();}}
    public Completion complete(String level,String device,long revision,String line){var s=session(level,device);if(!s.lock.tryLock())throw new SimulationException("BUSY","当前设备仍在处理命令。",409);try{if(revision!=s.revision)throw new SimulationException("STALE_STATE","状态已变化，请刷新。",409);
        var t=telnetSessions.get(level+":"+device);
        if(t!=null&&DeviceKinds.isHost(s.state)){
            if(t.phase()!=TelnetPhase.CONNECTED||!known(t.targetLevelId(),t.targetDeviceId()))return new Completion(line,List.of());
            var ts=session(t.targetLevelId(),t.targetDeviceId());
            if(!ts.lock.tryLock())throw new SimulationException("BUSY","目标设备仍在处理命令，请稍后重试。",409);
            try{return engine.complete(ts.state,line);}finally{ts.lock.unlock();}
        }
        return DeviceKinds.isHost(s.state)?hostEngine.complete(s.state,line):engine.complete(s.state,line);}finally{s.lock.unlock();}}
    public Result submit(Event event){
        if(event==null||event.requestId()==null||event.expectedRevision()<0||event.type()==null||event.data()!=null&&event.data().length()>4000)throw new IllegalArgumentException("事件字段无效。");
        if(!known(event.levelId(),event.deviceId()))throw new IllegalArgumentException("当前实验中没有该设备。");
        var s=session(event.levelId(),event.deviceId());if(!s.lock.tryLock())throw new SimulationException("BUSY","当前设备仍在处理上一条命令。",409);
        try{
            var prior=s.attempts.get(event.requestId());if(prior!=null){if(!prior.event().equals(event))throw new SimulationException("REQUEST_ID_REUSED","请求ID已用于其他事件。",409);if(prior.failure()!=null)throw prior.failure();return prior.result();}
            if(event.expectedRevision()!=s.revision)throw new SimulationException("STALE_STATE","状态已变化，请刷新后重新输入。",409);
            try{
                String key=event.levelId()+":"+event.deviceId();
                var telnet=telnetSessions.get(key);
                if(telnet!=null&&DeviceKinds.isHost(s.state)){
                    var tr=handleTelnet(key,s,telnet,event);
                    remember(s,event,new Attempt(event,tr,null));return tr;
                }
                Outcome outcome;List<KnowledgeCatalog.Chunk> evidence=List.of();String explanation;
                if(event.type().equals("COMMAND")){
                    if(event.portId()!=null||event.enabled()!=null||event.interfaceConfig()!=null)throw new IllegalArgumentException("命令事件不能包含接口操作字段。");
                    if(DeviceKinds.isHost(s.state)){
                        outcome=hostEngine.execute(s.state,event.command());
                        if(outcome.code().equals("TELNET_CONNECT")){
                            var tr=initiateTelnet(key,s,event,outcome.output());
                            remember(s,event,new Attempt(event,tr,null));return tr;
                        }
                        explanation=outcome.explanation();
                    }else{
                        outcome=engine.execute(s.state,event.command());
                        if(outcome.accepted()){
                            evidence=isCatalogDevice(event.levelId(),event.deviceId())?catalog.search(event.levelId(),event.deviceId(),event.command(),true):List.of();
                            explanation=ai.analyze(s.state,event,outcome,evidence).explanation();
                        }else explanation=outcome.explanation();
                    }
                }else if(Set.of("INTERFACE_ADD","INTERFACE_UPDATE","INTERFACE_DELETE").contains(event.type())){
                    var updated=new InterfaceEditor(engine).apply(s.state,event);
                    explanation=event.type().equals("INTERFACE_DELETE")?"接口已删除。":"接口配置已应用；输入 save 并确认后保留启动配置。";
                    outcome=new Outcome(true,"OK","[接口配置] "+explanation,explanation,updated);
                }else{
                    if(event.command()!=null||event.enabled()==null||event.interfaceConfig()!=null)throw new IllegalArgumentException("物理操作参数无效。");
                    State updated=switch(event.type()){
                        case "CABLE" -> engine.cable(s.state,event.portId(),event.enabled());
                        case "POWER" -> {if(event.portId()!=null)throw new IllegalArgumentException("电源事件不需要端口。");yield engine.power(s.state,event.enabled());}
                        default -> throw new IllegalArgumentException("未知事件类型。");};
                    outcome=new Outcome(true,"OK","","场景操作已应用。",updated);explanation=outcome.explanation();
                }
                if(outcome.accepted()){s.state=outcome.state();s.revision++;}
                s.last=new Last(outcome.accepted(),outcome.code(),explanation);
                var result=new Result(event.requestId(),outcome.accepted(),outcome.code(),outcome.output(),explanation,snapshot(event.levelId(),event.deviceId(),s),evidence);
                remember(s,event,new Attempt(event,result,null));return result;
            }catch(SimulationException ex){remember(s,event,new Attempt(event,null,ex));throw ex;}
        }finally{s.lock.unlock();}
    }
    private void remember(Session s,Event e,Attempt a){s.attempts.put(e.requestId(),a);if(s.attempts.size()>256)s.attempts.remove(s.attempts.keySet().iterator().next());}

    // ===== Telnet 跨设备会话 =====

    /** 在当前关卡查找管理地址匹配且已上电的 VRP 设备（含 Vlanif 等端口 IP），返回设备 ID。 */
    private Optional<String> findTarget(String level,String ip){
        long wanted;try{wanted=CommandEngine.ip(ip);}catch(Exception e){return Optional.empty();}
        var ids=new LinkedHashSet<String>();
        try{catalog.level(level).devices().forEach(d->ids.add(d.id()));}catch(Exception ignore){}
        String prefix=level+":";
        userDevices.keySet().stream().filter(k->k.startsWith(prefix)).map(k->k.substring(prefix.length())).forEach(ids::add);
        for(var id:ids){
            if(!known(level,id))continue;
            var ts=session(level,id);
            if(DeviceKinds.isHost(ts.state)||!ts.state.poweredOn())continue;
            for(var p:ts.state.ports()){
                if(p.ipAddress().isEmpty())continue;
                try{if(CommandEngine.ip(p.ipAddress())==wanted)return Optional.of(id);}catch(Exception ignore){}
            }
        }
        return Optional.empty();
    }
    /** 读取目标设备 vty 视图下的认证模式与密码（由 user-interface vty 系列命令写入 settings）。 */
    private static VtyAuth vtyAuth(State s){
        String mode="",password="";
        for(var e:s.settings().entrySet()){
            if(!e.getKey().startsWith("ui-vty"))continue;
            if(e.getKey().endsWith("/authentication-mode"))mode=e.getValue();
            if(e.getKey().contains("/set authentication password "))password=e.getValue();
        }
        return new VtyAuth(mode,password);
    }
    private Result telnetFailure(Session pc,Event event,String output,String code,String explanation){
        pc.last=new Last(false,code,explanation);
        return new Result(event.requestId(),false,code,output,explanation,snapshot(event.levelId(),event.deviceId(),pc),List.of());
    }
    /** 发起连接：按 IP 定位目标，检查 vty 认证配置；需要密码时进入 AWAITING_PASSWORD，否则直接 CONNECTED。 */
    private Result initiateTelnet(String key,Session pc,Event event,String trying){
        String ip=event.command().trim().replaceAll("\\s+"," ").substring("telnet".length()).trim();
        var found=findTarget(event.levelId(),ip);
        if(found.isEmpty())return telnetFailure(pc,event,trying+"\nConnection failed: 当前实验中不存在管理地址为 "+ip+" 的设备（或未上电）。","TELNET_TARGET_NOT_FOUND","实验中不存在该管理地址的设备或设备已掉电，telnet 连接失败。");
        var target=session(event.levelId(),found.get());
        if(!target.lock.tryLock())throw new SimulationException("BUSY","目标设备仍在处理命令，请稍后重试 telnet。",409);
        try{
            var auth=vtyAuth(target.state);
            if(auth.mode().equals("aaa"))return telnetFailure(pc,event,trying+"\nConnection failed: AAA 认证尚未模拟，请将 vty 改为 password 认证。","TELNET_AAA_UNSUPPORTED","AAA 认证暂未模拟；验证 telnet 请使用 password 认证。");
            pc.revision++;
            boolean needPassword=auth.mode().equals("password")&&!auth.password().isEmpty();
            if(needPassword){
                telnetSessions.put(key,new TelnetSession(event.levelId(),found.get(),ip,TelnetPhase.AWAITING_PASSWORD));
                pc.last=new Last(true,"TELNET_CONNECTING","telnet 已连通，需在提示符处输入 vty 登录密码完成认证。");
                var out=trying+"Connected to "+ip+" ...\n\nLogin authentication\n\nPassword: ";
                return new Result(event.requestId(),true,"TELNET_CONNECTING",out,pc.last.explanation(),telnetSnapshot(event.levelId(),event.deviceId(),pc,target.state,"Password: "),List.of());
            }
            telnetSessions.put(key,new TelnetSession(event.levelId(),found.get(),ip,TelnetPhase.CONNECTED));
            pc.last=new Last(true,"TELNET_CONNECTED","已通过 telnet 进入远端设备用户视图；在用户视图输入 quit 可退出。");
            var out=trying+"Connected to "+ip+" ...\n";
            return new Result(event.requestId(),true,"TELNET_CONNECTED",out,pc.last.explanation(),telnetSnapshot(event.levelId(),event.deviceId(),pc,target.state,target.state.prompt()),List.of());
        }finally{target.lock.unlock();}
    }
    /** telnet 会话中的输入入口：密码阶段或已连接阶段。 */
    private Result handleTelnet(String key,Session pc,TelnetSession t,Event event){
        if(!event.type().equals("COMMAND")||event.command()==null||event.command().isBlank()||event.portId()!=null||event.enabled()!=null||event.interfaceConfig()!=null)
            throw new IllegalArgumentException("telnet 会话中仅可提交终端命令；请先在用户视图输入 quit 退出。");
        if(!known(t.targetLevelId(),t.targetDeviceId())){
            telnetSessions.remove(key);pc.revision++;
            return telnetFailure(pc,event,"Connection closed: 目标设备已不存在。","TELNET_TARGET_GONE","目标设备已被移除，telnet 会话结束。");
        }
        var target=session(t.targetLevelId(),t.targetDeviceId());
        if(!target.lock.tryLock())throw new SimulationException("BUSY","目标设备仍在处理命令，请稍后重试。",409);
        try{
            if(!target.state.poweredOn()){
                telnetSessions.remove(key);pc.revision++;
                return telnetFailure(pc,event,"Connection closed by remote host.","TELNET_CLOSED","目标设备已掉电，telnet 会话结束。");
            }
            if(t.phase()==TelnetPhase.AWAITING_PASSWORD)return passwordStep(key,pc,t,target,event);
            return connectedStep(key,pc,t,target,event);
        }finally{target.lock.unlock();}
    }
    private Result passwordStep(String key,Session pc,TelnetSession t,Session target,Event event){
        var auth=vtyAuth(target.state);
        String input=event.command().trim().replaceAll("\\s+"," ");
        if(auth.mode().equals("aaa")){telnetSessions.remove(key);pc.revision++;
            return telnetFailure(pc,event,"Login authentication failed: AAA 认证尚未模拟。","TELNET_AAA_UNSUPPORTED","AAA 认证暂未模拟，telnet 已断开；请改用 password 认证。");}
        if(!input.equals(auth.password())){telnetSessions.remove(key);
            return telnetFailure(pc,event,"Password comparison failed.\nConnection closed.","TELNET_AUTH_FAILED","密码错误，telnet 认证失败并已断开；请重新发起 telnet。");}
        telnetSessions.put(key,new TelnetSession(t.targetLevelId(),t.targetDeviceId(),t.targetIp(),TelnetPhase.CONNECTED));
        pc.revision++;pc.last=new Last(true,"TELNET_LOGIN","登录成功，已进入远端设备用户视图；quit 可退出 telnet。");
        var out="Login authentication successful.\nInfo: The max number of VTY users is 5,and the number of current VTY users on line is 1.";
        return new Result(event.requestId(),true,"TELNET_LOGIN",out,pc.last.explanation(),telnetSnapshot(event.levelId(),event.deviceId(),pc,target.state,target.state.prompt()),List.of());
    }
    /** 已连接阶段：命令路由到目标设备引擎；目标状态变化与直接打开该设备标签一致，用户视图 quit 断开。 */
    private Result connectedStep(String key,Session pc,TelnetSession t,Session target,Event event){
        String command=event.command().trim();
        if(target.state.view().equals("USER")&&command.equalsIgnoreCase("quit")){
            telnetSessions.remove(key);pc.revision++;
            pc.last=new Last(true,"TELNET_CLOSED","已退出 telnet，返回本机 PC 提示符。");
            return new Result(event.requestId(),true,"TELNET_CLOSED","Connection closed to "+t.targetIp()+".",pc.last.explanation(),snapshot(event.levelId(),event.deviceId(),pc),List.of());
        }
        var outcome=engine.execute(target.state,command);
        String explanation=outcome.explanation();List<KnowledgeCatalog.Chunk> evidence=List.of();
        if(outcome.accepted()){
            if(isCatalogDevice(t.targetLevelId(),t.targetDeviceId()))evidence=catalog.search(t.targetLevelId(),t.targetDeviceId(),command,true);
            explanation=ai.analyze(target.state,event,outcome,evidence).explanation();
            target.state=outcome.state();target.revision++;pc.revision++;
        }
        pc.last=new Last(outcome.accepted(),outcome.code(),explanation);
        return new Result(event.requestId(),outcome.accepted(),outcome.code(),outcome.output(),explanation,telnetSnapshot(event.levelId(),event.deviceId(),pc,target.state,target.state.prompt()),evidence);
    }

    /** 新增设备：仅接受教材文档中的 5 种类型；PC/服务器字段与 eNSP 基础配置页一致（MAC/本机地址/子网掩码/网关）。 */
    public synchronized Snapshot addDevice(DeviceRequest request){
        if(request==null||request.levelId()==null||request.levelId().isBlank())throw new IllegalArgumentException("缺少实验标识。");
        catalog.level(request.levelId());
        var kind=DeviceKinds.of(request.kind());
        String name=request.name()==null||request.name().isBlank()?kind.defaultHostname():request.name().trim();
        if(!name.matches("[A-Za-z0-9_-]{1,32}"))throw new IllegalArgumentException("设备名须为1-32位字母、数字、下划线或连字符。");
        String prefix=request.levelId()+":";
        final String wanted=name;
        boolean duplicate=userDevices.entrySet().stream().anyMatch(e->e.getKey().startsWith(prefix)&&e.getValue().device().name().equals(wanted))||isCatalogDevice(request.levelId(),name);
        if(duplicate)throw new IllegalArgumentException("设备名已存在。");
        String id="u"+UUID.randomUUID().toString().substring(0,8);
        UserDevice device;
        if(DeviceKinds.isHost(kind.id())){
            String mac=DeviceKinds.normalizeMac(request.mac());
            if(request.ipAddress()==null||request.ipAddress().isBlank())throw new IllegalArgumentException("请填写本机地址（IPv4）。");
            String ip;
            try{ip=dotted(CommandEngine.ip(request.ipAddress()));}catch(Exception e){throw new IllegalArgumentException("本机地址格式无效。");}
            if(request.mask()==null||request.mask().isBlank())throw new IllegalArgumentException("请填写子网掩码。");
            String mask;
            try{mask=CommandEngine.mask(request.mask());}catch(Exception e){throw new IllegalArgumentException("子网掩码格式无效。");}
            String gateway=request.gateway()==null||request.gateway().isBlank()?"":request.gateway().trim();
            if(!gateway.isEmpty()){try{CommandEngine.ip(gateway);}catch(Exception e){throw new IllegalArgumentException("网关地址格式无效。");}}
            device=new UserDevice(new KnowledgeCatalog.Device(id,name,kind.id(),List.of("Ethernet0/0/0")),
                State.host(name,kind.id(),mac,ip,mask,gateway,Boolean.TRUE.equals(request.webServer())));
        }else{
            int count=request.interfaceCount()==null?kind.defaultInterfaces():request.interfaceCount();
            var interfaces=DeviceKinds.interfaces(kind.id(),count);
            device=new UserDevice(new KnowledgeCatalog.Device(id,name,kind.id(),interfaces),State.initial(name,interfaces));
        }
        userDevices.put(request.levelId()+":"+id,device);
        return snapshot(request.levelId(),id);
    }
    public List<KnowledgeCatalog.Device> devices(String level){
        var list=new ArrayList<>(catalog.level(level).devices());
        userDevices.forEach((key,value)->{if(key.startsWith(level+":"))list.add(value.device());});
        return list;
    }
    private static String dotted(long n){return ((n>>>24)&255)+"."+((n>>>16)&255)+"."+((n>>>8)&255)+"."+(n&255);}
    public synchronized void removeDevice(String level,String device){
        if(!userDevices.containsKey(level+":"+device))throw new SimulationException("NOT_USER_DEVICE","只能删除新增的设备，教材预置设备不可移除。",400);
        userDevices.remove(level+":"+device);sessions.remove(level+":"+device);
        telnetSessions.remove(level+":"+device);
        // 不主动清理指向该设备的 telnet 会话：由 handleTelnet 在下一次命令时返回“连接中断”，避免 PC 侧无提示静默退出。
    }
}
