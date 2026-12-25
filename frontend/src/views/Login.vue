<template>
  <AuthShell>
    <div class="form-head">
      <span class="eyebrow">WELCOME BACK</span>
      <h2>登录系统</h2>
      <p>使用你的账号进入实验室设备预约平台</p>
    </div>

    <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @keyup.enter="submit">
      <el-form-item label="用户名" prop="username">
        <el-input v-model="form.username" size="large" placeholder="请输入用户名" autocomplete="username">
          <template #prefix><el-icon><User /></el-icon></template>
        </el-input>
      </el-form-item>
      <el-form-item label="密码" prop="password">
        <el-input v-model="form.password" size="large" type="password" show-password placeholder="请输入密码" autocomplete="current-password">
          <template #prefix><el-icon><Lock /></el-icon></template>
        </el-input>
      </el-form-item>

      <el-button type="primary" size="large" class="submit-btn" :loading="loading" @click="submit">
        登录
      </el-button>
    </el-form>

    <div class="form-foot">
      还没有账号？<router-link to="/register">注册学生账号</router-link>
    </div>
  </AuthShell>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import AuthShell from '../components/AuthShell.vue'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const route = useRoute()
const auth = useAuthStore()
const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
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
    await auth.login({ username: form.username.trim(), password: form.password })
    ElMessage.success('登录成功')
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/dashboard'
    router.replace(redirect)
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
  margin-bottom: 26px;
  color: #8b95a5;
  font-size: 13px;
}

.el-form-item {
  margin-bottom: 20px;
}

:deep(.el-form-item__label) {
  color: #374151;
  font-weight: 550;
  padding-bottom: 6px;
}

.submit-btn {
  width: 100%;
  height: 44px;
  margin-top: 4px;
  border-radius: 10px;
  font-size: 14px;
  letter-spacing: 0.02em;
  box-shadow: 0 8px 20px rgba(37, 99, 235, 0.22);
}

.form-foot {
  margin-top: 24px;
  text-align: center;
  font-size: 12px;
  color: #9ca3af;
}

.form-foot a {
  font-weight: 600;
}
</style>
