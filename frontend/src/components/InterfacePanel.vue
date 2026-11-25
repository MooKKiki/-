<script setup lang="ts">
import { computed, nextTick, reactive, ref } from 'vue'
import type { Action, Port, State } from '../lab/types'

const props = defineProps<{ state: State; busy: boolean; execute: (action: Action) => Promise<boolean> }>()
const families = [
  { id: 'GigabitEthernet', title: 'GigabitEthernet · 千兆物理口', help: '用于路由器互联、交换机上联，可插拔网线。', physical: true },
  { id: 'Ethernet', title: 'Ethernet · 以太网物理口', help: '用于接入侧以太网端口，可插拔网线。', physical: true },
  { id: 'Vlanif', title: 'Vlanif · VLAN 三层接口', help: '用于 VLAN 网关或管理地址；应用时自动创建同编号 VLAN。', physical: false },
  { id: 'LoopBack', title: 'LoopBack · 环回接口', help: '用于稳定的逻辑地址，教材常使用 /32 掩码；不需要网线。', physical: false },
  { id: 'Eth-Trunk', title: 'Eth-Trunk · 聚合接口', help: '支持接口基础配置；成员绑定、LACP 和实际链路聚合尚未模拟。', physical: false },
]
const physical = (id: string) => /^(GigabitEthernet|Ethernet)\d+\/\d+\/\d+$/u.test(id)
const editor = ref(false), editing = ref(''), deleting = ref(''), feedback = ref(''), invalid = ref('')
const formElement = ref<HTMLFormElement>()
const draft = reactive({ family: 'GigabitEthernet', number: '', ipAddress: '', mask: '', adminUp: true, mode: 'HYBRID', vlan: 1 })
const family = computed(() => families.find(item => item.id === draft.family)!)
const switching = computed(() => family.value.physical || draft.family === 'Eth-Trunk')
const locked = computed(() => props.busy || !props.state.poweredOn || !!props.state.pendingConfirmation)
const interfaceId = computed(() => draft.family + draft.number.trim())
function nextNumber() {
  for (let n = 0; n < 4095; n++) {
    const number = family.value.physical ? `0/0/${n}` : String(draft.family === 'Vlanif' ? n + 1 : n)
    if (!props.state.ports.some(p => p.id === draft.family + number)) return number
  }
  return ''
}
function changeFamily() {
  draft.number = nextNumber(); draft.mode = 'HYBRID'; draft.vlan = 1
  draft.mask = draft.ipAddress ? (draft.family === 'LoopBack' ? '32' : '24') : ''
}
async function open(port?: Port) {
  editing.value = port?.id || ''; invalid.value = ''; feedback.value = ''; deleting.value = ''
  draft.family = port ? families.find(item => port.id.startsWith(item.id))!.id : 'GigabitEthernet'
  draft.number = port ? port.id.substring(draft.family.length) : nextNumber()
  draft.ipAddress = port?.ipAddress || ''; draft.mask = port?.mask || ''; draft.adminUp = port?.adminUp ?? true
  draft.mode = switching.value ? port?.mode || 'HYBRID' : 'HYBRID'
  draft.vlan = switching.value && draft.mode === 'ACCESS' ? port?.vlan || 1 : 1
  editor.value = true
  await nextTick(); formElement.value?.querySelector<HTMLInputElement | HTMLSelectElement>('input:not(:disabled), select:not(:disabled)')?.focus()
}
async function apply() {
  if (locked.value) return
  invalid.value = ''
  const ipAddress = draft.ipAddress.trim(), mask = draft.mask.trim()
  if (!!ipAddress !== !!mask) { invalid.value = 'IP 地址和掩码请同时填写，或同时留空以清除地址。'; return }
  const success = await props.execute({ type: editing.value ? 'INTERFACE_UPDATE' : 'INTERFACE_ADD', portId: interfaceId.value,
    interfaceConfig: { ipAddress, mask, adminUp: draft.adminUp, mode: switching.value ? draft.mode : 'HYBRID', vlan: switching.value && draft.mode === 'ACCESS' ? Number(draft.vlan) : 1 } })
  if (success) { editor.value = false; feedback.value = `${interfaceId.value} 已应用。需要重启保留配置时，请在终端执行 save 并确认。` }
  else invalid.value = '未应用，请查看页面错误提示。已保留你的输入。'
}
async function remove(id: string) {
  if (locked.value) return
  if (await props.execute({ type: 'INTERFACE_DELETE', portId: id })) {
    deleting.value = ''; feedback.value = `${id} 已删除。`
    if (editing.value === id) editor.value = false
  }
}
function status(port: Port) {
  if (!props.state.poweredOn) return '设备断电'
  if (!port.adminUp) return '已停用'
  if (physical(port.id)) return port.cableConnected ? '已接线' : '未接线'
  return '已启用'
}
</script>

<template>
  <section class="card interface-card">
    <div class="panel-heading"><div><span class="section-kicker">INTERFACES</span><h2>接口配置 <small class="interface-count">{{ state.ports.length }}</small></h2></div><button class="primary" :disabled="locked" @click="open()">＋ 新增接口</button></div>
    <div class="power-strip"><span><i class="power-dot" :class="{ on: state.poweredOn }"></i>电源{{ state.poweredOn ? '已开启' : '已关闭' }}</span><button class="secondary" :disabled="busy" @click="execute({type:'POWER',enabled:!state.poweredOn})">{{ state.poweredOn ? '关闭电源' : '开启电源' }}</button></div>
    <p v-if="!state.poweredOn || state.pendingConfirmation" class="interface-hint">{{ state.poweredOn ? '请先在终端回答 y / n，完成保存确认。' : '电源关闭时可以接线；请先开机再修改配置。' }}</p>
    <p v-if="feedback" role="status" class="interface-feedback">{{ feedback }}</p>
    <form v-if="editor" ref="formElement" class="interface-editor" @submit.prevent="apply">
      <div class="editor-heading"><h3>{{ editing ? '编辑接口' : '新增接口' }}</h3><button type="button" class="secondary" :disabled="busy" @click="editor=false">取消</button></div>
      <fieldset :disabled="locked">
        <div class="interface-form-grid">
          <label>接口类型<select v-model="draft.family" :disabled="!!editing" @change="changeFamily"><option v-for="item in families" :key="item.id" :value="item.id">{{ item.title }}</option></select></label>
          <label>接口编号<input v-model="draft.number" :disabled="!!editing" required :pattern="family.physical ? '(0|[1-9][0-9]{0,4})/(0|[1-9][0-9]{0,4})/(0|[1-9][0-9]{0,4})' : '(0|[1-9][0-9]{0,3})'" :placeholder="family.physical ? '例如 0/0/2' : draft.family === 'Vlanif' ? '1–4094' : '0–1023'" :title="family.physical ? '槽位/子卡/端口，如 0/0/2；各段为0–65535' : draft.family === 'Vlanif' ? 'VLAN 编号1–4094' : '接口编号0–1023'" maxlength="17"></label>
          <p class="field-help full-width">{{ family.help }}<strong>{{ interfaceId }}</strong></p>
          <label>IPv4 地址<input v-model="draft.ipAddress" placeholder="例如 192.168.1.1" inputmode="decimal" maxlength="15" pattern="([0-9]{1,3}\.){3}[0-9]{1,3}" title="IPv4 地址，如 192.168.1.1"></label>
          <label>子网掩码 / 前缀长度<input v-model="draft.mask" placeholder="24 或 255.255.255.0" maxlength="15" pattern="([0-9]{1,3}\.){3}[0-9]{1,3}|[0-9]{1,2}" title="0–32 的前缀长度，或连续子网掩码"></label>
          <p class="field-help full-width">两项都留空表示不配置 IP；编辑时留空会清除原地址。</p>
          <label v-if="switching">端口模式<select v-model="draft.mode"><option value="HYBRID">Hybrid · 混合</option><option value="ACCESS">Access · 接入</option><option value="TRUNK">Trunk · 干道</option></select></label>
          <label v-if="switching && draft.mode === 'ACCESS'">默认 VLAN<input v-model.number="draft.vlan" type="number" min="1" max="4094" step="1" required><small>不存在时自动创建 VLAN。</small></label>
          <p v-if="switching && draft.mode !== 'ACCESS'" class="field-help">当前记录端口模式；Trunk/Hybrid 的 VLAN 放行列表与转发尚未模拟。</p>
          <label class="checkbox-label full-width"><input v-model="draft.adminUp" type="checkbox">启用接口（取消勾选相当于 shutdown）</label>
        </div>
        <p v-if="invalid" class="error-message" role="alert">{{ invalid }}</p>
        <div class="editor-actions"><span>应用后同步终端配置</span><button type="submit" class="primary">{{ busy ? '正在应用…' : '应用配置' }}</button></div>
      </fieldset>
    </form>
    <div class="table-wrap"><table><thead><tr><th>接口 / 状态</th><th>IP / 掩码</th><th>操作</th></tr></thead><tbody>
      <tr v-for="port in state.ports" :key="port.id"><td><span class="mono">{{ port.id }}</span><small class="port-detail">{{ status(port) }}<template v-if="physical(port.id) || port.id.startsWith('Eth-Trunk')"> · {{ port.mode }}<template v-if="port.mode==='ACCESS'"> · VLAN {{ port.vlan }}</template></template><template v-else> · 逻辑接口</template></small></td><td class="mono">{{ port.ipAddress || '未配置' }}<small class="port-detail">{{ port.mask || '—' }}</small></td><td><div class="port-actions"><button class="secondary" :disabled="locked" :aria-label="`编辑 ${port.id}`" @click="open(port)">编辑</button><button v-if="physical(port.id)" class="secondary" :disabled="busy" :aria-label="`${port.cableConnected ? '拔线' : '接线'} ${port.id}`" @click="execute({type:'CABLE',portId:port.id,enabled:!port.cableConnected})">{{ port.cableConnected ? '拔线' : '接线' }}</button><button class="delete-button" :disabled="locked" :aria-label="`删除 ${port.id}`" @click="deleting=port.id">删除</button></div></td></tr>
      <tr v-if="!state.ports.length"><td colspan="3" class="empty-table">还没有接口，点击“新增接口”开始配置。</td></tr>
    </tbody></table></div>
    <div v-if="deleting" class="delete-confirmation" role="alert"><p>删除 <strong>{{ deleting }}</strong> 及其接口配置？{{ physical(deleting) ? '此物理口重启后也不会恢复。' : '已 save 的旧配置会在重启后恢复，需再次 save 才能保留删除。' }}</p><button class="secondary" :disabled="busy" @click="deleting=''">取消</button><button class="danger" :disabled="locked" @click="remove(deleting)">确认删除</button></div>
    <details class="interface-guide"><summary>接口类型与配置说明</summary><p>教材中的 GE / Ethernet 是物理端口；Vlanif、LoopBack、Eth-Trunk 是逻辑接口。IP、掩码是接口参数。Console / VTY 登录配置在终端完成；TCP / UDP 端口属于服务或 ACL，不能作为网线接口新增。</p><p>新增物理口作为仿真硬件保留。IP、VLAN 和逻辑接口等未 save 的修改会在断电重启后丢失；重启后端会重置全部状态。接线仅记录物理动作，不代表协议连通。</p></details>
  </section>
</template>
