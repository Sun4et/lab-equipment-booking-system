<template>
  <AuthShell>
    <div class="form-head">
      <span class="eyebrow">CREATE ACCOUNT</span>
      <h2>注册学生账号</h2>
      <p>教师与管理员账号由实验室管理员在后台创建</p>
    </div>

    <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @keyup.enter="submit">
      <div class="form-row">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="4-20位字母/数字/下划线" />
        </el-form-item>
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="form.realName" placeholder="请输入真实姓名" />
        </el-form-item>
      </div>
      <div class="form-row">
        <el-form-item label="学号" prop="userNo">
          <el-input v-model="form.userNo" placeholder="请输入学号（选填）" />
        </el-form-item>
        <el-form-item label="院系" prop="department">
          <el-input v-model="form.department" placeholder="如：电子信息学院" />
        </el-form-item>
      </div>
      <div class="form-row">
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="选填" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="选填" />
        </el-form-item>
      </div>
      <div class="form-row">
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="6-20位密码" />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" show-password placeholder="再次输入密码" />
        </el-form-item>
      </div>

      <el-button type="primary" size="large" class="submit-btn" :loading="loading" @click="submit">
        注册
      </el-button>
    </el-form>

    <div class="form-foot">
      已有账号？<router-link to="/login">返回登录</router-link>
    </div>
  </AuthShell>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import AuthShell from '../components/AuthShell.vue'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const auth = useAuthStore()
const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  realName: '',
  userNo: '',
  department: '',
  phone: '',
  email: '',
  password: '',
  confirmPassword: ''
})

const validateConfirm = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请再次输入密码'))
  } else if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { pattern: /^[A-Za-z0-9_]{4,20}$/, message: '用户名为4-20位字母、数字或下划线', trigger: 'blur' }
  ],
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20位', trigger: 'blur' }
  ],
  confirmPassword: [{ required: true, validator: validateConfirm, trigger: 'blur' }],
  phone: [{ pattern: /^$|^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }]
}

async function submit() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  loading.value = true
  try {
    await auth.register({
      username: form.username.trim(),
      realName: form.realName.trim(),
      userNo: form.userNo.trim(),
      department: form.department.trim(),
      phone: form.phone.trim(),
      email: form.email.trim(),
      password: form.password
    })
    ElMessage.success('注册成功，请使用新账号登录')
    router.replace('/login')
  } catch (e) {
    // 错误消息由请求拦截器统一提示
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.form-head .eyebrow {
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.22em;
  color: var(--el-color-primary);
}

.form-head h2 {
  margin-top: 12px;
  font-size: 26px;
  letter-spacing: -0.03em;
  font-weight: 700;
  color: #111827;
}

.form-head p {
  margin-top: 8px;
  margin-bottom: 22px;
  color: #8b95a5;
  font-size: 13px;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
}

.el-form-item {
  margin-bottom: 16px;
}

:deep(.el-form-item__label) {
  color: #374151;
  font-weight: 550;
  padding-bottom: 5px;
  font-size: 12px;
}

.submit-btn {
  width: 100%;
  height: 44px;
  margin-top: 2px;
  border-radius: 10px;
  font-size: 14px;
  box-shadow: 0 8px 20px rgba(37, 99, 235, 0.22);
}

.form-foot {
  margin-top: 22px;
  text-align: center;
  font-size: 12px;
  color: #9ca3af;
}

.form-foot a {
  font-weight: 600;
}

@media (max-width: 480px) {
  .form-row {
    grid-template-columns: 1fr;
    gap: 0;
  }
}
</style>
