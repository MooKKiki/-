package com.hmlab.ensp.workbench;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import java.util.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.regex.Pattern;

@Component
public class KnowledgeCatalog {
    public record Device(String id,String name,String kind,List<String> interfaces) {}
    public record Level(String id,String title,String projectId,List<Device> devices,int stepCount,int chunkCount,List<String> issues) {}
    public record Chunk(String id,String levelId,String deviceId,String type,String content,String reviewStatus,String source,List<String> commands,List<String> entities) {}
    private final List<Level> levels;
    private final List<Chunk> chunks;
    private final String version;
    public KnowledgeCatalog(ObjectMapper mapper){
        try{
            var manifest=mapper.readTree(bytes("manifest.json"));version=manifest.path("version").asText();
            var fields=manifest.path("files").fields();
            while(fields.hasNext()){var f=fields.next();if(!Set.of("levels.json","steps.jsonl","chunks.jsonl").contains(f.getKey()))throw new IllegalStateException("Unexpected knowledge file");
                if(!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes(f.getKey()))).equals(f.getValue().asText()))throw new IllegalStateException("Knowledge hash mismatch");}
            levels=List.of(mapper.readValue(bytes("levels.json"),Level[].class));
            var loaded=new ArrayList<Chunk>();for(var line:new String(bytes("chunks.jsonl"),StandardCharsets.UTF_8).split("\n"))if(!line.isBlank())loaded.add(mapper.readValue(line,Chunk.class));chunks=List.copyOf(loaded);
        }catch(Exception ex){throw new IllegalStateException("Cannot load verified knowledge release files",ex);}
    }
    private byte[] bytes(String file)throws java.io.IOException{try(var input=getClass().getResourceAsStream("/knowledge/v1/"+file)){if(input==null)throw new java.io.IOException("Missing knowledge release");return input.readAllBytes();}}
    public String version(){return version;}
    public List<Level> levels(){return levels;}
    public Level level(String id){return levels.stream().filter(l->l.id().equals(id)).findFirst().orElseThrow(()->new IllegalArgumentException("实验不存在。"));}
    public Device device(String level,String id){return level(level).devices().stream().filter(d->d.id().equals(id)).findFirst().orElseThrow(()->new IllegalArgumentException("当前实验中没有该设备。"));}
    private Set<String> terms(String value){var terms=new HashSet<String>();var m=Pattern.compile("[a-z0-9]+(?:[./-][a-z0-9]+)*|[\\p{IsHan}]{1,2}").matcher(value.toLowerCase(Locale.ROOT));while(m.find())terms.add(m.group());return terms;}
    public List<Chunk> search(String level,String device,String query,boolean verifiedOnly){
        device(level,device);if(query==null||query.isBlank())return List.of();if(query.length()>2000)throw new IllegalArgumentException("检索文字过长。");
        var tokens=terms(query);if(tokens.isEmpty())return List.of();
        record Scored(Chunk chunk,long score){}
        return chunks.stream().filter(c->c.levelId().equals(level)&&(c.deviceId().isEmpty()||c.deviceId().equals(device)))
            .filter(c->!verifiedOnly||c.reviewStatus().equals("verified"))
            .map(c->{var ct=terms(c.content());long score=tokens.stream().filter(ct::contains).count();if(c.commands().stream().anyMatch(cmd->cmd.equalsIgnoreCase(query.trim())))score+=20;return new Scored(c,score);})
            .filter(c->c.score()>0).sorted(Comparator.comparingLong(Scored::score).reversed().thenComparing(c->c.chunk().id()))
            .limit(6).map(Scored::chunk).toList();
    }
}
