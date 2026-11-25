# AI 交换机仿真实施计划

目标：把不可操作的真实设备连接框架改为可接收场景事件、调用可配置模型、返回结构化状态的仿真应用。按照已确认的 AI 路线实施。

- [x] 建立测试：后端仿真 API、模型协议、状态校验与请求幂等；前端词补全和多行输入策略。状态服务与补全验证了失败到通过的过程。
- [x] 新建 simulation 包及 AI 客户端：配置、事件、状态、提示、响应校验、串行状态提交、错误响应。
- [x] 替换前端主流程：本地终端编辑与 Tab、回车调用事件接口、电源及插拔事件、状态表、AI 分析和配置提示。
- [x] 更新启动配置和 README，标明旧真实设备接口是历史框架，不再是首页入口。
- [x] 运行后端及前端测试和构建；重启当前项目服务并验证页面和未配置提示。没有真实模型配置时如实说明未完成真实模型联调。

代码位置：`backend/src/main/java/com/hmlab/ensp/simulation/`、`backend/src/test/java/com/hmlab/ensp/simulation/`、`frontend/src/simulation/`、`frontend/src/components/SimulationTerminal.vue`、`frontend/src/App.vue`。不覆盖历史需求文档，不安装/操作 eNSP。

## 验证记录（2026-11-24）

- 后端 Maven test：14 项通过（包含原有 3 项协议测试）；Maven package 成功。
- 前端 Vitest：9 项通过；vue-tsc 与 Vite build 成功。
- 浏览器：页面载入四个接口；输入 sys 后 Tab 补全 system-view；回车提交及插入网线均显示缺少模型配置，状态版本保持 0，控件恢复可用。
- 模型协议由本地 HTTP 测试服务验证请求结构、鉴权头、状态上下文、JSON 解析及错误脱敏；未提供真实服务商地址/模型/密钥，尚未验证真实 AI 反馈质量或与 eNSP 的一致性。
