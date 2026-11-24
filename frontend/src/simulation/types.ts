export interface SimPort { id: string; adminUp: boolean; cableConnected: boolean; mode: 'ACCESS' | 'TRUNK' | 'HYBRID'; vlan: number }
export interface SimState {
  hostname: string; poweredOn: boolean; view: 'USER' | 'SYSTEM' | 'INTERFACE' | 'VLAN'; context: string
  vlans: number[]; ports: SimPort[]; pendingConfirmation: string; configuration: string
}
export interface SimResult { requestId: string; revision: number; accepted: boolean; output: string; explanation: string; state: SimState }
export interface SimSnapshot { revision: number; state: SimState; configured: boolean; model: string; lastResult: SimResult | null }
export type SimAction = { type: 'COMMAND'; command: string } | { type: 'CABLE'; portId: string; enabled: boolean } | { type: 'POWER'; enabled: boolean }
export function promptFor(state: SimState): string {
  if (!state.poweredOn) return '(power off) '
  if (state.pendingConfirmation) return '[Y/N] '
  if (state.view === 'USER') return `<${state.hostname}>`
  if (state.view === 'INTERFACE') return `[${state.hostname}-${state.context}]`
  if (state.view === 'VLAN') return `[${state.hostname}-vlan${state.context}]`
  return `[${state.hostname}]`
}
