<template>
  <div class="page">
    <div class="page-heading">
      <div>
        <h2>用户管理</h2>
        <p>管理学生、教师与管理员账号，支持启停用与密码重置</p>
      </div>
      <el-button type="primary" @click="openCreate">
        <el-icon><Plus /></el-icon>新增用户
      </el-button>
    </div>

    <div class="app-card filter-card">
      <el-form :model="query" inline label-width="0">
        <el-form-item>
          <el-input v-model="query.keyword" placeholder="搜索用户名、姓名、学号或邮箱" clearable style="width: 270px" @keyup.enter="search">
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-select v-model="query.role" placeholder="全部角色" clearable style="width: 135px" @change="search">
            <el-option label="学生" value="STUDENT" />
            <el-option label="教师" value="TEACHER" />
            <el-option label="管理员" value="ADMIN" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 135px" @change="search">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">查询</el-button>
          <el-button @click="reset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="app-card table-card">
      <el-table v-loading="loading" :data="records" empty-text="暂无用户">
        <el-table-column label="用户" min-width="160">
          <template #default="{ row }">
            <div class="user-cell">
              <div class="user-avatar">{{ (row.realName || row.username).slice(0, 1) }}</div>
              <div class="user-text">
                <strong>{{ row.realName }}</strong>
                <span>@{{ row.username }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="学号/工号" width="96">
          <template #default="{ row }">
            <span class="mono">{{ row.userNo || '—' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="院系/部门" min-width="112" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="muted">{{ row.department || '—' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="联系方式" min-width="154">
          <template #default="{ row }">
            <div class="contact-cell">
              <span>{{ row.phone || '未填写手机号' }}</span>
              <span>{{ row.email || '未填写邮箱' }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="角色" width="82">
          <template #default="{ row }">
            <el-tag :type="ROLE_TAG_TYPES[row.role] || 'info'" size="small" effect="light">
              {{ roleLabel(row.role) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="70">
          <template #default="{ row }">
            <el-switch
              :model-value="row.status"
              :active-value="1"
              :inactive-value="0"
              :loading="statusLoadingId === row.id"
              :disabled="row.id === auth.user?.id"
              @change="(val) => changeStatus(row, val)"
            />
          </template>
        </el-table-column>
        <el-table-column label="创建日期" width="98">
          <template #default="{ row }">
            <span class="muted time-text">{{ formatDate(row.createTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="184" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="openEdit(row)">编辑</el-button>
            <el-button link type="primary" size="small" @click="handleResetPassword(row)">重置密码</el-button>
            <el-button link type="danger" size="small" :disabled="row.id === auth.user?.id" @click="handleDelete(row)">删除</el-button>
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
          @current-change="loadUsers"
        />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑用户' : '新增用户'" width="620px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="user-form">
        <div class="form-grid">
          <el-form-item label="用户名" prop="username">
            <el-input v-model="form.username" :disabled="isEdit" placeholder="4-20位字母、数字或下划线" />
          </el-form-item>
          <el-form-item v-if="!isEdit" label="初始密码" prop="password">
            <el-input v-model="form.password" type="password" show-password placeholder="6-20位密码" />
          </el-form-item>
          <el-form-item v-else label="角色" prop="role">
            <el-select v-model="form.role" style="width: 100%">
              <el-option label="学生" value="STUDENT" />
              <el-option label="教师" value="TEACHER" />
              <el-option label="管理员" value="ADMIN" />
            </el-select>
          </el-form-item>
          <el-form-item label="姓名" prop="realName">
            <el-input v-model="form.realName" placeholder="请输入真实姓名" />
          </el-form-item>
          <el-form-item v-if="!isEdit" label="角色" prop="role">
            <el-select v-model="form.role" style="width: 100%">
              <el-option label="学生" value="STUDENT" />
              <el-option label="教师" value="TEACHER" />
              <el-option label="管理员" value="ADMIN" />
            </el-select>
          </el-form-item>
          <el-form-item label="学号/工号" prop="userNo">
            <el-input v-model="form.userNo" placeholder="选填" />
          </el-form-item>
          <el-form-item label="院系/部门" prop="department">
            <el-input v-model="form.department" placeholder="如：电子信息学院" />
          </el-form-item>
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="form.phone" placeholder="选填" />
          </el-form-item>
          <el-form-item label="邮箱" prop="email">
            <el-input v-model="form.email" placeholder="选填" />
          </el-form-item>
          <el-form-item label="账号状态" prop="status">
            <el-radio-group v-model="form.status">
              <el-radio :value="1">启用</el-radio>
              <el-radio :value="0">禁用</el-radio>
            </el-radio-group>
          </el-form-item>
        </div>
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
  createUser,
  deleteUser,
  getUsers,
  resetUserPassword,
  updateUser,
  updateUserStatus
} from '../api'
import { useAuthStore } from '../stores/auth'
import { ROLE_TAG_TYPES, formatDate, roleLabel } from '../utils/format'

const auth = useAuthStore()
const loading = ref(false)
const submitting = ref(false)
const records = ref([])
const total = ref(0)
const statusLoadingId = ref(null)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()

const query = reactive({
  page: 1,
  pageSize: 10,
  keyword: '',
  role: '',
  status: ''
})

const form = reactive({
  id: null,
  username: '',
  password: '',
  realName: '',
  userNo: '',
  department: '',
  phone: '',
  email: '',
  role: 'STUDENT',
  status: 1
})

const validatePassword = (rule, value, callback) => {
  if (!isEdit.value) {
    if (!value) return callback(new Error('请输入初始密码'))
    if (value.length < 6 || value.length > 20) return callback(new Error('密码长度为6-20位'))
  }
  callback()
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { pattern: /^[A-Za-z0-9_]{4,20}$/, message: '用户名为4-20位字母、数字或下划线', trigger: 'blur' }
  ],
  password: [{ validator: validatePassword, trigger: 'blur' }],
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }],
  phone: [{ pattern: /^$|^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }]
}

async function loadUsers() {
  loading.value = true
  try {
    const res = await getUsers({
      page: query.page,
      pageSize: query.pageSize,
      keyword: query.keyword.trim() || undefined,
      role: query.role || undefined,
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
  loadUsers()
}

function reset() {
  query.page = 1
  query.keyword = ''
  query.role = ''
  query.status = ''
  loadUsers()
}

function resetForm() {
  Object.assign(form, {
    id: null, username: '', password: '', realName: '', userNo: '',
    department: '', phone: '', email: '', role: 'STUDENT', status: 1
  })
}

function openCreate() {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}

function openEdit(row) {
  isEdit.value = true
  Object.assign(form, {
    id: row.id, username: row.username, password: '', realName: row.realName,
    userNo: row.userNo || '', department: row.department || '', phone: row.phone || '',
    email: row.email || '', role: row.role, status: row.status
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
    if (isEdit.value) {
      await updateUser(form.id, {
        realName: form.realName.trim(),
        userNo: form.userNo.trim(),
        department: form.department.trim(),
        phone: form.phone.trim(),
        email: form.email.trim(),
        role: form.role,
        status: form.status
      })
      ElMessage.success('用户信息已更新')
      if (form.id === auth.user?.id) {
        auth.fetchMe().catch(() => {})
      }
    } else {
      await createUser({
        username: form.username.trim(),
        password: form.password,
        realName: form.realName.trim(),
        userNo: form.userNo.trim(),
        department: form.department.trim(),
        phone: form.phone.trim(),
        email: form.email.trim(),
        role: form.role,
        status: form.status
      })
      ElMessage.success('用户创建成功')
    }
    dialogVisible.value = false
    loadUsers()
  } catch (e) {
    // 拦截器已提示
  } finally {
    submitting.value = false
  }
}

async function changeStatus(row, value) {
  statusLoadingId.value = row.id
  try {
    await updateUserStatus(row.id, value)
    ElMessage.success(value === 1 ? '账号已启用' : '账号已禁用')
    loadUsers()
  } catch (e) {
    // 拦截器已提示
  } finally {
    statusLoadingId.value = null
  }
}

async function handleResetPassword(row) {
  try {
    await ElMessageBox.confirm(`确定将用户“${row.realName}（${row.username}）”的密码重置为 123456 吗？`, '重置密码', {
      type: 'warning', confirmButtonText: '确定重置', cancelButtonText: '取消'
    })
  } catch (e) {
    return
  }
  try {
    await resetUserPassword(row.id)
    ElMessage.success('密码已重置为 123456')
  } catch (e) {
    // 拦截器已提示
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除用户“${row.realName}（${row.username}）”吗？该操作不可恢复。`, '删除用户', {
      type: 'warning', confirmButtonText: '确定删除', cancelButtonText: '取消'
    })
  } catch (e) {
    return
  }
  try {
    await deleteUser(row.id)
    ElMessage.success('用户已删除')
    loadUsers()
  } catch (e) {
    // 拦截器已提示
  }
}

onMounted(loadUsers)
</script>

<style scoped>
.user-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-avatar {
  display: grid;
  place-items: center;
  flex-shrink: 0;
  width: 32px;
  height: 32px;
  border-radius: 9px;
  background: #f1f5f9;
  color: #475569;
  font-size: 12px;
  font-weight: 600;
}

.user-text {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.user-text strong {
  font-size: 13px;
  font-weight: 550;
  color: #1f2937;
}

.user-text span {
  font-size: 10px;
  color: #9ca3af;
}

.contact-cell {
  display: flex;
  flex-direction: column;
  gap: 2px;
  font-size: 11px;
  color: #6b7280;
}

.time-text {
  font-size: 11px;
  font-variant-numeric: tabular-nums;
}

.user-form :deep(.el-form-item__label) {
  padding-bottom: 5px;
  color: #374151;
  font-weight: 550;
  font-size: 12px;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 16px;
}

.form-grid :deep(.el-form-item) {
  margin-bottom: 17px;
}
</style>
