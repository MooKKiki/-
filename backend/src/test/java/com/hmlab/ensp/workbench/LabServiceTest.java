package com.hmlab.ensp.workbench;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hmlab.ensp.simulation.AiProperties;
import com.hmlab.ensp.simulation.SimulationException;
import org.junit.jupiter.api.Test;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import static org.assertj.core.api.Assertions.*;
import static com.hmlab.ensp.workbench.LabTypes.*;

class LabServiceTest {
    KnowledgeCatalog catalog=new KnowledgeCatalog(new ObjectMapper());
    Event command(long rev,String text){return new Event(UUID.randomUUID(),rev,"p03-l01","R1","COMMAND",text,null,null,"");}
    @Test void onlySubmittedValidCommandInvokesAiAndScopeIsIsolated(){
        var calls=new AtomicInteger();
        var ai=new LabAiClient(new AiProperties("","","",5),new ObjectMapper()){
            public Feedback analyze(State s,Event e,Outcome p,List<KnowledgeCatalog.Chunk> chunks){calls.incrementAndGet();assertThat(chunks).allMatch(c->c.levelId().equals("p03-l01")&&(c.deviceId().isEmpty()||c.deviceId().equals("R1")));return new Feedback("test",List.of());}
        };
        var service=new LabService(catalog,new CommandEngine(),new SimpleHostEngine(),ai);
        assertThat(service.complete("p03-l01","R1",0,"sys").line()).isEqualTo("system-view ");
        assertThat(service.snapshot("p03-l01","R1").revision()).isZero();
        assertThat(service.submit(command(0,"sys")).accepted()).isFalse();assertThat(calls).hasValue(0);
        assertThat(service.submit(command(0,"syy")).snapshot().prompt()).isEqualTo("<HUAWEI>");
        var event=command(0,"system-view");var result=service.submit(event);
        assertThat(result.snapshot().prompt()).isEqualTo("[HUAWEI]");
        assertThat(service.submit(event)).isEqualTo(result);assertThat(calls).hasValue(1);
        assertThat(service.snapshot("p03-l01","R2").prompt()).isEqualTo("<HUAWEI>");
        assertThat(service.snapshot("p03-l02","R1").revision()).isZero();
        assertThatThrownBy(()->service.submit(command(0,"quit"))).isInstanceOf(SimulationException.class);
    }
    @Test void modelFailureIsAtomicAndDeduplicated(){
        var calls=new AtomicInteger();
        var ai=new LabAiClient(new AiProperties("","","",5),new ObjectMapper()){
            public Feedback analyze(State s,Event e,Outcome p,List<KnowledgeCatalog.Chunk> chunks){calls.incrementAndGet();throw new SimulationException("AI_TIMEOUT","timeout",504);}
        };
        var service=new LabService(catalog,new CommandEngine(),new SimpleHostEngine(),ai);var event=command(0,"system-view");
        assertThatThrownBy(()->service.submit(event)).isInstanceOf(SimulationException.class);
        assertThatThrownBy(()->service.submit(event)).isInstanceOf(SimulationException.class);
        assertThat(calls).hasValue(1);assertThat(service.snapshot("p03-l01","R1").revision()).isZero();
        assertThat(service.snapshot("p03-l01","R1").state().view()).isEqualTo("USER");
    }
    @Test void retrievalKeepsScopeAndReviewBoundary(){
        assertThat(catalog.levels()).hasSize(18);
        var hits=catalog.search("p03-l01","R1","ip address 192.168.1.254 255.255.255.0",true);
        assertThat(hits).isNotEmpty().allMatch(c->c.reviewStatus().equals("verified")&&c.levelId().equals("p03-l01")&&c.deviceId().equals("R1"));
        assertThat(catalog.search("p06-l02","R1","rule deny",true)).isEmpty();
        assertThat(catalog.search("p03-l01","R1","zzzzzzzz",true)).isEmpty();
    }
}
