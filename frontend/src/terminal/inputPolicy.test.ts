import { describe, expect, it } from 'vitest'
import { isMultilinePaste, encodeInput, decodeTerminalChunk } from './inputPolicy'

describe('terminal input boundaries', () => {
  it('rejects the entire multiline paste including a trailing newline', () => {
    for (const value of ['system-view\nsysname test', 'save\r', 'a\r\nb', 'a\u2028b', 'a\u2029b']) {
      expect(isMultilinePaste(value)).toBe(true)
    }
    expect(isMultilinePaste('display current-configuration')).toBe(false)
  })

  it('sends Tab and Enter once without resending a prefix', () => {
    expect(encodeInput(1, 'sys')).toEqual({ type: 'terminal.input', inputSeq: 1, text: 'sys' })
    expect(encodeInput(2, '\t').text).toBe('\t')
    expect(encodeInput(3, '\r').text).toBe('\r')
  })

  it('retains multibyte text split between network chunks', () => {
    const decoder = new TextDecoder('utf-8')
    expect(decodeTerminalChunk(decoder, '5L0=')).toBe('')
    expect(decodeTerminalChunk(decoder, 'oA==')).toBe('你')
  })
})
