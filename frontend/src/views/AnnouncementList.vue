<template>
  <div class="page">
    <div class="page-heading">
      <div>
        <h2>公告</h2>
        <p>查看实验室通知、开放安排与设备使用规则</p>
      </div>
      <div class="search-box">
        <el-input v-model="query.keyword" placeholder="搜索公告标题或内容" clearable style="width: 250px" @keyup.enter="search">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-button type="primary" @click="search">搜索</el-button>
      </div>
    </div>

    <div v-loading="loading" class="announcement-list">
      <article v-for="item in records" :key="item.id" class="announcement-card app-card">
        <div class="date-badge">
          <strong>{{ dayOf(item.createTime) }}</strong>
          <span>{{ monthOf(item.createTime) }}</span>
        </div>
        <div class="announcement-body">
          <h3>{{ item.title }}</h3>
          <div class="announcement-meta">
            <span><el-icon><User /></el-icon>{{ item.publisherName }}</span>
            <span><el-icon><Clock /></el-icon>{{ formatDateTime(item.createTime) }}</span>
          </div>
          <p class="announcement-content">{{ item.content }}</p>
        </div>
      </article>
      <div v-if="!loading && records.length === 0" class="app-card empty-card">
        <el-empty description="暂无公告" :image-size="110" />
      </div>
    </div>

    <div v-if="total > 0" class="pagination-wrap">
      <el-pagination
        v-model:current-page="query.page"
        background
        layout="total, prev, pager, next"
        :total="total"
        :page-size="query.pageSize"
        @current-change="loadAnnouncements"
      />
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { getAnnouncements } from '../api'
import { formatDateTime } from '../utils/format'

const loading = ref(false)
const records = ref([])
const total = ref(0)

const query = reactive({
  page: 1,
  pageSize: 5,
  keyword: ''
})

const monthNames = ['一月', '二月', '三月', '四月', '五月', '六月', '七月', '八月', '九月', '十月', '十一月', '十二月']

function dayOf(value) {
  if (!value) return '--'
  return String(value).slice(8, 10)
}

function monthOf(value) {
  if (!value) return '----'
  const month = Number(String(value).slice(5, 7))
  return `${String(value).slice(0, 4)} · ${monthNames[month - 1] || ''}`
}

async function loadAnnouncements() {
  loading.value = true
  try {
    const res = await getAnnouncements({
      page: query.page,
      pageSize: query.pageSize,
      keyword: query.keyword.trim() || undefined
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
  loadAnnouncements()
}

onMounted(loadAnnouncements)
</script>

<style scoped>
.search-box {
  display: flex;
  gap: 8px;
}

.announcement-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
  min-height: 200px;
}

.announcement-card {
  display: flex;
  gap: 22px;
  padding: 22px 24px;
  transition: box-shadow 0.2s ease, border-color 0.2s ease;
}

.announcement-card:hover {
  border-color: #dde5ef;
  box-shadow: 0 12px 30px rgba(15, 23, 42, 0.05);
}

.date-badge {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  width: 68px;
  height: 68px;
  border: 1px solid #e7edf5;
  border-radius: 13px;
  background: linear-gradient(150deg, #f8fbff, #f2f6fc);
}

.date-badge strong {
  font-size: 24px;
  line-height: 1;
  font-weight: 680;
  letter-spacing: -0.03em;
  color: #1f2937;
}

.date-badge span {
  margin-top: 6px;
  font-size: 9px;
  color: #93a0b4;
  white-space: nowrap;
}

.announcement-body {
  flex: 1;
  min-width: 0;
}

.announcement-body h3 {
  font-size: 16px;
  font-weight: 650;
  color: #111827;
  letter-spacing: -0.01em;
}

.announcement-meta {
  display: flex;
  align-items: center;
  gap: 18px;
  margin-top: 8px;
  font-size: 11px;
  color: #9ca3af;
}

.announcement-meta span {
  display: inline-flex;
  align-items: center;
  gap: 5px;
}

.announcement-content {
  margin-top: 14px;
  padding-top: 14px;
  border-top: 1px solid #f1f3f6;
  font-size: 13px;
  line-height: 1.9;
  color: #4b5563;
  white-space: pre-wrap;
  word-break: break-word;
}

.empty-card {
  padding: 40px 0;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
}

@media (max-width: 640px) {
  .announcement-card {
    flex-direction: column;
    gap: 14px;
  }
}
</style>
