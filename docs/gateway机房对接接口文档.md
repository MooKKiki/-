# 大模型中间层（gateway）机房对接接口文档

版本：2026-12-01 ｜ 适用后端：`com.hmlab.ensp.gateway` ｜ 面向读者：虚拟设备机房（eNSP 客户端）开发方

## 1. 快速接入

本服务是“虚拟设备机房 ↔ 大模型”的中间层。机房负责设备摆放、接线、终端渲染等本地交互；
本服务负责把场景与命令交给大模型分析，返回回显、提示符与合法性判定。命令的**回显与判定完全由
大模型生成**，本服务不维护设备配置状态；实验步骤顺序在绑定关卡时由服务端确定性校验（见 §5.3）。

### 1.1 最小调用闭环

1. 学生选关卡、点击进入（机房本地，无接口调用）。
2. 学生选设备、摆放、接线、配置（机房本地，无接口调用）。
3. `POST /api/gateway/sessions`：学生打开终端开始实验前，提交场景快照（`levelId` + 设备清单 + 接线）→ `sessionId`。
4. 循环：每输入一行命令调用 `POST /api/gateway/sessions/{id}/commands` → 回显/提示符/判定；按 Tab 时调用 `GET /api/gateway/sessions/{id}/completions`（可选，见 §3.4）。
5. 运行期拓扑有变化时：
   - `POST /api/gateway/sessions/{id}/topology`：增删设备/接线时推送增量变更（推荐，见 §3.5）
   - ~~`POST /api/gateway/sessions/{id}/scene`：整体替换场景（可选，见 §3.6）~~
6. `DELETE /api/gateway/sessions/{id}`：实验结束或换场景时清理。

服务端采用**快照式上下文**，每轮命令都会随附当前拓扑快照供模型判定。学生中途增删设备或
改动连线时，调用 `/topology`（增量）或 `/scene`（全量），下一次 `/commands` 即按新拓扑判定；
不调用则场景保持上一次推送的快照不变。

### 1.2 接口总表

| # | 方法 | 路径 | 作用 | 必要性 |
|---|---|---|---|---|
| 1 | GET | `/levels` | 选关下拉数据源（id/title/projectId） | 建会话前 |
| 2 | POST | `/sessions` | 初始化会话，提交场景快照，返回 sessionId | 必需 |
| 3 | POST | `/sessions/{id}/commands` | 提交一行命令，返回回显/提示符/判定 | 核心 |
| 4 | GET | `/sessions/{id}/completions` | Tab 补全候选，只读不调模型 | 可选 |
| 5 | POST | `/sessions/{id}/topology` | 增量拓扑变更（增删设备/接线/改配置） | 按需 |
| 6 | POST | `/sessions/{id}/scene` | 全量替换场景 | 按需 |
| 7 | DELETE | `/sessions/{id}` | 结束会话 | 按需 |
| 8 | POST | `/sessions/{id}/commands/stream` | 流式命令，仅联调 | 非生产 |

## 2. 通用约定

| 项 | 约定 |
|---|---|
| Base URL | `http://<服务器>:8080/api/gateway` |
| 编码与格式 | 请求与响应均为 `Content-Type: application/json; charset=UTF-8` |
| 鉴权 | 当前免登录（机房内网直连）；后续加鉴权会另行通知 |
| 会话存储 | 内存态 + SQLite 快照，服务重启可恢复空闲 2 小时内的会话；空闲超过 2 小时的会话自动回收 |
| deviceId 大小写 | 不敏感（`sw1` 与 `SW1` 等价） |
| 错误响应格式 | 统一 `{"code": "...", "message": "..."}`，HTTP 状态码见各接口 |

## 3. 接口参考（按调用顺序）

### 3.1 关卡列表

`GET /api/gateway/levels`

学生选关卡时机房展示下拉列表用，数据与知识库发布物（RAG/顺序校验）同源。

响应 HTTP 200：

```json
[
  { "id": "p01-l01", "title": "关卡一  配置网络设备基础参数", "projectId": "p01" },
  { "id": "p03-l01", "title": "关卡一  运用静态路由实现分支网络互联", "projectId": "p03" }
]
```

| 字段 | 说明 |
|---|---|
| `id` | 关卡编号，创建会话时作为 `levelId` 传入 |
| `title` | 关卡标题，直接用于下拉展示 |
| `projectId` | 所属实验项目；多个项目下关卡标题可能重名，下拉建议按此分组 |

### 3.2 初始化会话

`POST /api/gateway/sessions`

学生打开终端、开始实验前调用。服务端把场景发给大模型做一次“场景复述”，并将场景固定为该会话上下文。

#### 3.2.1 请求参数

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `scene` | string | 二选一 | 实验名称，如 `"VLAN 间路由实验"`；**自由描述模式**下可整段写场景文字（设备、IP、接线用自然语言描述），此时 `devices` 可传空数组 |
| `levelId` | string | **强烈建议** | 关卡编号，如 `"p03-l01"`。决定 RAG 教材证据召回与步骤顺序校验是否生效；留空则两者都关闭，模型只凭场景和对话历史判定 |
| `devices` | array | 二选一 | 设备清单。`scene` 描述与 `devices` 至少其一非空，否则返回 400 `INVALID_SCENE` |
| `devices[].id` | string | 是 | 设备标识，后续提交命令时使用。建议与教材一致（如 `S1`、`R1`、`PC1`）；不一致时顺序校验会自动回退到关卡级注册表，但模型判定依赖名称/类型语义。自由描述模式（`devices` 为空）下不校验 deviceId，命令里的设备名原样交给模型 |
| `devices[].name` | string | 否 | 显示名/型号，如 `"S5700"`，会注入提示词帮助模型识别设备种类 |
| `devices[].type` | string | 是 | `SWITCH`（交换机）/ `ROUTER`（路由器）/ `PC`（终端）/ `SERVER`（服务器） |
| `devices[].interfaces` | string[] | 否 | 接口清单（只含接口名），如 `["GigabitEthernet0/0/1"]`。华为设备请写全称，模型按厂商风格回显 |
| `devices[].interfaceConfigs` | array | 否 | 接口级初始配置，用于路由器/交换机的多接口 IP、VLAN、接口 MAC |
| `devices[].interfaceConfigs[].name` | string | 是 | 接口名，如 `"GigabitEthernet0/0/1"`；同一设备内不可重复 |
| `devices[].interfaceConfigs[].ip` / `mask` | string | 否 | 该接口的三层地址，如 `"192.168.1.254"` / `"255.255.255.0"` |
| `devices[].interfaceConfigs[].mac` | string | 否 | 该接口 MAC |
| `devices[].interfaceConfigs[].vlan` | number | 否 | access VLAN，如 `10` |
| `devices[].interfaceConfigs[].mode` | string | 否 | `access` / `trunk` |
| `devices[].ip` / `mask` / `gateway` | string | PC 建议 | 主机级 IP/掩码/网关，如 `"192.168.1.10"`、`"255.255.255.0"`、`"192.168.1.1"` |
| `devices[].mac` | string | 否 | 主机 MAC（PC/服务器），端口安全实验用，如 `"5489-98e3-1e45"` |
| `devices[].dns` | string | 否 | PC/服务器 DNS |
| `devices[].hostname` | string | 否 | 主机名/计算机名 |
| `devices[].services` | string[] | 否 | 服务器提供的服务，如 `["HTTP","DNS"]` |
| `links` | array | 否 | 接线清单（机房画布上的连线） |
| `links[].aDevice` / `aInterface` | string | 是 | 连线 A 端设备与接口 |
| `links[].bDevice` / `bInterface` | string | 是 | 连线 B 端设备与接口 |

> `devices[].interfaces` 只用于接口名清单与补全；接口的 IP/VLAN/MAC 等初始配置放 `interfaceConfigs`。

#### 3.2.2 请求示例

```json
{
  "scene": "VLAN 间路由实验",
  "levelId": "p03-l01",
  "devices": [
    { "id": "S1", "name": "S5700", "type": "SWITCH",
      "interfaces": ["GigabitEthernet0/0/1", "GigabitEthernet0/0/2", "GigabitEthernet0/0/3"],
      "interfaceConfigs": [
        { "name": "GigabitEthernet0/0/1", "vlan": 10, "mode": "access" },
        { "name": "GigabitEthernet0/0/3", "mode": "trunk" }] },
    { "id": "R1", "name": "AR1", "type": "ROUTER",
      "interfaces": ["GigabitEthernet0/0/0", "GigabitEthernet0/0/1"],
      "interfaceConfigs": [
        { "name": "GigabitEthernet0/0/0", "ip": "192.168.1.1", "mask": "255.255.255.0" },
        { "name": "GigabitEthernet0/0/1", "ip": "10.1.12.1", "mask": "255.255.255.0" }] },
    { "id": "PC1", "type": "PC", "interfaces": ["Ethernet0"],
      "ip": "192.168.1.10", "mask": "255.255.255.0", "gateway": "192.168.1.1",
      "mac": "5489-98e3-1e45", "dns": "192.168.1.1", "hostname": "PC-1" }
  ],
  "links": [
    { "aDevice": "PC1", "aInterface": "Ethernet0", "bDevice": "S1", "bInterface": "GigabitEthernet0/0/1" },
    { "aDevice": "S1", "aInterface": "GigabitEthernet0/0/3", "bDevice": "R1", "bInterface": "GigabitEthernet0/0/0" }
  ]
}
```

#### 3.2.3 响应

HTTP 200：

```json
{ "sessionId": "cc3f6330-....-....", "ack": "**场景复述：VLAN 间路由实验**\n\n**设备共 3 台：**\n..." }
```

| 字段 | 说明 |
|---|---|
| `sessionId` | UUID 字符串。**机房必须保存**，后续所有调用携带；每个学生会话独立一个 |
| `ack` | 大模型对拓扑的 Markdown 复述，联调自检用；生产界面可不展示 |

#### 3.2.4 错误

| HTTP | code | 原因 |
|---|---|---|
| 400 | `INVALID_SCENE` | `scene` 描述与 `devices` 均为空；或设备缺 `id`/`type`、id 重复、接线引用不存在的设备、接口配置缺接口名或重复 |
| 400 | `INVALID_REQUEST` | JSON 字段类型不合法 |

### 3.3 提交命令

`POST /api/gateway/sessions/{sessionId}/commands`

学生在某台设备的 eNSP 交互窗口每敲一行命令（回车）调用一次。

#### 3.3.1 请求参数

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `deviceId` | string | 是 | 命令发往的设备，必须是创建会话时 `devices[].id` 之一 |
| `command` | string | 是 | 用户输入的一行命令原文，如 `"ip route-static 192.168.2.0 255.255.255.0 192.168.1.1"`。不要预先过滤 |

#### 3.3.2 响应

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
| `judgement.verdict` | 判定枚举：`OK` / `ERROR` / `ORDER_ERROR`，见 §5 |
| `judgement.reason` | 判定理由文本；`OK` 时通常为空，非 `OK` 时可直接展示给学生 |
| `evidence[].content` | 扩块后注入给模型的教材原文（单块扩块上限 300 字符；全部证据合计预算 700 字符，默认最多 3 块） |

#### 3.3.3 输出契约：终端只呈现回显与错误

模型返回的原始文本含三部分：命令回显 + 提示符行（如 `<R1>`/`[R1]`）+ 末行 `[JUDGEMENT] ...`。
服务端已拆分为 `output`/`prompt`/`judgement` 三个字段：**面向学生的终端只应渲染 `output`**（命令回显，
错误命令的 `output` 即设备风格错误文案）。`prompt` 用于更新终端标题、`judgement`/`evidence` 为内部
与调试信息，**不应直接输出给学生**。

#### 3.3.4 错误

| HTTP | code | 机房处理建议 |
|---|---|---|
| 410 | `SESSION_GONE` | 会话不存在/已过期/重启未恢复。提示重新进入实验（重建会话） |
| 409 | `BUSY` | 同一会话上一条命令仍在处理，等返回后再发 |
| 400 | `INVALID_COMMAND` | `deviceId` 或 `command` 缺失、命令超长或含控制字符 |
| 400 | `UNKNOWN_DEVICE` | 设备不在场景，检查 deviceId 与创建会话时是否一致（仅结构化 `devices` 非空时会出现；自由描述模式不校验） |

### 3.4 Tab 补全

`GET /api/gateway/sessions/{sessionId}/completions?deviceId=S1&line=int+vlan`

学生在终端按 Tab 时调用（建议 150～300ms 防抖）：机房用返回的 `line` 写回输入框，用 `candidates`
展示候选。该接口**只读**——不请求大模型、不改变提示符与步骤进度，可高频调用，与 `gateway.html` 无关，
生产终端直接对接即可。

| 参数 | 必填 | 说明 |
|---|---|---|
| `deviceId` | 是 | 当前终端所属设备（创建会话时的 `devices[].id`） |
| `line` | 否 | 当前输入行原文（光标前内容）。空串时返回当前视图全部可用命令 |

响应 HTTP 200：

```json
{ "line": "interface GigabitEthernet0/0/1 ", "candidates": ["interface GigabitEthernet0/0/1"] }
```

| 字段 | 说明 |
|---|---|
| `line` | 补全后的整行。唯一候选时已追加关键字与空格，可直接写回输入框；多个候选时为最长公共前缀；无候选时原样返回 |
| `candidates` | 当前设备当前视图下与该行前缀匹配的命令；`line` 为空时即该视图全部命令，可直接渲染候选列表 |

行为说明：

- 视图由服务端会话中该设备的最新 `prompt` 推断：`<S1>` 用户视图、`[S1]` 系统视图、`[S1-GE0/0/1]` 接口视图、`C:\>` 主机视图；
- 支持行首缩写展开：`int`→`interface`、`sys`→`system-view`、`dis`/`disp`→`display`（仅当当前视图允许该命令时改写）；
- 结构化场景下，系统视图候选会并入该设备 `interfaces` 中的真实接口名，便于直接补出完整接口；
- 错误：会话不存在/已过期 410 `SESSION_GONE`；设备不在当前场景 400 `UNKNOWN_DEVICE`；缺 `deviceId` 400 `INVALID_COMMAND`。

### 3.5 运行期增量拓扑变更（推荐）

`POST /api/gateway/sessions/{sessionId}/topology`

学生在画布上新增设备、换型号、删除设备、增删接线时，**只推变化项**，不必重传整份场景。
应用后下一条 `commands` 的拓扑快照立即反映新设备（含型号 `name`）与接线，大模型无需额外“同步”调用。

请求体（四个字段都可选，但至少给一项）：

| 字段 | 类型 | 说明 |
|---|---|---|
| `devices` | array | 按 `id` 新增或覆盖设备；同 id 即“原地换型号/类型/接口”，也可借此更新 IP/MAC/VLAN 等初始配置。字段同 §3.2.1 的 `devices[]` |
| `removeDevices` | string[] | 要删除的设备 id，其接线一并删除 |
| `links` | array | 新增接线（`aDevice/aInterface` ↔ `bDevice/bInterface`），已存在的同一条线自动去重 |
| `removeLinks` | array | 删除接线，按两端匹配（a/b 方向不敏感） |

请求示例：

```json
{
  "devices": [{ "id": "S100", "name": "S5700", "type": "SWITCH",
                "interfaces": ["GigabitEthernet0/0/1"] }],
  "links": [{ "aDevice": "S100", "aInterface": "GigabitEthernet0/0/1",
              "bDevice": "SW1", "bInterface": "GigabitEthernet0/0/3" }]
}
```

响应 HTTP 200（应用后的总数，可用于核对画布）：

```json
{ "status": "updated", "devices": 3, "links": 2 }
```

- 新增设备立即可被 `commands` 的 `deviceId` 引用；删除设备后对其下发命令返回 400 `UNKNOWN_DEVICE`。
- 同 id 覆盖时保留提示符与已执行进度；接口清单变化会把提示符重置。
- 错误：410 `SESSION_GONE`；400 `INVALID_SCENE`（无任何变更、设备缺 `id`/`type`、超过 64 台、接线引用不存在的设备）。
- 与 §3.6 全量接口二选一：机房持有完整清单用全量，按点击事件推送用增量。

### 3.6 运行期全量替换场景

`POST /api/gateway/sessions/{sessionId}/scene`

学生在机房画布上增删设备或改动接线后调用，用新场景**整体替换**该会话的场景快照（请求体与
`POST /sessions` 完全一致）。下一次 `commands` 的拓扑快照即反映新场景，新增设备可被 `deviceId` 引用。

- 请求体：同 §3.2.1 的 `scene`/`levelId`/`devices`/`links`，校验规则一致。
- 响应 HTTP 200：`{ "status": "updated" }`。
- 错误：会话不存在 410 `SESSION_GONE`；场景非法 400 `INVALID_SCENE`。
- 语义为**全量替换**而非增量：请推送变更后的完整设备/接线清单。已执行的配置进度（每设备已完成动作）不受影响。

> 何时该调、何时不该调，见 §4。

### 3.7 结束会话

`DELETE /api/gateway/sessions/{sessionId}`

学生退出实验、更换关卡或机房重建场景前调用。

- HTTP 200 `{"status": "deleted"}`：成功（幂等性注意：重复删除返回 410）。
- HTTP 410 `SESSION_GONE`：会话已不存在或已过期，可忽略。

### 3.8 调试流式端点（仅联调，非生产）

`POST /api/gateway/sessions/{sessionId}/commands/stream`（`text/event-stream`，SSE）

与 `/commands` 同一条链路，但把模型输出逐段推送，供 `gateway.html` 调试控制台边生成边显示。
事件：`meta`（{evidence, ragMs}）、`token`（{t} 原始增量）、`done`（{output,prompt,judgement,evidence,modelMs,contextCount,raw}）、`error`（{code,message}）。
**机房生产不要调用此端**（仍用 §3.3 非流式 `/commands`）；流式原始 `token` 含尾部提示符/`[JUDGEMENT]`，
由调试前端渲染时剔除，不影响生产输出。

## 4. 运行期场景更新：何时调用

**与上下文的关系**

- 两个场景接口只更新会话里保存的 `scene` 快照，**不调用模型、不产生回显或 `ack`**。
- 下一次 `POST /commands` 组装上下文时，会读取**最新**场景并拼进“拓扑快照”，因此拓扑更新对下一条命令立即生效，无需重建会话，历史对话与已执行命令进度保留。
- 创建会话返回的 `ack` 是最初拓扑的复述，场景更新后**不会重新生成**；不要用 `ack` 代表当前拓扑，最新状态以 `/topology` 响应和后续命令为准。

**需要调用**

| 场景 | 建议接口 |
|---|---|
| 学生从零搭网：每放一台设备、每连一根线 | `/topology`，只推新增项 |
| 增删设备、换型号、换接口 | `/topology`（`devices` / `removeDevices`） |
| 改接线、拔线重连 | `/topology`（`links` / `removeLinks`） |
| 改设备初始配置（PC 的 IP/MAC/DNS、接口 VLAN 等） | `/topology` 用同 `id` 覆盖 `devices` |
| 本地画布回滚、导入或断线重连后整体对账 | `/scene` 全量替换 |

**不需要调用**

- 学生只是敲命令 → `/commands`；只是 Tab 补全 → `/completions`。
- 换关卡 → 按约定结束旧会话并重新 `POST /sessions`，不要用 `/scene` 改 `levelId` 硬切，避免关卡语料与顺序进度错位。

**使用建议**

- 拖拽/连线常连续触发多次变动，建议 300ms 左右防抖，合并为一次推送。
- 场景接口不占用命令锁，尽量在上一条命令返回后再推送，避免与在途命令竞争。
- 用响应里的 `devices` / `links` 总数与画布核对；更新随会话持久化到 SQLite，重启后恢复最新场景。
- 若机房始终在建会话前准备完整场景且运行期不改动，则无需调用这两个接口。

## 5. 判定语义与服务端行为（机房必读）

### 5.1 `OK`
命令被模型接受，`output`/`prompt` 可直接渲染。

### 5.2 `ERROR`
命令错误（语法错误、视图不对、参数非法、连通性失败等）。`output` 是设备风格的错误回显
（如 `Error: Unrecognized command found at '^' position.`），`prompt` 一般不变。

### 5.3 `ORDER_ERROR`（步骤顺序拦截）
仅当会话绑定了 `levelId` 且服务端 `gateway.order-validation=true`（默认开）时可能出现：
命令**精确命中教材命令注册表**、但该步骤的前置教材步骤未完成。特点：

- 该次调用**不请求大模型**（零延迟、零成本），`output` 为固定拒绝文案并列出缺少的前置与可先执行的动作；
- 会话历史与步骤进度**不推进**——学生补齐前置命令后重试同一命令即可通过；
- 机房按 `ERROR` 同样渲染即可，`reason` 可直接展示。

### 5.4 模型记忆（快照式）
服务端每轮命令都会随附一段【当前拓扑快照】（当前设备清单、每台设备最新提示符/视图、已确立的
配置动作、物理接线）并附上最近几轮原始命令与回显，模型以此为准保持配置一致，因此“记得”之前
配过的 VLAN、IP、路由。机房无需重复发送历史；若拓扑中途变化，调 §3.6 的 `/scene` 或 §3.5 的 `/topology` 推送新场景即可。

## 6. 设备终端调用说明（机房前端对接）

按一台设备在机房里的完整生命周期，接口使用如下。

### 6.1 设备动作与接口对照

| 设备动作 | 接口 | 是否必需 |
|---|---|---|
| 点击关卡进入机房、建会话 | `POST /sessions` | 是 |
| 打开某台设备的终端窗口 | **无接口**（纯前端本地） | — |
| 在终端敲一行命令并回车 | `POST /sessions/{id}/commands` | 是（核心） |
| 按 Tab 补全 | `GET /sessions/{id}/completions` | 可选 |
| 运行中增删设备、接线、改初始配置 | `POST /sessions/{id}/topology` | 按需 |
| 运行中整体替换场景 | `POST /sessions/{id}/scene` | 按需 |
| 关闭终端窗口 | **无接口**（纯前端） | — |
| 结束整个实验 | `DELETE /sessions/{id}` | 按需 |
| 流式回显（仅联调） | `POST /sessions/{id}/commands/stream` | 可选 |

### 6.2 打开终端窗口

终端窗口由机房前端本地打开，后端不维护“窗口”概念。打开时的初始提示符按设备类型取：

- PC / 服务器：`C:\>`
- 交换机 / 路由器：`<Huawei>`

服务端没有查询提示符的接口。同一会话内重开窗口时，机房应本地缓存上一次 `commands` 返回的 `prompt`；缓存丢失时先按上述默认值显示，首条命令返回后会自动纠正。

### 6.3 输入命令

每敲一行、回车一次，调用一次 `POST /sessions/{sessionId}/commands`：

```json
{ "deviceId": "SW1", "command": "system-view" }
```

前端处理：

1. 将响应 `output` 追加到终端；
2. 用响应 `prompt` 替换当前提示符（空串表示保持原样）；
3. `judgement.verdict` 非 `OK` 时按需提示，`reason` 可直接展示；
4. `evidence` 为 RAG 证据，学生界面一般不展示。

要点：

- 同一 `sessionId` 下不同 `deviceId` 各自维护提示符与已执行进度，可同时打开多台设备终端。
- 后端自动记录每台设备提示符，机房**不需要**回传 prompt。
- 同一会话命令串行，上一条未返回就发下一条会得到 409 `BUSY`。
- 会话不存在/过期返回 410 `SESSION_GONE`，需重新建会话。
- 设备不在当前场景返回 400 `UNKNOWN_DEVICE`。
- 顺序不符返回 `judgement.verdict = ORDER_ERROR`，此时未调模型，补齐前置步骤后重发即可。

### 6.4 查看配置、ping、ipconfig

无专用接口，全部走 `commands`，例如：

- 交换机/路由器：`display current-configuration`、`display vlan`
- PC：`ipconfig`、`ping 192.168.1.1`

### 6.5 Tab 补全

直接调用 §3.4 的 `/completions`，按 150～300ms 防抖；`line` 传光标前整行，返回的 `line` 写回输入框，
`candidates` 渲染候选。不要在机房侧硬编码命令词表，否则视图切换后候选会不一致。

### 6.6 关闭窗口与结束实验

- **关闭单台设备终端窗口**：纯前端行为，不调接口；后端保留该设备提示符与进度，下次打开继续。
- **结束整个实验**：`DELETE /sessions/{id}`，返回 `{ "status": "deleted" }`；重复删除返回 410。
- 也可不显式删除，会话空闲超 2 小时会被自动回收。

### 6.7 本期不做

- **设备电源开/关、重启**：本期不实现，没有对应接口。
- **查询设备当前状态/提示符**：没有只读接口，状态只从 `commands` 响应获取。

## 7. 服务端配置项（对接方了解即可）

| 配置键 | 默认 | 作用 |
|---|---|---|
| `gateway.order-validation` | `true` | 关闭后不再产生 `ORDER_ERROR`，全部交给模型判定 |
| `gateway.retrieval.vector-enabled` | `true` | RAG 语义向量召回开关；异常时自动降级为纯词法召回 |
| `gateway.retrieval.top-k` | `3` | 每条命令注入的最大教材证据块数 |
| `gateway.retrieval.char-budget` | `700` | 证据注入合并字符预算（单块扩块上限 300 字符） |

## 8. 联调检查清单

1. `levelId` 是否传入——不传则教材证据召回与顺序校验均不生效（服务端日志无 `[RAG证据]` 行即可判定）；可先用 `GET /levels` 拿到合法关卡号。
2. `devices[].id` 建议与教材设备一致（`S1`/`R1`/`PC1`），否则模型提示符与回显中的设备名可能与机房画布不一致。
3. 每次命令响应都要用 `prompt` 更新终端提示符；`prompt` 为空串时保持原样。
4. 410 `SESSION_GONE` 的恢复路径只有一个：重新 `POST /sessions` 建新会话。
5. 并发压测口径：单实例 MVP 约 50-100 并发命令；更高并发需机房侧排队限流或等服务端横向扩容。
6. 联调期可用内置页面人工模拟机房调用：`http://<服务器>:8080/gateway.html`。
7. 终端 Tab 补全请调用 §3.4 的 `/completions`，不要在机房侧硬编码命令词表，否则视图切换后候选会不一致。

## 9. curl 快速示例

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

# 3. Tab 补全（只读，不调模型）
curl "http://localhost:8080/api/gateway/sessions/xxxx/completions?deviceId=R1&line=sys"
# => {"line":"system-view ","candidates":["system-view"]}

# 4. 结束会话
curl -X DELETE http://localhost:8080/api/gateway/sessions/xxxx
```
