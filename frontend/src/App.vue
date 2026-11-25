<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import LabTerminal from './components/LabTerminal.vue'
import InterfacePanel from './components/InterfacePanel.vue'
import AddDeviceDialog from './components/AddDeviceDialog.vue'
import { useLab } from './lab/useLab'
import type { Action, Tab } from './lab/types'
const { levels, levelId, deviceId, snapshot, busy, loading, error, data, evidence, tabs, devices, init, select, submit, complete, openDevice, closeTab, addDevice, removeDevice } = useLab()
const notice = ref('')
const showAdd = ref(false)
const pickId = ref('')
const prompts: Record<string, string> = {}
const powered: Record<string, boolean> = {}
const terminals = new Map<string, InstanceType<typeof LabTerminal>>()
const level = computed(() => levels.value.find(l => l.id === levelId.value))
const state = computed(() => snapshot.value?.state)
const activeTab = computed(() => tabs.value.find(t => t.deviceId === deviceId.value && t.levelId === levelId.value))
// 终端面板标题：设备名 + 设备标识（deviceId），与标签页一致，方便多终端时区分当前操作的是哪台。
const consoleTitle = computed(() => {
  const tab = activeTab.value
  if (!tab) return state.value?.hostname || ''
  return tab.deviceId ? `${tab.name}-${tab.deviceId}` : tab.name
})
const isUserDevice = computed(() => deviceId.value.startsWith('u'))
// 预置设备（如 S3700）始终开机且标签常驻：不进下拉选项、没有关闭叉号；仅新增设备（id 以 u 开头）可关闭、可删除。
const pickable = computed(() => devices.value.filter(d => !tabs.value.some(t => t.levelId === levelId.value && t.deviceId === d.id)))
const closable = (tab: Tab) => tab.deviceId.startsWith('u')
function setTerminal(id: string, el: unknown) { if (el) terminals.set(id, el as InstanceType<typeof LabTerminal>); else terminals.delete(id) }
watch(snapshot, value => { if (value) { prompts[value.deviceId] = value.prompt; powered[value.deviceId] = value.state.poweredOn } })
async function act(action: Action) {
  notice.value = ''
  const result = await submit(action)
  await terminals.get(deviceId.value)?.finish(result?.output || (error.value ? `[应用提示] ${error.value}` : ''), action.type !== 'COMMAND')
  return !!result?.accepted
}
async function openPicked() {
  const device = devices.value.find(d => d.id === pickId.value)
  if (device) await openDevice(device)
}
async function openTab(tab: Tab) { if (tab.deviceId !== deviceId.value) await select(tab.levelId, tab.deviceId) }
async function onClose(tab: Tab) { await closeTab(tab) }
async function onDeleteActive() {
  const tab = activeTab.value
  if (tab && window.confirm(`删除设备 ${tab.name}？其运行状态将一并移除，教材预置设备不受影响。`)) await removeDevice(tab)
}
onMounted(init)
</script>
<template>
  <div class="workspace">
    <header class="topbar"><a class="brand" href="/"><span class="brand-icon">N</span><span>NETWORK LAB<small>网页设备仿真实验</small></span></a><span class="api-status"><i :class="{ online: snapshot?.configured }"></i>{{ snapshot?.configured ? 'AI 已配置' : 'AI 待配置' }}</span></header>
    <main>
      <div class="page-heading"><div><p class="eyebrow">COMMAND / STATE / KNOWLEDGE</p><h1>终端实验工作台</h1></div><button class="secondary" :disabled="busy || loading || !deviceId" @click="select(levelId, deviceId)">刷新状态</button></div>
      <div class="notice-banner"><span>实验范围</span>基础视图、接口/IP、VLAN、静态路由配置已建模。协议收敛和真实流量尚未模拟；反馈不保证与 eNSP 逐字一致。</div>
      <details v-if="level?.issues.length" class="card coverage"><summary>当前教材资料说明（{{ level.issues.length }}）</summary><p v-for="issue in level.issues" :key="issue">{{ issue }}</p></details>
      <div v-if="snapshot && !snapshot.configured" class="card setup-card"><h2>配置 AI 后执行有效命令</h2><p>后端配置 AI_BASE_URL、AI_MODEL、AI_API_KEY 后重启。接口表单、Tab 补全和错误输入判断可以直接使用；有效终端命令会请求 AI 分析，失败时不改变配置。</p></div>
      <p v-if="error" role="alert" class="error-message">{{ error }}</p>
      <p v-if="loading" role="status">正在读取设备状态…</p>
      <template v-if="tabs.length">
        <section class="card terminal-card">
          <div class="device-bar">
            <label class="device-pick"><span>设备</span>
              <select v-model="pickId"><option value="" disabled>选择新增设备打开终端…</option><option v-for="d in pickable" :key="d.id" :value="d.id">{{ d.id }} · {{ d.name }}（{{ d.kind }}）</option></select>
            </label>
            <button class="secondary" :disabled="!pickId || busy || loading" @click="openPicked">打开终端</button>
            <button class="primary" :disabled="!levelId" @click="showAdd = true">＋ 新增设备</button>
            <button v-if="isUserDevice" class="danger" :disabled="busy || loading" @click="onDeleteActive">删除该设备</button>
          </div>
          <div class="tab-bar" role="tablist" aria-label="已打开的设备终端">
            <button v-for="tab in tabs" :key="tab.levelId + '/' + tab.deviceId" role="tab" :aria-selected="tab.deviceId === deviceId" class="tab" :class="{ active: tab.deviceId === deviceId }" @click="openTab(tab)">
              <i class="power-dot" :class="{ off: powered[tab.deviceId] === false }"></i>{{ tab.name }}<small>{{ tab.deviceId }} · {{ tab.kind }}</small>
              <span v-if="tab.deviceId === deviceId && closable(tab)" class="tab-close" role="button" tabindex="0" aria-label="关闭终端（设备继续运行）" @click.stop="onClose(tab)" @keydown.enter.stop="onClose(tab)">×</span>
            </button>
          </div>
          <div class="panel-heading"><div><span class="section-kicker">DEVICE CONSOLE</span><h2>{{ consoleTitle }}</h2></div><span class="pill" :class="{ active: busy }">{{ busy ? '正在处理…' : snapshot?.state.view || '未选择' }} · {{ snapshot ? 'v' + snapshot.revision : '—' }}</span></div>
          <LabTerminal v-for="tab in tabs" :key="tab.levelId + '/' + tab.deviceId" :ref="el => setTerminal(tab.deviceId, el)" v-show="tab.deviceId === deviceId" :prompt="prompts[tab.deviceId] || ''" :busy="busy || loading || tab.deviceId !== deviceId" :complete="complete" @command="act({type:'COMMAND',command:$event})" @notice="notice=$event" />
          <div class="session-footer"><span role="status">{{ notice || snapshot?.lastResult?.explanation || '关闭标签不会关机，设备保持运行；回来点标签即可。' }}</span><span>{{ snapshot?.kbVersion }}</span></div>
        </section>
        <div v-if="state && snapshot" class="lab-bottom">
          <InterfacePanel :state="state" :busy="busy || loading" :execute="act" />
          <section class="card analysis-card"><div class="panel-heading"><div><span class="section-kicker">AI & SOURCES</span><h2>本次分析依据</h2></div><span class="pill">{{ snapshot.model || '模型未配置' }}</span></div><div class="analysis-content"><p>{{ snapshot.lastResult?.explanation || '提交命令后显示分析说明与本次检索的教材来源。' }}</p><details v-for="item in evidence" :key="item.id" class="evidence-item"><summary>{{ item.id }} · {{ item.reviewStatus }}</summary><small>{{ item.source }}</small><pre>{{ item.content }}</pre></details><p v-if="snapshot.lastResult && !evidence.length" class="small-note">本次没有引用已审核教材片段；不代表命令非法，支持范围由语法和行为模型决定。</p><label class="data-label" for="lab-data">补充实验背景</label><textarea id="lab-data" v-model="data" :disabled="busy" maxlength="4000" placeholder="可填写实验目的，不要输入服务密钥。"></textarea></div></section>
        </div>
      </template>
      <AddDeviceDialog v-if="showAdd && levelId" :level-id="levelId" :add="addDevice" @created="showAdd = false" @close="showAdd = false" />
      <footer class="page-footer"><span>{{ tabs.length }} console tabs · AI assisted simulation</span><span>运行状态存于内存，重启后端后重置</span></footer>
    </main>
  </div>
</template>

<style scoped>
.device-bar { display: flex; flex-wrap: wrap; gap: 8px; align-items: center; margin-bottom: 10px; }
.device-pick { display: flex; align-items: center; gap: 6px; font-size: 13px; }
.device-pick select { padding: 6px 8px; border: 1px solid #c8d4e0; border-radius: 8px; font-size: 13px; min-width: 180px; }
.danger { padding: 6px 12px; border: 1px solid #c98080; border-radius: 8px; background: #fdf3f3; color: #9c3434; cursor: pointer; font-size: 13px; }
.danger:disabled { opacity: 0.5; cursor: default; }
.tab-bar { display: flex; flex-wrap: wrap; gap: 6px; margin-bottom: 10px; }
.tab { display: inline-flex; align-items: center; gap: 6px; padding: 5px 10px; border: 1px solid #c8d4e0; border-radius: 8px; background: #f2f6fa; font-size: 13px; cursor: pointer; }
.tab.active { border-color: #2c6fad; background: #e7f0fa; font-weight: 600; }
.tab small { color: #67788a; font-weight: 400; }
.power-dot { width: 8px; height: 8px; border-radius: 50%; background: #35b27f; display: inline-block; }
.power-dot.off { background: #98a5b3; }
.tab-close { margin-left: 2px; color: #67788a; font-weight: 700; padding: 0 2px; border-radius: 4px; }
.tab-close:hover { color: #9c3434; background: #fbe9e9; }
</style>
