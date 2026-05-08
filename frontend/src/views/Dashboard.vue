<template>
  <div class="min-h-screen bg-gradient-to-br from-gray-50 to-gray-100">
    <!-- Navbar -->
    <nav class="bg-white/80 backdrop-blur-md shadow-lg border-b border-gray-200">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="flex justify-between h-16">
          <div class="flex items-center">
            <div class="flex items-center space-x-3">
              <div class="w-10 h-10 bg-gradient-to-br from-blue-600 to-indigo-600 rounded-lg flex items-center justify-center">
                <svg class="w-6 h-6 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2"></path>
                </svg>
              </div>
              <h1 class="text-2xl font-bold bg-gradient-to-r from-blue-600 to-indigo-600 bg-clip-text text-transparent">信息管理系统</h1>
            </div>
          </div>
          <div class="flex items-center space-x-4">
            <div class="flex items-center space-x-2 px-4 py-2 bg-gray-100 rounded-lg">
              <svg class="w-5 h-5 text-gray-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z"></path>
              </svg>
              <span class="text-gray-700 font-medium">{{ user?.username }}</span>
            </div>
            <button @click="logout" class="text-red-600 hover:text-red-700 font-medium px-4 py-2 rounded-lg hover:bg-red-50 transition-all duration-200">
              退出登录
            </button>
          </div>
        </div>
      </div>
    </nav>

    <!-- Tab Navigation -->
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 pt-6">
      <div class="flex space-x-4 border-b border-gray-200 overflow-x-auto">
        <button 
          @click="activeTab = 'products'"
          :class="[
            'px-6 py-3 font-semibold transition-all duration-200 whitespace-nowrap',
            activeTab === 'products' 
              ? 'border-b-2 border-blue-600 text-blue-600' 
              : 'text-gray-500 hover:text-gray-700'
          ]">
          商品管理
        </button>
        <button 
          @click="activeTab = 'employees'"
          :class="[
            'px-6 py-3 font-semibold transition-all duration-200 whitespace-nowrap',
            activeTab === 'employees' 
              ? 'border-b-2 border-blue-600 text-blue-600' 
              : 'text-gray-500 hover:text-gray-700'
          ]">
          员工管理
        </button>
        <button 
          @click="activeTab = 'orders'"
          :class="[
            'px-6 py-3 font-semibold transition-all duration-200 whitespace-nowrap',
            activeTab === 'orders' 
              ? 'border-b-2 border-blue-600 text-blue-600' 
              : 'text-gray-500 hover:text-gray-700'
          ]">
          订单管理
        </button>
        <button 
          @click="activeTab = 'stockLogs'"
          :class="[
            'px-6 py-3 font-semibold transition-all duration-200 whitespace-nowrap',
            activeTab === 'stockLogs' 
              ? 'border-b-2 border-blue-600 text-blue-600' 
              : 'text-gray-500 hover:text-gray-700'
          ]">
          库存流水
        </button>
      </div>
    </div>

    <!-- Content -->
    <main class="max-w-7xl mx-auto py-8 sm:px-6 lg:px-8">
      <div class="px-4 py-6 sm:px-0">

        <!-- Products Tab -->
        <template v-if="activeTab === 'products'">
          <div class="flex justify-between items-center mb-6">
            <div>
              <h2 class="text-3xl font-bold text-gray-800">商品管理</h2>
              <p class="text-gray-500 mt-1">管理您的商品信息</p>
            </div>
            <div class="flex items-center space-x-4">
              <div class="relative">
                <input
                  v-model="searchKeyword"
                  @input="handleSearch"
                  type="text"
                  placeholder="搜索..."
                  class="w-64 pl-10 pr-4 py-2 border border-gray-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent bg-white/80 backdrop-blur-sm"
                />
                <svg class="w-5 h-5 text-gray-400 absolute left-3 top-2.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z"></path>
                </svg>
              </div>
              <button @click="openModal()" 
                class="bg-gradient-to-r from-blue-600 to-indigo-600 text-white px-6 py-3 rounded-xl hover:from-blue-700 hover:to-indigo-700 transform hover:-translate-y-0.5 transition-all duration-200 shadow-lg hover:shadow-xl flex items-center space-x-2">
                <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4"></path>
                </svg>
                <span class="font-semibold">添加商品</span>
              </button>
            </div>
          </div>

          <div class="bg-white/80 backdrop-blur-sm shadow-xl rounded-2xl overflow-hidden border border-gray-200">
            <table class="min-w-full divide-y divide-gray-200">
              <thead class="bg-gradient-to-r from-gray-50 to-gray-100">
                <tr>
                  <th class="px-6 py-4 text-left text-xs font-bold text-gray-600 uppercase tracking-wider">编号</th>
                  <th class="px-6 py-4 text-left text-xs font-bold text-gray-600 uppercase tracking-wider">名称</th>
                  <th class="px-6 py-4 text-left text-xs font-bold text-gray-600 uppercase tracking-wider">描述</th>
                  <th class="px-6 py-4 text-left text-xs font-bold text-gray-600 uppercase tracking-wider">价格</th>
                  <th class="px-6 py-4 text-left text-xs font-bold text-gray-600 uppercase tracking-wider">库存</th>
                  <th class="px-6 py-4 text-right text-xs font-bold text-gray-600 uppercase tracking-wider">操作</th>
                </tr>
              </thead>
              <tbody class="bg-white divide-y divide-gray-100">
                <tr v-for="product in displayProducts" :key="product.id" class="hover:bg-gray-50 transition-colors duration-150">
                  <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500 font-medium">{{ product.id }}</td>
                  <td class="px-6 py-4 whitespace-nowrap text-sm font-semibold text-gray-900">{{ product.name }}</td>
                  <td class="px-6 py-4 text-sm text-gray-600">{{ product.description }}</td>
                  <td class="px-6 py-4 whitespace-nowrap text-sm font-semibold text-green-600">¥{{ product.price }}</td>
                  <td class="px-6 py-4 whitespace-nowrap text-sm">
                    <span class="px-3 py-1 rounded-full text-xs font-semibold" :class="stockBadgeClass(product)">
                      {{ product.stock }}
                      <template v-if="product.stock <= (product.lowStockThreshold || 5)"> 低库存</template>
                      <template v-else-if="product.stock <= 10"> 库存紧张</template>
                    </span>
                  </td>
                  <td class="px-6 py-4 whitespace-nowrap text-right text-sm font-medium space-x-3">
                    <button @click="openModal(product)" class="text-indigo-600 hover:text-indigo-900 font-medium hover:underline">编辑</button>
                    <button @click="confirmDelete(product)" class="text-red-600 hover:text-red-900 font-medium hover:underline">删除</button>
                  </td>
                </tr>
                <tr v-if="displayProducts.length === 0">
                  <td colspan="6" class="px-6 py-12 text-center">
                    <div class="flex flex-col items-center justify-center text-gray-400">
                      <svg class="w-16 h-16 mb-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M20 13V6a2 2 0 00-2-2H6a2 2 0 00-2 2v7m16 0v5a2 2 0 01-2 2H6a2 2 0 01-2-2v-5m16 0h-2.586a1 1 0 00-.707.293l-2.414 2.414a1 1 0 01-.707.293h-3.172a1 1 0 01-.707-.293l-2.414-2.414A1 1 0 006.586 13H4"></path>
                      </svg>
                      <p class="text-lg font-medium">{{ searchKeyword ? '未找到匹配的商品' : '暂无商品' }}</p>
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </template>

        <!-- Employees Tab -->
        <template v-if="activeTab === 'employees'">
          <div class="flex justify-between items-center mb-6">
            <div>
              <h2 class="text-3xl font-bold text-gray-800">员工管理</h2>
              <p class="text-gray-500 mt-1">管理员工信息</p>
            </div>
            <div class="flex items-center space-x-4">
              <div class="relative">
                <input
                  v-model="searchKeyword"
                  @input="handleSearch"
                  type="text"
                  placeholder="搜索..."
                  class="w-64 pl-10 pr-4 py-2 border border-gray-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent bg-white/80 backdrop-blur-sm"
                />
                <svg class="w-5 h-5 text-gray-400 absolute left-3 top-2.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z"></path>
                </svg>
              </div>
              <button @click="openModal()" 
                class="bg-gradient-to-r from-blue-600 to-indigo-600 text-white px-6 py-3 rounded-xl hover:from-blue-700 hover:to-indigo-700 transform hover:-translate-y-0.5 transition-all duration-200 shadow-lg hover:shadow-xl flex items-center space-x-2">
                <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4"></path>
                </svg>
                <span class="font-semibold">添加员工</span>
              </button>
            </div>
          </div>

          <div class="bg-white/80 backdrop-blur-sm shadow-xl rounded-2xl overflow-hidden border border-gray-200">
            <table class="min-w-full divide-y divide-gray-200">
              <thead class="bg-gradient-to-r from-gray-50 to-gray-100">
                <tr>
                  <th class="px-6 py-4 text-left text-xs font-bold text-gray-600 uppercase tracking-wider">编号</th>
                  <th class="px-6 py-4 text-left text-xs font-bold text-gray-600 uppercase tracking-wider">用户名</th>
                  <th class="px-6 py-4 text-left text-xs font-bold text-gray-600 uppercase tracking-wider">角色</th>
                  <th class="px-6 py-4 text-right text-xs font-bold text-gray-600 uppercase tracking-wider">操作</th>
                </tr>
              </thead>
              <tbody class="bg-white divide-y divide-gray-100">
                <tr v-for="employee in displayEmployees" :key="employee.id" class="hover:bg-gray-50 transition-colors duration-150">
                  <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500 font-medium">{{ employee.id }}</td>
                  <td class="px-6 py-4 whitespace-nowrap text-sm font-semibold text-gray-900">{{ employee.username }}</td>
                  <td class="px-6 py-4 whitespace-nowrap text-sm">
                    <span class="px-3 py-1 rounded-full text-xs font-semibold" :class="employee.role === 'ADMIN' ? 'bg-purple-100 text-purple-800' : 'bg-blue-100 text-blue-800'">
                      {{ employee.role === 'ADMIN' ? '管理员' : '普通用户' }}
                    </span>
                  </td>
                  <td class="px-6 py-4 whitespace-nowrap text-right text-sm font-medium space-x-3">
                    <button @click="openModal(employee)" class="text-indigo-600 hover:text-indigo-900 font-medium hover:underline">编辑</button>
                    <button @click="confirmDelete(employee)" class="text-red-600 hover:text-red-900 font-medium hover:underline">删除</button>
                  </td>
                </tr>
                <tr v-if="displayEmployees.length === 0">
                  <td colspan="4" class="px-6 py-12 text-center">
                    <div class="flex flex-col items-center justify-center text-gray-400">
                      <svg class="w-16 h-16 mb-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0zm6 3a2 2 0 11-4 0 2 2 0 014 0zM7 10a2 2 0 11-4 0 2 2 0 014 0z"></path>
                      </svg>
                      <p class="text-lg font-medium">{{ searchKeyword ? '未找到匹配的员工' : '暂无员工' }}</p>
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </template>

        <!-- Orders Tab -->
        <OrderManagement v-if="activeTab === 'orders'" @toast="showToast" />

        <!-- Stock Logs Tab -->
        <StockLogView v-if="activeTab === 'stockLogs'" />

      </div>
    </main>

    <!-- Product Modal -->
    <div v-if="showModal && activeTab === 'products'" class="fixed inset-0 bg-black/50 backdrop-blur-sm flex items-center justify-center z-50 p-4">
      <div class="bg-white rounded-2xl p-8 w-full max-w-md shadow-2xl transform transition-all animate-fade-in">
        <h3 class="text-2xl font-bold mb-6 bg-gradient-to-r from-blue-600 to-indigo-600 bg-clip-text text-transparent">
          {{ isEditing ? '编辑商品' : '添加商品' }}
        </h3>
        <form @submit.prevent="saveProduct" class="space-y-4">
          <div>
            <label class="block text-gray-700 text-sm font-semibold mb-2">商品名称</label>
            <input v-model="productForm.name" type="text" class="w-full px-4 py-3 border border-gray-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent transition-all bg-gray-50/50" placeholder="请输入商品名称" required>
          </div>
          <div>
            <label class="block text-gray-700 text-sm font-semibold mb-2">商品描述</label>
            <input v-model="productForm.description" type="text" class="w-full px-4 py-3 border border-gray-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent transition-all bg-gray-50/50" placeholder="请输入商品描述">
          </div>
          <div>
             <label class="block text-gray-700 text-sm font-semibold mb-2">价格 (¥)</label>
            <input v-model="productForm.price" type="number" step="0.01" class="w-full px-4 py-3 border border-gray-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent transition-all bg-gray-50/50" placeholder="0.00" required>
          </div>
          <div>
            <label class="block text-gray-700 text-sm font-semibold mb-2">库存数量</label>
            <input v-model="productForm.stock" type="number" class="w-full px-4 py-3 border border-gray-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent transition-all bg-gray-50/50" placeholder="0" required>
          </div>
          <div>
            <label class="block text-gray-700 text-sm font-semibold mb-2">低库存阈值</label>
            <input v-model="productForm.lowStockThreshold" type="number" class="w-full px-4 py-3 border border-gray-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent transition-all bg-gray-50/50" placeholder="5">
          </div>
          <div class="flex justify-end gap-3 pt-4">
            <button type="button" @click="showModal = false" class="px-6 py-3 bg-gray-100 text-gray-700 rounded-xl hover:bg-gray-200 font-medium transition-all duration-200">
              取消
            </button>
            <button type="submit" class="px-6 py-3 bg-gradient-to-r from-blue-600 to-indigo-600 text-white rounded-xl hover:from-blue-700 hover:to-indigo-700 font-medium shadow-lg hover:shadow-xl transform hover:-translate-y-0.5 transition-all duration-200">
              保存
            </button>
          </div>
        </form>
      </div>
    </div>

    <!-- Employee Modal -->
    <div v-if="showModal && activeTab === 'employees'" class="fixed inset-0 bg-black/50 backdrop-blur-sm flex items-center justify-center z-50 p-4">
      <div class="bg-white rounded-2xl p-8 w-full max-w-md shadow-2xl transform transition-all animate-fade-in">
        <h3 class="text-2xl font-bold mb-6 bg-gradient-to-r from-blue-600 to-indigo-600 bg-clip-text text-transparent">
          {{ isEditing ? '编辑员工' : '添加员工' }}
        </h3>
        <form @submit.prevent="saveEmployee" class="space-y-4">
          <div>
            <label class="block text-gray-700 text-sm font-semibold mb-2">用户名</label>
            <input v-model="employeeForm.username" type="text" class="w-full px-4 py-3 border border-gray-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent transition-all bg-gray-50/50" placeholder="请输入用户名" required>
          </div>
          <div>
            <label class="block text-gray-700 text-sm font-semibold mb-2">密码</label>
            <input v-model="employeeForm.password" type="password" class="w-full px-4 py-3 border border-gray-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent transition-all bg-gray-50/50" placeholder="请输入密码" required>
          </div>
          <div>
            <label class="block text-gray-700 text-sm font-semibold mb-2">角色</label>
            <select v-model="employeeForm.role" class="w-full px-4 py-3 border border-gray-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent transition-all bg-gray-50/50" required>
              <option value="USER">普通用户</option>
              <option value="ADMIN">管理员</option>
            </select>
          </div>
          <div class="flex justify-end gap-3 pt-4">
            <button type="button" @click="showModal = false" class="px-6 py-3 bg-gray-100 text-gray-700 rounded-xl hover:bg-gray-200 font-medium transition-all duration-200">
              取消
            </button>
            <button type="submit" class="px-6 py-3 bg-gradient-to-r from-blue-600 to-indigo-600 text-white rounded-xl hover:from-blue-700 hover:to-indigo-700 font-medium shadow-lg hover:shadow-xl transform hover:-translate-y-0.5 transition-all duration-200">
              保存
            </button>
          </div>
        </form>
      </div>
    </div>

    <!-- Confirm Dialog -->
    <ConfirmDialog v-if="deleteDialog.show"
      title="确认删除"
      :message="activeTab === 'products' 
        ? `确定要删除商品「${deleteDialog.item?.name}」吗？此操作无法撤销。`
        : `确定要删除员工「${deleteDialog.item?.username}」吗？此操作无法撤销。`"
      confirm-text="删除"
      cancel-text="取消"
      @confirm="handleDelete"
      @cancel="deleteDialog.show = false" />

    <!-- Toast Notification -->
    <Toast v-if="toast.message" 
      :message="toast.message" 
      :type="toast.type"
      @close="toast.message = ''" />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import api from '../api'
import Toast from '../components/Toast.vue'
import ConfirmDialog from '../components/ConfirmDialog.vue'
import OrderManagement from '../components/OrderManagement.vue'
import StockLogView from '../components/StockLogView.vue'

const router = useRouter()
const user = ref(JSON.parse(localStorage.getItem('user')))
const activeTab = ref('products')
const searchKeyword = ref('')

const products = ref([])
const displayProducts = computed(() => products.value)

const employees = ref([])
const displayEmployees = computed(() => employees.value)

const showModal = ref(false)
const isEditing = ref(false)

const productForm = ref({
  id: null,
  name: '',
  description: '',
  price: 0,
  stock: 0,
  lowStockThreshold: 5
})

const employeeForm = ref({
  id: null,
  username: '',
  password: '',
  role: 'USER'
})

const toast = reactive({
  message: '',
  type: 'success'
})

const deleteDialog = reactive({
  show: false,
  item: null
})

const stockBadgeClass = (product) => {
  const threshold = product.lowStockThreshold || 5
  if (product.stock <= threshold) return 'bg-red-100 text-red-800'
  if (product.stock <= 10) return 'bg-orange-100 text-orange-800'
  return 'bg-green-100 text-green-800'
}

const showToast = (payload) => {
  toast.message = payload.message
  toast.type = payload.type
}

const fetchProducts = async () => {
    try {
        const res = await api.get('/products')
        if (res.data.code === 200) {
            products.value = res.data.data
        }
    } catch (e) {
        console.error(e)
        toast.message = '获取商品列表失败'
        toast.type = 'error'
    }
}

const fetchEmployees = async () => {
    try {
        const res = await api.get('/employees')
        if (res.data.code === 200) {
            employees.value = res.data.data
        }
    } catch (e) {
        console.error(e)
        toast.message = '获取员工列表失败'
        toast.type = 'error'
    }
}

const handleSearch = async () => {
    if (!searchKeyword.value.trim()) {
        if (activeTab.value === 'products') {
            fetchProducts()
        } else {
            fetchEmployees()
        }
        return
    }
    
    try {
        if (activeTab.value === 'products') {
            const res = await api.get(`/products/search?keyword=${searchKeyword.value}`)
            if (res.data.code === 200) {
                products.value = res.data.data
            }
        } else {
            const res = await api.get(`/employees/search?keyword=${searchKeyword.value}`)
            if (res.data.code === 200) {
                employees.value = res.data.data
            }
        }
    } catch (e) {
        console.error(e)
        toast.message = '搜索失败'
        toast.type = 'error'
    }
}

watch(activeTab, () => {
    searchKeyword.value = ''
    if (activeTab.value === 'products') {
        fetchProducts()
    } else if (activeTab.value === 'employees') {
        fetchEmployees()
    }
})

const logout = () => {
    localStorage.removeItem('user')
    router.push('/login')
}

const openModal = (item = null) => {
    if (activeTab.value === 'products') {
        if (item) {
            isEditing.value = true
            productForm.value = { ...item, lowStockThreshold: item.lowStockThreshold || 5 }
        } else {
            isEditing.value = false
            productForm.value = { id: null, name: '', description: '', price: 0, stock: 0, lowStockThreshold: 5 }
        }
    } else {
        if (item) {
            isEditing.value = true
            employeeForm.value = { ...item, password: '' }
        } else {
            isEditing.value = false
            employeeForm.value = { id: null, username: '', password: '', role: 'USER' }
        }
    }
    showModal.value = true
}

const saveProduct = async () => {
    try {
        if (isEditing.value) {
            await api.put('/products', productForm.value)
            toast.message = '商品更新成功'
        } else {
            await api.post('/products', productForm.value)
            toast.message = '商品添加成功'
        }
        toast.type = 'success'
        showModal.value = false
        fetchProducts()
    } catch (e) {
        toast.message = '操作失败，请重试'
        toast.type = 'error'
    }
}

const saveEmployee = async () => {
    try {
        let res
        if (isEditing.value) {
            res = await api.put('/employees', employeeForm.value)
        } else {
            res = await api.post('/employees', employeeForm.value)
        }
        
        if (res.data.code !== 200) {
            toast.message = res.data.message || '操作失败'
            toast.type = 'error'
            return
        }
        
        toast.message = isEditing.value ? '员工更新成功' : '员工添加成功'
        toast.type = 'success'
        showModal.value = false
        fetchEmployees()
    } catch (e) {
        toast.message = e.response?.data?.message || '操作失败，请重试'
        toast.type = 'error'
    }
}

const confirmDelete = (item) => {
    deleteDialog.item = item
    deleteDialog.show = true
}

const handleDelete = async () => {
    try {
        if (activeTab.value === 'products') {
            const res = await api.delete(`/products/${deleteDialog.item.id}`)
            if (res.data.code !== 200) {
                toast.message = res.data.message || '删除失败'
                toast.type = 'error'
                deleteDialog.show = false
                return
            }
            toast.message = '商品删除成功'
            fetchProducts()
        } else {
            const res = await api.delete(`/employees/${deleteDialog.item.id}`)
            if (res.data.code !== 200) {
                toast.message = res.data.message || '删除失败'
                toast.type = 'error'
                deleteDialog.show = false
                return
            }
            toast.message = '员工删除成功'
            fetchEmployees()
        }
        toast.type = 'success'
        deleteDialog.show = false
    } catch (e) {
        toast.message = e.response?.data?.message || '删除失败，请重试'
        toast.type = 'error'
        deleteDialog.show = false
    }
}

onMounted(() => {
    fetchProducts()
    fetchEmployees()
})
</script>
