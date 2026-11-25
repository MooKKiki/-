import { afterEach, describe, expect, it, vi } from 'vitest'
import { useLab } from './useLab'
import type { Snapshot, Tab } from './types'
function snapshot(deviceId: string): Snapshot {
  return { kbVersion: 'v1', levelId: 'p03-l01', deviceId, revision: 0, configured: false, model: '', prompt: '<HUAWEI>', lastResult: null,
    state: { hostname: 'HUAWEI', poweredOn: true, view: 'USER', context: '', ports: [], vlans: [1], routes: [], pendingConfirmation: '' } }
}
const response = (value: unknown) => ({ ok: true, json: async () => value } as Response)
afterEach(() => vi.unstubAllGlobals())
describe('scoped terminal requests', () => {
  it('a late device response cannot overwrite the current device', async () => {
    let resolveFirst!: (value: Response) => void
    vi.stubGlobal('fetch', vi.fn().mockImplementationOnce(() => new Promise<Response>(resolve => { resolveFirst = resolve })).mockResolvedValueOnce(response(snapshot('R2'))))
    const lab = useLab()
    const first = lab.select('p03-l01', 'R1')
    await lab.select('p03-l01', 'R2')
    resolveFirst(response(snapshot('R1'))); await first
    expect(lab.snapshot.value?.deviceId).toBe('R2')
    expect(lab.loading.value).toBe(false)
  })
  it('completion only performs a read request and leaves revision unchanged', async () => {
    const fetch = vi.fn().mockResolvedValueOnce(response(snapshot('R1'))).mockResolvedValueOnce(response({ line: 'system-view ', candidates: ['system-view'] }))
    vi.stubGlobal('fetch', fetch)
    const lab = useLab(); await lab.select('p03-l01', 'R1')
    expect((await lab.complete('sys')).line).toBe('system-view ')
    expect(fetch.mock.calls[1]?.[0]).toContain('/completion?')
    expect(fetch.mock.calls[1]?.[1]).toBeUndefined()
    expect(lab.snapshot.value?.revision).toBe(0)
  })
  it('interface edits use the current revision and publish the server state', async () => {
    const updated = snapshot('R1'); updated.revision = 1
    updated.state.ports = [{ id: 'Vlanif20', ipAddress: '10.20.0.1', mask: '255.255.255.0', adminUp: true, cableConnected: false, mode: 'HYBRID', vlan: 1 }]
    let sent: Record<string, unknown> = {}
    vi.stubGlobal('fetch', vi.fn().mockResolvedValueOnce(response(snapshot('R1'))).mockImplementationOnce(async (_url, options) => {
      sent = JSON.parse(options.body)
      return response({ accepted: true, snapshot: updated, evidence: [] })
    }))
    const lab = useLab(); await lab.select('p03-l01', 'R1')
    await lab.submit({ type: 'INTERFACE_ADD', portId: 'Vlanif20', interfaceConfig: { ipAddress: '10.20.0.1', mask: '24', adminUp: true, mode: 'HYBRID', vlan: 1 } })
    expect(sent).toMatchObject({ type: 'INTERFACE_ADD', portId: 'Vlanif20', expectedRevision: 0, interfaceConfig: { mask: '24' } })
    expect(lab.snapshot.value?.state.ports[0]?.mask).toBe('255.255.255.0')
    expect(lab.snapshot.value?.revision).toBe(1)
    expect(lab.busy.value).toBe(false)
  })
  it('a failed interface edit preserves the last confirmed state', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValueOnce(response(snapshot('R1'))).mockResolvedValueOnce({ ok: false, json: async () => ({ message: '接口被静态路由引用' }) }))
    const lab = useLab(); await lab.select('p03-l01', 'R1')
    expect(await lab.submit({ type: 'INTERFACE_DELETE', portId: 'GigabitEthernet0/0/0' })).toBeNull()
    expect(lab.snapshot.value?.revision).toBe(0)
    expect(lab.error.value).toBe('接口被静态路由引用')
    expect(lab.busy.value).toBe(false)
  })
  it('addDevice posts the form, opens a tab and activates the new device', async () => {
    const created = snapshot('u1'); created.prompt = 'PC1>'
    const fetch = vi.fn()
      .mockResolvedValueOnce(response(created))
      .mockResolvedValueOnce(response({ devices: [{ id: 'u1', name: 'PC1', kind: 'pc', interfaces: ['Ethernet0/0/0'] }] }))
      .mockResolvedValueOnce(response(created))
    vi.stubGlobal('fetch', fetch)
    const lab = useLab(); lab.levelId.value = 'p03-l01'
    const result = await lab.addDevice({ levelId: 'p03-l01', kind: 'pc', name: 'PC1', ipAddress: '192.168.1.10', mask: '255.255.255.0', gateway: '192.168.1.1' })
    expect(result?.deviceId).toBe('u1')
    expect(fetch.mock.calls[0]?.[0]).toBe('/api/lab/devices')
    expect(JSON.parse(fetch.mock.calls[0]?.[1].body)).toMatchObject({ kind: 'pc', ipAddress: '192.168.1.10' })
    expect(lab.tabs.value).toEqual([{ levelId: 'p03-l01', deviceId: 'u1', name: 'PC1', kind: 'pc' }])
    expect(lab.deviceId.value).toBe('u1')
  })
  it('closing the active tab falls back to the remaining device without clearing backend state', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue(response(snapshot('R1'))))
    const lab = useLab()
    lab.levelId.value = 'p03-l01'
    const tabs: Tab[] = [{ levelId: 'p03-l01', deviceId: 'R1', name: 'R1', kind: 'router' }, { levelId: 'p03-l01', deviceId: 'S1', name: 'S1', kind: 'switch-l2' }]
    lab.tabs.value = tabs; lab.deviceId.value = 'S1'
    await lab.closeTab(tabs[1])
    expect(lab.tabs.value.map(t => t.deviceId)).toEqual(['R1'])
    expect(lab.deviceId.value).toBe('R1')
  })
})
