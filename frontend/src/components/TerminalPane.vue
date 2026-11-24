<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { Terminal } from '@xterm/xterm'
import { FitAddon } from '@xterm/addon-fit'
import '@xterm/xterm/css/xterm.css'
import { isMultilinePaste } from '../terminal/inputPolicy'

const props = defineProps<{ connected: boolean }>()
const emit = defineEmits<{ input: [text: string]; notice: [text: string] }>()
const container = ref<HTMLDivElement>()
const exitButton = ref<HTMLButtonElement>()
let terminal: Terminal | undefined
let observer: ResizeObserver | undefined

function onPaste(event: ClipboardEvent) {
  if (isMultilinePaste(event.clipboardData?.getData('text/plain') ?? '')) {
    event.preventDefault()
    event.stopImmediatePropagation()
    emit('notice', '已拒绝整段多行粘贴，请每次输入一条命令。')
  }
}

onMounted(() => {
  terminal = new Terminal({
    disableStdin: !props.connected,
    cursorBlink: true,
    fontFamily: 'Cascadia Code, Consolas, monospace',
    fontSize: 14,
    lineHeight: 1.3,
    scrollback: 3000,
    theme: { background: '#111b2a', foreground: '#d7e4f5', cursor: '#67dbd0', selectionBackground: '#304761' },
  })
  const fit = new FitAddon()
  terminal.loadAddon(fit)
  terminal.open(container.value!)
  fit.fit()
  terminal.onData(text => emit('input', text))
  terminal.attachCustomKeyEventHandler(event => {
    if (event.ctrlKey && event.shiftKey && event.key === 'F6') {
      event.preventDefault()
      exitButton.value?.focus()
      return false
    }
    return true
  })
  container.value!.addEventListener('paste', onPaste, true)
  observer = new ResizeObserver(() => fit.fit())
  observer.observe(container.value!)
})

watch(() => props.connected, value => {
  if (terminal) {
    terminal.options.disableStdin = !value
    if (value) terminal.focus()
  }
})

onBeforeUnmount(() => {
  container.value?.removeEventListener('paste', onPaste, true)
  observer?.disconnect()
  terminal?.dispose()
})

defineExpose({ write: (text: string) => terminal?.write(text), clear: () => terminal?.reset() })
</script>

<template>
  <div class="terminal-surface">
    <div ref="container" class="terminal-container" aria-label="交换机交互终端"></div>
    <div v-if="!connected" class="terminal-empty">
      <span class="terminal-symbol">&gt;_</span>
      <strong>等待设备连接</strong>
      <span>真实设备输出将在这里显示</span>
    </div>
  </div>
  <div class="terminal-help">
    <span><kbd>Tab</kbd> 补全 <kbd>Enter</kbd> 执行 <kbd>Ctrl+C</kbd> 中断</span>
    <button ref="exitButton" class="text-button" type="button">终端外焦点 · Ctrl+Shift+F6</button>
  </div>
</template>
