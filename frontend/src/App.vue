<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import SimulationTerminal from './components/SimulationTerminal.vue'
import { useSimulation } from './simulation/useSimulation'
import type { SimAction, SimPort } from './simulation/types'
const { snapshot, busy, loading, message, lastError, history, extraData, refresh, submit } = useSimulation()
const terminal = ref<InstanceType<typeof SimulationTerminal>>()
const localNotice = ref('')
const state = computed(() => snapshot.value?.state)
const activePorts = computed(() => state.value?.ports.filter(port => linked(port)).length ?? 0)
const viewName = computed(() => ({ USER:'用户视图', SYSTEM:'系统视图', INTERFACE:'接口视图', VLAN:'VLAN 视图' })[state.value?.view ?? 'USER'])
function linked(port: SimPort) { return !!state.value?.poweredOn && port.adminUp && port.cableConnected }
async function act(action: SimAction) {
  localNotice.value = ''
  const result = await submit(action)
  await terminal.value?.finish(result?.output ?? '', action.type !== 'COMMAND')
}
onMounted(refresh)
</script>
<template>
  <div class="workspace">
    <header class="topbar"><a class="brand" href="/"><span class="brand-icon">N</span><span>NETWORK LAB<small>AI 交换机仿真实验</small></span></a><span class="api-status"><i :class="{online:snapshot?.configured}"></i>{{ snapshot?.configured ? 'AI 已配置' : 'AI 待配置' }}</span></header>
    <main>
      <div class="page-heading"><div><p class="eyebrow">VIRTUAL LAB / AI SIMULATION</p><h1>让操作发生在虚拟场景</h1><p class="subtitle">输入命令，插拔网线。AI 根据当前设备状态分析并反馈。</p></div><button class="secondary" :disabled="busy || loading" @click="refresh">{{ loading ? '读取中…' : '刷新场景' }}</button></div>
      <div class="notice-banner"><span>AI 仿真</span>无需真实交换机或 eNSP。反馈由模型生成，可能与真实设备行为不同。</div>
      <div v-if="!snapshot?.configured" class="card setup-card">
        <h2>先配置你的模型服务</h2><p>后端读取 <code>AI_BASE_URL</code>、<code>AI_MODEL</code>、<code>AI_API_KEY</code>。支持提供 Chat Completions 和 JSON 输出模式的兼容服务。</p>
        <p>在启动后端的终端设置这三个环境变量后重启，点击“刷新场景”。密钥只放在后端，不要填入命令或补充数据。</p>
        <details><summary>查看配置示例</summary><pre>$env:AI_BASE_URL = 'https://你的服务地址/v1'
$env:AI_MODEL = '你的模型名称'
$env:AI_API_KEY = '你的密钥'
cd backend
mvn spring-boot:run</pre></details>
      </div>
      <p v-if="lastError" role="alert" class="error-message">{{ lastError }}</p>
      <div v-if="state && snapshot" class="workspace-grid simulation-grid">
        <aside class="card device-card">
          <div class="section-kicker">01 / PHYSICAL ACTION</div><h2>虚拟交换机</h2>
          <div class="device-avatar">SW</div><h3>{{ state.hostname }}</h3><p class="device-id">{{ state.poweredOn ? '电源已开启' : '电源已关闭' }} · {{ activePorts }} / 4 链路连通</p>
          <button class="primary power-button" :disabled="busy || loading" @click="act({type:'POWER',enabled:!state.poweredOn})">{{ state.poweredOn ? '关闭电源' : '开启电源' }}</button>
          <div class="physical-ports"><div v-for="port in state.ports" :key="port.id" class="physical-port"><div><i :class="{lit:linked(port)}"></i><span>{{ port.id.replace('GigabitEthernet','GE') }}</span></div><button class="secondary" :disabled="busy || loading" @click="act({type:'CABLE',portId:port.id,enabled:!port.cableConnected})">{{ port.cableConnected ? '拔出网线' : '插入网线' }}</button></div></div>
          <p class="small-note">插线表示连接已开启的虚拟对端。电源切换在本实验中保留配置；不模拟真实流量。</p>
          <label class="data-label" for="event-data">补充数据 <small>随下一次操作发送给模型</small></label><textarea id="event-data" v-model="extraData" maxlength="4000" :disabled="busy" placeholder="例如：实验目标、对端说明或操作背景"></textarea>
        </aside>
        <div class="main-column">
          <section class="card terminal-card"><div class="panel-heading"><div><span class="section-kicker">02 / COMMAND INPUT</span><h2>命令输入与反馈</h2></div><span class="pill" :class="{active:busy}">{{ busy ? 'AI 分析中…' : viewName }}</span></div>
            <SimulationTerminal ref="terminal" :state="state" :busy="busy || loading" @command="act({type:'COMMAND',command:$event})" @notice="localNotice=$event" />
            <div class="session-footer"><span role="status">{{ localNotice || message }}</span><span>状态版本 {{ snapshot.revision }}</span></div>
          </section>
          <section class="card"><div class="panel-heading"><div><span class="section-kicker">03 / VIRTUAL STATE</span><h2>接口状态</h2></div><span class="pill">仿真数据</span></div><div class="table-wrap"><table><thead><tr><th>接口</th><th>接线</th><th>管理</th><th>链路</th><th>模式 / VLAN</th></tr></thead><tbody><tr v-for="port in state.ports" :key="port.id"><td class="mono">{{ port.id.replace('GigabitEthernet','GE') }}</td><td>{{ port.cableConnected ? '已连接' : '未连接' }}</td><td>{{ port.adminUp ? '启用' : '关闭' }}</td><td><span :class="['link-status',{up:linked(port)}]">{{ linked(port) ? 'UP' : 'DOWN' }}</span></td><td>{{ port.mode }} / {{ port.vlan }}</td></tr></tbody></table></div></section>
          <section class="card analysis-card"><div class="panel-heading"><div><span class="section-kicker">04 / AI FEEDBACK</span><h2>分析说明</h2></div><span class="pill">{{ snapshot.model || '未选择模型' }}</span></div><div class="analysis-content"><p>{{ snapshot.lastResult?.explanation || '提交命令或实物操作后，这里显示 AI 的判断依据与结果。' }}</p><div v-if="snapshot.lastResult" class="analysis-result">{{ snapshot.lastResult.accepted ? '操作已接受' : '操作被拒绝' }}</div></div><details v-if="history.length" class="history"><summary>本页最近操作（{{ history.length }}）</summary><ol><li v-for="entry in history" :key="entry.result.requestId"><code>{{ entry.action }}</code><span>{{ entry.result.accepted ? '接受' : '拒绝' }} · v{{ entry.result.revision }}</span></li></ol></details></section>
        </div>
      </div>
      <footer class="page-footer"><span>Virtual switch · AI simulation</span><span>当前场景保存在后端内存，重启后重置</span></footer>
    </main>
  </div>
</template>
