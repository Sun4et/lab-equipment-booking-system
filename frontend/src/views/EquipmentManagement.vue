<template>
  <div class="page">
    <div class="page-heading">
      <div>
        <h2>设备管理</h2>
        <p>维护设备基础信息、所属实验室、库存数量与可预约状态</p>
      </div>
      <el-button type="primary" @click="openCreate">
        <el-icon><Plus /></el-icon>新增设备
      </el-button>
    </div>

    <div class="app-card filter-card">
      <el-form :model="query" inline label-width="0">
        <el-form-item>
          <el-input v-model="query.keyword" placeholder="搜索设备名称、型号或描述" clearable style="width: 230px" @keyup.enter="search">
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-select v-model="query.categoryId" placeholder="全部分类" clearable style="width: 155px" @change="search">
            <el-option v-for="item in categories" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-select v-model="query.labId" placeholder="全部实验室" clearable style="width: 170px" @change="search">
            <el-option v-for="item in labs" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 135px" @change="search">
            <el-option v-for="item in EQUIPMENT_STATUS_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">查询</el-button>
          <el-button @click="reset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="app-card table-card">
      <el-table v-loading="loading" :data="records" empty-text="暂无设备">
        <el-table-column label="设备" min-width="175">
          <template #default="{ row }">
            <div class="cell-main">
              <strong>{{ row.name }}</strong>
              <span>{{ row.model || '型号未登记' }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="分类" width="158" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="category-text">{{ row.categoryName }}</span>
          </template>
        </el-table-column>
        <el-table-column label="所属实验室" min-width="146">
          <template #default="{ row }">
            <span class="lab-text"><el-icon><OfficeBuilding /></el-icon>{{ row.labName }}</span>
          </template>
        </el-table-column>
        <el-table-column label="总库存" width="76" align="center">
          <template #default="{ row }">
            <span class="stock-num">{{ row.totalStock }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="86">
          <template #default="{ row }">
            <el-tag :type="EQUIPMENT_STATUS[row.status]?.type || 'info'" size="small">
              {{ equipmentStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="描述" min-width="178" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="muted">{{ row.description || '—' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="106" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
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
          @current-change="loadEquipment"
        />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑设备' : '新增设备'" width="640px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <div class="form-grid">
          <el-form-item label="设备名称" prop="name">
            <el-input v-model="form.name" maxlength="80" placeholder="如：数字示波器" />
          </el-form-item>
          <el-form-item label="设备型号" prop="model">
            <el-input v-model="form.model" maxlength="80" placeholder="如：RIGOL DS1054Z" />
          </el-form-item>
          <el-form-item label="设备分类" prop="categoryId">
            <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
              <el-option v-for="item in categories" :key="item.id" :label="item.name" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="所属实验室" prop="labId">
            <el-select v-model="form.labId" placeholder="请选择实验室" style="width: 100%">
              <el-option v-for="item in labs" :key="item.id" :label="item.name" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="可预约总数量" prop="totalStock">
            <el-input-number v-model="form.totalStock" :min="1" :max="9999" controls-position="right" style="width: 100%" />
          </el-form-item>
          <el-form-item label="设备状态" prop="status">
            <el-select v-model="form.status" style="width: 100%">
              <el-option v-for="item in EQUIPMENT_STATUS_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
        </div>
        <el-form-item label="设备描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" maxlength="500" show-word-limit placeholder="设备参数、用途与使用注意事项（选填）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  createEquipment,
  deleteEquipment,
  getCategories,
  getEquipment,
  getLabs,
  updateEquipment
} from '../api'
import {
  EQUIPMENT_STATUS,
  EQUIPMENT_STATUS_OPTIONS,
  equipmentStatusLabel
} from '../utils/format'

const loading = ref(false)
const submitting = ref(false)
const records = ref([])
const total = ref(0)
const categories = ref([])
const labs = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()

const query = reactive({
  page: 1,
  pageSize: 10,
  keyword: '',
  categoryId: null,
  labId: null,
  status: ''
})

const form = reactive({
  id: null,
  name: '',
  model: '',
  categoryId: null,
  labId: null,
  totalStock: 1,
  status: 'AVAILABLE',
  description: ''
})

const rules = {
  name: [{ required: true, message: '请输入设备名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择设备分类', trigger: 'change' }],
  labId: [{ required: true, message: '请选择所属实验室', trigger: 'change' }],
  totalStock: [{ required: true, message: '请输入设备总数量', trigger: 'change' }],
  status: [{ required: true, message: '请选择设备状态', trigger: 'change' }]
}

async function loadRefs() {
  await Promise.all([
    getCategories().then((res) => (categories.value = res.data || [])).catch(() => {}),
    getLabs().then((res) => (labs.value = res.data || [])).catch(() => {})
  ])
}

async function loadEquipment() {
  loading.value = true
  try {
    const res = await getEquipment({
      page: query.page,
      pageSize: query.pageSize,
      keyword: query.keyword.trim() || undefined,
      categoryId: query.categoryId || undefined,
      labId: query.labId || undefined,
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
  loadEquipment()
}

function reset() {
  query.page = 1
  query.keyword = ''
  query.categoryId = null
  query.labId = null
  query.status = ''
  loadEquipment()
}

function openCreate() {
  isEdit.value = false
  Object.assign(form, {
    id: null, name: '', model: '', categoryId: null, labId: null,
    totalStock: 1, status: 'AVAILABLE', description: ''
  })
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}

function openEdit(row) {
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    name: row.name,
    model: row.model || '',
    categoryId: row.categoryId,
    labId: row.labId,
    totalStock: row.totalStock,
    status: row.status,
    description: row.description || ''
  })
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}

async function submit() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  submitting.value = true
  try {
    const payload = {
      name: form.name.trim(),
      model: form.model.trim(),
      categoryId: form.categoryId,
      labId: form.labId,
      totalStock: form.totalStock,
      status: form.status,
      description: form.description.trim()
    }
    if (isEdit.value) {
      await updateEquipment(form.id, payload)
      ElMessage.success('设备信息已更新')
    } else {
      await createEquipment(payload)
      ElMessage.success('设备创建成功')
    }
    dialogVisible.value = false
    loadEquipment()
  } catch (e) {
    // 拦截器已提示
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除设备“${row.name}”吗？该操作不可恢复。`, '删除设备', {
      type: 'warning', confirmButtonText: '确定删除', cancelButtonText: '取消'
    })
  } catch (e) {
    return
  }
  try {
    await deleteEquipment(row.id)
    ElMessage.success('设备已删除')
    loadEquipment()
  } catch (e) {
    // 拦截器已提示
  }
}

onMounted(async () => {
  await loadRefs()
  await loadEquipment()
})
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

.category-text {
  display: inline-block;
  max-width: 100%;
  padding: 3px 8px;
  border-radius: 6px;
  background: #f5f7fa;
  color: #57657a;
  font-size: 11px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.lab-text {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  font-size: 12px;
  color: #4b5563;
}

.stock-num {
  display: inline-block;
  min-width: 28px;
  font-weight: 600;
  color: #1f2937;
  font-variant-numeric: tabular-nums;
}

.time-text {
  font-size: 11px;
  font-variant-numeric: tabular-nums;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 16px;
}

.form-grid :deep(.el-form-item) {
  margin-bottom: 17px;
}

:deep(.el-form-item__label) {
  padding-bottom: 5px;
  color: #374151;
  font-weight: 550;
  font-size: 12px;
}
</style>
