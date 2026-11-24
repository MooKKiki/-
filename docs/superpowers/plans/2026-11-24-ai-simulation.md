# AI 交换机仿真实施计划

目标：把不可操作的真实设备连接框架改为可接收场景事件、调用可配置模型、返回结构化状态的仿真应用。按照已确认的 AI 路线实施。

- [ ] 写失败测试：后端仿真 API、模型协议、状态校验与请求幂等；前端词补全和输入编辑。
- [ ] 新建 simulation 包及 AI 客户端：配置、事件、状态、提示、响应校验、串行状态提交、错误响应。
- [ ] 替换前端主流程：本地终端编辑与 Tab、回车调用事件接口、电源及插拔事件、状态表、AI 分析和配置提示。
- [ ] 更新启动配置和 README，标明旧真实设备接口是历史框架，不再是首页入口。
- [ ] 运行后端及前端测试和构建；重启当前项目服务并验证页面和未配置提示。没有真实模型配置时如实说明未完成真实模型联调。

代码位置：`backend/src/main/java/com/hmlab/ensp/simulation/`、`backend/src/test/java/com/hmlab/ensp/simulation/`、`frontend/src/simulation/`、`frontend/src/components/SimulationTerminal.vue`、`frontend/src/App.vue`。不覆盖历史需求文档，不安装/操作 eNSP。
