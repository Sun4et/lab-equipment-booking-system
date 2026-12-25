<template>
  <div class="page">
    <div class="page-heading">
      <div>
        <h2>设备预约</h2>
        <p>浏览实验室设备，选择合适的时段提交预约申请</p>
      </div>
      <el-button plain @click="loadAll">
        <el-icon><Refresh /></el-icon>刷新
      </el-button>
    </div>

    <div class="app-card filter-card">
      <el-form :model="query" inline label-width="0">
        <el-form-item>
          <el-input v-model="query.keyword" placeholder="搜索设备名称、型号或描述" clearable style="width: 240px" @keyup.enter="search">
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-select v-model="query.categoryId" placeholder="全部分类" clearable style="width: 160px" @change="search">
            <el-option v-for="item in categories" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-select v-model="query.labId" placeholder="全部实验室" clearable style="width: 175px" @change="search">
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

    <div v-loading="loading" class="equipment-area">
      <div v-if="records.length" class="equipment-grid">
        <div v-for="item in records" :key="item.id" class="equipment-card app-card">
          <div class="equipment-cover">
            <div class="equipment-icon">
              <el-icon><component :is="iconFor(item)" /></el-icon>
            </div>
            <el-tag :type="EQUIPMENT_STATUS[item.status]?.type || 'info'" effect="light" round>
              {{ equipmentStatusLabel(item.status) }}
            </el-tag>
          </div>
          <div class="equipment-body">
            <div class="equipment-category">{{ item.categoryName }}</div>
            <h3>{{ item.name }}</h3>
            <p class="equipment-model">{{ item.model || '型号未登记' }}</p>
            <p class="equipment-desc">{{ item.description || '暂无设备描述' }}</p>
            <div class="equipment-meta">
              <span><el-icon><OfficeBuilding /></el-icon>{{ item.labName }}</span>
              <span><el-icon><Box /></el-icon>库存 {{ item.totalStock }} 台</span>
            </div>
          </div>
          <el-button
            type="primary"
            class="book-btn"
            :disabled="item.status !== 'AVAILABLE'"
            @click="openBooking(item)"
          >
            <el-icon><Calendar /></el-icon>
            {{ item.status === 'AVAILABLE' ? '预约设备' : equipmentStatusLabel(item.status) }}
          </el-button>
        </div>
      </div>
      <div v-else-if="!loading" class="app-card empty-card">
        <el-empty description="没有找到符合条件的设备" :image-size="110" />
      </div>
    </div>

    <div v-if="total > 0" class="pagination-wrap">
      <el-pagination
        v-model:current-page="query.page"
        background
        layout="total, prev, pager, next"
        :total="total"
        :page-size="query.pageSize"
        @current-change="loadEquipment"
      />
    </div>

    <BookingDialog v-model="dialogVisible" :equipment="currentEquipment" @success="loadEquipment" />
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { getCategories, getEquipment, getLabs } from '../api'
import { EQUIPMENT_STATUS, EQUIPMENT_STATUS_OPTIONS, equipmentStatusLabel } from '../utils/format'
import BookingDialog from '../components/BookingDialog.vue'

const loading = ref(false)
const categories = ref([])
const labs = ref([])
const records = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const currentEquipment = ref(null)

const query = reactive({
  page: 1,
  pageSize: 9,
  keyword: '',
  categoryId: null,
  labId: null,
  status: 'AVAILABLE'
})

function iconFor(item) {
  const name = item.categoryName || ''
  if (name.includes('电子') || name.includes('测量')) return 'Cpu'
  if (name.includes('计算机') || name.includes('网络')) return 'Monitor'
  if (name.includes('光学') || name.includes('物理')) return 'Sunny'
  if (name.includes('机械') || name.includes('制造')) return 'Tools'
  return 'SetUp'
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
  query.status = 'AVAILABLE'
  loadEquipment()
}

function openBooking(item) {
  currentEquipment.value = item
  dialogVisible.value = true
}

async function loadAll() {
  await Promise.all([
    getCategories().then((res) => (categories.value = res.data || [])).catch(() => {}),
    getLabs().then((res) => (labs.value = res.data || [])).catch(() => {}),
    loadEquipment()
  ])
}

onMounted(loadAll)
</script>

<style scoped>
.equipment-area {
  min-height: 220px;
}

.equipment-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(305px, 1fr));
  gap: 16px;
}

.equipment-card {
  display: flex;
  flex-direction: column;
  padding: 18px;
  transition: transform 0.2s ease, box-shadow 0.2s ease, border-color 0.2s ease;
}

.equipment-card:hover {
  transform: translateY(-3px);
  border-color: #dbe4f0;
  box-shadow: 0 16px 38px rgba(15, 23, 42, 0.07);
}

.equipment-cover {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.equipment-icon {
  display: grid;
  place-items: center;
  width: 48px;
  height: 48px;
  border-radius: 13px;
  background: linear-gradient(140deg, #f4f7fb, #eaf1fb);
  border: 1px solid #e5edf8;
  color: #2563eb;
  font-size: 23px;
}

.equipment-body {
  flex: 1;
}

.equipment-category {
  font-size: 10px;
  font-weight: 650;
  letter-spacing: 0.12em;
  color: #93a0b4;
  text-transform: uppercase;
}

.equipment-body h3 {
  margin-top: 6px;
  font-size: 17px;
  font-weight: 650;
  letter-spacing: -0.015em;
  color: #111827;
}

.equipment-model {
  margin-top: 4px;
  font-size: 11px;
  color: #9ca3af;
}

.equipment-desc {
  margin-top: 12px;
  min-height: 44px;
  font-size: 12px;
  line-height: 1.7;
  color: #6b7280;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.equipment-meta {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-top: 16px;
  padding-top: 13px;
  border-top: 1px solid #f0f2f6;
  font-size: 11px;
  color: #7c8798;
}

.equipment-meta span {
  display: inline-flex;
  align-items: center;
  gap: 5px;
}

.book-btn {
  width: 100%;
  height: 38px;
  margin-top: 16px;
  border-radius: 9px;
}

.empty-card {
  padding: 48px 0;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  padding-top: 4px;
}
</style>
