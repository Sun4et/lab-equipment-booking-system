<template>
  <div class="page">
    <div class="page-heading">
      <div>
        <h2>我的预约</h2>
        <p>查看预约进度，按时使用并归还设备</p>
      </div>
      <el-button type="primary" @click="router.push('/equipment')">
        <el-icon><Plus /></el-icon>预约新设备
      </el-button>
    </div>

    <div class="app-card filter-card">
      <el-form :model="query" inline label-width="0">
        <el-form-item>
          <el-input v-model="query.keyword" placeholder="搜索预约单号、设备名称或用途" clearable style="width: 270px" @keyup.enter="search">
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 140px" @change="search">
            <el-option v-for="item in BOOKING_STATUS_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">查询</el-button>
          <el-button @click="reset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="app-card table-card">
      <el-table v-loading="loading" :data="records" empty-text="暂无预约记录">
        <el-table-column label="预约单号" width="160">
          <template #default="{ row }">
            <span class="mono">{{ row.bookingNo }}</span>
          </template>
        </el-table-column>
        <el-table-column label="设备" min-width="160">
          <template #default="{ row }">
            <div class="cell-main">
              <strong>{{ row.equipmentName }}</strong>
              <span>{{ row.equipmentModel || '—' }} · {{ row.labName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="使用时间" width="172">
          <template #default="{ row }">
            <div class="time-cell">
              <span>{{ formatDateTime(row.startTime) }}</span>
              <span>至 {{ formatDateTime(row.endTime) }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="数量" width="56" align="center" prop="quantity" />
        <el-table-column label="状态" width="86">
          <template #default="{ row }">
            <el-tag :type="BOOKING_STATUS[row.status]?.type || 'info'" size="small">
              {{ bookingStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="审批意见" min-width="116" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="muted">{{ row.approvalComment || '—' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="148" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="showDetail(row)">详情</el-button>
            <el-button v-if="canCancel(row)" link type="warning" size="small" @click="handleCancel(row)">取消</el-button>
            <el-button v-if="canReturn(row)" link type="success" size="small" @click="handleReturn(row)">归还</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="table-footer">
        <el-pagination
          v-model:current-page="query.page"
          v-model:page-size="query.pageSize"
          background
          layout="total, prev, pager, next"
          :total="total"
          @current-change="loadBookings"
        />
      </div>
    </div>

    <el-dialog v-model="detailVisible" title="预约详情" width="620px">
      <el-descriptions v-if="detail" :column="2" border size="small" label-width="88px">
        <el-descriptions-item label="预约单号" :span="2">
          <span class="mono">{{ detail.bookingNo }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="预约状态">
          <el-tag :type="BOOKING_STATUS[detail.status]?.type || 'info'" size="small">
            {{ bookingStatusLabel(detail.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="预约数量">{{ detail.quantity }} 台</el-descriptions-item>
        <el-descriptions-item label="设备名称">{{ detail.equipmentName }}</el-descriptions-item>
        <el-descriptions-item label="设备型号">{{ detail.equipmentModel || '—' }}</el-descriptions-item>
        <el-descriptions-item label="设备分类">{{ detail.categoryName || '—' }}</el-descriptions-item>
        <el-descriptions-item label="所属实验室">{{ detail.labName }}</el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ formatDateTime(detail.startTime) }}</el-descriptions-item>
        <el-descriptions-item label="结束时间">{{ formatDateTime(detail.endTime) }}</el-descriptions-item>
        <el-descriptions-item label="预约用途" :span="2">{{ detail.purpose }}</el-descriptions-item>
        <el-descriptions-item label="审批人">{{ detail.approverName || '—' }}</el-descriptions-item>
        <el-descriptions-item label="审批时间">{{ formatDateTime(detail.approveTime) }}</el-descriptions-item>
        <el-descriptions-item label="审批意见" :span="2">{{ detail.approvalComment || '—' }}</el-descriptions-item>
        <el-descriptions-item label="归还时间">{{ formatDateTime(detail.returnTime) }}</el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ formatDateTime(detail.createTime) }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { cancelBooking, getMyBookings, returnBooking } from '../api'
import {
  BOOKING_STATUS,
  BOOKING_STATUS_OPTIONS,
  bookingStatusLabel,
  formatDateTime
} from '../utils/format'

const router = useRouter()
const loading = ref(false)
const records = ref([])
const total = ref(0)
const detailVisible = ref(false)
const detail = ref(null)

const query = reactive({
  page: 1,
  pageSize: 10,
  keyword: '',
  status: ''
})

function canCancel(row) {
  if (row.status === 'PENDING') return true
  return row.status === 'APPROVED' && dayjs().isBefore(dayjs(row.startTime))
}

function canReturn(row) {
  return row.status === 'APPROVED'
}

async function loadBookings() {
  loading.value = true
  try {
    const res = await getMyBookings({
      page: query.page,
      pageSize: query.pageSize,
      keyword: query.keyword.trim() || undefined,
      status: query.status || undefined
    })
    records.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e) {
    // 拦截器已提示
  } finally {
    loading.value = false
  }
}

function search() {
  query.page = 1
  loadBookings()
}

function reset() {
  query.page = 1
  query.keyword = ''
  query.status = ''
  loadBookings()
}

function showDetail(row) {
  detail.value = row
  detailVisible.value = true
}

async function handleCancel(row) {
  try {
    await ElMessageBox.confirm(
      `确定取消预约“${row.equipmentName}”吗？对应时段库存将被释放。`,
      '取消预约',
      { type: 'warning', confirmButtonText: '确定取消', cancelButtonText: '再想想' }
    )
  } catch (e) {
    return
  }
  try {
    await cancelBooking(row.id)
    ElMessage.success('预约已取消')
    detailVisible.value = false
    loadBookings()
  } catch (e) {
    // 拦截器已提示
  }
}

async function handleReturn(row) {
  try {
    await ElMessageBox.confirm(
      `确定归还“${row.equipmentName}”吗？归还后预约将变为已完成，设备库存将被释放。`,
      '归还设备',
      { type: 'success', confirmButtonText: '确认归还', cancelButtonText: '取消' }
    )
  } catch (e) {
    return
  }
  try {
    await returnBooking(row.id)
    ElMessage.success('设备已归还')
    detailVisible.value = false
    loadBookings()
  } catch (e) {
    // 拦截器已提示
  }
}

onMounted(loadBookings)
</script>

<style scoped>
.cell-main {
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.cell-main strong {
  font-size: 13px;
  font-weight: 550;
  color: #1f2937;
}

.cell-main span {
  font-size: 11px;
  color: #9ca3af;
}

.time-cell {
  display: flex;
  flex-direction: column;
  gap: 2px;
  font-size: 12px;
  color: #4b5563;
  font-variant-numeric: tabular-nums;
}

.time-cell span:last-child {
  color: #9ca3af;
  font-size: 11px;
}
</style>
