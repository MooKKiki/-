<script setup lang="ts">
import type { LinkState, PortSnapshot } from '../protocol/events'
defineProps<{ snapshot: PortSnapshot }>()
const label = (value: LinkState) => ({ UP: '启用 / UP', DOWN: '关闭 / DOWN', UNKNOWN: '未知' })[value]
</script>

<template>
  <div class="table-wrap">
    <table>
      <thead><tr><th>接口</th><th>管理状态</th><th>链路状态</th><th>协议状态</th></tr></thead>
      <tbody>
        <tr v-for="port in snapshot.ports" :key="port.id">
          <td class="mono">{{ port.id }}</td>
          <td>{{ label(port.admin) }}</td>
          <td>{{ label(port.link) }}</td>
          <td>{{ label(port.protocol) }}</td>
        </tr>
        <tr v-if="!snapshot.ports.length"><td colspan="4" class="empty-table">暂无接口观测数据<br><small>接入独立监测通道后显示真实状态</small></td></tr>
      </tbody>
    </table>
  </div>
</template>
