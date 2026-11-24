# Java 前后端框架实施计划

**目标**：建立可启动、可构建的 Spring Boot 和 Vue 工程，打通真实 HTTP/WebSocket 应用边界，设备适配器未接入时明确返回未就绪，不生成虚假设备输出。

**执行**：在当前会话按 executing-plans 执行。目录尚无 Git 仓库，不创建分支或提交。当前任务为代码框架，真实设备协议接入及监测校准不在本轮完成声明中。

**技术栈**：Java 21、Spring Boot、Maven；Vue 3、TypeScript、Vite、xterm.js；配置文件持久保存设备连接参数，无数据库。

- [x] 后端构建与边界测试：创建 `backend/pom.xml`，JUnit + MockMvc 验证 `/api/device` 返回禁用/未接入能力、不泄露凭据，`/api/device/ports` 返回未知监测状态和空接口列表；真实 WebSocket 测试验证未配置适配器时返回应用错误并关闭。
- [x] 后端实现：`config/DeviceProperties`、`device/DeviceController`、`terminal/TerminalConnection`、`terminal/TerminalConnector`、`monitor/PortStatusReader`、`monitor/PortStateStore`、`session/DeviceSessionService`、`web/TerminalWebSocketHandler`。提供默认未接入适配器，外部设备配置从 `config/device.yml` 导入，监听本机。
- [x] 前端工程：`frontend/package.json`、Vite 和 TypeScript 配置；设备信息面板、xterm 终端、端口表；WebSocket 类型定义及连接管理；断线不自动重连，Tab 交由设备，拒绝多行粘贴。用单元测试覆盖粘贴和控制键输入规则。
- [x] 文档与运行：创建 README、设备配置示例、忽略规则；写清两进程启动、配置保存和当前未接入状态。
- [x] 验证：`mvn test`、`mvn package`、`npm test`、`npm run build`；实际启动后端检查 HTTP，检查前端响应及代理。缺少真实 eNSP 时明确记录未完成设备联调。

接口契约：`GET /api/device` 返回设备标识、名称、连接端点、能力和终端编码；`GET /api/device/ports` 返回 `{revision, monitoring, observedAt, ports}`；`/ws/device` 接收 `{type:'terminal.input', inputSeq, text}`，返回 `session.state`、`app.error`、`terminal.output`、`ports.snapshot`。未接入时只发状态及 `ADAPTER_NOT_CONFIGURED`，不伪造设备提示符或 up/down。

## 执行结果

2026-11-24：后端 3 项测试通过，Maven package 成功；前端 3 项测试通过，TypeScript 类型检查及 Vite build 成功。浏览器经 5173 端口读取配置、点击检查连接，确认同源 WebSocket 返回适配器未接入信息；检查时浏览器控制台无 error/warn。

本轮仅完成框架。WebSocket 输入转发和设备输出泵、CLI 识别、端口调度与新鲜度更新未实现；真实设备一致性未验证。前端协议及组件已提供相关接入位置。
