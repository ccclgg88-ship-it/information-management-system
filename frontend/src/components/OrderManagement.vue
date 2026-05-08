<template>
  <div>
    <div class="flex justify-between items-center mb-6">
      <div>
        <h2 class="text-3xl font-bold text-gray-800">订单管理</h2>
        <p class="text-gray-500 mt-1">管理您的销售订单</p>
      </div>
      <div class="flex items-center space-x-4">
        <select v-model="filterStatus" @change="fetchOrders"
          class="px-4 py-2 border border-gray-200 rounded-xl bg-white/80 backdrop-blur-sm text-sm focus:outline-none focus:ring-2 focus:ring-blue-500">
          <option value="">全部状态</option>
          <option value="PENDING">待付款</option>
          <option value="PAID">已付款</option>
          <option value="SHIPPED">已发货</option>
          <option value="COMPLETED">已完成</option>
          <option value="CANCELLED">已取消</option>
        </select>
        <input v-model="searchText" @input="debouncedFetch" type="text" placeholder="搜索订单号/客户名..."
          class="w-56 pl-4 pr-4 py-2 border border-gray-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-500 bg-white/80 backdrop-blur-sm text-sm" />
        <button @click="openCreateModal"
          class="bg-gradient-to-r from-blue-600 to-indigo-600 text-white px-6 py-3 rounded-xl hover:from-blue-700 hover:to-indigo-700 transform hover:-translate-y-0.5 transition-all duration-200 shadow-lg hover:shadow-xl flex items-center space-x-2">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4"></path>
          </svg>
          <span class="font-semibold">新建订单</span>
        </button>
      </div>
    </div>

    <div class="bg-white/80 backdrop-blur-sm shadow-xl rounded-2xl overflow-hidden border border-gray-200">
      <table class="min-w-full divide-y divide-gray-200">
        <thead class="bg-gradient-to-r from-gray-50 to-gray-100">
          <tr>
            <th class="px-6 py-4 text-left text-xs font-bold text-gray-600 uppercase tracking-wider">订单号</th>
            <th class="px-6 py-4 text-left text-xs font-bold text-gray-600 uppercase tracking-wider">客户</th>
            <th class="px-6 py-4 text-left text-xs font-bold text-gray-600 uppercase tracking-wider">状态</th>
            <th class="px-6 py-4 text-left text-xs font-bold text-gray-600 uppercase tracking-wider">金额</th>
            <th class="px-6 py-4 text-left text-xs font-bold text-gray-600 uppercase tracking-wider">创建时间</th>
            <th class="px-6 py-4 text-right text-xs font-bold text-gray-600 uppercase tracking-wider">操作</th>
          </tr>
        </thead>
        <tbody class="bg-white divide-y divide-gray-100">
          <tr v-for="order in orders" :key="order.id" class="hover:bg-gray-50 transition-colors duration-150">
            <td class="px-6 py-4 whitespace-nowrap text-sm font-semibold text-gray-900">{{ order.orderNo }}</td>
            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-600">{{ order.customerName }}</td>
            <td class="px-6 py-4 whitespace-nowrap text-sm">
              <span class="px-3 py-1 rounded-full text-xs font-semibold" :class="statusBadgeClass(order.status)">
                {{ statusLabel(order.status) }}
              </span>
            </td>
            <td class="px-6 py-4 whitespace-nowrap text-sm font-semibold text-green-600">¥{{ order.totalAmount }}</td>
            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ formatTime(order.createdAt) }}</td>
            <td class="px-6 py-4 whitespace-nowrap text-right text-sm font-medium space-x-3">
              <button @click="viewOrder(order)" class="text-indigo-600 hover:text-indigo-900 font-medium hover:underline">查看</button>
              <button v-if="order.status === 'PENDING'" @click="confirmDeleteOrder(order)" class="text-red-600 hover:text-red-900 font-medium hover:underline">删除</button>
            </td>
          </tr>
          <tr v-if="orders.length === 0">
            <td colspan="6" class="px-6 py-12 text-center text-gray-400">
              <p class="text-lg font-medium">暂无订单</p>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <div v-if="showCreateModal" class="fixed inset-0 bg-black/50 backdrop-blur-sm flex items-center justify-center z-50 p-4">
      <div class="bg-white rounded-2xl p-8 w-full max-w-lg shadow-2xl max-h-[90vh] overflow-y-auto">
        <h3 class="text-2xl font-bold mb-6 bg-gradient-to-r from-blue-600 to-indigo-600 bg-clip-text text-transparent">新建订单</h3>
        <form @submit.prevent="submitCreate" class="space-y-4">
          <div>
            <label class="block text-gray-700 text-sm font-semibold mb-2">客户名称</label>
            <input v-model="createForm.customerName" type="text" required
              class="w-full px-4 py-3 border border-gray-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-500 bg-gray-50/50" placeholder="请输入客户名称" />
          </div>
          <div>
            <label class="block text-gray-700 text-sm font-semibold mb-2">备注</label>
            <input v-model="createForm.remark" type="text"
              class="w-full px-4 py-3 border border-gray-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-500 bg-gray-50/50" placeholder="备注（可选）" />
          </div>
          <div>
            <label class="block text-gray-700 text-sm font-semibold mb-2">商品明细</label>
            <OrderItemSelector
              :products="products"
              @update:total="createForm.totalAmount = $event"
              @update:lines="createForm.lines = $event"
              ref="itemSelectorRef" />
          </div>
          <div class="flex justify-between items-center pt-2">
            <span class="text-lg font-bold text-gray-800">合计: ¥{{ createForm.totalAmount.toFixed(2) }}</span>
            <div class="flex gap-3">
              <button type="button" @click="showCreateModal = false"
                class="px-6 py-3 bg-gray-100 text-gray-700 rounded-xl hover:bg-gray-200 font-medium transition-all">取消</button>
              <button type="submit"
                class="px-6 py-3 bg-gradient-to-r from-blue-600 to-indigo-600 text-white rounded-xl hover:from-blue-700 hover:to-indigo-700 font-medium shadow-lg">提交订单</button>
            </div>
          </div>
        </form>
      </div>
    </div>

    <div v-if="showDetailModal" class="fixed inset-0 bg-black/50 backdrop-blur-sm flex items-center justify-center z-50 p-4">
      <div class="bg-white rounded-2xl p-8 w-full max-w-2xl shadow-2xl max-h-[90vh] overflow-y-auto">
        <h3 class="text-2xl font-bold mb-6 bg-gradient-to-r from-blue-600 to-indigo-600 bg-clip-text text-transparent">订单详情</h3>
        <div v-if="detailOrder" class="space-y-6">
          <div class="grid grid-cols-2 gap-4">
            <div><span class="text-gray-500 text-sm">订单号</span><p class="font-semibold">{{ detailOrder.order.orderNo }}</p></div>
            <div><span class="text-gray-500 text-sm">客户</span><p class="font-semibold">{{ detailOrder.order.customerName }}</p></div>
            <div><span class="text-gray-500 text-sm">状态</span>
              <span class="ml-2 px-3 py-1 rounded-full text-xs font-semibold" :class="statusBadgeClass(detailOrder.order.status)">{{ statusLabel(detailOrder.order.status) }}</span>
            </div>
            <div><span class="text-gray-500 text-sm">金额</span><p class="font-semibold text-green-600">¥{{ detailOrder.order.totalAmount }}</p></div>
            <div class="col-span-2"><span class="text-gray-500 text-sm">备注</span><p class="font-semibold">{{ detailOrder.order.remark || '无' }}</p></div>
          </div>

          <div>
            <h4 class="text-lg font-bold text-gray-800 mb-3">状态时间轴</h4>
            <div class="flex items-center space-x-2">
              <template v-for="(s, i) in statusTimeline" :key="i">
                <div class="flex items-center space-x-1">
                  <div class="w-8 h-8 rounded-full flex items-center justify-center text-xs font-bold"
                    :class="isStatusReached(s) ? 'bg-blue-600 text-white' : 'bg-gray-200 text-gray-500'">
                    {{ i + 1 }}
                  </div>
                  <span class="text-xs font-medium" :class="isStatusReached(s) ? 'text-blue-600' : 'text-gray-400'">{{ statusLabel(s) }}</span>
                </div>
                <svg v-if="i < statusTimeline.length - 1" class="w-6 h-2 text-gray-300" fill="currentColor" viewBox="0 0 24 10">
                  <rect width="24" height="4" rx="2" y="3"/>
                </svg>
              </template>
            </div>
          </div>

          <div>
            <h4 class="text-lg font-bold text-gray-800 mb-3">商品明细</h4>
            <table class="w-full text-sm">
              <thead>
                <tr class="border-b">
                  <th class="text-left py-2 text-gray-500">商品</th>
                  <th class="text-right py-2 text-gray-500">单价</th>
                  <th class="text-right py-2 text-gray-500">数量</th>
                  <th class="text-right py-2 text-gray-500">小计</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="item in detailOrder.items" :key="item.id" class="border-b border-gray-100">
                  <td class="py-2 font-medium">{{ item.productNameSnapshot }}</td>
                  <td class="py-2 text-right">¥{{ item.unitPriceSnapshot }}</td>
                  <td class="py-2 text-right">{{ item.quantity }}</td>
                  <td class="py-2 text-right font-semibold">¥{{ item.subtotal }}</td>
                </tr>
              </tbody>
            </table>
          </div>

          <div class="flex justify-between pt-4">
            <div class="flex gap-3">
              <button v-if="canAdvance(detailOrder.order.status)"
                @click="advanceStatus(detailOrder.order)"
                class="px-6 py-2.5 bg-gradient-to-r from-green-600 to-emerald-600 text-white rounded-xl hover:from-green-700 hover:to-emerald-700 font-medium shadow-lg transition-all">
                推进到下一状态
              </button>
              <button v-if="canCancel(detailOrder.order.status)"
                @click="cancelOrder(detailOrder.order)"
                class="px-6 py-2.5 bg-gradient-to-r from-red-600 to-red-700 text-white rounded-xl hover:from-red-700 hover:to-red-800 font-medium shadow-lg transition-all">
                取消订单
              </button>
            </div>
            <button @click="showDetailModal = false"
              class="px-6 py-2.5 bg-gray-100 text-gray-700 rounded-xl hover:bg-gray-200 font-medium transition-all">关闭</button>
          </div>
        </div>
      </div>
    </div>

    <ConfirmDialog v-if="deleteDialog.show"
      title="确认删除"
      :message="`确定要删除订单「${deleteDialog.order?.orderNo}」吗？此操作无法撤销。`"
      confirm-text="删除"
      cancel-text="取消"
      @confirm="handleDeleteOrder"
      @cancel="deleteDialog.show = false" />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import api from '../api'
import ConfirmDialog from './ConfirmDialog.vue'
import OrderItemSelector from './OrderItemSelector.vue'

const emit = defineEmits(['toast'])

const orders = ref([])
const products = ref([])
const filterStatus = ref('')
const searchText = ref('')
const showCreateModal = ref(false)
const showDetailModal = ref(false)
const detailOrder = ref(null)
const itemSelectorRef = ref(null)

const createForm = reactive({
  customerName: '',
  remark: '',
  totalAmount: 0,
  lines: []
})

const deleteDialog = reactive({
  show: false,
  order: null
})

const statusTimeline = ['PENDING', 'PAID', 'SHIPPED', 'COMPLETED']

const statusLabel = (status) => {
  const map = { PENDING: '待付款', PAID: '已付款', SHIPPED: '已发货', COMPLETED: '已完成', CANCELLED: '已取消' }
  return map[status] || status
}

const statusBadgeClass = (status) => {
  const map = {
    PENDING: 'bg-yellow-100 text-yellow-800',
    PAID: 'bg-blue-100 text-blue-800',
    SHIPPED: 'bg-purple-100 text-purple-800',
    COMPLETED: 'bg-green-100 text-green-800',
    CANCELLED: 'bg-red-100 text-red-800'
  }
  return map[status] || 'bg-gray-100 text-gray-800'
}

const isStatusReached = (status) => {
  if (!detailOrder.value) return false
  const current = detailOrder.value.order.status
  const order = ['PENDING', 'PAID', 'SHIPPED', 'COMPLETED']
  return order.indexOf(current) >= order.indexOf(status)
}

const canAdvance = (status) => {
  return ['PENDING', 'PAID', 'SHIPPED'].includes(status)
}

const canCancel = (status) => {
  return ['PENDING', 'PAID', 'SHIPPED'].includes(status)
}

const nextStatus = (status) => {
  const map = { PENDING: 'PAID', PAID: 'SHIPPED', SHIPPED: 'COMPLETED' }
  return map[status]
}

const formatTime = (t) => {
  if (!t) return ''
  return t.replace('T', ' ').substring(0, 19)
}

const showToast = (message, type) => {
  emit('toast', { message, type })
}

const fetchOrders = async () => {
  try {
    const params = {}
    if (filterStatus.value) params.status = filterStatus.value
    if (searchText.value) {
      params.orderNo = searchText.value
      params.customerName = searchText.value
    }
    const res = await api.get('/orders', { params })
    if (res.data.code === 200) {
      orders.value = res.data.data
    }
  } catch (e) {
    showToast('获取订单列表失败', 'error')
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

let debounceTimer = null
const debouncedFetch = () => {
  clearTimeout(debounceTimer)
  debounceTimer = setTimeout(fetchOrders, 300)
}

const openCreateModal = () => {
  createForm.customerName = ''
  createForm.remark = ''
  createForm.totalAmount = 0
  createForm.lines = []
  showCreateModal.value = true
}

const submitCreate = async () => {
  if (!createForm.lines || createForm.lines.length === 0 || createForm.lines.some(l => !l.productId)) {
    showToast('请选择至少一个商品', 'error')
    return
  }
  try {
    const res = await api.post('/orders', {
      customerName: createForm.customerName,
      remark: createForm.remark,
      items: createForm.lines
    })
    if (res.data.code === 200) {
      showCreateModal.value = false
      showToast('订单创建成功', 'success')
      fetchOrders()
    } else if (res.data.code === 409) {
      const shortages = res.data.data
      if (shortages && shortages.length > 0) {
        shortages.forEach(s => {
          showToast(`${s.productName} 库存不足: 需要${s.requested}, 可用${s.available}`, 'error')
        })
      }
    } else {
      showToast(res.data.message || '创建失败', 'error')
    }
  } catch (e) {
    if (e.response && e.response.status === 409) {
      const shortages = e.response.data.data
      if (shortages && shortages.length > 0) {
        shortages.forEach(s => {
          showToast(`${s.productName} 库存不足: 需要${s.requested}, 可用${s.available}`, 'error')
        })
      }
    } else {
      showToast(e.response?.data?.message || '创建失败', 'error')
    }
  }
}

const viewOrder = async (order) => {
  try {
    const res = await api.get(`/orders/${order.id}`)
    if (res.data.code === 200) {
      detailOrder.value = res.data.data
      showDetailModal.value = true
    }
  } catch (e) {
    showToast('获取订单详情失败', 'error')
  }
}

const advanceStatus = async (order) => {
  const target = nextStatus(order.status)
  if (!target) return
  try {
    const res = await api.patch(`/orders/${order.id}/status`, { targetStatus: target })
    if (res.data.code === 200) {
      showToast('状态更新成功', 'success')
      detailOrder.value.order.status = target
      fetchOrders()
    } else {
      showToast(res.data.message || '状态更新失败', 'error')
    }
  } catch (e) {
    showToast(e.response?.data?.message || '状态更新失败', 'error')
  }
}

const cancelOrder = async (order) => {
  try {
    const res = await api.patch(`/orders/${order.id}/status`, { targetStatus: 'CANCELLED' })
    if (res.data.code === 200) {
      showToast('订单已取消', 'success')
      detailOrder.value.order.status = 'CANCELLED'
      fetchOrders()
    } else {
      showToast(res.data.message || '取消失败', 'error')
    }
  } catch (e) {
    showToast(e.response?.data?.message || '取消失败', 'error')
  }
}

const confirmDeleteOrder = (order) => {
  deleteDialog.order = order
  deleteDialog.show = true
}

const handleDeleteOrder = async () => {
  try {
    const res = await api.delete(`/orders/${deleteDialog.order.id}`)
    if (res.data.code === 200) {
      showToast('订单删除成功', 'success')
      fetchOrders()
    } else {
      showToast(res.data.message || '删除失败', 'error')
    }
  } catch (e) {
    showToast(e.response?.data?.message || '删除失败', 'error')
  }
  deleteDialog.show = false
}

onMounted(() => {
  fetchOrders()
  fetchProducts()
})
</script>
