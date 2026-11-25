<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { DEVICE_KINDS, IPV4, MASK, MAC, kindMeta, randomMac } from '../lab/deviceKinds'
import type { DeviceRequest, Snapshot } from '../lab/types'

const emit = defineEmits<{ created: [snapshot: Snapshot]; close: [] }>()
const props = defineProps<{ levelId: string; add: (request: DeviceRequest) => Promise<Snapshot | null> }>()

const step = ref<1 | 2>(1), kind = ref(''), submitting = ref(false), formError = ref('')
const form = reactive({ name: '', interfaceCount: 4, mac: '', ipAddress: '', mask: '255.255.255.0', gateway: '', webServer: false })
const meta = computed(() => kindMeta(kind.value))
const isHost = computed(() => meta.value?.cli === 'HOST')

function choose(id: string) {
  kind.value = id; formError.value = ''
  const k = kindMeta(id)!
  form.name = ''; form.interfaceCount = k.defaultInterfaces; form.mac = ''
  form.ipAddress = ''; form.mask = '255.255.255.0'; form.gateway = ''; form.webServer = false
  step.value = 2
}
function validate(): string {
  if (form.name && !/^[A-Za-z0-9_-]{1,32}$/.test(form.name)) return '设备名须为1-32位字母、数字、下划线或连字符。'
  if (!isHost.value) {
    if (form.interfaceCount < 1 || form.interfaceCount > 20) return '接口数量应为 1-20。'
    return ''
  }
  if (form.mac && !MAC.test(form.mac)) return 'MAC 地址格式应为 00-25-9E-01-02-03，留空则自动生成。'
  if (!IPV4.test(form.ipAddress)) return '请填写本机地址（IPv4），与 eNSP 基础配置一致。'
  if (!MASK.test(form.mask)) return '子网掩码应为点分格式或 0-32 前缀长度。'
  if (form.gateway && !IPV4.test(form.gateway)) return '网关应为合法的 IPv4 地址，或留空。'
  return ''
}
async function submit() {
  formError.value = validate()
  if (formError.value || submitting.value) return
  submitting.value = true
  const k = meta.value!
  const snapshot = await props.add({
    levelId: props.levelId, kind: k.id, name: form.name.trim() || k.defaultHostname,
    ...(isHost.value
      ? { mac: form.mac.toUpperCase(), ipAddress: form.ipAddress, mask: form.mask, gateway: form.gateway, webServer: k.id === 'server' ? form.webServer : undefined }
      : { interfaceCount: form.interfaceCount }),
  })
  submitting.value = false
  if (snapshot) emit('created', snapshot)
}
</script>
<template>
  <div class="dialog-backdrop" role="dialog" aria-modal="true" aria-label="新增设备">
    <div class="dialog-card">
      <div class="panel-heading">
        <div><span class="section-kicker">ADD DEVICE</span><h2>{{ step === 1 ? '选择设备类型' : `新增${meta?.label}` }}</h2></div>
        <button class="text-button" type="button" @click="emit('close')">关闭</button>
      </div>
      <p class="dialog-note">类型与《虚拟仿真实验汇总1023》一致，暂不支持防火墙等其他设备。</p>
      <div v-if="step === 1" class="kind-grid">
        <button v-for="k in DEVICE_KINDS" :key="k.id" class="kind-card" type="button" @click="choose(k.id)">
          <strong>{{ k.label }}</strong><small>{{ k.hint }}</small>
        </button>
      </div>
      <form v-else class="kind-form" @submit.prevent="submit">
        <button class="text-button" type="button" @click="step = 1">← 重新选择类型</button>
        <label>设备名称<input v-model="form.name" :placeholder="`留空使用默认名 ${meta?.defaultHostname}`" maxlength="32" autocomplete="off"></label>
        <template v-if="!isHost">
          <label>接口数量<input v-model.number="form.interfaceCount" type="number" min="1" max="20"></label>
          <p class="dialog-note">物理接口按 GigabitEthernet0/0/x 生成，与 eNSP 型号面板一致。</p>
        </template>
        <template v-else>
          <label>MAC 地址
            <span class="field-row">
              <input v-model="form.mac" placeholder="留空自动生成" autocomplete="off">
              <button class="secondary small" type="button" @click="form.mac = randomMac()">随机</button>
            </span>
          </label>
          <label>本机地址（IPv4）*<input v-model="form.ipAddress" placeholder="如 192.168.1.10" autocomplete="off"></label>
          <label>子网掩码*<input v-model="form.mask" placeholder="如 255.255.255.0 或 24"></label>
          <label>网关<input v-model="form.gateway" placeholder="如 192.168.1.1，可留空" autocomplete="off"></label>
          <label v-if="kind === 'server'" class="checkbox-row"><input v-model="form.webServer" type="checkbox">开启 Web 服务</label>
        </template>
        <p v-if="formError" class="error-message" role="alert">{{ formError }}</p>
        <button class="primary" type="submit" :disabled="submitting">{{ submitting ? '正在创建…' : '创建设备' }}</button>
      </form>
    </div>
  </div>
</template>

<style scoped>
.dialog-backdrop { position: fixed; inset: 0; background: rgba(8, 16, 24, 0.55); display: flex; align-items: center; justify-content: center; z-index: 40; }
.dialog-card { width: min(520px, 92vw); max-height: 86vh; overflow: auto; background: #fff; border-radius: 12px; padding: 18px 20px; box-shadow: 0 18px 48px rgba(8, 16, 24, 0.35); }
.dialog-note { font-size: 12px; color: #5b6b7a; margin: 6px 0 10px; }
.kind-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(150px, 1fr)); gap: 10px; }
.kind-card { display: flex; flex-direction: column; gap: 4px; padding: 14px 12px; border: 1px solid #d4dee8; border-radius: 10px; background: #f7fafc; cursor: pointer; text-align: left; }
.kind-card:hover { border-color: #2c6fad; background: #eef5fb; }
.kind-card small { color: #5b6b7a; }
.kind-form { display: flex; flex-direction: column; gap: 10px; }
.kind-form label { display: flex; flex-direction: column; gap: 4px; font-size: 13px; }
.kind-form input { padding: 7px 9px; border: 1px solid #c8d4e0; border-radius: 8px; font-size: 14px; }
.field-row { display: flex; gap: 8px; align-items: center; }
.field-row input { flex: 1; }
.checkbox-row { flex-direction: row !important; align-items: center; gap: 6px !important; }
.checkbox-row input { width: auto; }
.small { padding: 6px 10px; font-size: 12px; }
</style>
