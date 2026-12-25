<template>
  <el-dialog
    :model-value="modelValue"
    title="预约详情"
    width="660px"
    @update:model-value="emit('update:modelValue', $event)"
  >
    <el-descriptions v-if="booking" :column="2" border size="small" label-width="88px">
      <el-descriptions-item label="预约单号" :span="2">
        <span class="mono">{{ booking.bookingNo }}</span>
      </el-descriptions-item>
      <el-descriptions-item label="预约人">
        {{ booking.userRealName }}
        <span class="role-text">（{{ roleLabel(booking.userRole) }} · {{ booking.username }}）</span>
      </el-descriptions-item>
      <el-descriptions-item label="院系">
        {{ booking.userDepartment || '—' }}
      </el-descriptions-item>
      <el-descriptions-item label="预约状态">
        <el-tag :type="BOOKING_STATUS[booking.status]?.type || 'info'" size="small">
          {{ bookingStatusLabel(booking.status) }}
        </el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="预约数量">{{ booking.quantity }} 台</el-descriptions-item>
      <el-descriptions-item label="设备名称">{{ booking.equipmentName }}</el-descriptions-item>
      <el-descriptions-item label="设备型号">{{ booking.equipmentModel || '—' }}</el-descriptions-item>
      <el-descriptions-item label="设备分类">{{ booking.categoryName || '—' }}</el-descriptions-item>
      <el-descriptions-item label="所属实验室">{{ booking.labName }}</el-descriptions-item>
      <el-descriptions-item label="开始时间">{{ formatDateTime(booking.startTime) }}</el-descriptions-item>
      <el-descriptions-item label="结束时间">{{ formatDateTime(booking.endTime) }}</el-descriptions-item>
      <el-descriptions-item label="预约用途" :span="2">{{ booking.purpose }}</el-descriptions-item>
      <el-descriptions-item label="审批人">{{ booking.approverName || '—' }}</el-descriptions-item>
      <el-descriptions-item label="审批时间">{{ formatDateTime(booking.approveTime) }}</el-descriptions-item>
      <el-descriptions-item label="审批意见" :span="2">{{ booking.approvalComment || '—' }}</el-descriptions-item>
      <el-descriptions-item label="归还时间">{{ formatDateTime(booking.returnTime) }}</el-descriptions-item>
      <el-descriptions-item label="提交时间">{{ formatDateTime(booking.createTime) }}</el-descriptions-item>
    </el-descriptions>
  </el-dialog>
</template>

<script setup>
import {
  BOOKING_STATUS,
  bookingStatusLabel,
  formatDateTime,
  roleLabel
} from '../utils/format'

defineProps({
  modelValue: { type: Boolean, default: false },
  booking: { type: Object, default: null }
})
const emit = defineEmits(['update:modelValue'])
</script>

<style scoped>
.role-text {
  color: #9ca3af;
  font-size: 12px;
}
</style>
