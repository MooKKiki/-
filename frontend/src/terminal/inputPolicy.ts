export function isMultilinePaste(text: string): boolean {
  return /[\r\n\u2028\u2029]/u.test(text)
}
export function encodeInput(inputSeq: number, text: string) {
  return { type: 'terminal.input' as const, inputSeq, text }
}
export function decodeTerminalChunk(decoder: TextDecoder, base64: string): string {
  const bytes = Uint8Array.from(atob(base64), character => character.charCodeAt(0))
  return decoder.decode(bytes, { stream: true })
}
