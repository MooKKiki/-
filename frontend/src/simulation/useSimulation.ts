import { ref } from 'vue'
import type { SimAction, SimResult, SimSnapshot } from './types'

export function useSimulation() {
  const snapshot = ref<SimSnapshot | null>(null)
  const busy = ref(false)
  const loading = ref(false)
  const message = ref('')
  const lastError = ref('')
  const history = ref<{ action: string; result: SimResult }[]>([])
  const extraData = ref('')
  async function refresh() {
    if (busy.value || loading.value) return
    loading.value = true
    try {
      const response = await fetch('/api/simulation')
      if (!response.ok) throw new Error('读取失败')
      const value = await response.json()
      if (!value?.state || !Array.isArray(value.state.ports) || !Number.isSafeInteger(value.revision)) throw new Error('返回格式不正确')
      snapshot.value = value as SimSnapshot
      message.value = value.configured ? 'AI 服务已配置，可以提交命令或场景操作。' : '请先配置模型服务；你可以输入命令，执行时会提示缺少配置。'
      lastError.value = ''
    } catch { lastError.value = '无法读取仿真场景，请确认 Java 后端已启动。' }
    finally { loading.value = false }
  }
  async function submit(action: SimAction): Promise<SimResult | null> {
    if (!snapshot.value || busy.value || loading.value) return null
    busy.value = true; lastError.value = ''; message.value = 'AI 正在结合当前状态分析操作…'
    try {
      const response = await fetch('/api/simulation/events', {
        method: 'POST', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ ...action, requestId: crypto.randomUUID(), expectedRevision: snapshot.value.revision, data: extraData.value }),
      })
      const value = await response.json()
      if (!response.ok) throw new Error(value.message || `请求失败（${response.status}）`)
      if (!value?.state || !Array.isArray(value.state.ports) || typeof value.accepted !== 'boolean' || typeof value.output !== 'string') throw new Error('AI 响应格式异常，请刷新状态。')
      const result = value as SimResult
      snapshot.value = { ...snapshot.value, revision: result.revision, state: result.state, lastResult: result }
      const label = action.type === 'COMMAND' ? action.command : action.type === 'POWER' ? (action.enabled ? '接通电源' : '断开电源') : `${action.portId} ${action.enabled ? '插入网线' : '拔出网线'}`
      history.value = [{ action: label, result }, ...history.value].slice(0, 10)
      message.value = result.accepted ? '分析完成，仿真状态已更新。' : '操作未被接受，设备状态保持不变。'
      return result
    } catch (error) {
      lastError.value = error instanceof Error ? error.message : '请求失败。'
      message.value = '此次请求未在页面应用；网络中断时请刷新确认服务器状态。不会自动重试。'
      return null
    } finally { busy.value = false }
  }
  return { snapshot, busy, loading, message, lastError, history, extraData, refresh, submit }
}
