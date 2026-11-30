# 网页设备仿真实验

Java21 + Spring Boot3.5 后端，Vue3 + TypeScript + xterm 单终端前端。无需运行 eNSP。用户自由输入一条命令，后端检查完整关键字、参数、视图和前置条件，再结合知识库调用 OpenAI 兼容模型分析；成功后提交本次状态并返回提示符。没有后续命令推荐列表，不会执行教材中剩余的命令。

当前是基础配置MVP，不是完整VRP/网络协议模拟器。规则维护配置、提示符和查询回显，AI提供基于证据的解释，不能任意改状态。输出尚未按特定型号/VRP版本校准，不保证与eNSP逐字一致。

## 启动

需要JDK21、Maven3.9+、Node.js22.12+（推荐24）和npm10+。在启动后端的PowerShell中：

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21'
$env:Path = "$env:JAVA_HOME\bin;" + $env:Path
$env:AI_BASE_URL = 'https://你的服务商API基础地址/v1'
$env:AI_MODEL = '该服务商支持的模型名称'
$env:AI_API_KEY = '你的API密钥'
cd backend
mvn spring-boot:run
```

基础地址不含 `/chat/completions`，程序追加该路径。模型需支持Chat Completions的JSON输出模式。可选 `AI_TIMEOUT_SECONDS` 为5～180秒，默认60秒。也可参照 `config/ai.example.yml` 创建已被Git忽略的 `config/ai.local.yml`。密钥只留后端，不输入命令或补充背景。配置变更后重启后端。“AI已配置”不等于认证成功。

语义召回使用随 jar 发布的本地哈希伪向量（`knowledge/v1/vectors.jsonl`，manifest 记录 `provider=local-hash-v1`、维度 128），已进入 gateway 检索主链路作为四路召回之一。可调项在 `application.yml` 的 `gateway.retrieval` 段：`vector-enabled: false` 时该召回路整路关闭，检索退回词法与命令匹配；`top-k`、`char-budget` 控制注入规模。将来替换为真实 embedding 模型时，只重建向量发布物并迁移 pgvector/Qdrant，运行时接口不变（详见 `docs/superpowers/specs/2026-11-27-拓扑任务图混合RAG设计.md`）。

另开终端：

```powershell
cd frontend
npm ci
npm run dev
```

访问 <http://127.0.0.1:5173>，Java默认监听 `127.0.0.1:8080`。Vite代理 `/api` 到后端。未配置模型时，Tab、错误输入校验和物理操作可用；有效命令会显示模型未配置，配置不改变。

## 操作

1. 打开页面后工作区为空；在「实验关卡」下拉里选本次要做的关卡（18 个关卡按项目分组，项目内标题重复，靠分组区分），再点「＋ 新增设备」创建交换机、路由器或 PC，创建后自动打开它的终端。终端里第一条提示符统一显示 `<Huawei>`，执行过命令后才跟随后端返回的真实提示符。切关卡不影响其他关卡已打开的终端，刷新后回到上次所在关卡。
2. 输入 `sys` 后按Tab，补全为 `system-view `；再按Enter，成功后显示 `[HUAWEI]`。直接输入完整命令也可以。
3. 输入 `sysname SW1` 后显示 `[SW1]`；再输入 `interface GigabitEthernet0/0/1` 进入接口视图。
4. 输入 `ip address 10.1.1.1 24`，状态表更新。`display this` 查看当前视图配置，`quit` 退一级，`return` 回用户视图。
5. 用户视图输入 `save` 后回答 `y`，保存本次服务运行期间的启动配置。电源关闭再开启恢复该配置；未保存修改丢失。

`sys` 直接Enter被拒绝；`syy`无补全项，Enter不会被AI纠正后执行。逐个关键词Tab补全，多候选时继续输入消除歧义。Tab不调用模型、不推进状态版本。拒绝多行粘贴，Ctrl+C清空输入。目前支持行尾编辑，尚无命令历史、分页或交互式密码输入。

终端下方的“接口配置”支持新增、编辑、删除 GigabitEthernet、Ethernet、Vlanif、LoopBack、Eth-Trunk。按类型填写接口编号、IPv4/掩码、启停，以及物理口/Eth-Trunk 的端口模式和 Access VLAN；对应 VLAN 不存在时自动创建。IP/掩码同时留空会清除地址。表单原子提交，与终端共享状态，无需 AI；失败保留输入且不改配置。关闭电源或等待 save 确认时禁止编辑。删除需二次确认，有路由引用时拒绝。新增物理接口作为仿真硬件保留，物理接口删除同时移出启动清单；IP/VLAN/逻辑接口仍遵循 save 规则。Eth-Trunk 成员、LACP、Trunk/Hybrid VLAN 放行与报文转发尚未模拟。

Console/VTY 属于终端登录配置，TCP/UDP port 属于服务或 ACL 参数，均不作为可新增网线接口。接口插拔、电源控件位于终端下方。接线仅记录物理动作，不代表协议连通。补充背景随有效命令发送给模型；分析依据显示本次检索的已审核片段和来源。

## 实现范围

| 部分 | 当前行为 |
| --- | --- |
| 校验 | 关键字、参数数量、IPv4/掩码、数值范围、视图、VLAN等前置条件；失败不提交状态 |
| 视图/命名 | USER、SYSTEM、接口、VLAN、AAA、console、VTY；sysname、quit、return |
| 配置 | 资料中的物理接口，Vlanif/LoopBack/Eth-Trunk逻辑接口创建，接口IP、shutdown、VLAN、access默认VLAN、静态路由、console/VTY基础认证配置 |
| 查询 | display current-configuration/this/interface/vlan/ip routing-table；基于当前状态生成，路由查询仅显示配置 |
| 保存 | save的Y/N确认；内存区分运行配置与启动配置 |
| 隔离 | 登录用户隔离工作区（`owner:levelId:deviceId`），再按关卡+设备划分；账号在 `config/users.yml` 配置 |
| AI | 有效命令调用模型；只接收结构化说明和合法引用，不能覆盖状态或提示符 |
| RAG | 18关卡、406条命令实例、322切片；精确命令加关键词检索，按当前关卡/设备/审核状态过滤，最多4块（扩块后共受 1500 字预算） |

资料覆盖不等于行为覆盖。18关卡文本和表格已进入发布数据；仅静态路由关卡的配置片段完成首批语义核验，未审核和冲突片段不提供给AI作为权威证据。图片独有参数、SSH缺失和原文矛盾保留资料说明。接口按当前设备资料初始化，目标IP不预配置，允许用户输入其他合法IP。

尚未实现多设备拓扑连接与报文转发、OSPF/RIP收敛、ACL转发、NAT、MSTP、VRRP、完整AAA/SSH及聚合链路协议。已注册的 `ping`、`ospf`、`acl` 返回未支持；未注册命令返回未识别，不代表真实VRP不支持。逻辑接口创建不代表协议已实现。设备类型尚未限制物理接口二三层能力。

状态仅存后端内存，重启后端会清空，包括save配置。未使用数据库和向量数据库；语义召回向量作为知识库发布文件随 jar 读取并在启动时校验哈希，向量不可用时自动退回词法检索。绑定关卡的 gateway 会话另有一道确定性顺序门禁（`gateway.order-validation`）：跳步命令由命令注册表直接返回 ORDER_ERROR，不经模型判定。

## 新接口

| 接口 | 用途 |
| --- | --- |
| `GET /api/lab/catalog` | 版本、关卡、设备接口及资料问题 |
| `GET /api/lab?levelId=p03-l01&deviceId=R1` | 状态、prompt、revision及模型配置情况 |
| `GET /api/lab/completion?levelId=p03-l01&deviceId=R1&revision=0&line=sys` | 只读Tab补全 |
| `GET /api/lab/search?levelId=p03-l01&deviceId=R1&q=system-view` | 查阅片段，包括未审核资料 |
| `POST /api/lab/events` | 命令、接线、电源、接口增改删事件 |

```json
{
  "requestId": "ed2d34b2-8d10-442e-a2c0-cf245afcc116",
  "expectedRevision": 0,
  "levelId": "p03-l01",
  "deviceId": "R1",
  "type": "COMMAND",
  "command": "system-view",
  "data": "练习进入系统视图"
}
```

物理事件使用 `type=CABLE, portId, enabled` 或 `type=POWER, enabled`，不带command，直接由规则处理，不调用AI。每个新操作使用新UUID，expectedRevision取最新快照。相同ID仅接受完全相同的事件；最近256次请求缓存结果或模型失败，重放不重复调用模型。并发/过期版本返回409，刷新后操作。

接口事件使用 `INTERFACE_ADD`、`INTERFACE_UPDATE`、`INTERFACE_DELETE`，均携带 `portId`。增改还需 `interfaceConfig: {"ipAddress":"10.1.1.1","mask":"24","adminUp":true,"mode":"HYBRID","vlan":1}`；删除不带配置。五种类型沿用完整 VRP 名称，接口编号规范化；物理编号各段0–65535，Vlanif 1–4094，LoopBack/Eth-Trunk 0–1023，表单最多128个接口。表单配置不调用 AI，保持当前终端视图；删除当前接口则返回系统视图。

接受的操作推进revision；拒绝输入不推进。模型认证、超时、无效JSON或无效引用均不提交配置，不自动重试。网络中断后先刷新再决定是否重试。服务错误与命令错误分开显示。

## 构建与验证

从项目根目录运行：

```powershell
python scripts/build_knowledge.py
python scripts/build_knowledge.py --check
python -m unittest discover -s scripts -p 'test_*.py'
```

仅从 `docs/knowledge-base/虚拟仿真实验知识库.md` 构建。发布文件位于 `backend/src/main/resources/knowledge/v1/`，包括levels、steps、chunks、topology、tasks、command-specs、vectors和manifest；后端启动校验哈希，资料修改后需重建后端。steps仅保存来源，不驱动后续指令展示/执行；command-specs 是确定性顺序门禁的事实源，前置依赖需人工核验后登记。

```powershell
# backend目录，JDK21
mvn test
mvn package
# frontend目录，Node22.12+
npm test
npm run build
```

后端产物 `backend/target/ensp-backend-0.1.0-SNAPSHOT.jar`，前端产物 `frontend/dist/`。独立构建，联调用 `npm run dev`；`npm run preview` 不代理后端。模型协议测试使用本地HTTP桩，无需密钥，不等于真实服务商联调通过。

新入口：`backend/src/main/java/com/hmlab/ensp/workbench/`、`frontend/src/lab/`、`frontend/src/components/LabTerminal.vue`。旧simulation及真实设备API保留兼容，首页不再使用。设计见 `docs/superpowers/specs/2026-11-24-单终端AI设备仿真设计.md`。
