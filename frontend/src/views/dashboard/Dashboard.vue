<template>
  <div>
    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card" v-for="s in statCards" :key="s.label">
        <div :class="['stat-icon', s.color]"><el-icon size="22"><component :is="s.icon" /></el-icon></div>
        <div class="stat-info">
          <div class="stat-value">{{ summary[s.key] ?? '-' }}</div>
          <div class="stat-label">{{ s.label }}</div>
        </div>
      </div>
    </div>

    <!-- 图表区 -->
    <div class="charts-row">
      <!-- 出入库趋势 -->
      <div class="chart-card page-card">
        <div class="chart-title">近7天出入库趋势</div>
        <div ref="trendChart" class="chart-body"></div>
      </div>
      <!-- 库存TOP10 -->
      <div class="chart-card page-card">
        <div class="chart-title">库存量 TOP 10</div>
        <div ref="topChart" class="chart-body"></div>
      </div>
    </div>

    <!-- 预警提示 -->
    <div v-if="summary.lowAlert > 0 || summary.highAlert > 0" class="alert-bar page-card">
      <el-icon color="#E6A23C"><Warning /></el-icon>
      <span>当前有 <b>{{ summary.lowAlert }}</b> 种货物库存不足预警，
             <b>{{ summary.highAlert }}</b> 种货物超高库存预警。</span>
      <el-button size="small" type="warning" text @click="$router.push('/inventory?alert=low')">查看</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { getDashboardSummary, getDashboardTrend, getInventoryTop } from '@/api/index'

const summary = ref({})
const trendChart = ref()
const topChart = ref()
let trendIns, topIns

const statCards = [
  { key: 'goodsCount',       label: '货物总数',     icon: 'Goods',        color: 'blue' },
  { key: 'lowAlert',         label: '低库存预警',   icon: 'Warning',      color: 'red' },
  { key: 'pendingInbound',   label: '待入库审批',   icon: 'Download',     color: 'green' },
  { key: 'pendingOutbound',  label: '待出库审批',   icon: 'Upload',       color: 'orange' },
  { key: 'pendingReplenish', label: '待补货审批',   icon: 'RefreshRight', color: 'purple' },
  { key: 'userCount',        label: '系统用户',     icon: 'User',         color: 'teal' },
]

onMounted(async () => {
  const [sum, trend, top] = await Promise.all([
    getDashboardSummary(),
    getDashboardTrend(),
    getInventoryTop()
  ])
  summary.value = sum
  await nextTick()
  initTrend(trend)
  initTop(top)
})

function initTrend(data) {
  trendIns = echarts.init(trendChart.value)
  trendIns.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['入库', '出库'], bottom: 0 },
    grid: { top: 10, left: 40, right: 20, bottom: 40 },
    xAxis: { type: 'category', data: data.dates, axisLabel: { fontSize: 11 } },
    yAxis: { type: 'value', minInterval: 1 },
    series: [
      { name: '入库', type: 'line', smooth: true, data: data.inCounts,
        itemStyle: { color: '#4F6EF7' }, areaStyle: { opacity: 0.1 } },
      { name: '出库', type: 'line', smooth: true, data: data.outCounts,
        itemStyle: { color: '#F56C6C' }, areaStyle: { opacity: 0.1 } }
    ]
  })
}

function initTop(data) {
  topIns = echarts.init(topChart.value)
  topIns.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { top: 10, left: 80, right: 20, bottom: 30 },
    xAxis: { type: 'value' },
    yAxis: { type: 'category', data: data.map(d => d.name), axisLabel: { fontSize: 11 } },
    series: [{
      type: 'bar', data: data.map(d => d.quantity),
      itemStyle: { color: '#4F6EF7', borderRadius: [0, 4, 4, 0] },
      label: { show: true, position: 'right', fontSize: 11 }
    }]
  })
}

function resize() { trendIns?.resize(); topIns?.resize() }
onMounted(() => window.addEventListener('resize', resize))
onUnmounted(() => { window.removeEventListener('resize', resize); trendIns?.dispose(); topIns?.dispose() })
</script>

<style scoped>
.stats-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 14px;
  margin-bottom: 20px;
}

.stat-card {
  background: var(--card-bg);
  border-radius: var(--radius);
  box-shadow: var(--shadow);
  padding: 16px;
  display: flex;
  align-items: center;
  gap: 14px;
}

.stat-icon {
  width: 46px;
  height: 46px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-icon.blue   { background: #EEF1FE; color: #4F6EF7; }
.stat-icon.red    { background: #FEF0F0; color: #F56C6C; }
.stat-icon.green  { background: #F0F9EB; color: #67C23A; }
.stat-icon.orange { background: #FFF7E6; color: #E6A23C; }
.stat-icon.purple { background: #F5EEFF; color: #9B59B6; }
.stat-icon.teal   { background: #E8FAFB; color: #1ABC9C; }

.stat-value { font-size: 24px; font-weight: 800; line-height: 1; }
.stat-label { font-size: 12px; color: var(--text-secondary); margin-top: 4px; }

.charts-row { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; margin-bottom: 16px; }
.chart-card { min-height: 300px; }
.chart-title { font-size: 15px; font-weight: 600; margin-bottom: 12px; }
.chart-body { height: 260px; }

.alert-bar {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  color: #E6A23C;
  background: #FFF7E6;
  border: 1px solid #FAD89F;
}

@media (max-width: 1200px) {
  .stats-grid { grid-template-columns: repeat(3, 1fr); }
}

@media (max-width: 768px) {
  .stats-grid { grid-template-columns: repeat(2, 1fr); gap: 10px; }
  .charts-row { grid-template-columns: 1fr; }
  .stat-value { font-size: 20px; }
  .chart-body { height: 200px; }
}

@media (max-width: 480px) {
  .stats-grid { grid-template-columns: 1fr 1fr; }
  .stat-card { padding: 12px; gap: 10px; }
  .stat-icon { width: 38px; height: 38px; }
}
</style>
