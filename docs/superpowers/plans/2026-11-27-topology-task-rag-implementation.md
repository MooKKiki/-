# 拓扑任务图混合 RAG 落地实施计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 将方案 A 落地为可运行的关卡范围检索、可选本地向量召回和确定性命令顺序校验。

**Architecture:** 离线脚本发布结构化 levels/topology/tasks/command-specs/chunks/vectors/manifest；后端 `KnowledgeCatalog` 只读取 manifest 指定且哈希匹配的发布物。`SimulationRetriever` 在 level/device/review 硬过滤后并行概念上执行 command、BM25、entity、vector 四路召回，以 RRF 融合并按证据预算返回；`CommandOrderValidator` 独立根据 command spec 和会话已完成动作返回 ORDER_ERROR，RAG 只提供解释证据。

**Tech Stack:** Java 21 records/collections, Spring Boot 3.5.8, Jackson, JUnit 5/AssertJ, Python 3 标准库离线构建。

---

### Task 1: 扩展发布 schema 与离线构建物

**Files:**
- Modify: `scripts/build_knowledge.py`
- Modify: `backend/src/main/resources/knowledge/v1/levels.json`
- Modify: `backend/src/main/resources/knowledge/v1/chunks.jsonl`
- Modify: `backend/src/main/resources/knowledge/v1/steps.jsonl`
- Create: `backend/src/main/resources/knowledge/v1/topology.jsonl`
- Create: `backend/src/main/resources/knowledge/v1/tasks.jsonl`
- Create: `backend/src/main/resources/knowledge/v1/command-specs.jsonl`
- Create: `backend/src/main/resources/knowledge/v1/vectors.jsonl`
- Modify: `backend/src/main/resources/knowledge/v1/manifest.json`
- Test: `scripts/test_build_knowledge.py`

- [x] **Step 1: Write failing schema checks** for required level fields, topology/task/spec records, vector dimensions and manifest files.
- [x] **Step 2: Run `python scripts/test_build_knowledge.py` and verify failure** because new records/files are absent.
- [x] **Step 3: Implement minimal publisher extension**. Preserve existing Markdown extraction and add topology/task/spec defaults plus deterministic hashed pseudo-embeddings for local development; include embedding model, dimension and template metadata in manifest. Pseudo vectors are explicitly marked `provider=local-hash-v1` so production can replace them without changing runtime interfaces.
- [x] **Step 4: Run script tests and `python scripts/build_knowledge.py --check`**; expected all pass and release is current.

### Task 2: Add catalog records, vector store abstraction and strict loading

**Files:**
- Modify: `backend/src/main/java/com/hmlab/ensp/workbench/KnowledgeCatalog.java`
- Create: `backend/src/main/java/com/hmlab/ensp/workbench/VectorStore.java`
- Create: `backend/src/main/java/com/hmlab/ensp/workbench/LocalVectorStore.java`
- Test: `backend/src/test/java/com/hmlab/ensp/workbench/KnowledgeCatalogTest.java`

- [x] **Step 1: Write failing tests** for loading topology/tasks/specs/vectors, manifest metadata, level passable, and cosine lookup.
- [x] **Step 2: Run targeted Maven tests and verify failure** from missing records/files.
- [x] **Step 3: Implement records and loaders**. Keep old fields source-compatible, make vector loading optional only when manifest omits vectors, validate vector dimension and finite values, and expose `vectorStore()` plus structured collections.
- [x] **Step 4: Run targeted tests and confirm pass.**

### Task 3: Implement four-way RRF retrieval

**Files:**
- Modify: `backend/src/main/java/com/hmlab/ensp/simulation/SimulationRetriever.java`
- Test: `backend/src/test/java/com/hmlab/ensp/simulation/SimulationRetrieverTest.java`

- [x] **Step 1: Write failing tests** for vector semantic recall, hard level filtering, conflict exclusion without fallback, RRF evidence cap and vector-unavailable lexical fallback.
- [x] **Step 2: Run targeted tests and verify failure.**
- [x] **Step 3: Implement `VectorStore` query, command/BM25/entity ranked lists and RRF (`k=60`)** after one shared hard-filter pass; retain block expansion and evidence budget. Remove conflict fallback and keep passable out of ordinary evidence filtering.
- [x] **Step 4: Run targeted tests and confirm pass.**

### Task 4: Add deterministic command order validation

**Files:**
- Create: `backend/src/main/java/com/hmlab/ensp/simulation/CommandOrderValidator.java`
- Test: `backend/src/test/java/com/hmlab/ensp/simulation/CommandOrderValidatorTest.java`

- [x] **Step 1: Write failing tests** for A accepted, B before A returns ORDER_ERROR with unchanged revision, unknown command, view error, and idempotent completed action.
- [x] **Step 2: Run targeted tests and verify failure.**
- [x] **Step 3: Implement pure validator records and state transition**. It parses exact command specs, checks required view and prerequisite IDs, and never mutates state on rejection.
- [x] **Step 4: Run targeted tests and confirm pass.**

### Task 5: Integrate configuration and verify full release

**Files:**
- Modify: `backend/src/main/resources/application.yml`
- Modify: `README.md`
- Modify: `docs/superpowers/specs/2026-11-27-拓扑任务图混合RAG设计.md`

- [x] **Step 1: Add configuration for knowledge version, vector enablement and top-k without changing defaults.**
- [x] **Step 2: Document local vector file versus future pgvector/Qdrant migration.**
- [x] **Step 3: Run `mvn test`, `python scripts/build_knowledge.py --check`, and `git diff --check`.**
- [x] **Step 4: Review only task-related diff and report exact verification evidence.**

## 落地记录（2026-11-27）

验证证据：`mvn test` 35/35 通过（GatewayControllerTest 10、SessionStoreTest 4、CommandOrderValidatorTest 9、SimulationRetrieverTest 7、KnowledgeCatalogTest 5）；`python scripts/test_build_knowledge.py` 通过；`build_knowledge.py --check` 发布物一致（18 关卡/406 steps/389 chunks/18 拓扑/406 任务与规格/389 向量）；`git diff --check` 无空白错误。

与计划的偏差：
1. 未单独创建 `VectorStore.java` 接口，`LocalVectorStore` 直接作为可替换边界（类注释已标明 pgvector/Qdrant 迁移位）。
2. 证据单元默认 `top-k=4`（非设计目标值 6），字符预算 1500；两者及向量路开关已配置化为 `gateway.retrieval.*`。
3. 额外集成（设计 §10.2 要求）：`CommandOrderValidator` 已接入 `GatewayService.submit`，绑定 levelId 的会话跳步命令不调模型直接返回 ORDER_ERROR，模型判定非 ERROR 后才原子提交已完成动作与 revision；当前发布物 `prerequisiteIds` 全为空，门禁需人工核验登记前置后才会实际拦截。
