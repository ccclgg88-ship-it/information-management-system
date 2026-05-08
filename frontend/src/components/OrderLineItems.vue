<template>
  <div class="space-y-4">
    <div v-for="(item, index) in items" :key="index" class="flex items-center gap-3 p-3 bg-gray-50 rounded-xl border border-gray-100">
      <div class="flex-1">
        <select 
          v-model="item.productId" 
          @change="handleProductChange(index)"
          class="w-full px-3 py-2 border border-gray-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent bg-white"
        >
          <option :value="null">请选择商品</option>
          <option v-for="product in products" :key="product.id" :value="product.id">
            {{ product.name }} - ¥{{ product.price }} (库存: {{ product.stock }})
          </option>
        </select>
      </div>
      <div class="w-28">
        <input 
          type="number" 
          v-model.number="item.quantity" 
          @input="handleQuantityChange(index)"
          min="1"
          class="w-full px-3 py-2 border border-gray-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent bg-white"
          placeholder="数量"
        />
      </div>
      <div class="w-24 text-right text-sm font-semibold text-gray-700">
        ¥{{ getItemTotal(index) }}
      </div>
      <button 
        type="button"
        v-if="items.length > 1"
        @click="removeItem(index)"
        class="p-2 text-red-500 hover:bg-red-50 rounded-lg transition-colors"
      >
        <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16"></path>
        </svg>
      </button>
    </div>
    <button 
      type="button"
      @click="addItem"
      class="w-full py-2 border-2 border-dashed border-gray-300 rounded-xl text-gray-500 hover:border-blue-400 hover:text-blue-500 transition-colors flex items-center justify-center gap-2"
    >
      <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4"></path>
      </svg>
      添加商品行
    </button>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  items: {
    type: Array,
    required: true
  },
  products: {
    type: Array,
    required: true
  }
})

const emit = defineEmits(['update:items', 'total-change'])

const getProductPrice = (productId) => {
  if (!productId) return 0
  const product = props.products.find(p => p.id === productId)
  return product ? product.price : 0
}

const getItemTotal = (index) => {
  const item = props.items[index]
  if (!item.productId || !item.quantity) return '0.00'
  const price = getProductPrice(item.productId)
  return (price * item.quantity).toFixed(2)
}

const totalAmount = computed(() => {
  return props.items.reduce((sum, item) => {
    if (!item.productId || !item.quantity) return sum
    return sum + getProductPrice(item.productId) * item.quantity
  }, 0)
})

const handleProductChange = () => {
  emit('update:items', [...props.items])
  emit('total-change', totalAmount.value)
}

const handleQuantityChange = () => {
  emit('update:items', [...props.items])
  emit('total-change', totalAmount.value)
}

const addItem = () => {
  emit('update:items', [...props.items, { productId: null, quantity: 1 }])
}

const removeItem = (index) => {
  const newItems = props.items.filter((_, i) => i !== index)
  emit('update:items', newItems)
  emit('total-change', newItems.reduce((sum, item) => {
    if (!item.productId || !item.quantity) return sum
    return sum + getProductPrice(item.productId) * item.quantity
  }, 0))
}
</script>
