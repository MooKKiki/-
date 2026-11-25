package com.hmlab.ensp.workbench;

import java.util.*;

public final class LabTypes {
    private LabTypes() {}
    public record Port(String id, boolean adminUp, boolean cableConnected, String mode, int vlan, String ipAddress, String mask) {}
    public record Route(String destination,String mask,String nextHop,String interfaceId) {}
    public record Saved(String hostname,List<Port> ports,List<Integer> vlans,List<Route> routes,Map<String,String> settings) {}
    public record State(String hostname,boolean poweredOn,String view,String context,List<Port> ports,
                        List<Integer> vlans,List<Route> routes,Map<String,String> settings,String pendingConfirmation,Saved startup) {
        public State { ports=List.copyOf(ports); vlans=List.copyOf(vlans); routes=List.copyOf(routes); settings=Map.copyOf(settings); }
        public static State initial(List<String> interfaces) {return initial("HUAWEI",interfaces);}
        public static State initial(String hostname,List<String> interfaces) {
            var ports=interfaces.stream().filter(id->id.matches("(?:GigabitEthernet|Ethernet)\\d+/\\d+/\\d+"))
                .map(id->new Port(id,true,false,"HYBRID",1,"","")).toList();
            var saved=new Saved(hostname,ports,List.of(1),List.of(),Map.of());
            return new State(hostname,true,"USER","",ports,List.of(1),List.of(),Map.of(),"",saved);
        }
        /** PC/服务器：无视图栈，提示符为“主机名>”；MAC/IP/掩码/网关存于 settings，字段与 eNSP 基础配置页一致。 */
        public static State host(String hostname,String kind,String mac,String ip,String mask,String gateway,boolean webServer) {
            var ports=List.of(new Port("Ethernet0/0/0",true,false,"HOST",1,ip,mask));
            var settings=new LinkedHashMap<String,String>();
            settings.put("kind",kind);settings.put("mac",mac);settings.put("ip",ip);settings.put("mask",mask);settings.put("gateway",gateway);
            if(webServer)settings.put("webServer","on");
            var immutable=Map.copyOf(settings);
            return new State(hostname,true,"HOST","",ports,List.of(),List.of(),immutable,"",new Saved(hostname,ports,List.of(),List.of(),immutable));
        }
        public boolean isHost(){return view.equals("HOST");}
        public String prompt() {
            if(!poweredOn) return "(power off) ";
            if(!pendingConfirmation.isEmpty()) return "Are you sure to continue?[Y/N]";
            if(view.equals("HOST")) return hostname+">";
            if(view.equals("USER")) return "<"+hostname+">";
            if(view.equals("SYSTEM")) return "["+hostname+"]";
            return "["+hostname+"-"+context+"]";
        }
    }
    public record Outcome(boolean accepted,String code,String output,String explanation,State state) {}
    public record Completion(String line,List<String> candidates) {}
    public record InterfaceConfig(String ipAddress,String mask,Boolean adminUp,String mode,Integer vlan) {}
    public record Event(UUID requestId,long expectedRevision,String levelId,String deviceId,String type,String command,String portId,Boolean enabled,String data,InterfaceConfig interfaceConfig) {
        public Event(UUID requestId,long expectedRevision,String levelId,String deviceId,String type,String command,String portId,Boolean enabled,String data) {
            this(requestId,expectedRevision,levelId,deviceId,type,command,portId,enabled,data,null);
        }
    }
}
