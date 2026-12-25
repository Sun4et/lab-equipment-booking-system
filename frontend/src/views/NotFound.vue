<template>
  <div class="not-found">
    <div class="code">404</div>
    <h1>页面不存在</h1>
    <p>你访问的页面可能已被移动或删除，请检查地址是否正确。</p>
    <el-button type="primary" @click="goHome">返回首页</el-button>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const auth = useAuthStore()

function goHome() {
  router.replace(auth.token ? '/dashboard' : '/login')
}
</script>

<style scoped>
.not-found {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  padding: 32px;
  text-align: center;
  background: #f6f7f9;
}

.code {
  font-size: 110px;
  line-height: 1;
  font-weight: 760;
  letter-spacing: -0.06em;
  color: #111827;
}

h1 {
  margin-top: 14px;
  font-size: 22px;
  font-weight: 650;
}

p {
  margin-top: 10px;
  margin-bottom: 24px;
  color: #6b7280;
  font-size: 13px;
}
</style>
