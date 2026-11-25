package com.hmlab.ensp.workbench;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hmlab.ensp.simulation.AiProperties;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.UUID;
import static org.assertj.core.api.Assertions.*;
import static com.hmlab.ensp.workbench.LabTypes.*;

/** Telnet 跨设备会话：PC 通过管理 IP 登录交换机，密码认证、命令路由与 quit 断开的完整流程。 */
class TelnetSessionTest {
    final ObjectMapper mapper=new ObjectMapper().disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    final KnowledgeCatalog catalog=new KnowledgeCatalog(mapper);
    final LabAiClient ai=new LabAiClient(new AiProperties("","","",5),mapper){
        public Feedback analyze(State s,Event e,Outcome p,List<KnowledgeCatalog.Chunk> c){return new Feedback("test",List.of());}
    };
    final LabService service=new LabService(catalog,new CommandEngine(),new SimpleHostEngine(),ai);
    static final String LEVEL="p03-l01";

    LabService.Result command(String device,long revision,String line){
        return service.submit(new Event(UUID.randomUUID(),revision,LEVEL,device,"COMMAND",line,null,null,""));
    }
    LabService.Snapshot pc(String name,String ip){
        return service.addDevice(new LabService.DeviceRequest(LEVEL,"pc",name,null,null,ip,"255.255.255.0","",null));
    }
    /** 创建 SW1 并配置 Vlanif1 管理地址；password 非空时同时配置 vty password 认证。 */
    String configuredSwitch(String ip,String password){
        var sw=service.addDevice(new LabService.DeviceRequest(LEVEL,"switch-l2","SW1",null,null,null,null,null,null));
        long r=sw.revision();
        r=command(sw.deviceId(),r,"system-view").snapshot().revision();
        r=command(sw.deviceId(),r,"interface Vlanif1").snapshot().revision();
        r=command(sw.deviceId(),r,"ip address "+ip+" 255.255.255.0").snapshot().revision();
        r=command(sw.deviceId(),r,"quit").snapshot().revision();
        if(password!=null){
            r=command(sw.deviceId(),r,"user-interface vty 0 4").snapshot().revision();
            r=command(sw.deviceId(),r,"authentication-mode password").snapshot().revision();
            r=command(sw.deviceId(),r,"set authentication password simple "+password).snapshot().revision();
            r=command(sw.deviceId(),r,"quit").snapshot().revision();
        }
        command(sw.deviceId(),r,"quit");
        return sw.deviceId();
    }

    @Test void telnetUnknownTargetFailsWithoutChangingPc(){
        var p=pc("PCA","192.168.1.10");
        var res=command(p.deviceId(),p.revision(),"telnet 10.9.9.9");
        assertThat(res.accepted()).isFalse();assertThat(res.code()).isEqualTo("TELNET_TARGET_NOT_FOUND");
        assertThat(res.output()).contains("Trying 10.9.9.9");
        assertThat(res.snapshot().prompt()).isEqualTo("PCA>");
        var bad=command(p.deviceId(),res.snapshot().revision(),"telnet");
        assertThat(bad.code()).isEqualTo("INVALID_PARAMETERS");
    }

    @Test void telnetPasswordFlowRoutesCommandsAndQuitRestoresPcPrompt(){
        String switchId=configuredSwitch("192.168.1.200","123456");
        var p=pc("PCB","192.168.1.11");
        var connect=command(p.deviceId(),p.revision(),"telnet 192.168.1.200");
        assertThat(connect.code()).isEqualTo("TELNET_CONNECTING");
        assertThat(connect.output()).contains("Connected to 192.168.1.200","Login authentication","Password:");
        assertThat(connect.snapshot().prompt()).isEqualTo("Password: ");
        var wrong=command(p.deviceId(),connect.snapshot().revision(),"badpass");
        assertThat(wrong.accepted()).isFalse();assertThat(wrong.code()).isEqualTo("TELNET_AUTH_FAILED");
        assertThat(wrong.snapshot().prompt()).isEqualTo("PCB>");
        var again=command(p.deviceId(),wrong.snapshot().revision(),"telnet 192.168.1.200");
        var login=command(p.deviceId(),again.snapshot().revision(),"123456");
        assertThat(login.code()).isEqualTo("TELNET_LOGIN");
        assertThat(login.snapshot().prompt()).isEqualTo("<SW1>");
        var sys=command(p.deviceId(),login.snapshot().revision(),"system-view");
        assertThat(sys.accepted()).isTrue();assertThat(sys.snapshot().prompt()).isEqualTo("[SW1]");
        assertThat(service.snapshot(LEVEL,switchId).prompt()).isEqualTo("[SW1]");
        var back=command(p.deviceId(),sys.snapshot().revision(),"quit");
        assertThat(back.snapshot().prompt()).isEqualTo("<SW1>");
        var close=command(p.deviceId(),back.snapshot().revision(),"quit");
        assertThat(close.code()).isEqualTo("TELNET_CLOSED");
        assertThat(close.output()).contains("Connection closed to 192.168.1.200");
        assertThat(close.snapshot().prompt()).isEqualTo("PCB>");
        var help=command(p.deviceId(),close.snapshot().revision(),"help");
        assertThat(help.output()).contains("telnet");
    }

    @Test void telnetWithoutAuthConnectsDirectlyAndSharesTargetState(){
        String switchId=configuredSwitch("192.168.1.201",null);
        var p=pc("PCC","192.168.1.12");
        var connect=command(p.deviceId(),p.revision(),"telnet 192.168.1.201");
        assertThat(connect.code()).isEqualTo("TELNET_CONNECTED");
        assertThat(connect.snapshot().prompt()).isEqualTo("<SW1>");
        var display=command(p.deviceId(),connect.snapshot().revision(),"display current-configuration");
        assertThat(display.output()).contains("sysname SW1","interface Vlanif1","ip address 192.168.1.201");
        var rename=command(p.deviceId(),display.snapshot().revision(),"system-view");
        command(p.deviceId(),rename.snapshot().revision(),"sysname CORE");
        assertThat(service.snapshot(LEVEL,switchId).state().hostname()).isEqualTo("CORE");
        assertThatThrownBy(()->service.submit(new Event(UUID.randomUUID(),service.snapshot(LEVEL,p.deviceId()).revision(),LEVEL,p.deviceId(),"POWER",null,null,true,"")))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test void telnetCompletionUsesTargetGrammar(){
        configuredSwitch("192.168.1.202","consoletest");
        var p=pc("PCD","192.168.1.13");
        var connect=command(p.deviceId(),p.revision(),"telnet 192.168.1.202");
        var login=command(p.deviceId(),connect.snapshot().revision(),"consoletest");
        assertThat(login.snapshot().prompt()).isEqualTo("<SW1>");
        var c=service.complete(LEVEL,p.deviceId(),login.snapshot().revision(),"sys");
        assertThat(c.candidates()).contains("system-view");
        var waiting=command(p.deviceId(),login.snapshot().revision(),"system-view");
        var close=command(p.deviceId(),waiting.snapshot().revision(),"quit");
        assertThat(close.snapshot().prompt()).isEqualTo("<SW1>");
    }

    @Test void telnetClosesWhenTargetDeviceRemoved(){
        String switchId=configuredSwitch("192.168.1.203",null);
        var p=pc("PCE","192.168.1.14");
        var connect=command(p.deviceId(),p.revision(),"telnet 192.168.1.203");
        service.removeDevice(LEVEL,switchId);
        var after=command(p.deviceId(),connect.snapshot().revision(),"display vlan");
        assertThat(after.accepted()).isFalse();assertThat(after.code()).isEqualTo("TELNET_TARGET_GONE");
        assertThat(after.snapshot().prompt()).isEqualTo("PCE>");
    }

    @Test void poweredOffTargetRefusesTelnet(){
        String switchId=configuredSwitch("192.168.1.204",null);
        service.submit(new Event(UUID.randomUUID(),service.snapshot(LEVEL,switchId).revision(),LEVEL,switchId,"POWER",null,null,false,""));
        var p=pc("PCF","192.168.1.15");
        var res=command(p.deviceId(),p.revision(),"telnet 192.168.1.204");
        assertThat(res.accepted()).isFalse();assertThat(res.code()).isEqualTo("TELNET_TARGET_NOT_FOUND");
    }
}
