<script setup lang="ts">
import { nextTick, onMounted, onBeforeUnmount, ref, watch } from 'vue'
import { Terminal } from '@xterm/xterm'
import { FitAddon } from '@xterm/addon-fit'
import '@xterm/xterm/css/xterm.css'
import { isMultilinePaste } from '../terminal/inputPolicy'
import type { Completion } from '../lab/types'
const props = defineProps<{ prompt: string; busy: boolean; complete: (line: string) => Promise<Completion> }>()
const emit = defineEmits<{ command: [text: string]; notice: [text: string] }>()
const host = ref<HTMLDivElement>(), exit = ref<HTMLButtonElement>()
let terminal: Terminal | undefined, observer: ResizeObserver | undefined
let line = '', editVersion = 0, disposed = false, escape = false, completionBusy = false, submitting = false
function redraw() { terminal?.write('\r\x1b[2K' + props.prompt + line) }
const clean = (s: string) => s.replace(/\x1b\[[0-?]*[ -/]*[@-~]/gu, '').replace(/[\x00-\x08\x0b-\x1f\x7f]/gu, '')
async function tabComplete() {
  if (completionBusy) return
  completionBusy = true; const version = editVersion, original = line
  try {
    const result = await props.complete(original)
    if (disposed || version !== editVersion || props.busy || submitting) return
    line = result.line
    if (result.candidates.length > 1) terminal?.write('\r\n' + result.candidates.join('  ') + '\r\n')
    else if (!result.candidates.length) emit('notice', '没有匹配的补全项；请检查命令或参数。')
    redraw()
  } finally { completionBusy = false }
}
function input(text: string) {
  if (props.busy || submitting) return
  for (const char of text) {
    if (char === '\x1b') { escape = true; continue }
    if (escape) { if (/[A-Za-z~]/u.test(char)) escape = false; continue }
    if (char === '\t') { void tabComplete(); continue }
    if ((char === '\r' || char === '\n') && completionBusy) { emit('notice', '正在补全，请候选返回后再按 Enter。'); return }
    editVersion++
    if (char === '\r' || char === '\n') {
      const command = line.trim(); line = ''; terminal?.write('\r\n')
      if (command) { submitting = true; emit('command', command); return }
      redraw()
    } else if (char === '\x7f' || char === '\b') { line = Array.from(line).slice(0, -1).join(''); redraw() }
    else if (char === '\x03') { line = ''; terminal?.write('^C\r\n'); redraw() }
    else if (char >= ' ' && char !== '\x7f' && line.length < 2000) { line += char; terminal?.write(char) }
  }
}
function paste(event: ClipboardEvent) {
  if (isMultilinePaste(event.clipboardData?.getData('text/plain') || '')) { event.preventDefault(); event.stopImmediatePropagation(); emit('notice', '请逐条输入，已阻止多行粘贴。') }
}
onMounted(() => {
  terminal = new Terminal({ cursorBlink: true, fontFamily: 'Consolas, monospace', fontSize: 14, lineHeight: 1.3, scrollback: 3000, theme: { background: '#0d1520', foreground: '#d9e7f3', cursor: '#69dec1' } })
  const fit = new FitAddon(); terminal.loadAddon(fit); terminal.open(host.value!); fit.fit(); terminal.onData(input)
  terminal.attachCustomKeyEventHandler(event => {
    if (event.ctrlKey && event.shiftKey && event.key === 'F6') { event.preventDefault(); exit.value?.focus(); return false }
    return true
  })
  host.value?.addEventListener('paste', paste, true)
  observer = new ResizeObserver(() => { fit.fit() }); observer.observe(host.value!)
  terminal.write('网页设备实验 · 输入完整命令后按 Enter\r\n缩写请先按 Tab 补全；每次只处理你提交的一条命令。\r\n\r\n'); redraw()
})
watch(() => props.prompt, () => { if (!submitting && !props.busy) redraw() })
watch(() => props.busy, value => { if (terminal) terminal.options.disableStdin = value })
onBeforeUnmount(() => { disposed = true; observer?.disconnect(); host.value?.removeEventListener('paste', paste, true); terminal?.dispose() })
defineExpose({ finish: async (output: string, physical = false) => {
  await nextTick(); submitting = false
  terminal?.write('\r\x1b[2K')
  if (physical) terminal?.write('\r\n')
  if (output) terminal?.write(clean(output).replace(/\r?\n/gu, '\r\n') + '\r\n')
  redraw()
} })
</script>
<template>
  <div class="terminal-surface lab-terminal"><div ref="host" class="terminal-container" aria-label="设备命令终端"></div></div>
  <div class="terminal-help"><span><kbd>Tab</kbd> 补全后 <kbd>Enter</kbd> 提交 · <kbd>Ctrl+C</kbd> 清空输入</span><button ref="exit" class="text-button">退出终端焦点 · Ctrl+Shift+F6</button></div>
</template>
