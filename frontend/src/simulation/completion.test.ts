import { describe, it, expect } from 'vitest'
import { complete } from './completion'
import type { SimState } from './types'

const state: SimState = { hostname: 'Huawei', poweredOn: true, view: 'USER', context: '', vlans: [1], ports: [], pendingConfirmation: '', configuration: '' }
describe('local completion is an editor, not model execution', () => {
  it('completes an unambiguous prefix', () => { expect(complete('sys',state).line).toBe('system-view ') })
  it('completes a subsequent keyword', () => { expect(complete('display cu',state).line).toBe('display current-configuration ') })
  it('does not offer interface configuration in user view', () => {
    const withPorts: SimState = { ...state, ports: [{ id: 'GigabitEthernet0/0/1', adminUp: true, cableConnected: false, mode: 'HYBRID', vlan: 1 }] }
    expect(complete('i', withPorts).candidates).toEqual([])
    expect(complete('interface g', { ...withPorts, view: 'SYSTEM' }).line).toBe('interface gigabitethernet0/0/1 ')
  })
  it('does not choose an ambiguous command', () => {
    const value = complete('s',state)
    expect(value.line).toBe('s')
    expect(value.candidates).toContain('save')
    expect(value.candidates).toContain('system-view')
  })
  it('uses current view and leaves arbitrary parameter input intact', () => {
    expect(complete('sys',{ ...state, view: 'SYSTEM' }).line).toBe('sysname ')
    expect(complete('sysname exam',{ ...state, view: 'SYSTEM' }).line).toBe('sysname exam')
  })
  it('does not complete at a confirmation prompt or while power is off', () => {
    expect(complete('s',{ ...state, poweredOn: false }).candidates).toEqual([])
    expect(complete('s',{ ...state, pendingConfirmation: 'save' }).candidates).toEqual([])
  })
})
