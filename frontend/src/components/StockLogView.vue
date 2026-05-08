<template>
  <div>
    <div class="flex justify-between items-center mb-6">
      <div>
        <h2 class="text-3xl font-bold text-gray-800">库存流水</h2>
        <p class="text-gray-500 mt-1">查看库存变动记录</p>
      </div>
      <div class="flex items-center space-x-4">
        <select v-model="filterProductId" @change="fetchLogs"
          class="px-4 py-2 border border-gray-200 rounded-xl bg-white/80 backdrop-blur-sm text-sm focus:outline-none focus:ring-2 focus:ring-blue-500">
          <option :value="null">全部商品</option>
          <option v-for="p in products" :key="p.id" :value="p.id">{{ p.name }}</option>
        </select>
        <select v-model="filterChangeType" @change="fetchLogs"
          class="px-4 py-2 border border-gray-200 rounded-xl bg-white/80 backdrop-blur-sm text-sm focus:outline-none focus:ring-2 focus:ring-blue-500">
          <option value="">全部类型</option>
          <option value="ORDER_DEDUCT">订单扣减</option>
          <option value="CANCEL_REFUND">取消退款</option>
          <option value="MANUAL_ADJUST">手动调整</option>
        </select>
      </div>
    </div>

    <div class="bg-white/80 backdrop-blur-sm shadow-xl rounded-2xl overflow-hidden border border-gray-200">
      <table class="min-w-full divide-y divide-gray-200">
        <thead class="bg-gradient-to-r from-gray-50 to-gray-100">
          <tr>
            <th class="px-6 py-4 text-left text-xs font-bold text-gray-600 uppercase tracking-wider">编号</th>
            <th class="px-6 py-4 text-left text-xs font-bold text-gray-600 uppercase tracking-wider">商品ID</th>
            <th class="px-6 py-4 text-left text-xs font-bold text-gray-600 uppercase tracking-wider">变动类型</th>
            <th class="px-6 py-4 text-left text-xs font-bold text-gray-600 uppercase tracking-wider">变动数量</th>
            <th class="px-6 py-4 text-left text-xs font-bold text-gray-600 uppercase tracking-wider">变动后库存</th>
            <th class="px-6 py-4 text-left text-xs font-bold text-gray-600 uppercase tracking-wider">关联订单</th>
            <th class="px-6 py-4 text-left text-xs font-bold text-gray-600 uppercase tracking-wider">操作人</th>
            <th class="px-6 py-4 text-left text-xs font-bold text-gray-600 uppercase tracking-wider">时间</th>
          </tr>
        </thead>
        <tbody class="bg-white divide-y divide-gray-100">
          <tr v-for="log in logs" :key="log.id" class="hover:bg-gray-50 transition-colors duration-150">
            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500 font-medium">{{ log.id }}</td>
            <td class="px-6 py-4 whitespace-nowrap text-sm font-semibold text-gray-900">{{ log.productId }}</td>
            <td class="px-6 py-4 whitespace-nowrap text-sm">
              <span class="px-3 py-1 rounded-full text-xs font-semibold" :class="changeTypeClass(log.changeType)">
                {{ changeTypeLabel(log.changeType) }}
              </span>
            </td>
            <td class="px-6 py-4 whitespace-nowrap text-sm font-bold" :class="log.changeAmount > 0 ? 'text-green-600' : 'text-red-600'">
              {{ log.changeAmount > 0 ? '+' : '' }}{{ log.changeAmount }}
            </td>
            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-600">{{ log.stockAfter }}</td>
            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ log.relatedOrderId || '-' }}</td>
            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-600">{{ log.operator || '-' }}</td>
            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ formatTime(log.createdAt) }}</td>
          </tr>
          <tr v-if="logs.length === 0">
            <td colspan="8" class="px-6 py-12 text-center text-gray-400">
              <p class="text-lg font-medium">暂无库存流水</p>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../api'

const logs = ref([])
const products = ref([])
const filterProductId = ref(null)
const filterChangeType = ref('')

const changeTypeLabel = (type) => {
  const map = { ORDER_DEDUCT: '订单扣减', CANCEL_REFUND: '取消退款', MANUAL_ADJUST: '手动调整' }
  return map[type] || type
}

const changeTypeClass = (type) => {
  const map = {
    ORDER_DEDUCT: 'bg-red-100 text-red-800',
    CANCEL_REFUND: 'bg-green-100 text-green-800',
    MANUAL_ADJUST: 'bg-blue-100 text-blue-800'
  }
  return map[type] || 'bg-gray-100 text-gray-800'
}

const formatTime = (t) => {
  if (!t) return ''
  return t.replace('T', ' ').substring(0, 19)
}

const fetchLogs = async () => {
  try {
    const params = {}
    if (filterProductId.value) params.productId = filterProductId.value
    if (filterChangeType.value) params.changeType = filterChangeType.value
    const res = await api.get('/stock-logs', { params })
    if (res.data.code === 200) {
      logs.value = res.data.data
    }
  } catch (e) {
    console.error(e)
  }
}

const fetchProducts = async () => {
  try {
    const res = await api.get('/products')
    if (res.data.code === 200) {
      products.value = res.data.data
    }
  } catch (e) {
    console.error(e)
  }
}

onMounted(() => {
  fetchLogs()
  fetchProducts()
})
</script>
