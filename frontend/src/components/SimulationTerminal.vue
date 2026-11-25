<script setup lang="ts">
import { onMounted, onBeforeUnmount, ref, watch, nextTick } from 'vue'
import { Terminal } from '@xterm/xterm'
import { FitAddon } from '@xterm/addon-fit'
import '@xterm/xterm/css/xterm.css'
import { complete } from '../simulation/completion'
import { promptFor, type SimState } from '../simulation/types'
import { isMultilinePaste } from '../terminal/inputPolicy'
const props = defineProps<{ state: SimState; busy: boolean }>()
const emit = defineEmits<{ command: [command: string]; notice: [message: string] }>()
const host = ref<HTMLDivElement>()
const exit = ref<HTMLButtonElement>()
let terminal: Terminal | undefined
let observer: ResizeObserver | undefined
let line = ''
let escapeSequence = false
const clean = (text: string) => text.replace(/\x1b\[[0-?]*[ -/]*[@-~]/gu, '').replace(/[\x00-\x08\x0b-\x1f\x7f]/gu, '')
function redraw() { terminal?.write('\r\x1b[2K' + promptFor(props.state) + line) }
function input(text: string) {
  if (props.busy) return
  for (const char of text) {
    if (char === '\x1b') { escapeSequence = true; continue }
    if (escapeSequence) { if (/[A-Za-z~]/u.test(char)) escapeSequence = false; continue }
    if (char === '\r' || char === '\n') {
      const command = line.trim(); line = ''; terminal?.write('\r\n')
      if (command) { emit('command', command); return }
      redraw()
    } else if (char === '\t') {
      const completion = complete(line, props.state); line = completion.line
      if (completion.candidates.length > 1) terminal?.write('\r\n' + completion.candidates.join('  ') + '\r\n')
      redraw()
    } else if (char === '\x7f' || char === '\b') { line = Array.from(line).slice(0,-1).join(''); redraw() }
    else if (char === '\x03') { line = ''; terminal?.write('^C\r\n'); redraw() }
    else if (char >= ' ' && line.length < 2000) { line += char; terminal?.write(char) }
  }
}
function onPaste(event: ClipboardEvent) {
  if (isMultilinePaste(event.clipboardData?.getData('text/plain') ?? '')) {
    event.preventDefault(); event.stopImmediatePropagation(); emit('notice','已拒绝多行粘贴，请逐条提交。')
  }
}
onMounted(() => {
  terminal = new Terminal({ cursorBlink: true, fontSize: 14, fontFamily: 'Cascadia Code, Consolas, monospace', lineHeight: 1.3, scrollback: 3000,
    theme: { background: '#111b2a', foreground: '#d7e4f5', cursor: '#67dbd0' } })
  const fit = new FitAddon(); terminal.loadAddon(fit); terminal.open(host.value!); fit.fit()
  terminal.onData(input)
  terminal.attachCustomKeyEventHandler(event => {
    if (event.ctrlKey && event.shiftKey && event.key === 'F6') { event.preventDefault(); exit.value?.focus(); return false }
    return true
  })
  host.value!.addEventListener('paste',onPaste,true)
  observer = new ResizeObserver(() => { fit.fit(); redraw() }); observer.observe(host.value!)
  terminal.write('AI 交换机仿真 · 回显由模型生成\r\n\r\n'); redraw()
})
watch(() => props.busy, value => { if (terminal) terminal.options.disableStdin = value })
watch(() => props.state, () => { if (!props.busy) redraw() })
onBeforeUnmount(() => { observer?.disconnect(); host.value?.removeEventListener('paste',onPaste,true); terminal?.dispose() })
defineExpose({ finish: async (output: string, physical = false) => {
  await nextTick()
  terminal?.write('\r\x1b[2K')
  if (physical) terminal?.write('\r\n')
  if (output) terminal?.write(clean(output).replace(/\r?\n/gu,'\r\n') + '\r\n')
  redraw()
} })
</script>
<template>
  <div class="terminal-surface"><div ref="host" class="terminal-container" aria-label="AI 仿真命令终端"></div></div>
  <div class="terminal-help"><span><kbd>Tab</kbd> 本地补全 <kbd>Enter</kbd> AI 分析 <kbd>Ctrl+C</kbd> 清空输入</span><button ref="exit" class="text-button">退出终端焦点 · Ctrl+Shift+F6</button></div>
</template>
