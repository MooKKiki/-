export interface Device { id: string; name: string; kind: string; interfaces: string[] }
export interface DeviceRequest { levelId: string; kind: string; name?: string; interfaceCount?: number; mac?: string; ipAddress?: string; mask?: string; gateway?: string; webServer?: boolean }
export interface Tab { levelId: string; deviceId: string; name: string; kind: string }
export interface Level { id: string; title: string; projectId: string; devices: Device[]; stepCount: number; chunkCount: number; issues: string[] }
export interface Port { id: string; adminUp: boolean; cableConnected: boolean; mode: string; vlan: number; ipAddress: string; mask: string }
export interface State { hostname: string; poweredOn: boolean; view: string; context: string; ports: Port[]; vlans: number[]; routes: { destination: string; mask: string; nextHop: string; interfaceId: string }[]; pendingConfirmation: string }
export interface Snapshot { kbVersion: string; levelId: string; deviceId: string; revision: number; configured: boolean; model: string; state: State; prompt: string; lastResult: { accepted: boolean; code: string; explanation: string } | null }
export interface Chunk { id: string; levelId: string; deviceId: string; type: string; content: string; reviewStatus: string; source: string }
export interface Result { requestId: string; accepted: boolean; code: string; output: string; explanation: string; snapshot: Snapshot; evidence: Chunk[] }
export interface Completion { line: string; candidates: string[] }
export interface InterfaceConfig { ipAddress: string; mask: string; adminUp: boolean; mode: string; vlan: number }
export type Action = { type: 'COMMAND'; command: string } | { type: 'POWER'; enabled: boolean } | { type: 'CABLE'; portId: string; enabled: boolean }
  | { type: 'INTERFACE_ADD' | 'INTERFACE_UPDATE'; portId: string; interfaceConfig: InterfaceConfig }
  | { type: 'INTERFACE_DELETE'; portId: string }
