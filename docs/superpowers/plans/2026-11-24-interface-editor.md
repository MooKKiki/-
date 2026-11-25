# 接口配置 Implementation Plan

**Goal:** 移除多余选择栏，交付与终端同步的接口增改删面板。
**Architecture:** Vue 独立 InterfacePanel + 类型化配置事件；Java InterfaceEditor 复用 CommandEngine 规则以原子方式更新状态。
**Tech Stack:** 现有 Vue3/TypeScript、Java21/Spring Boot，无新依赖。
**Spec:** docs/superpowers/specs/2026-11-24-interface-editor-design.md

## Tasks

- [x] 在 InterfaceEditingTest 增加 JSON 事件测试：配置同步、失败回滚、幂等、硬件/配置保存差异与删除依赖；先运行看到新事件不被接受。
- [x] 扩展 LabTypes.Event（保留旧构造器）、新增 InterfaceEditor、LabService 路由配置事件。
- [x] 实现 InterfacePanel（浏览器基础校验与后端权威校验），替换 App 选择栏和旧接口表；补充 useLab 请求边界测试。
- [ ] 更新 README，运行完整后端/前端测试及构建，检查实际页面。

## Review focus

- 接口编号规范化，防止同一口以大小写/前导零重复创建。
- 未提交表单在失败后保留，忙碌/断电时不能越过后端保护。
- save 的启动配置与物理口清单、接线恢复分离。
- 删除引用接口不能留下运行或启动路由悬空。
- 窄屏表单及按钮可访问，成功反馈不等同于已经 save。

## 验证记录

- 最终后端完整测试32项通过，含7项接口状态测试和新增HTTP JSON往返测试。
- 前端原有11项测试与Vue/Vite生产构建通过；随后新增2项请求边界测试，已通过TypeScript检查，尚未执行这2项Vitest用例。
- 浏览器检查受阻：CUA运行时缺少browser-accessibility.wasm.br，桌面/窄屏视觉验收未完成。
- 后端package未通过：输出JAR无法重命名；最后完整打包权限请求被拒绝，不再重试。现有运行服务未重启。
- 独立只读审查两次均反馈无法读取任务内容，未取得有效外部审查；主执行者已检查配置恢复和字段校验。
- 保留原有未提交工作，未提交或发布。
