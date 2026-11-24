package com.hmlab.ensp.simulation;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import static com.hmlab.ensp.simulation.SimulationTypes.*;

@RestController
@RequestMapping("/api/simulation")
public class SimulationController {
    private final SimulationService service;
    public SimulationController(SimulationService service) { this.service = service; }
    @GetMapping public SimulationService.Snapshot snapshot() { return service.snapshot(); }
    @PostMapping("/events") public Result submit(@Valid @RequestBody Event event) { return service.submit(event); }
    @ExceptionHandler(SimulationException.class)
    ResponseEntity<Map<String,String>> failure(SimulationException ex) {
        return ResponseEntity.status(ex.status()).body(Map.of("code",ex.code(),"message",ex.getMessage()));
    }
    @ExceptionHandler({MethodArgumentNotValidException.class,HttpMessageNotReadableException.class})
    ResponseEntity<Map<String,String>> invalid() {
        return ResponseEntity.badRequest().body(Map.of("code","INVALID_EVENT","message","事件格式无效，请检查字段和操作类型。"));
    }
}
