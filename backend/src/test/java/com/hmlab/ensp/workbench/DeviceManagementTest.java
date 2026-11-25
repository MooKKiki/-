package com.hmlab.ensp.workbench;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hmlab.ensp.simulation.AiProperties;
import com.hmlab.ensp.simulation.SimulationException;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.UUID;
import static org.assertj.core.api.Assertions.*;
import static com.hmlab.ensp.workbench.LabTypes.*;

class DeviceManagementTest {
    final ObjectMapper mapper=new ObjectMapper().disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    final KnowledgeCatalog catalog=new KnowledgeCatalog(mapper);
    final LabAiClient ai=new LabAiClient(new AiProperties("","","",5),mapper){
        public Feedback analyze(State s,Event e,Outcome p,List<KnowledgeCatalog.Chunk> c){return new Feedback("test",List.of());}
    };
    final LabService service=new LabService(catalog,new CommandEngine(),new SimpleHostEngine(),ai);

    LabService.Result command(String level,String device,long revision,String line){
        return service.submit(new Event(UUID.randomUUID(),revision,level,device,"COMMAND",line,null,null,""));
    }

    @Test void addsPcWithDocumentFieldsAndHostPrompt(){
        var snap=service.addDevice(new LabService.DeviceRequest("p03-l01","pc","PC1",null,"","192.168.1.10","255.255.255.0","192.168.1.1",null));
        assertThat(snap.prompt()).isEqualTo("PC1>");
        assertThat(snap.state().settings()).containsEntry("kind","pc").containsEntry("ip","192.168.1.10")
            .containsEntry("mask","255.255.255.0").containsEntry("gateway","192.168.1.1");
        assertThat(snap.state().settings().get("mac")).matches("[0-9A-F]{2}(?:-[0-9A-F]{2}){5}");
        assertThat(snap.state().ports()).extracting(Port::id).containsExactly("Ethernet0/0/0");
    }

    @Test void hostPingFollowsSubnetAndGatewayAndRejectsUnknownCommands(){
        var snap=service.addDevice(new LabService.DeviceRequest("p03-l01","pc","PC2",null,"00-25-9E-01-02-03","192.168.1.10","24","",null));
        assertThat(snap.state().settings()).containsEntry("mac","00-25-9E-01-02-03").containsEntry("mask","255.255.255.0");
        var bad=command("p03-l01",snap.deviceId(),snap.revision(),"system-view");
        assertThat(bad.accepted()).isFalse();assertThat(bad.code()).isEqualTo("UNKNOWN_COMMAND");
        var offline=command("p03-l01",snap.deviceId(),snap.revision(),"ping 192.168.1.20");
        assertThat(offline.accepted()).isFalse();assertThat(offline.code()).isEqualTo("NO_CABLE");
        var wired=service.submit(new Event(UUID.randomUUID(),offline.snapshot().revision(),"p03-l01",snap.deviceId(),"CABLE",null,"Ethernet0/0/0",true,""));
        var same=command("p03-l01",snap.deviceId(),wired.snapshot().revision(),"ping 192.168.1.20");
        assertThat(same.accepted()).isTrue();assertThat(same.output()).contains("Reply from 192.168.1.20");
        var outside=command("p03-l01",snap.deviceId(),same.snapshot().revision(),"ping 8.8.8.8");
        assertThat(outside.output()).contains("Request time out");
        var shown=command("p03-l01",snap.deviceId(),outside.snapshot().revision(),"display ip-address");
        assertThat(shown.output()).contains("192.168.1.10","255.255.255.0","00-25-9E-01-02-03");
    }

    @Test void vrpDeviceUsesKindDefaultsAndRejectsEthernetShorthandForGigabitPorts(){
        var snap=service.addDevice(new LabService.DeviceRequest("p03-l01","switch-l3","",null,null,null,null,null,null));
        assertThat(snap.prompt()).isEqualTo("<Quidway>");
        assertThat(snap.state().ports()).extracting(Port::id).containsExactly("GigabitEthernet0/0/0","GigabitEthernet0/0/1","GigabitEthernet0/0/2","GigabitEthernet0/0/3");
        var system=command("p03-l01",snap.deviceId(),snap.revision(),"system-view");
        assertThat(system.accepted()).isTrue();
        var wrong=command("p03-l01",snap.deviceId(),system.snapshot().revision(),"interface Ethernet 0/0/0");
        assertThat(wrong.accepted()).isFalse();assertThat(wrong.explanation()).contains("接口不存在");
        var right=command("p03-l01",snap.deviceId(),system.snapshot().revision(),"interface GigabitEthernet0/0/0");
        assertThat(right.accepted()).isTrue();assertThat(right.snapshot().prompt()).isEqualTo("[Quidway-GigabitEthernet0/0/0]");
    }

    @Test void invalidHostFieldsAndDuplicateNamesAreRejected(){
        service.addDevice(new LabService.DeviceRequest("p03-l01","server","SRV1",null,null,"10.0.0.2","255.255.255.0","",true));
        assertThatThrownBy(()->service.addDevice(new LabService.DeviceRequest("p03-l01","server","SRV1",null,null,"10.0.0.3","255.255.255.0","",false))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(()->service.addDevice(new LabService.DeviceRequest("p03-l01","pc","",null,null,"999.1.1.1","255.255.255.0","",null))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(()->service.addDevice(new LabService.DeviceRequest("p03-l01","pc","",null,"12-34","", "255.255.255.0","",null))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(()->service.addDevice(new LabService.DeviceRequest("p03-l01","firewall","FW1",null,null,null,null,null,null))).isInstanceOf(IllegalArgumentException.class);
        var list=service.devices("p03-l01");
        assertThat(list).anyMatch(d->d.name().equals("SRV1")&&d.kind().equals("server"));
    }

    @Test void catalogDevicesCannotBeRemovedAndUserDevicesDisAppearAfterDelete(){
        assertThatThrownBy(()->service.removeDevice("p03-l01","R1")).isInstanceOf(SimulationException.class);
        var snap=service.addDevice(new LabService.DeviceRequest("p03-l01","router","R9",2,null,null,null,null,null));
        assertThat(service.devices("p03-l01")).anyMatch(d->d.id().equals(snap.deviceId()));
        service.removeDevice("p03-l01",snap.deviceId());
        assertThat(service.devices("p03-l01")).noneMatch(d->d.id().equals(snap.deviceId()));
        assertThatThrownBy(()->service.snapshot("p03-l01",snap.deviceId())).isInstanceOf(IllegalArgumentException.class);
    }
}
