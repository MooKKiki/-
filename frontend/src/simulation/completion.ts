import type { SimState } from './types'
export function complete(line: string, state: SimState): { line: string; candidates: string[] } {
  if (!state.poweredOn || state.pendingConfirmation) return { line, candidates: [] }
  const common = ['display current-configuration', 'display vlan', 'display interface', 'quit']
  const byView: Record<SimState['view'], string[]> = {
    USER: ['system-view', 'save'],
    SYSTEM: ['sysname', 'vlan batch', 'vlan', 'interface', 'undo vlan'],
    INTERFACE: ['shutdown', 'undo shutdown', 'port link-type access', 'port link-type trunk', 'port link-type hybrid', 'port default vlan', 'interface'],
    VLAN: ['quit'],
  }
  const words = line.toLowerCase().split(/\s+/u)
  const prefix = words.pop() ?? ''
  const interfaces = state.view === 'SYSTEM' || state.view === 'INTERFACE'
    ? state.ports.map(port => `interface ${port.id.toLowerCase()}`) : []
  const paths = [...common, ...byView[state.view], ...interfaces]
  const candidates = [...new Set(paths.map(path => path.split(' ')).filter(path =>
    words.every((word, i) => path[i] === word) && path[words.length]?.startsWith(prefix))
    .map(path => path[words.length]))].sort()
  if (candidates.length !== 1) return { line, candidates }
  return { line: line.slice(0, line.length - prefix.length) + candidates[0] + ' ', candidates }
}
