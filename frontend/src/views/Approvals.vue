<template>
  <div class="page">
    <div class="page-heading">
      <div>
        <h2>预约审批</h2>
        <p>{{ isTeacher ? '审批学生提交的设备预约申请' : '审批学生与教师提交的设备预约申请' }}</p>
      </div>
      <div class="flex-align">
        <el-tag effect="plain" round>当前身份：{{ roleLabel(auth.role) }}</el-tag>
        <el-button :loading="loading" @click="loadApprovals">
          <el-icon><Refresh /></el-icon>刷新
        </el-button>
      </div>
    </div>

    <div class="app-card filter-card">
      <el-form :model="query" inline label-width="0">
        <el-form-item>
          <el-input v-model="query.keyword" placeholder="搜索预约单号、预约人、设备或用途" clearable style="width: 300px" @keyup.enter="search">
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

    <div class="review-hint">
      <el-icon><InfoFilled /></el-icon>
      <span v-if="isTeacher">教师只能审批学生提交的预约；教师本人的预约由管理员审批，且任何人都不能审批自己的预约。</span>
      <span v-else>管理员可以审批学生与教师提交的预约；管理员本人提交的预约自动通过。</span>
    </div>

    <div class="app-card table-card">
      <el-table v-loading="loading" :data="records" empty-text="暂无预约记录">
        <el-table-column label="预约人" width="136">
          <template #default="{ row }">
            <div class="applicant">
              <div class="applicant-avatar">{{ (row.userRealName || row.username || '?').slice(0, 1) }}</div>
              <div class="applicant-info">
                <strong>{{ row.userRealName }}</strong>
                <span><el-tag :type="ROLE_TAG_TYPES[row.userRole] || 'info'" size="small" effect="plain">{{ roleLabel(row.userRole) }}</el-tag> {{ row.username }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="设备" min-width="166">
          <template #default="{ row }">
            <div class="cell-main">
              <strong>{{ row.equipmentName }}</strong>
              <span>{{ row.categoryName }} · {{ row.labName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="使用时间" min-width="178">
          <template #default="{ row }">
            <div class="time-cell">
              <span>{{ formatDateTime(row.startTime) }}</span>
              <span>至 {{ formatDateTime(row.endTime) }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="数量" width="56" align="center" prop="quantity" />
        <el-table-column label="用途" min-width="130" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="muted">{{ row.purpose }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="84">
          <template #default="{ row }">
            <el-tag :type="BOOKING_STATUS[row.status]?.type || 'info'" size="small">
              {{ bookingStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="148" fixed="right">
          <template #default="{ row }">
            <template v-if="canReview(row)">
              <el-button link type="success" size="small" @click="openReview(row, true)">通过</el-button>
              <el-button link type="danger" size="small" @click="openReview(row, false)">驳回</el-button>
            </template>
            <el-button link type="primary" size="small" @click="showDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="table-footer">
        <el-pagination
          v-model:current-page="query.page"
          background
          layout="total, prev, pager, next"
          :total="total"
          :page-size="query.pageSize"
          @current-change="loadApprovals"
        />
      </div>
    </div>

    <el-dialog v-model="reviewVisible" :title="reviewForm.approved ? '通过预约申请' : '驳回预约申请'" width="520px">
      <div v-if="reviewTarget" class="review-summary">
        <div class="summary-row">
          <span>预约人</span>
          <strong>{{ reviewTarget.userRealName }}（{{ roleLabel(reviewTarget.userRole) }}）</strong>
        </div>
        <div class="summary-row">
          <span>预约设备</span>
          <strong>{{ reviewTarget.equipmentName }} × {{ reviewTarget.quantity }} 台</strong>
        </div>
        <div class="summary-row">
          <span>使用时间</span>
          <strong>{{ formatDateTime(reviewTarget.startTime) }} 至 {{ formatDateTime(reviewTarget.endTime) }}</strong>
        </div>
        <div class="summary-row">
          <span>预约用途</span>
          <strong>{{ reviewTarget.purpose }}</strong>
        </div>
      </div>
      <el-form label-position="top">
        <el-form-item :label="reviewForm.approved ? '审批意见（选填）' : '驳回原因（必填）'">
          <el-input
            v-model="reviewForm.comment"
            type="textarea"
            :rows="4"
            maxlength="255"
            show-word-limit
            :placeholder="reviewForm.approved ? '默认填写“同意”，可补充说明' : '请说明驳回原因，方便申请人修改后重新预约'"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewVisible = false">取消</el-button>
        <el-button :type="reviewForm.approved ? 'success' : 'danger'" :loading="reviewing" @click="submitReview">
          {{ reviewForm.approved ? '确认通过' : '确认驳回' }}
        </el-button>
      </template>
    </el-dialog>

    <BookingDetailDialog v-model="detailVisible" :booking="detailTarget" />
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getApprovals, reviewBooking } from '../api'
import { useAuthStore } from '../stores/auth'
import BookingDetailDialog from '../components/BookingDetailDialog.vue'
import {
  BOOKING_STATUS,
  BOOKING_STATUS_OPTIONS,
  ROLE_TAG_TYPES,
  bookingStatusLabel,
  formatDateTime,
  roleLabel
} from '../utils/format'

const auth = useAuthStore()
const isTeacher = computed(() => auth.role === 'TEACHER')

const loading = ref(false)
const records = ref([])
const total = ref(0)
const detailVisible = ref(false)
const detailTarget = ref(null)
const reviewVisible = ref(false)
const reviewTarget = ref(null)
const reviewing = ref(false)
const reviewForm = reactive({ approved: true, comment: '' })

const query = reactive({
  page: 1,
  pageSize: 10,
  keyword: '',
  status: ''
})

function canReview(row) {
  return row.status === 'PENDING' && row.userId !== auth.user?.id
}

async function loadApprovals() {
  loading.value = true
  try {
    const res = await getApprovals({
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
  loadApprovals()
}

function reset() {
  query.page = 1
  query.keyword = ''
  query.status = ''
  loadApprovals()
}

function showDetail(row) {
  detailTarget.value = row
  detailVisible.value = true
}

function openReview(row, approved) {
  reviewTarget.value = row
  reviewForm.approved = approved
  reviewForm.comment = ''
  reviewVisible.value = true
}

async function submitReview() {
  if (!reviewTarget.value) return
  const comment = reviewForm.comment.trim()
  if (!reviewForm.approved && !comment) {
    ElMessage.warning('驳回预约时请填写审批意见')
    return
  }
  reviewing.value = true
  try {
    await reviewBooking(reviewTarget.value.id, {
      approved: reviewForm.approved,
      comment: comment || undefined
    })
    ElMessage.success(reviewForm.approved ? '预约已通过' : '预约已驳回')
    reviewVisible.value = false
    loadApprovals()
  } catch (e) {
    // 拦截器已提示
  } finally {
    reviewing.value = false
  }
}

onMounted(loadApprovals)
</script>

<style scoped>
.review-hint {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 10px 14px;
  border: 1px solid #e6eefc;
  border-radius: 10px;
  background: #f6f9ff;
  color: #5b6b82;
  font-size: 12px;
  line-height: 1.6;
}

.review-hint .el-icon {
  flex-shrink: 0;
  margin-top: 2px;
  color: #2563eb;
}

.applicant {
  display: flex;
  align-items: center;
  gap: 9px;
}

.applicant-avatar {
  display: grid;
  place-items: center;
  flex-shrink: 0;
  width: 30px;
  height: 30px;
  border-radius: 9px;
  background: #f1f5f9;
  color: #475569;
  font-size: 12px;
  font-weight: 600;
}

.applicant-info {
  display: flex;
  flex-direction: column;
  gap: 3px;
  min-width: 0;
}

.applicant-info strong {
  font-size: 13px;
  font-weight: 550;
  color: #1f2937;
}

.applicant-info span {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 10px;
  color: #9ca3af;
}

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

.approve-info {
  display: flex;
  flex-direction: column;
  gap: 3px;
  font-size: 11px;
  color: #6b7280;
}

.approve-info span:last-child {
  color: #9ca3af;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.review-summary {
  display: flex;
  flex-direction: column;
  gap: 9px;
  margin-bottom: 18px;
  padding: 14px 15px;
  border: 1px solid #e8edf4;
  border-radius: 11px;
  background: #fafbfd;
}

.summary-row {
  display: flex;
  gap: 12px;
  font-size: 12px;
}

.summary-row span {
  flex-shrink: 0;
  width: 64px;
  color: #9ca3af;
}

.summary-row strong {
  color: #374151;
  font-weight: 550;
  line-height: 1.5;
}
</style>
