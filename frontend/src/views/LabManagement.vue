<template>
  <div class="page">
    <div class="page-heading">
      <div>
        <h2>实验室管理</h2>
        <p>维护实验室位置、简介与开放状态</p>
      </div>
      <el-button type="primary" @click="openCreate">
        <el-icon><Plus /></el-icon>新增实验室
      </el-button>
    </div>

    <div class="lab-grid" v-loading="loading">
      <div v-for="lab in labs" :key="lab.id" class="lab-card app-card">
        <div class="lab-top">
          <div class="lab-icon"><el-icon><OfficeBuilding /></el-icon></div>
          <el-tag :type="lab.status === 1 ? 'success' : 'info'" effect="light" round>
            {{ lab.status === 1 ? '开放中' : '已停用' }}
          </el-tag>
        </div>
        <h3>{{ lab.name }}</h3>
        <p class="lab-location"><el-icon><Location /></el-icon>{{ lab.location }}</p>
        <p class="lab-desc">{{ lab.description || '暂无实验室简介' }}</p>
        <div class="lab-foot">
          <span class="muted">创建于 {{ formatDate(lab.createTime) }}</span>
          <div>
            <el-button link type="primary" size="small" @click="openEdit(lab)">编辑</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(lab)">删除</el-button>
          </div>
        </div>
      </div>
      <div v-if="!loading && labs.length === 0" class="app-card empty-card">
        <el-empty description="暂无实验室" :image-size="100" />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑实验室' : '新增实验室'" width="540px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="实验室名称" prop="name">
          <el-input v-model="form.name" maxlength="60" placeholder="如：电子技术实验室" />
        </el-form-item>
        <el-form-item label="所在位置" prop="location">
          <el-input v-model="form.location" maxlength="120" placeholder="如：实验楼A-301" />
        </el-form-item>
        <el-form-item label="实验室简介" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" maxlength="255" show-word-limit placeholder="实验室主要功能与设备情况（选填）" />
        </el-form-item>
        <el-form-item label="开放状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">开放</el-radio>
            <el-radio :value="0">停用</el-radio>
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
import { createLab, deleteLab, getLabs, updateLab } from '../api'
import { formatDate } from '../utils/format'

const loading = ref(false)
const submitting = ref(false)
const labs = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()

const form = reactive({
  id: null,
  name: '',
  location: '',
  description: '',
  status: 1
})

const rules = {
  name: [{ required: true, message: '请输入实验室名称', trigger: 'blur' }],
  location: [{ required: true, message: '请输入所在位置', trigger: 'blur' }],
  status: [{ required: true, message: '请选择开放状态', trigger: 'change' }]
}

async function loadLabs() {
  loading.value = true
  try {
    const res = await getLabs()
    labs.value = res.data || []
  } catch (e) {
    // 拦截器已提示
  } finally {
    loading.value = false
  }
}

function openCreate() {
  isEdit.value = false
  Object.assign(form, { id: null, name: '', location: '', description: '', status: 1 })
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}

function openEdit(row) {
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    name: row.name,
    location: row.location,
    description: row.description || '',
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
      name: form.name.trim(),
      location: form.location.trim(),
      description: form.description.trim(),
      status: form.status
    }
    if (isEdit.value) {
      await updateLab(form.id, payload)
      ElMessage.success('实验室信息已更新')
    } else {
      await createLab(payload)
      ElMessage.success('实验室创建成功')
    }
    dialogVisible.value = false
    loadLabs()
  } catch (e) {
    // 拦截器已提示
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除实验室“${row.name}”吗？`, '删除实验室', {
      type: 'warning', confirmButtonText: '确定删除', cancelButtonText: '取消'
    })
  } catch (e) {
    return
  }
  try {
    await deleteLab(row.id)
    ElMessage.success('实验室已删除')
    loadLabs()
  } catch (e) {
    // 拦截器已提示
  }
}

onMounted(loadLabs)
</script>

<style scoped>
.lab-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 16px;
  min-height: 200px;
}

.lab-card {
  padding: 20px;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.lab-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 14px 34px rgba(15, 23, 42, 0.06);
}

.lab-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
}

.lab-icon {
  display: grid;
  place-items: center;
  width: 42px;
  height: 42px;
  border-radius: 12px;
  border: 1px solid #e6edf7;
  background: #f7faff;
  color: #2563eb;
  font-size: 20px;
}

.lab-card h3 {
  font-size: 16px;
  font-weight: 650;
  color: #111827;
}

.lab-location {
  display: flex;
  align-items: center;
  gap: 5px;
  margin-top: 6px;
  font-size: 12px;
  color: #6b7280;
}

.lab-desc {
  margin-top: 12px;
  min-height: 42px;
  font-size: 12px;
  line-height: 1.75;
  color: #7c8798;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.lab-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 16px;
  padding-top: 13px;
  border-top: 1px solid #f0f2f6;
  font-size: 11px;
}

.empty-card {
  grid-column: 1 / -1;
  padding: 40px 0;
}
</style>
