<template>
  <div class="page">
    <div class="page-heading">
      <div>
        <h2>公告管理</h2>
        <p>发布实验室通知、开放安排与设备使用须知</p>
      </div>
      <el-button type="primary" @click="openCreate">
        <el-icon><Plus /></el-icon>发布公告
      </el-button>
    </div>

    <div class="app-card filter-card">
      <el-form :model="query" inline label-width="0">
        <el-form-item>
          <el-input v-model="query.keyword" placeholder="搜索公告标题或内容" clearable style="width: 270px" @keyup.enter="search">
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 135px" @change="search">
            <el-option label="已发布" :value="1" />
            <el-option label="草稿" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">查询</el-button>
          <el-button @click="reset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="app-card table-card">
      <el-table v-loading="loading" :data="records" empty-text="暂无公告">
        <el-table-column label="公告标题" min-width="210">
          <template #default="{ row }">
            <div class="title-cell">
              <span class="title-dot" :class="{ draft: row.status === 0 }"></span>
              <strong>{{ row.title }}</strong>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="内容摘要" min-width="250" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="muted">{{ row.content }}</span>
          </template>
        </el-table-column>
        <el-table-column label="发布人" width="92">
          <template #default="{ row }">
            <span>{{ row.publisherName }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="82">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small" effect="light">
              {{ row.status === 1 ? '已发布' : '草稿' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="156">
          <template #default="{ row }">
            <span class="muted time-text">{{ formatDateTime(row.createTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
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
          @current-change="loadAnnouncements"
        />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑公告' : '发布公告'" width="660px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="公告标题" prop="title">
          <el-input v-model="form.title" maxlength="120" show-word-limit placeholder="请输入公告标题" />
        </el-form-item>
        <el-form-item label="公告内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="9" placeholder="支持换行，请输入公告正文" />
        </el-form-item>
        <el-form-item label="发布状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">立即发布</el-radio>
            <el-radio :value="0">保存为草稿</el-radio>
          </el-radio-group>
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
  createAnnouncement,
  deleteAnnouncement,
  getAdminAnnouncements,
  updateAnnouncement
} from '../api'
import { formatDateTime } from '../utils/format'

const loading = ref(false)
const submitting = ref(false)
const records = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()

const query = reactive({
  page: 1,
  pageSize: 10,
  keyword: '',
  status: ''
})

const form = reactive({
  id: null,
  title: '',
  content: '',
  status: 1
})

const rules = {
  title: [{ required: true, message: '请输入公告标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入公告内容', trigger: 'blur' }],
  status: [{ required: true, message: '请选择发布状态', trigger: 'change' }]
}

async function loadAnnouncements() {
  loading.value = true
  try {
    const res = await getAdminAnnouncements({
      page: query.page,
      pageSize: query.pageSize,
      keyword: query.keyword.trim() || undefined,
      status: query.status === '' ? undefined : query.status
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

function reset() {
  query.page = 1
  query.keyword = ''
  query.status = ''
  loadAnnouncements()
}

function openCreate() {
  isEdit.value = false
  Object.assign(form, { id: null, title: '', content: '', status: 1 })
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}

function openEdit(row) {
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    title: row.title,
    content: row.content,
    status: row.status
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
      title: form.title.trim(),
      content: form.content.trim(),
      status: form.status
    }
    if (isEdit.value) {
      await updateAnnouncement(form.id, payload)
      ElMessage.success('公告已更新')
    } else {
      await createAnnouncement(payload)
      ElMessage.success(form.status === 1 ? '公告已发布' : '草稿已保存')
    }
    dialogVisible.value = false
    loadAnnouncements()
  } catch (e) {
    // 拦截器已提示
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除公告“${row.title}”吗？`, '删除公告', {
      type: 'warning', confirmButtonText: '确定删除', cancelButtonText: '取消'
    })
  } catch (e) {
    return
  }
  try {
    await deleteAnnouncement(row.id)
    ElMessage.success('公告已删除')
    loadAnnouncements()
  } catch (e) {
    // 拦截器已提示
  }
}

onMounted(loadAnnouncements)
</script>

<style scoped>
.title-cell {
  display: flex;
  align-items: flex-start;
  gap: 8px;
}

.title-dot {
  flex-shrink: 0;
  width: 6px;
  height: 6px;
  margin-top: 6px;
  border-radius: 50%;
  background: #2563eb;
}

.title-dot.draft {
  background: #cbd5e1;
}

.title-cell strong {
  font-size: 13px;
  font-weight: 550;
  color: #1f2937;
  line-height: 1.5;
}

.time-text {
  font-size: 11px;
  font-variant-numeric: tabular-nums;
}
</style>
