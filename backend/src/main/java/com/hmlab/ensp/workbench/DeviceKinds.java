package com.hmlab.ensp.workbench;

import java.util.*;

/** 设备类型元数据：与教材文档设备清单一致，定义默认设备名、CLI 形态与接口模板。 */
public final class DeviceKinds {
    private DeviceKinds() {}
    public record Kind(String id,String label,String defaultHostname,String cli,int defaultInterfaces) {}

    public static final Map<String,Kind> ALL;
    static {
        var map=new LinkedHashMap<String,Kind>();
        map.put("switch-l2",new Kind("switch-l2","二层交换机（S3700）","Huawei","VRP",4));
        map.put("switch-l3",new Kind("switch-l3","三层交换机（S5700）","Quidway","VRP",4));
        map.put("router",new Kind("router","路由器","Huawei","VRP",4));
        map.put("pc",new Kind("pc","PC","PC","HOST",1));
        map.put("server",new Kind("server","服务器","Server","HOST",1));
        ALL=Collections.unmodifiableMap(map);
    }

    public static Kind of(String kind){var k=ALL.get(kind);if(k==null)throw new IllegalArgumentException("未知的设备类型。");return k;}
    public static boolean isHost(String kind){var k=ALL.get(kind);return k!=null&&k.cli().equals("HOST");}
    public static boolean isHost(LabTypes.State s){return s.settings().getOrDefault("kind","").equals("pc")||s.settings().getOrDefault("kind","").equals("server");}

    /** VRP 设备物理接口统一使用 GigabitEthernet 全称，PC/服务器网卡为 Ethernet。 */
    public static List<String> interfaces(String kind,int count){
        Kind k=of(kind);
        if(isHost(kind))return List.of("Ethernet0/0/0");
        if(count<1||count>20)throw new IllegalArgumentException("接口数量应为 1-20。");
        var list=new ArrayList<String>();for(int i=0;i<count;i++)list.add("GigabitEthernet0/0/"+i);return List.copyOf(list);
    }

    /** MAC 接受 aa-bb-cc-dd-ee-ff 或 aabb.ccdd.eeff 风格输入中的前一种，统一为大写短横线格式。 */
    public static String normalizeMac(String value){
        String mac=value==null?"":value.trim().toUpperCase(Locale.ROOT);
        if(mac.isEmpty())return randomMac();
        if(!mac.matches("[0-9A-F]{2}(?:-[0-9A-F]{2}){5}")||Set.of("000000000000","FFFFFFFFFFFF").contains(mac.replace("-","")))
            throw new IllegalArgumentException("MAC 地址格式应为 00-25-9E-xx-xx-xx。");
        return mac;
    }
    private static final Random RANDOM=new Random();
    public static String randomMac(){
        var b=new byte[3];RANDOM.nextBytes(b);
        return String.format("00-25-9E-%02X-%02X-%02X",b[0]&0xff,b[1]&0xff,b[2]&0xff);
    }
}
