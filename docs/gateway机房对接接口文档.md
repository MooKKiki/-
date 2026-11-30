# 大模型中间层（gateway）机房对接接口文档

版本：2026-11-27 ｜ 适用后端：`com.hmlab.ensp.gateway` ｜ 面向读者：虚拟设备机房（eNSP 客户端）开发方

## 1. 定位与总体流程

本服务是"虚拟设备机房 ↔ 大模型"的中间层。机房负责设备摆放、接线、终端渲染等本地交互；
本服务负责把场景与命令交给大模型分析，返回回显、提示符与合法性判定。命令的**回显与判定完全由
大模型生成**，本服务不维护设备配置状态；实验步骤顺序在绑定关卡时由服务端确定性校验（见 §5.3）。

真实使用流程与调用时序：

```
学生选关卡、点击进入            （机房本地，无接口调用）
学生选设备、摆放、接线、配置      （机房本地，无接口调用）
—— 学生打开终端开始实验 ——
POST /api/gateway/sessions      机房提交场景快照（levelId + 设备清单 + 接线）→ sessionId
POST /api/gateway/sessions/{id}/commands   每输入一行命令调用一次 → 回显/提示符/判定
  （循环）
POST /api/gateway/sessions/{id}/scene      学生中途增删设备/改接线时推送新场景（可选，见 §4.4）
DELETE /api/gateway/sessions/{id}          实验结束或换场景时清理
```

注意：服务端采用**快照式上下文**，每轮命令都会随附当前拓扑快照供模型判定。学生中途增删设备或
改动连线时，可选地调用 `POST /sessions/{id}/scene` 推送新场景，下一次 `commands` 即按新拓扑判定；
不调用则场景保持创建时的快照不变。

## 2. 通用约定

| 项 | 约定 |
|---|---|
| Base URL | `http://<服务器>:8080/api/gateway` |
| 编码与格式 | 请求与响应均为 `Content-Type: application/json; charset=UTF-8` |
| 鉴权 | 当前免登录（机房内网直连）；后续加鉴权会另行通知 |
| 会话存储 | 内存态。服务重启即清空；空闲超过 2 小时的会话自动回收 |
| deviceId 大小写 | 不敏感（`sw1` 与 `SW1` 等价） |
| 错误响应格式 | 统一 `{"code": "...", "message": "..."}`，HTTP 状态码见各接口 |

## 3. 接口零：关卡列表（选关下拉数据源）

`GET /api/gateway/levels`

学生选关卡时机房展示下拉列表用，数据与知识库发布物（RAG/顺序校验）同源。

响应 HTTP 200：

```json
[
  { "id": "p01-l01", "title": " VLAN 的创建与删除", "projectId": "p01" },
  { "id": "p03-l01", "title": "VLAN 间路由实验（单臂路由）", "projectId": "p03" }
]
```

| 字段 | 说明 |
|---|---|
| `id` | 关卡编号，创建会话时作为 `levelId` 传入 |
| `title` | 关卡标题，直接用于下拉展示 |
| `projectId` | 所属实验项目；多个项目下关卡标题可能重名，下拉建议按此分组 |

## 4. 接口一：初始化会话

`POST /api/gateway/sessions`

学生打开终端、开始实验前调用。服务端把场景发给大模型做一次"场景复述"，并将场景固定为该会话上下文。

### 3.1 请求参数

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `scene` | string | 二选一 | 实验名称，如 `"VLAN 间路由实验"`；**自由描述模式**下可整段写场景文字（设备、IP、接线用自然语言描述），此时 `devices` 可传空数组 |
| `levelId` | string | **强烈建议** | 关卡编号，如 `"p03-l01"`。决定 RAG 教材证据召回与步骤顺序校验是否生效；留空则两者都关闭，模型只凭场景和对话历史判定 |
| `devices` | array | 二选一 | 设备清单。`scene` 描述与 `devices` 至少其一非空，否则返回 400 `INVALID_SCENE` |
| `devices[].id` | string | 是 | 设备标识，后续提交命令时使用。建议与教材一致（如 `S1`、`R1`、`PC1`）；不一致时顺序校验会自动回退到关卡级注册表，但模型判定依赖名称/类型语义。自由描述模式（`devices` 为空）下不校验 deviceId，命令里的设备名原样交给模型 |
| `devices[].name` | string | 否 | 显示名/型号，如 `"S5700"`，会注入提示词帮助模型识别设备种类 |
| `devices[].type` | string | 是 | `SWITCH`（交换机）/ `ROUTER`（路由器）/ `PC`（终端） |
| `devices[].interfaces` | string[] | 否 | 接口列表，如 `["GigabitEthernet0/0/1"]`。华为设备请写全称，模型按厂商风格回显 |
| `devices[].ip` / `mask` / `gateway` | string | PC 建议 | PC 的初始 IP/掩码/网关，如 `"192.168.1.10"`、`"255.255.255.0"`、`"192.168.1.1"` |
| `links` | array | 否 | 接线清单（机房画布上的连线） |
| `links[].aDevice` / `aInterface` | string | 是 | 连线 A 端设备与接口 |
| `links[].bDevice` / `bInterface` | string | 是 | 连线 B 端设备与接口 |

### 3.2 请求示例

```json
{
  "scene": "VLAN 间路由实验",
  "levelId": "p03-l01",
  "devices": [
    { "id": "S1", "name": "S5700", "type": "SWITCH",
      "interfaces": ["GigabitEthernet0/0/1", "GigabitEthernet0/0/2", "GigabitEthernet0/0/3"] },
    { "id": "R1", "name": "AR1", "type": "ROUTER",
      "interfaces": ["GigabitEthernet0/0/0", "GigabitEthernet0/0/1"] },
    { "id": "PC1", "type": "PC", "interfaces": ["Ethernet0"],
      "ip": "192.168.1.10", "mask": "255.255.255.0", "gateway": "192.168.1.1" }
  ],
  "links": [
    { "aDevice": "PC1", "aInterface": "Ethernet0", "bDevice": "S1", "bInterface": "GigabitEthernet0/0/1" },
    { "aDevice": "S1", "aInterface": "GigabitEthernet0/0/3", "bDevice": "R1", "bInterface": "GigabitEthernet0/0/0" }
  ]
}
```

### 3.3 响应

HTTP 200：

```json
{ "sessionId": "cc3f6330-....-....", "ack": "**场景复述：VLAN 间路由实验**\n\n**设备共 3 台：**\n..." }
```

| 字段 | 说明 |
|---|---|
| `sessionId` | UUID 字符串。**机房必须保存**，后续所有调用携带；每个学生会话独立一个 |
| `ack` | 大模型对拓扑的 Markdown 复述，联调自检用；生产界面可不展示 |

错误：

| HTTP | code | 原因 |
|---|---|---|
| 400 | `INVALID_SCENE` | `scene` 描述与 `devices` 均为空；或设备缺 `id`/`type`、id 重复、接线引用不存在的设备 |
| 400 | `INVALID_REQUEST` | JSON 字段类型不合法 |

### 4.4 运行期更新场景（拓扑变更）

`POST /api/gateway/sessions/{sessionId}/scene`

学生在机房画布上增删设备或改动接线后调用，用新场景**整体替换**该会话的场景快照（请求体与
`POST /sessions` 完全一致）。下一次 `commands` 的拓扑快照即反映新场景，新增设备可被 `deviceId` 引用。

- 请求体：同 §4「初始化会话」的 `scene`/`levelId`/`devices`/`links`，校验规则一致。
- 响应 HTTP 200：`{ "status": "updated" }`。
- 错误：会话不存在 410 `SESSION_GONE`；场景非法 400 `INVALID_SCENE`。
- 语义为**全量替换**而非增量：请推送变更后的完整设备/接线清单。已执行的配置进度（每设备已完成动作）不受影响。

## 5. 接口二：提交命令（核心调用）

`POST /api/gateway/sessions/{sessionId}/commands`

学生在某台设备的 eNSP 交互窗口每敲一行命令（回车）调用一次。

### 4.1 请求参数

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `deviceId` | string | 是 | 命令发往的设备，必须是创建会话时 `devices[].id` 之一 |
| `command` | string | 是 | 用户输入的一行命令原文，如 `"ip route-static 192.168.2.0 255.255.255.0 192.168.1.1"`。不要预先过滤 |

### 4.2 响应

HTTP 200：

```json
{
  "output": "Info: The static route was added.",
  "prompt": "[R1]",
  "judgement": { "verdict": "OK", "reason": "" }
}
```

| 字段 | 说明 |
|---|---|
| `output` | 终端回显正文，`\n` 分隔多行；**不含命令本身**（终端已本地回显），**不含提示符**。可能为空串（如 `system-view` 成功时无回显） |
| `prompt` | 命令生效后的新提示符（如 `<R1>`、`[R1]`、`[R1-GigabitEthernet0/0/1]`），机房据此更新该设备终端。PC 设备可能为空串，此时保持原提示符 |
| `judgement.verdict` | 判定枚举：`OK` / `ERROR` / `ORDER_ERROR`，见 §6 |
| `judgement.reason` | 判定理由文本；`OK` 时通常为空，非 `OK` 时可直接展示给学生 |
| `evidence` | array，本次 **RAG 召回并注入给模型的教材 chunk 明细**（按相关性降序，最多 top-k=4 块）；未绑关卡、被顺序门禁拦截或无命中时为空数组 |
| `evidence[].id` | chunk 编号，如 `p03-l01-c0083`，可回链知识库定位原文 |
| `evidence[].score` | RRF 融合分（越大越相关，典型范围 0.01～0.08） |
| `evidence[].type` | 内容类型：`configuration`/`verification`/`principle` 等 |
| `evidence[].reviewStatus` | 审核状态：`verified`/`draft` |
| `evidence[].source` | 知识库来源定位（行号/原文表/正文块） |
| `evidence[].content` | 扩块后注入给模型的完整教材原文（≤1500 字符预算内） |

### 4.3 错误

| HTTP | code | 机房处理建议 |
|---|---|---|
| 404 | `SESSION_NOT_FOUND` | 会话不存在/已过期/服务重启过。提示重新进入实验（重建会话） |
| 400 | `INVALID_REQUEST` | `deviceId` 或 `command` 缺失 |
| 400 | `UNKNOWN_DEVICE` | 设备不在场景，检查 deviceId 与创建会话时是否一致（仅结构化 `devices` 非空时会出现；自由描述模式不校验） |

### 5.4 输出契约：终端只呈现回显与错误
模型返回的原始文本含三部分：命令回显 + 提示符行（如 `<R1>`/`[R1]`）+ 末行 `[JUDGEMENT] ...`。
服务端已拆分为 `output`/`prompt`/`judgement` 三个字段：**面向学生的终端只应渲染 `output`**（命令回显，
错误命令的 `output` 即设备风格错误文案）。`prompt` 用于更新终端标题、`judgement`/`evidence` 为内部
与调试信息，**不应直接输出给学生**。

### 5.5 调试流式端点（仅联调，非生产）

`POST /api/gateway/sessions/{sessionId}/commands/stream`（`text/event-stream`，SSE）

与 `/commands` 同一条链路，但把模型输出逐段推送，供 `gateway.html` 调试控制台边生成边显示。
事件：`meta`（{evidence, ragMs}）、`token`（{t} 原始增量）、`done`（{output,prompt,judgement,evidence,modelMs,contextCount,raw}）、`error`（{code,message}）。
**机房生产不要调用此端**（仍用 §5 非流式 `/commands`）；流式原始 `token` 含尾部提示符/`[JUDGEMENT]`，
由调试前端渲染时剔除，不影响生产输出。

## 6. 判定语义与服务端行为（机房必读）

### 6.1 `OK`
命令被模型接受，`output`/`prompt` 可直接渲染。

### 6.2 `ERROR`
命令错误（语法错误、视图不对、参数非法、连通性失败等）。`output` 是设备风格的错误回显
（如 `Error: Unrecognized command found at '^' position.`），`prompt` 一般不变。

### 6.3 `ORDER_ERROR`（步骤顺序拦截）
仅当会话绑定了 `levelId` 且服务端 `gateway.order-validation=true`（默认开）时可能出现：
命令**精确命中教材命令注册表**、但该步骤的前置教材步骤未完成。特点：

- 该次调用**不请求大模型**（零延迟、零成本），`output` 为固定拒绝文案并列出缺少的前置与可先执行的动作；
- 会话历史与步骤进度**不推进**——学生补齐前置命令后重试同一命令即可通过；
- 机房按 `ERROR` 同样渲染即可，`reason` 可直接展示。

### 6.4 模型记忆（快照式）
服务端每轮命令都会随附一段【当前拓扑快照】（当前设备清单、每台设备最新提示符/视图、已确立的
配置动作、物理接线）并附上最近几轮原始命令与回显，模型以此为准保持配置一致，因此“记得”之前
配过的 VLAN、IP、路由。机房无需重复发送历史；若拓扑中途变化，调 §4.4 的 `/scene` 推送新场景即可。

## 7. 接口三：结束会话

`DELETE /api/gateway/sessions/{sessionId}`

学生退出实验、更换关卡或机房重建场景前调用。

- HTTP 200 `{"status": "deleted"}`：成功（幂等性注意：重复删除返回 410）。
- HTTP 410 `SESSION_GONE`：会话已不存在或已过期，可忽略。

## 8. 服务端配置项（对接方了解即可）

| 配置键 | 默认 | 作用 |
|---|---|---|
| `gateway.order-validation` | `true` | 关闭后不再产生 `ORDER_ERROR`，全部交给模型判定 |
| `gateway.retrieval.vector-enabled` | `true` | RAG 语义向量召回开关；异常时自动降级为纯词法召回 |
| `gateway.retrieval.top-k` | `4` | 每条命令注入的最大教材证据块数 |
| `gateway.retrieval.char-budget` | `1500` | 证据注入字符预算 |

## 9. 联调检查清单

1. `levelId` 是否传入——不传则教材证据召回与顺序校验均不生效（服务端日志无 `[RAG证据]` 行即可判定）；可先用 `GET /levels` 拿到合法关卡号。
2. `devices[].id` 建议与教材设备一致（`S1`/`R1`/`PC1`），否则模型提示符与回显中的设备名可能与机房画布不一致。
3. 每次命令响应都要用 `prompt` 更新终端提示符；`prompt` 为空串时保持原样。
4. 404 `SESSION_NOT_FOUND` 的恢复路径只有一个：重新 `POST /sessions` 建新会话。
5. 并发压测口径：单实例 MVP 约 50-100 并发命令；更高并发需机房侧排队限流或等服务端横向扩容。
6. 联调期可用内置页面人工模拟机房调用：`http://<服务器>:8080/gateway.html`。

## 10. curl 快速示例

```bash
# 1. 建会话
curl -X POST http://localhost:8080/api/gateway/sessions \
  -H "Content-Type: application/json" \
  -d '{"scene":"VLAN 间路由实验","levelId":"p03-l01","devices":[{"id":"R1","type":"ROUTER","interfaces":["GigabitEthernet0/0/1"]}],"links":[]}'
# => {"sessionId":"xxxx","ack":"..."}

# 2. 提交命令
curl -X POST http://localhost:8080/api/gateway/sessions/xxxx/commands \
  -H "Content-Type: application/json" \
  -d '{"deviceId":"R1","command":"system-view"}'
# => {"output":"","prompt":"[R1]","judgement":{"verdict":"OK","reason":""}}

# 3. 结束会话
curl -X DELETE http://localhost:8080/api/gateway/sessions/xxxx
```
