import { ref } from 'vue'
import type { Action, Chunk, Completion, Device, DeviceRequest, Level, Result, Snapshot, Tab } from './types'

export function useLab() {
  const levels = ref<Level[]>([]), levelId = ref(''), deviceId = ref('')
  const snapshot = ref<Snapshot | null>(null), busy = ref(false), loading = ref(false), error = ref(''), data = ref('')
  const evidence = ref<Chunk[]>([]), tabs = ref<Tab[]>([]), devices = ref<Device[]>([])
  let generation = 0
  async function json<T>(url: string, options?: RequestInit): Promise<T> {
    const response = await fetch(url, options)
    const value = await response.json()
    if (!response.ok) throw new Error(value.message || `请求失败（${response.status}）`)
    return value as T
  }
  function params() { return new URLSearchParams({ levelId: levelId.value, deviceId: deviceId.value }) }
  async function select(level: string, device: string) {
    if (busy.value) return
    const mine = ++generation
    levelId.value = level; deviceId.value = device; snapshot.value = null; evidence.value = []; error.value = ''; loading.value = true
    if (!device) { loading.value = false; return }
    try {
      const value = await json<Snapshot>(`/api/lab?${params()}`)
      if (mine === generation) snapshot.value = value
    } catch (e) { if (mine === generation) error.value = e instanceof Error ? e.message : '读取场景失败' }
    finally { if (mine === generation) loading.value = false }
  }
  async function init() {
    try {
      const catalog = await json<{ levels: Level[] }>('/api/lab/catalog')
      levels.value = catalog.levels
      // 启动默认进入关卡一：只预置一台 S3700 交换机（主机名 huawei），其余设备需手动新增。
      const first = catalog.levels.find(l => l.id === 'p01-l01') || catalog.levels[0]
      if (first) { await loadDevices(first.id); await select(first.id, first.devices[0]?.id || ''); if (first.devices[0]) addTab(first.devices[0]) }
    } catch { error.value = '无法读取实验目录，请确认新版 Java 后端已启动。' }
  }
  function addTab(device: Device) {
    if (!tabs.value.some(t => t.levelId === levelId.value && t.deviceId === device.id))
      tabs.value.push({ levelId: levelId.value, deviceId: device.id, name: device.name, kind: device.kind })
  }
  async function loadDevices(level = levelId.value) {
    const fallback = levels.value.find(l => l.id === level)?.devices ?? []
    devices.value = fallback
    if (!level) return
    try {
      const value = await json<{ devices: Device[] }>(`/api/lab/devices?levelId=${encodeURIComponent(level)}`)
      if (levelId.value === level) devices.value = value.devices
    } catch { /* 目录设备列表兜底，新增设备接口不可用时不阻断实验 */ }
  }
  async function openDevice(device: Device) {
    if (busy.value) return
    if (levelId.value && device.id === deviceId.value) return
    addTab(device)
    await select(levelId.value, device.id)
  }
  async function closeTab(target: Tab) {
    tabs.value = tabs.value.filter(t => !(t.levelId === target.levelId && t.deviceId === target.deviceId))
    if (target.deviceId !== deviceId.value) return
    const last = tabs.value[tabs.value.length - 1]
    if (last) await select(last.levelId, last.deviceId)
    else { deviceId.value = ''; snapshot.value = null; evidence.value = [] }
  }
  async function addDevice(request: DeviceRequest): Promise<Snapshot | null> {
    if (busy.value) return null
    error.value = ''
    try {
      const value = await json<Snapshot>('/api/lab/devices', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(request) })
      await loadDevices(request.levelId)
      const created = devices.value.find(d => d.id === value.deviceId)
      if (created) addTab(created)
      await select(value.levelId, value.deviceId)
      return value
    } catch (e) { error.value = e instanceof Error ? e.message : '新增设备失败'; return null }
  }
  async function removeDevice(target: Tab) {
    error.value = ''
    try {
      await json(`/api/lab/devices/${encodeURIComponent(target.deviceId)}?levelId=${encodeURIComponent(target.levelId)}`, { method: 'DELETE' })
      await closeTab(target)
      await loadDevices()
    } catch (e) { error.value = e instanceof Error ? e.message : '删除设备失败' }
  }
  async function submit(action: Action) {
    if (!snapshot.value || busy.value || loading.value) return null
    busy.value = true; error.value = ''; const mine = generation
    try {
      const value = await json<Result>('/api/lab/events', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ ...action, requestId: crypto.randomUUID(), expectedRevision: snapshot.value.revision, levelId: levelId.value, deviceId: deviceId.value, data: data.value }) })
      if (mine === generation) { snapshot.value = value.snapshot; evidence.value = value.evidence }
      return value
    } catch (e) { error.value = e instanceof Error ? e.message : '请求失败，请刷新状态后重试'; return null }
    finally { busy.value = false }
  }
  async function complete(line: string): Promise<Completion> {
    if (!snapshot.value || busy.value || loading.value) return { line, candidates: [] }
    const mine = generation, revision = snapshot.value.revision
    const query = params(); query.set('revision', String(revision)); query.set('line', line)
    try {
      const value = await json<Completion>(`/api/lab/completion?${query}`)
      return mine === generation && revision === snapshot.value?.revision ? value : { line, candidates: [] }
    } catch (e) { error.value = e instanceof Error ? e.message : '补全失败'; return { line, candidates: [] } }
  }
  return { levels, levelId, deviceId, snapshot, busy, loading, error, data, evidence, tabs, devices, init, select, submit, complete, openDevice, closeTab, loadDevices, addDevice, removeDevice }
}
