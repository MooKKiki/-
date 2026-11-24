# eNSP 交换机控制台

基于 Java 21 + Spring Boot 3.5 和 Vue 3 的前后端分离代码框架。当前提供设备配置查询、未接入状态、WebSocket 协议入口、网页终端和端口状态表。

**这是工程框架，尚不能连接真实交换机。** 输入转发、VRP 回显识别、独立端口监测及 eNSP 联调是后续工作。界面不会生成虚假的交换机输出或端口状态。修改配置文件中的协议名称不会启用尚未实现的适配器。

## 目录

```text
backend/       Spring Boot、HTTP API、WebSocket 入口、设备适配接口、测试
frontend/      Vue 页面、xterm.js 终端、WebSocket 客户端、TypeScript 协议
config/        设备连接配置示例
docs/          需求、review、Java 技术设计、实施计划
```

## 环境

- JDK 21；以 `mvn -version` 显示的 Java 为准。
- Maven 3.9+。
- Node.js 22.12+，推荐 Node 24 LTS；npm 10+。
- 无需数据库。当前通过 YAML 保存设备信息，网页不提供修改和保存功能。

这台机器默认 `java` 为 Java 8、Maven 使用 Java 17、Node 为 16，需要在启动终端中选择正确版本。以下设置仅作用于当前 PowerShell：

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21'
$env:Path = "$env:JAVA_HOME\bin;" + $env:Path
```

Node 请切换至已安装的 Node 22.12+ 或 24。可通过 `node --version`、`npm --version` 确认，不需要修改项目源码。

## 启动

在项目根目录，将示例配置复制为本地配置（已有文件时不要覆盖）：

```powershell
Copy-Item config/device.example.yml config/device.yml
```

按实际端点修改本地文件；TCP 端口不是交换机 GE 接口编号。终端连接与只读监测连接分开设置。框架尚无凭据字段，后续适配器接入时使用环境变量或本地凭据配置，不向前端返回密码。

第一个终端启动后端：

```powershell
cd backend
mvn spring-boot:run
```

第二个终端启动前端：

```powershell
cd frontend
npm ci
npm run dev
```

访问 <http://127.0.0.1:5173>。Vite 将 `/api` 和 `/ws` 代理到本机 8080 端口，WebSocket 使用同源校验。后端默认只监听本机。

`config/device.yml` 的默认路径相对于 **backend 工作目录**。从其他目录启动 JAR 时，可显式传入 `--spring.config.import=optional:file:D:/your-project/config/device.yml`。修改配置后重启后端。

## 验证和构建

```powershell
cd backend
mvn test
mvn package
```

```powershell
cd frontend
npm test
npm run build
```

后端输出 `backend/target/ensp-backend-0.1.0-SNAPSHOT.jar`；前端输出 `frontend/dist/`。当前两个工程独立构建，尚未将前端嵌入 JAR。`npm run preview` 仅预览静态构建，不代理后端；前后端联调使用 `npm run dev`。

## 已建立的接口

| 接口 | 行为 |
| --- | --- |
| `GET /api/device` | 返回配置的设备信息、终端/监测适配能力；不包含凭据 |
| `GET /api/device/ports` | 默认 `NOT_CONFIGURED`、空接口列表和空观测时间 |
| `WS /ws/device` | 未接入时发送 `session.state` 和 `ADAPTER_NOT_CONFIGURED`，随后正常关闭 |

前端点击“检查连接”可验证浏览器 → Java WebSocket 的应用链路；收到“适配器尚未接入”不代表设备连接失败，而是当前实现边界。应用提示显示在终端外，终端只保留真正的设备输出。

## 后续接入位置

1. 实现 `TerminalConnector` / `TerminalConnection`：确认 Console 端点及协议，再接入实际终端读写。
2. 扩展 `DeviceSessionService`：单会话生命周期、字符有序写入、输出泵、编码、输入序号和资源释放。WebSocket 入口目前只实现未就绪分支，尚未实现转发。
3. 实现独立 `PortStatusReader`，扩展 `PortStateStore` 并加入监测调度：初始化快照、更新、过期、重连校准。不能向用户终端注入后台查询。
4. 新增 `CliObserver` 与目标版本样本：识别视图、结果、确认、分页；未知输出不得假定成功。
5. 在实际 eNSP 上验收“用户输入半条命令并按 Tab 时切换端口链路”，确认编辑缓冲不受监测影响。

前端已预留实时输出与状态事件处理、逐字符输入、Tab 和回车转发、整段多行粘贴拒绝，以及 Ctrl+Shift+F6 退出终端焦点。上述终端行为的真实设备一致性需在会话转发完成后联调。
