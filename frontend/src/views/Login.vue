<template>
  <div class="min-h-screen flex items-center justify-center bg-gradient-to-br from-blue-50 via-indigo-50 to-purple-50">
    <div class="bg-white/80 backdrop-blur-sm p-10 rounded-2xl shadow-2xl w-96 transform transition-all hover:scale-[1.02] duration-300">
      <div class="text-center mb-8">
        <h2 class="text-4xl font-bold bg-gradient-to-r from-blue-600 to-indigo-600 bg-clip-text text-transparent">用户登录</h2>
        <p class="text-gray-500 mt-2">欢迎回来，请登录您的账户</p>
      </div>
      <form @submit.prevent="handleLogin" class="space-y-5">
        <div>
          <label class="block text-gray-700 text-sm font-semibold mb-2">用户名</label>
          <input v-model="username" type="text" 
            class="w-full px-4 py-3 border border-gray-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent transition-all duration-200 bg-gray-50/50" 
            placeholder="请输入用户名"
            required>
        </div>
        <div>
          <label class="block text-gray-700 text-sm font-semibold mb-2">密码</label>
          <input v-model="password" type="password" 
            class="w-full px-4 py-3 border border-gray-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent transition-all duration-200 bg-gray-50/50" 
            placeholder="请输入密码"
            required>
        </div>
        <p v-if="error" class="text-red-500 text-sm bg-red-50 p-3 rounded-lg">{{ error }}</p>
        <button type="submit" :disabled="loading" 
          class="w-full bg-gradient-to-r from-blue-600 to-indigo-600 text-white font-semibold py-3 px-4 rounded-xl hover:from-blue-700 hover:to-indigo-700 transform hover:-translate-y-0.5 transition-all duration-200 shadow-lg hover:shadow-xl disabled:opacity-50 disabled:cursor-not-allowed">
          <span v-if="loading" class="flex items-center justify-center">
            <svg class="animate-spin -ml-1 mr-3 h-5 w-5 text-white" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
              <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
              <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
            </svg>
            登录中...
          </span>
          <span v-else>立即登录</span>
        </button>
      </form>
      <div class="mt-6 text-center">
        <router-link to="/register" class="text-blue-600 hover:text-blue-700 text-sm font-medium hover:underline transition-all">
          还没有账户？立即注册
        </router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import api from '../api'

const username = ref('')
const password = ref('')
const error = ref('')
const loading = ref(false)
const router = useRouter()

const handleLogin = async () => {
  if (!username.value || !password.value) {
    error.value = '请填写所有字段'
    return
  }
  
  loading.value = true
  error.value = ''
  
  try {
    const res = await api.post('/auth/login', {
      username: username.value,
      password: password.value
    })
    
    if (res.data.code === 200) {
      localStorage.setItem('user', JSON.stringify(res.data.data))
      router.push('/dashboard')
    } else {
      error.value = res.data.message
    }
  } catch (e) {
    error.value = e.response?.data?.message || '登录失败，请重试'
  } finally {
    loading.value = false
  }
}
</script>
