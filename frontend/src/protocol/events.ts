export type LinkState = 'UP' | 'DOWN' | 'UNKNOWN'
export interface Endpoint { protocol: string; host: string; port: number; available: boolean }
export interface DeviceInfo { id: string; name: string; charset: string; terminal: Endpoint; monitor: Endpoint }
export interface Port { id: string; admin: LinkState; link: LinkState; protocol: LinkState }
export interface PortSnapshot {
  revision: number
  monitoring: 'NOT_CONFIGURED' | 'UNKNOWN' | 'FRESH' | 'STALE'
  observedAt: string | null
  ports: Port[]
}
export type ServerEvent =
  | { type: 'terminal.output'; seq: number; data: string }
  | { type: 'session.state'; seq: number; connection: 'CONNECTED' | 'DISCONNECTED'; view: string; phase: string; result: string }
  | { type: 'ports.snapshot'; seq: number; snapshot: PortSnapshot }
  | { type: 'app.error'; seq: number; code: string; message: string }

// Minimal runtime guards: server payloads are not trusted merely because TypeScript has a type.
export function isServerEvent(value: unknown): value is ServerEvent {
  if (!value || typeof value !== 'object') return false
  const event = value as Record<string, unknown>
  if (!Number.isSafeInteger(event.seq) || Number(event.seq) < 1) return false
  switch (event.type) {
    case 'terminal.output': return typeof event.data === 'string'
    case 'session.state': return (event.connection === 'CONNECTED' || event.connection === 'DISCONNECTED')
      && ['view', 'phase', 'result'].every(key => typeof event[key] === 'string')
    case 'ports.snapshot': return isPortSnapshot(event.snapshot)
    case 'app.error': return typeof event.code === 'string' && typeof event.message === 'string'
    default: return false
  }
}

export function isPortSnapshot(value: unknown): value is PortSnapshot {
  if (!value || typeof value !== 'object') return false
  const data = value as PortSnapshot
  return Number.isSafeInteger(data.revision) && data.revision >= 0
    && ['NOT_CONFIGURED', 'UNKNOWN', 'FRESH', 'STALE'].includes(data.monitoring)
    && (data.observedAt === null || typeof data.observedAt === 'string')
    && Array.isArray(data.ports) && data.ports.every(port => port && typeof port.id === 'string'
      && [port.admin, port.link, port.protocol].every(state => ['UP', 'DOWN', 'UNKNOWN'].includes(state)))
}
