package com.hmlab.ensp.workbench;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import com.hmlab.ensp.simulation.SimulationException;
import java.util.Map;

@RestController
@RequestMapping("/api/lab")
public class LabController {
    private final LabService service;private final KnowledgeCatalog catalog;
    public LabController(LabService service,KnowledgeCatalog catalog){this.service=service;this.catalog=catalog;}
    @GetMapping("/catalog") public Object catalog(){return Map.of("kbVersion",catalog.version(),"levels",catalog.levels());}
    @GetMapping("/devices") public Object devices(@RequestParam String levelId){return Map.of("kbVersion",catalog.version(),"devices",service.devices(levelId));}
    @PostMapping("/devices") public LabService.Snapshot addDevice(@RequestBody LabService.DeviceRequest request){return service.addDevice(request);}
    @DeleteMapping("/devices/{deviceId}") public Object removeDevice(@RequestParam String levelId,@PathVariable String deviceId){service.removeDevice(levelId,deviceId);return Map.of("ok",true);}
    @GetMapping public LabService.Snapshot snapshot(@RequestParam String levelId,@RequestParam String deviceId){return service.snapshot(levelId,deviceId);}
    @GetMapping("/completion") public LabTypes.Completion complete(@RequestParam String levelId,@RequestParam String deviceId,@RequestParam long revision,@RequestParam(defaultValue="") String line){return service.complete(levelId,deviceId,revision,line);}
    @GetMapping("/search") public Object search(@RequestParam String levelId,@RequestParam String deviceId,@RequestParam String q){return Map.of("kbVersion",catalog.version(),"hits",catalog.search(levelId,deviceId,q,false));}
    @PostMapping("/events") public LabService.Result submit(@RequestBody LabTypes.Event event){return service.submit(event);}
    @ExceptionHandler(SimulationException.class) ResponseEntity<?> failure(SimulationException ex){return ResponseEntity.status(ex.status()).body(Map.of("code",ex.code(),"message",ex.getMessage()));}
    @ExceptionHandler({IllegalArgumentException.class,HttpMessageNotReadableException.class}) ResponseEntity<?> invalid(Exception ex){return ResponseEntity.badRequest().body(Map.of("code","INVALID_EVENT","message",ex instanceof IllegalArgumentException?ex.getMessage():"请求格式无效。"));}
}
