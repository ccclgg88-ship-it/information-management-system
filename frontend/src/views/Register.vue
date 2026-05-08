<template>
  <div class="min-h-screen flex items-center justify-center bg-gradient-to-br from-green-50 via-emerald-50 to-teal-50">
    <div class="bg-white/80 backdrop-blur-sm p-10 rounded-2xl shadow-2xl w-96 transform transition-all hover:scale-[1.02] duration-300">
      <div class="text-center mb-8">
        <h2 class="text-4xl font-bold bg-gradient-to-r from-green-600 to-emerald-600 bg-clip-text text-transparent">用户注册</h2>
        <p class="text-gray-500 mt-2">创建您的新账户</p>
      </div>
      <form @submit.prevent="handleRegister" class="space-y-5">
        <div>
          <label class="block text-gray-700 text-sm font-semibold mb-2">用户名</label>
          <input v-model="username" type="text" 
            class="w-full px-4 py-3 border border-gray-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-green-500 focus:border-transparent transition-all duration-200 bg-gray-50/50" 
            placeholder="至少3个字符"
            required>
        </div>
        <div>
          <label class="block text-gray-700 text-sm font-semibold mb-2">密码</label>
          <input v-model="password" type="password" 
            class="w-full px-4 py-3 border border-gray-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-green-500 focus:border-transparent transition-all duration-200 bg-gray-50/50" 
            placeholder="至少3个字符"
            required>
        </div>
        <p v-if="error" class="text-red-500 text-sm bg-red-50 p-3 rounded-lg">{{ error }}</p>
        <button type="submit" :disabled="loading" 
          class="w-full bg-gradient-to-r from-green-600 to-emerald-600 text-white font-semibold py-3 px-4 rounded-xl hover:from-green-700 hover:to-emerald-700 transform hover:-translate-y-0.5 transition-all duration-200 shadow-lg hover:shadow-xl disabled:opacity-50 disabled:cursor-not-allowed">
          <span v-if="loading" class="flex items-center justify-center">
            <svg class="animate-spin -ml-1 mr-3 h-5 w-5 text-white" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
              <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
              <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
            </svg>
            注册中...
          </span>
          <span v-else>立即注册</span>
        </button>
      </form>
      <div class="mt-6 text-center">
        <router-link to="/login" class="text-green-600 hover:text-green-700 text-sm font-medium hover:underline transition-all">
          已有账户？立即登录
        </router-link>
      </div>
    </div>

    <!-- Toast Notification -->
    <Toast v-if="toast.message" 
      :message="toast.message" 
      :type="toast.type"
      @close="toast.message = ''" />
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import api from '../api'
import Toast from '../components/Toast.vue'

const username = ref('')
const password = ref('')
const error = ref('')
const loading = ref(false)
const router = useRouter()

const toast = reactive({
  message: '',
  type: 'success'
})

const handleRegister = async () => {
  if (username.value.length < 3 || password.value.length < 3) {
      error.value = "用户名和密码必须至少3个字符"
      return
  }

  loading.value = true
  error.value = ''
  
  try {
    const res = await api.post('/auth/register', {
      username: username.value,
      password: password.value
    })
    
    if (res.data.code === 200) {
      toast.message = '注册成功！即将跳转到登录页面...'
      toast.type = 'success'
      setTimeout(() => {
        router.push('/login')
      }, 1500)
    } else {
      error.value = res.data.message
    }
  } catch (e) {
    error.value = e.response?.data?.message || '注册失败，请重试'
  } finally {
    loading.value = false
  }
}
</script>
