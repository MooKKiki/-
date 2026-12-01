# gateway 接口说明（每个接口是干什么的）

> 适用后端：`com.hmlab.ensp.gateway` ｜ Base URL：`http://<服务器>:8080/api/gateway`
> 面向读者：虚拟设备机房（eNSP 客户端）开发方、联调人员
> 当前鉴权：免登录（机房内网直连）

## 0. 接口总览

| 接口 | 方法 | 作用 | 是否调大模型 |
|---|---|---|---|
| `/levels` | GET | 取关卡下拉列表，供机房选关 | 否 |
| `/sessions` | POST | 初始化会话：提交场景（设备 + 接线 + 关卡），建立一次实验 | 是（场景复述） |
| `/sessions/{id}/scene` | POST | 运行期更新拓扑：**全量替换**设备/接线，复用当前会话 | 否 |
| `/sessions/{id}/topology` | POST | 运行期**增量**拓扑：点击设备/换型号/增减设备与接线，逐条推送 | 否 |
| `/sessions/{id}/commands` | POST | 提交某台设备的一行命令，返回回显/提示符/判定（机房生产用） | 是 |
| `/sessions/{id}/commands/stream` | POST | 同上，但以 SSE 流式返回，**仅联调页使用** | 是 |
| `/sessions/{id}/completions` | GET | 终端 Tab 补全：按当前视图返回候选命令 | 否 |
| `/sessions/{id}` | DELETE | 结束会话（退出实验/换场景） | 否 |

一次实验的调用顺序：

```
选关（GET /levels）→ 建会话（POST /sessions）→ 循环提交命令（POST /commands）
                                    ├→ 全量改拓扑（POST /scene）
                                    ├→ 增量改拓扑（POST /topology，点击设备/换型号/接线）
                                    └→ Tab 补全（GET /completions）
实验结束/换关卡 → DELETE /sessions/{id}
```

通用约定：

- 请求与响应均为 JSON（流式端为 `text/event-stream`），错误统一为 `{"code":"...","message":"..."}`。
- `deviceId` 大小写不敏感（`sw1` 与 `SW1` 等价）。
- 会话保存在内存中，并落 SQLite 快照；服务重启后可恢复空闲 2 小时内的会话。

---

## 1. GET /levels —— 关卡列表

**干什么**：给学生选关下拉框提供数据，与知识库（RAG 教材、步骤顺序校验）同源。

**调用时机**：进入实验前，机房渲染关卡下拉列表时。

**请求参数**：无。

**响应**：

```json
[
  { "id": "p03-l01", "title": "VLAN 间路由实验（单臂路由）", "projectId": "p03" }
]
```

| 字段 | 说明 |
|---|---|
| `id` | 关卡编号，建会话时作为 `levelId` 传入 |
| `title` | 关卡标题，直接展示 |
| `projectId` | 所属实验项目，用于分组 |

---

## 2. POST /sessions —— 初始化会话

**干什么**：把机房当前场景（设备清单、接口、接线、初始 IP、关卡）交给服务端，服务端让大模型做一次“场景复述”，并生成 `sessionId`。之后所有命令都挂在这个会话下。

**调用时机**：学生打开终端、开始实验时调用一次。

**请求参数**：

| 字段 | 必填 | 说明 |
|---|---|---|
| `scene` | 二选一 | 实验名称；自由描述模式下可整段写场景文字（此时 `devices` 可为空） |
| `levelId` | 强烈建议 | 关卡编号。决定 RAG 教材证据与步骤顺序校验是否生效；留空则两者关闭 |
| `devices` | 二选一 | 设备清单，与 `scene` 至少其一非空 |
| `devices[].id` | 是 | 设备标识，后续命令的 `deviceId` 用它 |
| `devices[].type` | 是 | `SWITCH` / `ROUTER` / `PC` |
| `devices[].name` | 否 | 型号/显示名（如 `S5700`） |
| `devices[].interfaces` | 否 | 接口清单（如 `GigabitEthernet0/0/1`），请写华为全称 |
| `devices[].ip/mask/gateway` | 否 | PC 初始 IP/掩码/网关 |
| `links[]` | 否 | 接线清单：`aDevice`/`aInterface` ↔ `bDevice`/`bInterface` |

**请求示例**：

```json
{
  "scene": "VLAN 间路由实验",
  "levelId": "p03-l01",
  "devices": [
    { "id": "S1", "type": "SWITCH", "interfaces": ["GigabitEthernet0/0/1", "GigabitEthernet0/0/3"] },
    { "id": "PC1", "type": "PC", "interfaces": ["Ethernet0"],
      "ip": "192.168.1.10", "mask": "255.255.255.0", "gateway": "192.168.1.1" }
  ],
  "links": [
    { "aDevice": "PC1", "aInterface": "Ethernet0",
      "bDevice": "S1", "bInterface": "GigabitEthernet0/0/1" }
  ]
}
```

**响应**：

```json
{ "sessionId": "cc3f6330-....-....", "ack": "【设备清单】S1 | 交换机 | ..." }
```

| 字段 | 说明 |
|---|---|
| `sessionId` | 会话唯一标识，机房必须保存 |
| `ack` | 大模型对拓扑的复述，联调用，生产界面可不展示 |

**错误**：400 `INVALID_SCENE`（场景与设备都为空、设备缺 `id`/`type`、id 重复、接线引用不存在的设备）；400 `INVALID_REQUEST`（JSON 字段类型不合法）。

---

## 3. 运行期更新拓扑（全量 / 增量）

### 3.1 全量替换：POST /sessions/{sessionId}/scene

**干什么**：学生中途增删设备、改接口、改接线时，把**最新完整场景**推送给当前会话。**不新建会话**，对话历史、各设备已执行进度全部保留；下一次命令的拓扑快照立即反映新拓扑。

**调用时机**：机房画布发生拓扑变更，且机房本地已持有完整设备/接线清单时。

**请求体**：与 `POST /sessions` 完全一致（全量替换，不是增量）。

**响应**：`{ "status": "updated" }`

**说明**：

- 按设备 id 合并状态：保留设备进度不丢；新增设备默认用户视图；删除设备会清理其提示符与进度；设备接口清单变化会把提示符重置（等价于重新连接回用户视图）。
- 切换关卡不属于拓扑更新，应结束会话后重新初始化。

**错误**：410 `SESSION_GONE`（会话不存在/过期）；400 `INVALID_SCENE`（场景非法）。

### 3.2 增量变更：POST /sessions/{sessionId}/topology

**干什么**：机房侧只推“这次变化了什么”——点击新增设备、换型号、删除设备、插/拔一根线，都由这一条补丁完成，**不必重传整份场景**。应用后**下一条命令**的拓扑快照立即生效，大模型看到的就是最新设备（含型号）与接线。

**调用时机**：机房画布每发生一次设备或接线变更就调用一次（可高频，不调大模型、不产生额外延迟）。

**请求参数**（四个字段都可选，但至少给一项）：

| 字段 | 说明 |
|---|---|
| `devices[]` | 按 `id` **新增或覆盖**设备。同 id 再次推送即“原地换型号/换类型/换接口”；字段同 `devices[]`（`id`、`type` 必填，`name` 为型号） |
| `removeDevices[]` | 要删除的设备 id；其接线会一并删除 |
| `links[]` | 新增接线，`aDevice/aInterface` ↔ `bDevice/bInterface`；已存在的同一条线自动去重 |
| `removeLinks[]` | 删除接线，按两端匹配（a/b 方向不敏感） |

**请求示例**（点击新增一台 S5700 并接到 SW1）：

```json
{
  "devices": [
    { "id": "S100", "name": "S5700", "type": "SWITCH",
      "interfaces": ["GigabitEthernet0/0/1"] }
  ],
  "links": [
    { "aDevice": "S100", "aInterface": "GigabitEthernet0/0/1",
      "bDevice": "SW1", "bInterface": "GigabitEthernet0/0/3" }
  ]
}
```

**请求示例**（删掉旧设备、换一台新的）：

```json
{ "removeDevices": ["S1"],
  "devices": [{ "id": "S5", "name": "S3700", "type": "SWITCH", "interfaces": ["GigabitEthernet0/0/1"] }] }
```

**响应**：应用后的总数，机房可用来核对本地画布：

```json
{ "status": "updated", "devices": 3, "links": 2 }
```

**说明**：

- 同 id 覆盖时，提示符与已执行进度保留；接口清单变化会把提示符重置（与全量更新一致）。
- 新增设备立即通过 `deviceId` 校验，可马上下发命令；删除设备后对其下发命令返回 400 `UNKNOWN_DEVICE`。
- 快照中设备会带上 `型号`（`devices[].name`），模型据此区分同类型不同型号设备。
- 与 3.1 二选一即可；机房持有完整清单时用全量，按点击事件推送时用增量。

**错误**：410 `SESSION_GONE`；400 `INVALID_SCENE`（未提供任何变更、设备缺 `id`/`type`、设备超过 64 台、接线引用了不存在的设备）。

---

## 4. POST /sessions/{sessionId}/commands —— 提交命令（核心接口）

**干什么**：学生在某台设备终端每敲一行命令，就调用一次；服务端把“当前设备 + 命令 + 拓扑快照 + RAG 教材证据”交给大模型，解析出回显、新提示符、合法性判定。

**调用时机**：终端回车时，每行一次。

**请求参数**：

| 字段 | 必填 | 说明 |
|---|---|---|
| `deviceId` | 是 | 命令发往哪台设备（即机房当前选中的设备） |
| `command` | 是 | 用户输入的一行原文，不要预先过滤 |

**响应**：

```json
{
  "output": "Info: The static route was added.",
  "prompt": "[R1]",
  "judgement": { "verdict": "OK", "reason": "" },
  "evidence": []
}
```

| 字段 | 说明 |
|---|---|
| `output` | 终端回显正文（不含命令本身、不含提示符），可能为空串 |
| `prompt` | 执行后的新提示符，机房据此更新终端；空串时保持原样 |
| `judgement.verdict` | `OK` / `ERROR` / `ORDER_ERROR` |
| `judgement.reason` | 判定理由，非 OK 时可直接展示 |
| `evidence` | 本次注入模型的教材 chunk 明细（调试用，生产可不展示） |

**错误**：

| HTTP | code | 含义 |
|---|---|---|
| 410 | `SESSION_GONE` | 会话不存在/过期/重启未恢复，需重新初始化 |
| 400 | `UNKNOWN_DEVICE` | 设备不在当前场景（仅结构化模式校验） |
| 400 | `INVALID_COMMAND` | 设备或命令为空/非法 |
| 409 | `BUSY` | 上一轮命令仍在处理 |

> 终端只渲染 `output`；`prompt` 用于更新提示符；`judgement`/`evidence` 为内部信息。

---

## 5. POST /sessions/{sessionId}/commands/stream —— 流式提交（仅联调）

**干什么**：与 `/commands` 同一条处理链路，但把大模型输出逐段推送，供 `gateway.html` 调试页边生成边显示。**机房生产不要用**。

**调用时机**：仅联调页调试时。

**响应**：SSE 事件流

| 事件 | 数据 | 说明 |
|---|---|---|
| `meta` | `{evidence, ragMs}` | 模型开始生成前推送召回证据与耗时 |
| `token` | `{t:"..."}` | 模型原始增量（含尾部提示符/`[JUDGEMENT]`，前端需自行剥离） |
| `done` | `{output,prompt,judgement,evidence,modelMs,contextCount,raw}` | 最终干净结果 + 调试信息 |
| `error` | `{code,message}` | 异常 |

---

## 6. GET /sessions/{sessionId}/completions —— Tab 补全

**干什么**：终端按 Tab 时，按该设备当前视图返回候选命令；支持缩写展开（`int`→`interface`、`sys`→`system-view`、`dis`→`display`）。只读接口，不调模型、不改任何会话状态，可高频调用。

**调用时机**：学生按 Tab（建议 150～300ms 防抖）。

**请求参数**：

| 参数 | 必填 | 说明 |
|---|---|---|
| `deviceId` | 是 | 当前终端所属设备 |
| `line` | 否 | 光标前的输入内容；空串返回当前视图全部命令 |

**响应**：

```json
{ "line": "interface GigabitEthernet0/0/1 ", "candidates": ["interface GigabitEthernet0/0/1"] }
```

- `line`：补全后的整行，可直接写回输入框；
- `candidates`：当前视图下匹配的候选列表。

**错误**：410 `SESSION_GONE`；400 `UNKNOWN_DEVICE`；400 `INVALID_COMMAND`。

---

## 7. DELETE /sessions/{sessionId} —— 结束会话

**干什么**：学生退出实验、换关卡或机房重建场景前，清理该会话。

**调用时机**：实验结束/换场景。

**响应**：200 `{ "status": "deleted" }`；会话已不存在时返回 410 `{ "code": "SESSION_GONE" }`（可忽略）。

---

## 8. 附：场景数据里“设备与接线”怎么传

- **选设备**：没有单独的“选中设备”接口，设备身份就是每条命令的 `deviceId`；初始化时用 `devices[].id` 声明全部设备。
- **接口↔接口**：用 `links[]` 声明，`aDevice.aInterface` ↔ `bDevice.bInterface`。
- 服务端每轮把设备清单（含各设备提示符、已执行命令、接口清单）与物理接线渲染成【当前拓扑快照】注入模型，模型据此判断连通性与逐跳转发，不依赖历史记忆。

示例（模型每轮看到的快照片段）：

```
【当前拓扑快照】
设备清单：
S1 | SWITCH | 提示符 <S1> | 已执行：system-view; vlan batch 10 | 接口 GigabitEthernet0/0/1,GigabitEthernet0/0/3
PC1 | PC | 提示符 C:\> | 初始IP 192.168.1.10/255.255.255.0
物理接线：
PC1.Ethernet0 ↔ S1.GigabitEthernet0/0/1
```
