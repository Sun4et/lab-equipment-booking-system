<template>
  <div class="page dashboard-page">
    <!-- ===================== 管理员看板 ===================== -->
    <template v-if="isAdmin">
      <div class="page-heading">
        <div>
          <h2>数据看板</h2>
          <p>实时掌握设备预约与实验室运行情况</p>
        </div>
        <div class="flex-align">
          <span class="date-chip"><el-icon><Calendar /></el-icon>{{ todayText }}</span>
          <el-button :loading="loading" @click="loadAdmin">
            <el-icon><Refresh /></el-icon>刷新数据
          </el-button>
        </div>
      </div>

      <div class="stat-grid">
        <StatCard
          v-for="card in adminCards"
          :key="card.label"
          :label="card.label"
          :value="card.value"
          :icon="card.icon"
          :accent="card.accent"
          :hint="card.hint"
          :clickable="!!card.to"
          @click="go(card.to)"
        />
      </div>

      <div class="charts-grid">
        <div class="app-card chart-card">
          <div class="card-head">
            <div>
              <h3>近 7 天预约趋势</h3>
              <p>按提交预约的时间统计</p>
            </div>
            <span class="card-badge blue">预约量</span>
          </div>
          <div ref="trendChartRef" class="chart chart-line"></div>
        </div>
        <div class="app-card chart-card">
          <div class="card-head">
            <div>
              <h3>预约状态分布</h3>
              <p>全部预约记录的状态占比</p>
            </div>
          </div>
          <div ref="statusChartRef" class="chart chart-donut"></div>
        </div>
      </div>

      <div class="charts-grid lower">
        <div class="app-card chart-card">
          <div class="card-head">
            <div>
              <h3>设备分类分布</h3>
              <p>各分类下的设备种类数量</p>
            </div>
          </div>
          <div ref="categoryChartRef" class="chart chart-bar"></div>
        </div>

        <div class="app-card recent-card">
          <div class="card-head">
            <div>
              <h3>最新预约</h3>
              <p>最近提交的 5 条预约记录</p>
            </div>
            <el-button text type="primary" @click="router.push('/approvals')">
              查看全部<el-icon class="el-icon--right"><ArrowRight /></el-icon>
            </el-button>
          </div>
          <el-table :data="recentBookings" size="small" class="recent-table">
            <el-table-column label="预约人" min-width="70">
              <template #default="{ row }">
                <div class="person-cell">
                  <strong>{{ row.userRealName }}</strong>
                  <span>{{ roleLabel(row.userRole) }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="设备" min-width="98">
              <template #default="{ row }">
                <span class="equipment-cell">{{ row.equipmentName }}</span>
              </template>
            </el-table-column>
            <el-table-column label="使用时间" min-width="126">
              <template #default="{ row }">
                <span class="time-cell">{{ shortRange(row) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="68" align="right">
              <template #default="{ row }">
                <el-tag :type="BOOKING_STATUS[row.status]?.type || 'info'" size="small" effect="light">
                  {{ bookingStatusLabel(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </template>

    <!-- ===================== 学生 / 教师首页 ===================== -->
    <template v-else>
      <div class="hero-card">
        <div class="hero-copy">
          <span class="hero-eyebrow">{{ roleLabel(auth.role) }}工作台</span>
          <h2>{{ greeting }}，{{ auth.displayName }}</h2>
          <p>{{ heroText }}</p>
        </div>
        <div class="hero-actions">
          <el-button type="primary" @click="router.push('/equipment')">
            <el-icon><Monitor /></el-icon>预约设备
          </el-button>
          <el-button @click="router.push(isTeacher ? '/approvals' : '/my-bookings')">
            <el-icon><Tickets /></el-icon>{{ isTeacher ? '审批预约' : '我的预约' }}
          </el-button>
        </div>
      </div>

      <div class="stat-grid">
        <StatCard
          v-for="card in userCards"
          :key="card.label"
          :label="card.label"
          :value="card.value"
          :icon="card.icon"
          :accent="card.accent"
          :hint="card.hint"
          :clickable="!!card.to"
          @click="go(card.to)"
        />
      </div>

      <div class="lower-grid">
        <div class="app-card list-card">
          <div class="card-head">
            <div>
              <h3>{{ isTeacher ? '待审批预约' : '最近预约' }}</h3>
              <p>{{ isTeacher ? '学生提交且等待处理的预约' : '你最近提交的设备预约记录' }}</p>
            </div>
            <el-button text type="primary" @click="router.push(isTeacher ? '/approvals' : '/my-bookings')">
              全部<el-icon class="el-icon--right"><ArrowRight /></el-icon>
            </el-button>
          </div>
          <div v-if="todoList.length" class="todo-list">
            <div v-for="item in todoList" :key="item.id" class="todo-item">
              <div class="todo-icon">
                <el-icon><component :is="isTeacher ? 'Stamp' : 'Monitor'" /></el-icon>
              </div>
              <div class="todo-main">
                <div class="todo-title">
                  <strong>{{ item.equipmentName }}</strong>
                  <el-tag :type="BOOKING_STATUS[item.status]?.type || 'info'" size="small">
                    {{ bookingStatusLabel(item.status) }}
                  </el-tag>
                </div>
                <div class="todo-meta">
                  <span v-if="isTeacher">{{ item.userRealName }} · {{ roleLabel(item.userRole) }}</span>
                  <span>{{ item.labName }}</span>
                  <span>{{ shortRange(item) }}</span>
                </div>
              </div>
              <el-button v-if="isTeacher" size="small" type="primary" plain @click="router.push('/approvals')">去审批</el-button>
            </div>
          </div>
          <el-empty v-else :image-size="72" description="暂无相关预约" />
        </div>

        <div class="app-card notice-card">
          <div class="card-head">
            <div>
              <h3>最新公告</h3>
              <p>实验室通知与预约规则</p>
            </div>
            <el-button text type="primary" @click="router.push('/announcements')">
              全部<el-icon class="el-icon--right"><ArrowRight /></el-icon>
            </el-button>
          </div>
          <div v-if="announcements.length" class="notice-list">
            <div v-for="item in announcements" :key="item.id" class="notice-item" @click="router.push('/announcements')">
              <div class="notice-dot"></div>
              <div class="notice-body">
                <strong>{{ item.title }}</strong>
                <p>{{ excerpt(item.content) }}</p>
                <span>{{ formatDateTime(item.createTime) }} · {{ item.publisherName }}</span>
              </div>
            </div>
          </div>
          <el-empty v-else :image-size="72" description="暂无公告" />
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import StatCard from '../components/StatCard.vue'
import { useAuthStore } from '../stores/auth'
import {
  getAdminOverview,
  getAnnouncements,
  getApprovals,
  getDashboardStats,
  getMyBookings
} from '../api'
import {
  BOOKING_STATUS,
  STATUS_COLORS,
  bookingStatusLabel,
  formatDateTime,
  roleLabel
} from '../utils/format'

const router = useRouter()
const auth = useAuthStore()

const role = computed(() => auth.role)
const isAdmin = computed(() => role.value === 'ADMIN')
const isTeacher = computed(() => role.value === 'TEACHER')

const loading = ref(false)
const overview = ref(null)
const stats = ref(null)
const announcements = ref([])
const todoList = ref([])

const trendChartRef = ref(null)
const statusChartRef = ref(null)
const categoryChartRef = ref(null)
const chartInstances = {}

const todayText = computed(() => {
  const now = new Date()
  const week = ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六']
  return `${now.getFullYear()}年${now.getMonth() + 1}月${now.getDate()}日 ${week[now.getDay()]}`
})

const greeting = computed(() => {
  const hour = new Date().getHours()
  if (hour < 6) return '夜深了'
  if (hour < 12) return '上午好'
  if (hour < 18) return '下午好'
  return '晚上好'
})

const heroText = computed(() => {
  if (isTeacher.value) {
    return stats.value?.pendingApprovalCount
      ? `当前有 ${stats.value.pendingApprovalCount} 条学生预约等待审批，请及时处理。`
      : '当前没有待审批的学生预约，可以查看设备或管理自己的预约。'
  }
  return '今天也要高效地完成实验任务，先看看有哪些设备可以预约吧。'
})

const recentBookings = computed(() => overview.value?.recentBookings || [])

const adminCards = computed(() => {
  const o = overview.value || {}
  return [
    { label: '注册用户', value: o.userCount ?? 0, icon: 'User', accent: 'blue', hint: `教师 ${o.teacherCount ?? 0} · 学生 ${o.studentCount ?? 0}` },
    { label: '设备种类', value: o.equipmentCount ?? 0, icon: 'Monitor', accent: 'green', hint: `设备总库存 ${o.totalStock ?? 0} 台` },
    { label: '实验室', value: o.labCount ?? 0, icon: 'OfficeBuilding', accent: 'purple', hint: `设备分类 ${o.categoryCount ?? 0} 个` },
    { label: '预约总量', value: o.bookingCount ?? 0, icon: 'Tickets', accent: 'slate', hint: `今日新增 ${o.todayBookingCount ?? 0} 条` },
    { label: '待审批预约', value: o.pendingBookingCount ?? 0, icon: 'Stamp', accent: 'amber', hint: '点击前往处理', to: '/approvals' }
  ]
})

const userCards = computed(() => {
  const s = stats.value || {}
  if (isTeacher.value) {
    return [
      { label: '待审批学生预约', value: s.pendingApprovalCount ?? 0, icon: 'Stamp', accent: 'amber', hint: '点击前往审批', to: '/approvals' },
      { label: '我的待使用', value: s.myApprovedCount ?? 0, icon: 'Calendar', accent: 'blue', hint: '审批已通过', to: '/my-bookings' },
      { label: '我的已完成', value: s.myCompletedCount ?? 0, icon: 'CircleCheck', accent: 'green', hint: '已归还设备', to: '/my-bookings' },
      { label: '可预约设备', value: s.availableEquipmentCount ?? 0, icon: 'Monitor', accent: 'purple', hint: `设备共 ${s.equipmentCount ?? 0} 种`, to: '/equipment' },
      { label: '开放实验室', value: s.labCount ?? 0, icon: 'OfficeBuilding', accent: 'slate', hint: '设备所属实验室' }
    ]
  }
  return [
    { label: '待审批', value: s.myPendingCount ?? 0, icon: 'Clock', accent: 'amber', hint: '等待教师审批', to: '/my-bookings' },
    { label: '待使用', value: s.myApprovedCount ?? 0, icon: 'Calendar', accent: 'blue', hint: '审批已通过', to: '/my-bookings' },
    { label: '已完成', value: s.myCompletedCount ?? 0, icon: 'CircleCheck', accent: 'green', hint: '已归还设备', to: '/my-bookings' },
    { label: '可预约设备', value: s.availableEquipmentCount ?? 0, icon: 'Monitor', accent: 'purple', hint: `设备共 ${s.equipmentCount ?? 0} 种`, to: '/equipment' },
    { label: '开放实验室', value: s.labCount ?? 0, icon: 'OfficeBuilding', accent: 'slate', hint: '设备所属实验室' }
  ]
})

function go(path) {
  if (path) router.push(path)
}

function shortRange(row) {
  const start = formatDateTime(row.startTime)
  const end = formatDateTime(row.endTime)
  if (start === '-' || end === '-') return '-'
  return `${start.slice(5, 16)} ~ ${end.slice(11, 16)}`
}

function excerpt(content) {
  if (!content) return ''
  const text = content.replace(/\s+/g, ' ')
  return text.length > 52 ? `${text.slice(0, 52)}…` : text
}

function initChart(el, key) {
  if (!el) return null
  if (!chartInstances[key]) {
    chartInstances[key] = echarts.init(el)
  }
  return chartInstances[key]
}

function renderCharts() {
  const o = overview.value
  if (!o) return
  const trend = o.bookingTrend || []
  const statusData = o.statusDistribution || []
  const category = o.categoryDistribution || []

  const trendChart = initChart(trendChartRef.value, 'trend')
  if (trendChart) {
    trendChart.setOption({
      grid: { left: 10, right: 18, top: 30, bottom: 6, containLabel: true },
      tooltip: { trigger: 'axis', axisPointer: { type: 'line', lineStyle: { color: '#cbd5e1' } } },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: trend.map((i) => i.name),
        axisLine: { lineStyle: { color: '#e5e7eb' } },
        axisTick: { show: false },
        axisLabel: { color: '#8b95a5', fontSize: 11 }
      },
      yAxis: {
        type: 'value',
        minInterval: 1,
        splitLine: { lineStyle: { color: '#f1f4f8' } },
        axisLabel: { color: '#8b95a5', fontSize: 11 }
      },
      series: [
        {
          name: '预约量',
          type: 'line',
          smooth: true,
          symbol: 'circle',
          symbolSize: 6,
          data: trend.map((i) => Number(i.value)),
          lineStyle: { width: 2.5, color: '#2563eb' },
          itemStyle: { color: '#2563eb', borderWidth: 2, borderColor: '#ffffff' },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(37, 99, 235, 0.20)' },
              { offset: 1, color: 'rgba(37, 99, 235, 0.01)' }
            ])
          }
        }
      ]
    })
  }

  const statusChart = initChart(statusChartRef.value, 'status')
  if (statusChart) {
    statusChart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}<br/>预约数：{c}（{d}%）' },
      legend: { bottom: 2, left: 'center', icon: 'circle', itemWidth: 8, itemHeight: 8, textStyle: { color: '#6b7280', fontSize: 11 } },
      series: [
        {
          name: '预约状态',
          type: 'pie',
          radius: ['48%', '70%'],
          center: ['50%', '43%'],
          avoidLabelOverlap: true,
          itemStyle: { borderColor: '#ffffff', borderWidth: 3, borderRadius: 5 },
          label: { show: false },
          emphasis: { scale: true, scaleSize: 4, label: { show: true, fontSize: 13, fontWeight: 600, color: '#111827', formatter: '{b}\n{c} 条' } },
          labelLine: { show: false },
          data: statusData.map((i) => ({
            name: bookingStatusLabel(i.name),
            value: Number(i.value),
            itemStyle: { color: STATUS_COLORS[i.name] || '#94a3b8' }
          }))
        }
      ]
    })
  }

  const categoryChart = initChart(categoryChartRef.value, 'category')
  if (categoryChart) {
    const names = category.map((i) => i.name).reverse()
    const values = category.map((i) => Number(i.value)).reverse()
    categoryChart.setOption({
      grid: { left: 8, right: 28, top: 8, bottom: 6, containLabel: true },
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' }, formatter: '{b}<br/>设备种类：{c} 种' },
      xAxis: {
        type: 'value',
        minInterval: 1,
        splitLine: { lineStyle: { color: '#f1f4f8' } },
        axisLabel: { color: '#8b95a5', fontSize: 11 }
      },
      yAxis: {
        type: 'category',
        data: names,
        axisLine: { show: false },
        axisTick: { show: false },
        axisLabel: { color: '#4b5563', fontSize: 11 }
      },
      series: [
        {
          type: 'bar',
          data: values,
          barWidth: 14,
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
              { offset: 0, color: '#93c5fd' },
              { offset: 1, color: '#2563eb' }
            ]),
            borderRadius: [0, 7, 7, 0]
          },
          label: { show: true, position: 'right', color: '#6b7280', fontSize: 11 }
        }
      ]
    })
  }
}

function resizeCharts() {
  Object.values(chartInstances).forEach((chart) => chart.resize())
}

async function loadAdmin() {
  loading.value = true
  try {
    const res = await getAdminOverview()
    overview.value = res.data
    await nextTick()
    renderCharts()
  } catch (e) {
    // 拦截器已提示
  } finally {
    loading.value = false
  }
}

async function loadUserDashboard() {
  try {
    const requests = [
      getDashboardStats(),
      getAnnouncements({ page: 1, pageSize: 4 }),
      isTeacher.value
        ? getApprovals({ page: 1, pageSize: 5, status: 'PENDING' })
        : getMyBookings({ page: 1, pageSize: 5 })
    ]
    const [statsRes, noticeRes, todoRes] = await Promise.all(requests)
    stats.value = statsRes.data
    announcements.value = noticeRes.data.records || []
    todoList.value = todoRes.data.records || []
  } catch (e) {
    // 拦截器已提示
  }
}

onMounted(() => {
  window.addEventListener('resize', resizeCharts)
  if (isAdmin.value) {
    loadAdmin()
  } else {
    loadUserDashboard()
  }
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeCharts)
  Object.values(chartInstances).forEach((chart) => chart.dispose())
})
</script>

<style scoped>
.dashboard-page {
  gap: 18px;
}

.date-chip {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  height: 32px;
  padding: 0 12px;
  border: 1px solid #e9edf2;
  border-radius: 9px;
  background: #ffffff;
  color: #6b7280;
  font-size: 12px;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(158px, 1fr));
  gap: 14px;
}

.charts-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.45fr) minmax(300px, 1fr);
  gap: 16px;
}

.charts-grid.lower {
  grid-template-columns: minmax(0, 1fr) minmax(0, 1.18fr);
}

.chart-card,
.recent-card,
.list-card,
.notice-card {
  padding: 18px 20px 16px;
}

.card-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 14px;
  margin-bottom: 8px;
}

.card-head h3 {
  font-size: 15px;
  font-weight: 650;
  color: #111827;
}

.card-head p {
  margin-top: 4px;
  font-size: 11px;
  color: #9ca3af;
}

.card-badge {
  padding: 3px 9px;
  border-radius: 999px;
  font-size: 10px;
  font-weight: 600;
}

.card-badge.blue {
  color: #2563eb;
  background: #eff6ff;
}

.chart {
  width: 100%;
}

.chart-line {
  height: 270px;
}

.chart-donut {
  height: 270px;
}

.chart-bar {
  height: 245px;
}

.recent-card {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.recent-table {
  --el-table-border-color: transparent;
  --el-table-header-bg-color: transparent;
  margin-top: -2px;
}

.person-cell {
  display: flex;
  flex-direction: column;
  line-height: 1.3;
}

.person-cell strong {
  font-weight: 550;
  color: #1f2937;
  font-size: 12px;
}

.person-cell span {
  color: #9ca3af;
  font-size: 10px;
}

.equipment-cell {
  font-size: 12px;
  color: #374151;
}

.time-cell {
  font-size: 11px;
  color: #6b7280;
  font-variant-numeric: tabular-nums;
}

.hero-card {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  padding: 30px 32px;
  overflow: hidden;
  border: 1px solid #e5ebf3;
  border-radius: 18px;
  background:
    radial-gradient(circle at 88% 15%, rgba(37, 99, 235, 0.12), transparent 28%),
    linear-gradient(115deg, #ffffff 0%, #f6f9ff 100%);
  box-shadow: 0 1px 2px rgba(15, 23, 42, 0.03);
}

.hero-card::after {
  content: '';
  position: absolute;
  right: -50px;
  bottom: -80px;
  width: 230px;
  height: 230px;
  border: 28px solid rgba(37, 99, 235, 0.045);
  border-radius: 50%;
}

.hero-copy {
  position: relative;
  z-index: 1;
}

.hero-eyebrow {
  display: inline-block;
  margin-bottom: 10px;
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.16em;
  color: var(--el-color-primary);
}

.hero-copy h2 {
  font-size: 25px;
  font-weight: 680;
  letter-spacing: -0.025em;
  color: #111827;
}

.hero-copy p {
  margin-top: 9px;
  color: #6b7280;
  font-size: 13px;
}

.hero-actions {
  position: relative;
  z-index: 1;
  display: flex;
  flex-shrink: 0;
  gap: 10px;
}

.hero-actions .el-button {
  height: 38px;
  border-radius: 10px;
}

.lower-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.15fr) minmax(0, 0.85fr);
  gap: 16px;
}

.todo-list,
.notice-list {
  display: flex;
  flex-direction: column;
  margin-top: 6px;
}

.todo-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 13px 2px;
  border-bottom: 1px solid #f2f4f7;
}

.todo-item:last-child {
  border-bottom: none;
}

.todo-icon {
  display: grid;
  place-items: center;
  flex-shrink: 0;
  width: 36px;
  height: 36px;
  border-radius: 10px;
  background: #f5f7fa;
  color: #4b5563;
  font-size: 17px;
}

.todo-main {
  flex: 1;
  min-width: 0;
}

.todo-title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}

.todo-title strong {
  font-size: 13px;
  font-weight: 600;
  color: #1f2937;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.todo-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 4px 12px;
  font-size: 11px;
  color: #9ca3af;
}

.notice-item {
  display: flex;
  gap: 11px;
  padding: 12px 2px;
  border-bottom: 1px solid #f2f4f7;
  cursor: pointer;
}

.notice-item:last-child {
  border-bottom: none;
}

.notice-dot {
  flex-shrink: 0;
  width: 6px;
  height: 6px;
  margin-top: 6px;
  border-radius: 50%;
  background: #2563eb;
}

.notice-body {
  min-width: 0;
}

.notice-body strong {
  display: block;
  font-size: 13px;
  font-weight: 600;
  color: #1f2937;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.notice-body p {
  margin-top: 5px;
  font-size: 11px;
  line-height: 1.6;
  color: #7c8798;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.notice-body span {
  display: block;
  margin-top: 6px;
  font-size: 10px;
  color: #b0b8c4;
}

@media (max-width: 1180px) {
  .charts-grid,
  .charts-grid.lower,
  .lower-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 760px) {
  .hero-card {
    flex-direction: column;
    align-items: flex-start;
  }

  .hero-actions {
    flex-wrap: wrap;
  }
}
</style>
