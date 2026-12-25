<template>
  <router-view />
</template>

<script setup>
import { onBeforeUnmount, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from './stores/auth'

const auth = useAuthStore()
const router = useRouter()

const onExpired = (event) => {
  auth.logout()
  ElMessage.error(event.detail || '登录已过期，请重新登录')
  const current = router.currentRoute.value
  if (current.path !== '/login') {
    router.push({ path: '/login', query: { redirect: current.fullPath } })
  }
}

onMounted(() => {
  window.addEventListener('auth-expired', onExpired)
  if (auth.token) {
    auth.fetchMe().catch(() => {
      // 令牌失效时由 auth-expired 事件统一处理
    })
  }
})

onBeforeUnmount(() => {
  window.removeEventListener('auth-expired', onExpired)
})
</script>
