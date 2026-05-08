<template>
  <div class="space-y-3">
    <div v-for="(line, index) in lines" :key="index"
      class="flex items-center gap-3 bg-gray-50/80 rounded-xl p-3">
      <select v-model="line.productId"
        @change="onProductChange(index)"
        class="flex-1 px-3 py-2 border border-gray-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 bg-white text-sm">
        <option :value="null" disabled>选择商品</option>
        <option v-for="p in products" :key="p.id" :value="p.id">
          {{ p.name }} (¥{{ p.price }}) 库存:{{ p.stock }}
        </option>
      </select>
      <input v-model.number="line.quantity" type="number" min="1"
        @input="onQuantityChange(index)"
        class="w-20 px-3 py-2 border border-gray-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 text-sm text-center"
        placeholder="数量" />
      <span class="w-24 text-right text-sm font-semibold text-gray-700">
        ¥{{ line.subtotal.toFixed(2) }}
      </span>
      <button @click="removeLine(index)"
        class="text-red-500 hover:text-red-700 p-1 rounded-lg hover:bg-red-50 transition-all">
        <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16"></path>
        </svg>
      </button>
    </div>
    <button type="button" @click="addLine"
      class="flex items-center gap-2 text-blue-600 hover:text-blue-700 font-medium text-sm px-4 py-2 rounded-lg hover:bg-blue-50 transition-all">
      <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4"></path>
      </svg>
      添加商品行
    </button>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'

const props = defineProps({
  products: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['update:total', 'update:lines'])

const lines = ref([
  { productId: null, quantity: 1, unitPrice: 0, subtotal: 0 }
])

const addLine = () => {
  lines.value.push({ productId: null, quantity: 1, unitPrice: 0, subtotal: 0 })
}

const removeLine = (index) => {
  if (lines.value.length > 1) {
    lines.value.splice(index, 1)
    recalc()
  }
}

const onProductChange = (index) => {
  const product = props.products.find(p => p.id === lines.value[index].productId)
  if (product) {
    lines.value[index].unitPrice = parseFloat(product.price)
    lines.value[index].subtotal = lines.value[index].unitPrice * lines.value[index].quantity
  }
  recalc()
}

const onQuantityChange = (index) => {
  const line = lines.value[index]
  if (line.quantity < 1) line.quantity = 1
  line.subtotal = line.unitPrice * line.quantity
  recalc()
}

const recalc = () => {
  const total = lines.value.reduce((sum, l) => sum + l.subtotal, 0)
  emit('update:total', total)
  emit('update:lines', lines.value.map(l => ({
    productId: l.productId,
    quantity: l.quantity
  })))
}

watch(() => props.products, () => {
  recalc()
}, { immediate: true })

defineExpose({ lines })
</script>
