package com.hmlab.ensp.gateway;

import com.hmlab.ensp.gateway.GatewayTypes.*;
import com.hmlab.ensp.simulation.SimulationException;
import com.hmlab.ensp.workbench.KnowledgeCatalog;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 大模型中间层对外接口，供虚拟设备机房调用：
 * GET    /api/gateway/levels                        可选关卡列表（前端下拉栏/机房选关）
 * POST   /api/gateway/sessions                      初始化场景（设备清单+接线）
 * POST   /api/gateway/sessions/{id}/commands        提交某台设备的一行命令
 * DELETE /api/gateway/sessions/{id}                 机房换场景/退出时清理
 * 该前缀不在登录拦截范围内（AuthWebConfiguration 仅拦截 /api/lab/**），MVP 免登录。
 */
@RestController
@RequestMapping("/api/gateway")
public class GatewayController {
    private final GatewayService service;
    private final KnowledgeCatalog catalog;
    public GatewayController(GatewayService service, KnowledgeCatalog catalog) {
        this.service = service; this.catalog = catalog;
    }

    /** 关卡下拉数据：来自知识库发布物 levels.json，与 RAG/顺序校验同源。 */
    @GetMapping("/levels")
    public List<Map<String, String>> levels() {
        return catalog.levels().stream()
            .map(l -> Map.of("id", l.id(), "title", l.title(), "projectId", l.projectId() == null ? "" : l.projectId()))
            .toList();
    }

    @PostMapping("/sessions")
    public SessionAck createSession(@RequestBody SceneRequest request) { return service.createSession(request); }

    @PostMapping("/sessions/{sessionId}/commands")
    public CommandResponse submit(@PathVariable UUID sessionId, @RequestBody CommandRequest request) {
        return service.submit(sessionId, request);
    }

    @DeleteMapping("/sessions/{sessionId}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable UUID sessionId) {
        return service.delete(sessionId)
            ? ResponseEntity.ok(Map.of("status", "deleted"))
            : ResponseEntity.status(410).body(Map.of("code", "SESSION_GONE", "message", "会话不存在或已过期。"));
    }

    @ExceptionHandler(SimulationException.class)
    ResponseEntity<Map<String, String>> failure(SimulationException ex) {
        return ResponseEntity.status(ex.status()).body(Map.of("code", ex.code(), "message", ex.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<Map<String, String>> invalid() {
        return ResponseEntity.badRequest().body(Map.of("code", "INVALID_REQUEST", "message", "请求格式无效，请检查字段。"));
    }
}
