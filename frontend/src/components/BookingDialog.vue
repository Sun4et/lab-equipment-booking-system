<template>
  <el-dialog
    :model-value="modelValue"
    width="580px"
    title="预约设备"
    destroy-on-close
    @update:model-value="emit('update:modelValue', $event)"
  >
    <div v-if="equipment" class="equipment-summary">
      <div class="summary-icon">
        <el-icon><Monitor /></el-icon>
      </div>
      <div class="summary-info">
        <strong>{{ equipment.name }}</strong>
        <span>{{ equipment.model || '型号未登记' }} · {{ equipment.labName }} · 库存 {{ equipment.totalStock }} 台</span>
      </div>
      <el-tag :type="EQUIPMENT_STATUS[equipment.status]?.type || 'info'" effect="light">
        {{ equipmentStatusLabel(equipment.status) }}
      </el-tag>
    </div>

    <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="booking-form">
      <div class="form-grid">
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker
            v-model="form.startTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            format="YYYY-MM-DD HH:mm:ss"
            placeholder="选择开始时间"
            style="width: 100%"
            :disabled-date="disabledDate"
            @change="checkAvailability"
          />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker
            v-model="form.endTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            format="YYYY-MM-DD HH:mm:ss"
            placeholder="选择结束时间"
            style="width: 100%"
            :disabled-date="disabledDate"
            @change="checkAvailability"
          />
        </el-form-item>
      </div>
      <div class="form-grid">
        <el-form-item label="预约数量" prop="quantity">
          <el-input-number
            v-model="form.quantity"
            :min="1"
            :max="equipment?.totalStock || 1"
            style="width: 100%"
            @change="checkAvailability"
          />
        </el-form-item>
        <el-form-item label="当前时段余量">
          <div class="availability-box" :class="availabilityClass">
            <template v-if="checking">
              <el-icon class="is-loading"><Loading /></el-icon>
              <span>正在查询余量...</span>
            </template>
            <template v-else-if="availability">
              <el-icon><CircleCheckFilled /></el-icon>
              <span v-if="availability.bookable">该时段还剩 {{ availability.availableQuantity }} 台可预约</span>
              <span v-else-if="availability.status !== 'AVAILABLE'">设备当前不可预约</span>
              <span v-else>该时段已无余量（已约 {{ availability.bookedQuantity }} 台）</span>
            </template>
            <template v-else>
              <el-icon><InfoFilled /></el-icon>
              <span>选择时间后自动查询余量</span>
            </template>
          </div>
        </el-form-item>
      </div>
      <el-form-item label="预约用途" prop="purpose">
        <el-input
          v-model="form.purpose"
          type="textarea"
          :rows="3"
          maxlength="255"
          show-word-limit
          placeholder="请简要说明实验内容或设备用途"
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="close">取消</el-button>
      <el-button type="primary" :loading="submitting" :disabled="!canSubmit" @click="submit">
        提交预约
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, nextTick, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import { createBooking, getAvailability } from '../api'
import { EQUIPMENT_STATUS, equipmentStatusLabel } from '../utils/format'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  equipment: { type: Object, default: null }
})
const emit = defineEmits(['update:modelValue', 'success'])

const formRef = ref()
const checking = ref(false)
const submitting = ref(false)
const availability = ref(null)
let availabilityRequestId = 0

const form = reactive({
  startTime: '',
  endTime: '',
  quantity: 1,
  purpose: ''
})

const validateEndTime = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请选择结束时间'))
  } else if (form.startTime && !dayjs(value).isAfter(dayjs(form.startTime))) {
    callback(new Error('结束时间必须晚于开始时间'))
  } else {
    callback()
  }
}

const rules = {
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [
    { required: true, message: '请选择结束时间', trigger: 'change' },
    { validator: validateEndTime, trigger: 'change' }
  ],
  quantity: [{ required: true, message: '请输入预约数量', trigger: 'change' }],
  purpose: [{ required: true, message: '请填写预约用途', trigger: 'blur' }]
}

const timeValid = computed(() => {
  return form.startTime && form.endTime &&
    dayjs(form.endTime).isAfter(dayjs(form.startTime)) &&
    !dayjs(form.startTime).isBefore(dayjs())
})

const canSubmit = computed(() => {
  if (!availability.value || !availability.value.bookable || checking.value) return false
  return form.quantity >= 1 &&
    form.quantity <= availability.value.availableQuantity &&
    timeValid.value
})

const availabilityClass = computed(() => {
  if (checking.value) return 'checking'
  if (!availability.value) return 'idle'
  if (availability.value.bookable) return 'ok'
  return 'danger'
})

function disabledDate(date) {
  return dayjs(date).isBefore(dayjs().startOf('day'))
}

function initForm() {
  const start = dayjs().add(1, 'hour').startOf('hour').add(1, 'hour')
  form.startTime = start.format('YYYY-MM-DD HH:mm:ss')
  form.endTime = start.add(2, 'hour').format('YYYY-MM-DD HH:mm:ss')
  form.quantity = 1
  form.purpose = ''
  availability.value = null
  nextTick(() => {
    formRef.value?.clearValidate()
    checkAvailability()
  })
}

async function checkAvailability() {
  availability.value = null
  if (!props.equipment || !timeValid.value) return
  const requestId = ++availabilityRequestId
  checking.value = true
  try {
    const res = await getAvailability(props.equipment.id, {
      startTime: form.startTime,
      endTime: form.endTime
    })
    if (requestId === availabilityRequestId) {
      availability.value = res.data
    }
  } catch (e) {
    if (requestId === availabilityRequestId) {
      availability.value = null
    }
  } finally {
    if (requestId === availabilityRequestId) {
      checking.value = false
    }
  }
}

async function submit() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  if (!canSubmit.value) {
    ElMessage.warning('请确认所选时段余量与预约数量')
    return
  }
  submitting.value = true
  try {
    await createBooking({
      equipmentId: props.equipment.id,
      quantity: form.quantity,
      startTime: form.startTime,
      endTime: form.endTime,
      purpose: form.purpose.trim()
    })
    ElMessage.success('预约提交成功，请等待审批')
    emit('success')
    close()
  } catch (e) {
    // 拦截器已提示
  } finally {
    submitting.value = false
  }
}

function close() {
  emit('update:modelValue', false)
}

watch(
  () => props.modelValue,
  (visible) => {
    if (visible) {
      initForm()
    } else {
      availabilityRequestId++
      checking.value = false
      availability.value = null
    }
  }
)
</script>

<style scoped>
.equipment-summary {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 13px 14px;
  margin-bottom: 20px;
  border: 1px solid #e8edf4;
  border-radius: 12px;
  background: #fafbfd;
}

.summary-icon {
  display: grid;
  place-items: center;
  flex-shrink: 0;
  width: 38px;
  height: 38px;
  border-radius: 10px;
  background: #ffffff;
  border: 1px solid #e8edf4;
  color: #2563eb;
  font-size: 18px;
}

.summary-info {
  flex: 1;
  min-width: 0;
}

.summary-info strong {
  display: block;
  font-size: 14px;
  font-weight: 600;
  color: #111827;
}

.summary-info span {
  display: block;
  margin-top: 3px;
  font-size: 11px;
  color: #8b95a5;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
}

.booking-form :deep(.el-form-item) {
  margin-bottom: 17px;
}

.booking-form :deep(.el-form-item__label) {
  padding-bottom: 5px;
  color: #374151;
  font-weight: 550;
  font-size: 12px;
}

.availability-box {
  display: flex;
  align-items: center;
  gap: 6px;
  width: 100%;
  height: 32px;
  padding: 0 10px;
  border-radius: 8px;
  font-size: 12px;
  white-space: nowrap;
  overflow: hidden;
}

.availability-box.ok {
  color: #047857;
  background: #ecfdf5;
}

.availability-box.danger {
  color: #b91c1c;
  background: #fef2f2;
}

.availability-box.checking,
.availability-box.idle {
  color: #6b7280;
  background: #f5f6f8;
}

@media (max-width: 560px) {
  .form-grid {
    grid-template-columns: 1fr;
    gap: 0;
  }
}
</style>
