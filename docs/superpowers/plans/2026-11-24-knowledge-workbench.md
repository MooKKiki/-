# Knowledge Workbench Implementation Plan

> 已中止：2026-11-24 用户取消双窗口与后续命令展示。不得继续本计划的 GuideStep、双窗口 UI 和后续步骤接口。当前需求见 `../specs/2026-11-24-单终端AI设备仿真设计.md`。仅创建了本计划和抽取器测试草稿，构建器尚未实现；该测试因缺少 build_knowledge 模块失败，不是已通过的交付。

> **For agentic workers:** Use subagent-driven-development for independent modules and integrate in this workspace.

**Goal:** 发布文字知识切片，提供按教材原序的只读命令窗口，以及自由输入、状态校验和证据检索。
**Architecture:** Java knowledge 包加载版本化 JSON 发布；lab 包维护按关卡/设备隔离的类型化场景；Vue 双终端页读取步骤且只通过显式事件改变状态。确定性已支持命令保证基本视图和静态路由配置；兼容 AI 客户端用检索证据提供辅助分析，未知/未建模操作不擅自变更状态。
**Tech Stack:** Java 21 / Spring Boot 3.5，Vue 3 / TypeScript，Python 标准库离线建库。当前规模先用内存关键词排序，无额外向量服务；这是对方案中 Lucene 建议的轻量替代，保留检索接口方便替换。
**Spec:** `docs/superpowers/specs/2026-11-24-知识库整理与切片RAG设计.md`、`2026-11-24-双窗口实验命令知识库设计.md`。

## Global Constraints

- 右窗只读，所有步骤可见，不自动执行；任意输入不等于所有命令都支持。
- 图片和 archive 不入业务索引；原文不因自动抽取而成为 verified。静态路由基础配置样本单独核实；疑似错误标冲突。
- 保留当前未提交编辑，直接在本任务已有工作目录集成；不重置、提交或复制遗漏既有修改。用户已明确要求开始编码，无需再次请求方案批准。
- 运行时不进行真实网络配置，无凭据时仍可浏览和使用明确标注的本地已支持命令；AI 结果不能绕过状态校验。

## Shared Interfaces

`KnowledgeTypes` records in `com.hmlab.ensp.knowledge`:
- `Device(String id,String name,String kind,List<String> interfaces)` (id 是教材角色如 R1，按 levelId 隔离；name 为初始 Huawei，不提前应用 sysname)。
- `Level(String id,String title,String projectId,List<Device> devices,int stepCount,int chunkCount,List<String> issues)`。
- `Step(String id,String levelId,String deviceId,int order,String command,String raw,String requiredView,String context,String reviewStatus,String source,String chunkId)`。
- `Chunk(String id,String levelId,String deviceId,String type,String content,String reviewStatus,String source,List<String> commands,List<String> entities)`。
- `CatalogResponse(String kbVersion,List<Level> levels)`。
`KnowledgeCatalog` component methods: `String version()`, `List<Level> levels()`, `Level level(String id)`, `List<Step> steps(String levelId)`, `List<Chunk> search(String levelId,String deviceId,String query,int limit)`, `List<Chunk> evidence(String levelId,String deviceId,String query,int limit)`（evidence 仅 verified，可空）。无效 ID 抛 IllegalArgumentException，由 API 转400。JSON发布资源路径 `knowledge/v1/`，由 manifest 列出 levels.json、steps.jsonl、chunks.jsonl，含 SHA256。

HTTP contract:
- GET `/api/knowledge/levels` → CatalogResponse。
- GET `/api/knowledge/search?levelId=&deviceId=&q=` → `{kbVersion,hits:Chunk[]}`（阅读可含 unreviewed/conflict，标明状态；不等于执行依据）。
- GET `/api/lab?levelId=&deviceId=` → Snapshot。
- GET `/api/knowledge/steps?levelId=&deviceId=` → `{kbVersion,stateRevision,steps:GuideStep[]}`。
- POST `/api/lab/events` event `{requestId,expectedRevision,levelId,deviceId,type:COMMAND|CABLE|POWER,command?,portId?,enabled?,data?}`。
- Snapshot `{kbVersion,levelId,deviceId,revision,configured,model,state,lastResult}`；state `{hostname,poweredOn,view,context,vlans,ports,pendingConfirmation,configuration,routes}`；ports `{id,adminUp,cableConnected,mode,vlan,ipAddress,mask}`；routes `{destination,mask,nextHop,interfaceId}`。view USER/SYSTEM/INTERFACE/VLAN；logical interfaces 可在支持的命令中创建。
- Result `{requestId,accepted,code,output,explanation,snapshot,evidence:Chunk[]}`；snapshot.lastResult 为 `{accepted,code,explanation}`，不递归包含 snapshot。
- GuideStep `{step:Step,status,reason}`，status READY/WAITING/OTHER_DEVICE/COMPLETE/REVIEW/UNSUPPORTED。
- API错误 `{code,message}`。前端切换关卡/设备只GET，使用 generation/AbortController 防止迟到请求覆盖。

## Tasks

- [ ] 1. `scripts/build_knowledge.py` 与测试：从整理版生成切片/步骤/设备及可复现 manifest；排除回显/编辑批注；检查原文来源及审核状态；实现 knowledge Java loader/search/API 和测试。
- [ ] 2. `backend/.../lab/` 与测试：类型化多设备状态、局部命令解释器、版本冲突和请求幂等、动态步骤标记、AI 证据分析；验证显示不执行、乱序命令/改名/IP/undo/电源隔离。
- [ ] 3. `frontend/src/lab/`、双黑窗组件与 App：按关卡/设备切换、只读步骤/来源检索、命令编辑及Tab、参数状态、物理操作；验证请求竞态和补全；build。
- [ ] 4. 集成全量测试、独立代码审核、修正、重建并重启开发服务器，浏览器验证双窗/输入/只读状态及README。

## Review Focus

跨关卡同名设备隔离；只读 GET 不推进 revision；未知命令不会变更状态；不把表格回显误作命令；知识版本/迟到响应不污染当前设备。对应 Python抽取、Java状态/API、前端请求测试。

## Progress / Rulings

- 2026-11-24：用户授权实施。继续使用已有工作目录与未提交的整理成果，按文件所有权并行工作。没有部署/真实网络操作。
