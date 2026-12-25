<template>
  <div class="page">
    <div class="page-heading">
      <div>
        <h2>个人中心</h2>
        <p>维护个人资料与登录密码</p>
      </div>
    </div>

    <div class="profile-grid">
      <aside class="profile-side app-card">
        <div class="profile-avatar">{{ (profile?.realName || profile?.username || 'U').slice(0, 1) }}</div>
        <h3>{{ profile?.realName || '—' }}</h3>
        <p class="profile-username">@{{ profile?.username }}</p>
        <el-tag :type="ROLE_TAG_TYPES[profile?.role] || 'info'" effect="light" round class="profile-role">
          {{ roleLabel(profile?.role) }}
        </el-tag>

        <div class="profile-divider"></div>

        <div class="info-list">
          <div class="info-row">
            <span><el-icon><Postcard /></el-icon>学号/工号</span>
            <strong>{{ profile?.userNo || '未填写' }}</strong>
          </div>
          <div class="info-row">
            <span><el-icon><School /></el-icon>院系/部门</span>
            <strong>{{ profile?.department || '未填写' }}</strong>
          </div>
          <div class="info-row">
            <span><el-icon><Phone /></el-icon>手机号</span>
            <strong>{{ profile?.phone || '未填写' }}</strong>
          </div>
          <div class="info-row">
            <span><el-icon><Message /></el-icon>邮箱</span>
            <strong class="break-text">{{ profile?.email || '未填写' }}</strong>
          </div>
          <div class="info-row">
            <span><el-icon><Calendar /></el-icon>注册时间</span>
            <strong>{{ formatDateTime(profile?.createTime) }}</strong>
          </div>
        </div>
      </aside>

      <div class="profile-main">
        <section class="app-card form-card">
          <div class="section-head">
            <div>
              <h3>基本资料</h3>
              <p>修改姓名、学号、院系与联系方式</p>
            </div>
          </div>
          <el-form ref="infoFormRef" :model="infoForm" :rules="infoRules" label-position="top">
            <div class="form-grid">
              <el-form-item label="用户名">
                <el-input :model-value="profile?.username" disabled />
              </el-form-item>
              <el-form-item label="姓名" prop="realName">
                <el-input v-model="infoForm.realName" maxlength="50" placeholder="请输入真实姓名" />
              </el-form-item>
              <el-form-item label="学号/工号" prop="userNo">
                <el-input v-model="infoForm.userNo" maxlength="30" placeholder="选填" />
              </el-form-item>
              <el-form-item label="院系/部门" prop="department">
                <el-input v-model="infoForm.department" maxlength="80" placeholder="如：电子信息学院" />
              </el-form-item>
              <el-form-item label="手机号" prop="phone">
                <el-input v-model="infoForm.phone" maxlength="20" placeholder="选填" />
              </el-form-item>
              <el-form-item label="邮箱" prop="email">
                <el-input v-model="infoForm.email" maxlength="80" placeholder="选填" />
              </el-form-item>
            </div>
            <div class="form-actions">
              <el-button type="primary" :loading="savingInfo" @click="saveProfile">保存资料</el-button>
            </div>
          </el-form>
        </section>

        <section class="app-card form-card">
          <div class="section-head">
            <div>
              <h3>修改密码</h3>
              <p>修改成功后需要重新登录</p>
            </div>
          </div>
          <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" label-position="top">
            <div class="form-grid">
              <el-form-item label="原密码" prop="oldPassword">
                <el-input v-model="passwordForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
              </el-form-item>
              <el-form-item label="新密码" prop="newPassword">
                <el-input v-model="passwordForm.newPassword" type="password" show-password placeholder="6-20位新密码" />
              </el-form-item>
              <el-form-item label="确认新密码" prop="confirmPassword">
                <el-input v-model="passwordForm.confirmPassword" type="password" show-password placeholder="再次输入新密码" />
              </el-form-item>
            </div>
            <div class="form-actions">
              <el-button type="primary" plain :loading="changingPassword" @click="changePassword">修改密码</el-button>
            </div>
          </el-form>
        </section>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { changePassword as changePasswordApi, getProfile, updateProfile } from '../api'
import { useAuthStore } from '../stores/auth'
import { ROLE_TAG_TYPES, formatDateTime, roleLabel } from '../utils/format'

const router = useRouter()
const auth = useAuthStore()
const profile = ref(null)
const infoFormRef = ref()
const passwordFormRef = ref()
const savingInfo = ref(false)
const changingPassword = ref(false)

const infoForm = reactive({
  realName: '',
  userNo: '',
  department: '',
  phone: '',
  email: ''
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const infoRules = {
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [{ pattern: /^$|^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }]
}

const validateConfirm = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请再次输入新密码'))
  } else if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的新密码不一致'))
  } else {
    callback()
  }
}

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20位', trigger: 'blur' }
  ],
  confirmPassword: [{ required: true, validator: validateConfirm, trigger: 'blur' }]
}

function fillProfile(user) {
  profile.value = user
  infoForm.realName = user.realName || ''
  infoForm.userNo = user.userNo || ''
  infoForm.department = user.department || ''
  infoForm.phone = user.phone || ''
  infoForm.email = user.email || ''
}

async function loadProfile() {
  try {
    const res = await getProfile()
    fillProfile(res.data)
  } catch (e) {
    // 拦截器已提示
  }
}

async function saveProfile() {
  if (!infoFormRef.value) return
  try {
    await infoFormRef.value.validate()
  } catch (e) {
    return
  }
  savingInfo.value = true
  try {
    const res = await updateProfile({
      realName: infoForm.realName.trim(),
      userNo: infoForm.userNo.trim(),
      department: infoForm.department.trim(),
      phone: infoForm.phone.trim(),
      email: infoForm.email.trim()
    })
    fillProfile(res.data)
    await auth.fetchMe()
    ElMessage.success('个人资料已更新')
  } catch (e) {
    // 拦截器已提示
  } finally {
    savingInfo.value = false
  }
}

async function changePassword() {
  if (!passwordFormRef.value) return
  try {
    await passwordFormRef.value.validate()
  } catch (e) {
    return
  }
  changingPassword.value = true
  try {
    await changePasswordApi({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    ElMessage.success('密码修改成功，请重新登录')
    auth.logout()
    router.replace('/login')
  } catch (e) {
    // 拦截器已提示
  } finally {
    changingPassword.value = false
  }
}

onMounted(loadProfile)
</script>

<style scoped>
.profile-grid {
  display: grid;
  grid-template-columns: 310px minmax(0, 1fr);
  gap: 18px;
  align-items: start;
}

.profile-side {
  padding: 28px 24px;
  text-align: center;
}

.profile-avatar {
  display: grid;
  place-items: center;
  width: 76px;
  height: 76px;
  margin: 0 auto;
  border-radius: 22px;
  background: #111827;
  color: #ffffff;
  font-size: 30px;
  font-weight: 650;
  box-shadow: 0 12px 28px rgba(17, 24, 39, 0.18);
}

.profile-side h3 {
  margin-top: 16px;
  font-size: 19px;
  font-weight: 650;
  color: #111827;
}

.profile-username {
  margin-top: 4px;
  font-size: 12px;
  color: #9ca3af;
}

.profile-role {
  margin-top: 12px;
}

.profile-divider {
  height: 1px;
  margin: 22px 0 16px;
  background: #f0f2f6;
}

.info-list {
  display: flex;
  flex-direction: column;
  gap: 13px;
  text-align: left;
}

.info-row {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  font-size: 12px;
}

.info-row span {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  flex-shrink: 0;
  color: #9ca3af;
}

.info-row strong {
  font-weight: 500;
  color: #374151;
  text-align: right;
}

.break-text {
  word-break: break-all;
}

.profile-main {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.form-card {
  padding: 24px 26px;
}

.section-head {
  margin-bottom: 20px;
  padding-bottom: 14px;
  border-bottom: 1px solid #f0f2f6;
}

.section-head h3 {
  font-size: 15px;
  font-weight: 650;
  color: #111827;
}

.section-head p {
  margin-top: 4px;
  font-size: 11px;
  color: #9ca3af;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 18px;
}

:deep(.el-form-item__label) {
  padding-bottom: 5px;
  color: #374151;
  font-weight: 550;
  font-size: 12px;
}

.form-actions {
  display: flex;
  justify-content: flex-start;
  padding-top: 4px;
}

@media (max-width: 980px) {
  .profile-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 640px) {
  .form-grid {
    grid-template-columns: 1fr;
  }
}
</style>
