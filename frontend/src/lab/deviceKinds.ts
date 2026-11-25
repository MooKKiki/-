export interface DeviceKindMeta {
  id: string
  label: string
  hint: string
  cli: 'VRP' | 'HOST'
  defaultHostname: string
  defaultInterfaces: number
}

/** 与后端 DeviceKinds.java 及教材文档设备清单保持一致，仅 5 种类型 */
export const DEVICE_KINDS: DeviceKindMeta[] = [
  { id: 'switch-l2', label: '二层交换机', hint: 'S3700 · VLAN/聚合/端口安全', cli: 'VRP', defaultHostname: 'Huawei', defaultInterfaces: 4 },
  { id: 'switch-l3', label: '三层交换机', hint: 'S5700 · Vlanif 互联/VRRP', cli: 'VRP', defaultHostname: 'Quidway', defaultInterfaces: 4 },
  { id: 'router', label: '路由器', hint: '静态路由/OSPF/NAT/ACL', cli: 'VRP', defaultHostname: 'Huawei', defaultInterfaces: 4 },
  { id: 'pc', label: 'PC', hint: '基础配置：MAC/IP/掩码/网关', cli: 'HOST', defaultHostname: 'PC', defaultInterfaces: 1 },
  { id: 'server', label: '服务器', hint: '被访问目标 · Web 服务开关', cli: 'HOST', defaultHostname: 'Server', defaultInterfaces: 1 },
]

export const kindMeta = (id: string) => DEVICE_KINDS.find(k => k.id === id)

export const IPV4 = /^(?:(?:25[0-5]|2[0-4]\d|1?\d?\d)\.){3}(?:25[0-5]|2[0-4]\d|1?\d?\d)$/
export const MASK = /^((?:25[0-5]|2[0-4]\d|1?\d?\d)\.){3}(?:25[0-5]|2[0-4]\d|1?\d?\d)$|^(?:3[0-2]|[12]?\d)$/
export const MAC = /^([0-9A-Fa-f]{2}-){5}[0-9A-Fa-f]{2}$/

/** 与文档图1-19/1-20 场景对应：MAC 留空由后端自动生成，可手改 */
export function randomMac() {
  const hex = (n: number) => Array.from({ length: n }, () => '0123456789ABCDEF'[Math.floor(Math.random() * 16)]).join('')
  return `00-25-9E-${hex(2)}-${hex(2)}-${hex(2)}`
}
