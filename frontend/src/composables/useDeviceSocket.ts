import { onBeforeUnmount, ref } from 'vue'
import { isServerEvent, type PortSnapshot } from '../protocol/events'
import { decodeTerminalChunk, encodeInput } from '../terminal/inputPolicy'

export function useDeviceSocket(output: (text: string) => void, updatePorts: (value: PortSnapshot) => void) {
  const status = ref<'CLOSED' | 'CONNECTING' | 'OPEN'>('CLOSED')
  const connected = ref(false)
  const view = ref('UNKNOWN')
  const notice = ref('尚未建立终端会话。')
  let socket: WebSocket | null = null
  let inputSeq = 0
  let serverSeq = 0
  let decoder: TextDecoder

  function disconnect() {
    const previous = socket
    socket = null
    previous?.close(1000, 'User disconnected')
    connected.value = false
    status.value = 'CLOSED'
    view.value = 'UNKNOWN'
  }

  function connect(charset: string) {
    if (status.value !== 'CLOSED') return
    try { decoder = new TextDecoder(charset) }
    catch { notice.value = `浏览器不支持设备编码 ${charset}。`; return }
    inputSeq = 0
    serverSeq = 0
    connected.value = false
    status.value = 'CONNECTING'
    notice.value = '正在检查终端连接…'
    const current = new WebSocket(`${location.protocol === 'https:' ? 'wss:' : 'ws:'}//${location.host}/ws/device`)
    socket = current
    current.onopen = () => {
      if (socket === current) status.value = 'OPEN'
    }
    current.onmessage = event => {
      if (socket !== current) return
      try {
        const value: unknown = JSON.parse(event.data)
        if (!isServerEvent(value) || value.seq <= serverSeq) throw new Error('invalid event')
        serverSeq = value.seq
        switch (value.type) {
          case 'terminal.output': output(decodeTerminalChunk(decoder, value.data)); break
          case 'session.state':
            connected.value = value.connection === 'CONNECTED'
            view.value = value.view
            notice.value = connected.value ? '设备终端已连接。' : '设备终端未连接。'
            break
          case 'ports.snapshot': updatePorts(value.snapshot); break
          case 'app.error': notice.value = value.message; break
        }
      } catch {
        notice.value = '收到无法解析的应用消息，连接已停止。'
        disconnect()
      }
    }
    current.onerror = () => {
      if (socket === current) notice.value = '无法建立应用连接，请确认后端已启动。'
    }
    current.onclose = event => {
      if (socket !== current) return
      if (connected.value || event.code !== 1000) notice.value = '终端连接已断开，输入不会自动重发。'
      connected.value = false
      status.value = 'CLOSED'
      view.value = 'UNKNOWN'
      socket = null
    }
  }

  function send(text: string) {
    if (!connected.value || socket?.readyState !== WebSocket.OPEN) return
    if (socket.bufferedAmount > 64 * 1024) {
      notice.value = '发送缓冲已满，连接停止；未确认的输入不会重发。'
      disconnect()
      return
    }
    socket.send(JSON.stringify(encodeInput(++inputSeq, text)))
  }

  onBeforeUnmount(disconnect)
  return { status, connected, view, notice, connect, disconnect, send }
}
