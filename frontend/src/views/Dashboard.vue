<template>
  <div class="min-h-screen bg-gradient-to-br from-gray-50 to-gray-100">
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

    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 pt-6">
      <div class="flex space-x-4 border-b border-gray-200 overflow-x-auto">
        <button 
          v-for="tab in tabs"
          :key="tab.id"
          @click="activeTab = tab.id"
          :class="[
            'px-6 py-3 font-semibold transition-all duration-200 whitespace-nowrap',
            activeTab === tab.id 
              ? 'border-b-2 border-blue-600 text-blue-600' 
              : 'text-gray-500 hover:text-gray-700'
          ]">
          {{ tab.name }}
        </button>
      </div>
    </div>

    <main class="max-w-7xl mx-auto py-8 sm:px-6 lg:px-8">
      <div class="px-4 py-6 sm:px-0">
        <div v-if="activeTab === 'products'" class="space-y-6">
          <div class="flex justify-between items-center">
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
                    <span 
                      class="px-3 py-1 rounded-full text-xs font-semibold"
                      :class="getStockBadgeClass(product)">
                      {{ getStockBadgeText(product) }}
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
        </div>

        <div v-if="activeTab === 'employees'" class="space-y-6">
          <div class="flex justify-between items-center">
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
        </div>

        <div v-if="activeTab === 'orders'" class="space-y-6">
          <div class="flex justify-between items-center">
            <div>
              <h2 class="text-3xl font-bold text-gray-800">订单管理</h2>
              <p class="text-gray-500 mt-1">管理您的销售订单</p>
            </div>
            <div class="flex items-center space-x-4">
              <select 
                v-model="orderFilter.status" 
                @change="fetchOrders"
                class="px-4 py-2 border border-gray-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent bg-white/80 backdrop-blur-sm"
              >
                <option value="">全部状态</option>
                <option value="PENDING">待处理</option>
                <option value="PAID">已付款</option>
                <option value="SHIPPED">已发货</option>
                <option value="COMPLETED">已完成</option>
                <option value="CANCELLED">已取消</option>
              </select>
              <div class="relative">
                <input
                  v-model="orderFilter.keyword"
                  @input="debouncedFetchOrders"
                  type="text"
                  placeholder="订单号/客户名..."
                  class="w-64 pl-10 pr-4 py-2 border border-gray-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent bg-white/80 backdrop-blur-sm"
                />
                <svg class="w-5 h-5 text-gray-400 absolute left-3 top-2.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z"></path>
                </svg>
              </div>
              <button @click="openOrderModal" 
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
                  <td class="px-6 py-4 whitespace-nowrap text-sm font-semibold text-blue-600">{{ order.orderNo }}</td>
                  <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{{ order.customerName }}</td>
                  <td class="px-6 py-4 whitespace-nowrap text-sm">
                    <span 
                      class="px-3 py-1 rounded-full text-xs font-semibold"
                      :class="getStatusBadgeClass(order.status)">
                      {{ getStatusText(order.status) }}
                    </span>
                  </td>
                  <td class="px-6 py-4 whitespace-nowrap text-sm font-semibold text-green-600">¥{{ order.totalAmount }}</td>
                  <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ formatDate(order.createdAt) }}</td>
                  <td class="px-6 py-4 whitespace-nowrap text-right text-sm font-medium space-x-3">
                    <button @click="viewOrderDetail(order.id)" class="text-indigo-600 hover:text-indigo-900 font-medium hover:underline">查看</button>
                    <button v-if="order.status === 'PENDING'" @click="confirmDeleteOrder(order)" class="text-red-600 hover:text-red-900 font-medium hover:underline">删除</button>
                  </td>
                </tr>
                <tr v-if="orders.length === 0">
                  <td colspan="6" class="px-6 py-12 text-center">
                    <div class="flex flex-col items-center justify-center text-gray-400">
                      <svg class="w-16 h-16 mb-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2"></path>
                      </svg>
                      <p class="text-lg font-medium">暂无订单</p>
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>

        <div v-if="activeTab === 'stockLogs'" class="space-y-6">
          <div class="flex justify-between items-center">
            <div>
              <h2 class="text-3xl font-bold text-gray-800">库存流水</h2>
              <p class="text-gray-500 mt-1">查看库存变动记录</p>
            </div>
            <div class="flex items-center space-x-4">
              <select 
                v-model="stockLogFilter.productId" 
                @change="fetchStockLogs"
                class="px-4 py-2 border border-gray-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent bg-white/80 backdrop-blur-sm"
              >
                <option :value="null">全部商品</option>
                <option v-for="product in products" :key="product.id" :value="product.id">
                  {{ product.name }}
                </option>
              </select>
              <select 
                v-model="stockLogFilter.changeType" 
                @change="fetchStockLogs"
                class="px-4 py-2 border border-gray-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent bg-white/80 backdrop-blur-sm"
              >
                <option value="">全部类型</option>
                <option value="ORDER_DEDUCT">订单扣减</option>
                <option value="CANCEL_REFUND">取消回补</option>
                <option value="MANUAL_ADJUST">手动调整</option>
              </select>
            </div>
          </div>
          
          <div class="bg-white/80 backdrop-blur-sm shadow-xl rounded-2xl overflow-hidden border border-gray-200">
            <table class="min-w-full divide-y divide-gray-200">
              <thead class="bg-gradient-to-r from-gray-50 to-gray-100">
                <tr>
                  <th class="px-6 py-4 text-left text-xs font-bold text-gray-600 uppercase tracking-wider">商品</th>
                  <th class="px-6 py-4 text-left text-xs font-bold text-gray-600 uppercase tracking-wider">变动类型</th>
                  <th class="px-6 py-4 text-left text-xs font-bold text-gray-600 uppercase tracking-wider">变动数量</th>
                  <th class="px-6 py-4 text-left text-xs font-bold text-gray-600 uppercase tracking-wider">变动后库存</th>
                  <th class="px-6 py-4 text-left text-xs font-bold text-gray-600 uppercase tracking-wider">关联订单</th>
                  <th class="px-6 py-4 text-left text-xs font-bold text-gray-600 uppercase tracking-wider">操作人</th>
                  <th class="px-6 py-4 text-left text-xs font-bold text-gray-600 uppercase tracking-wider">时间</th>
                </tr>
              </thead>
              <tbody class="bg-white divide-y divide-gray-100">
                <tr v-for="log in stockLogs" :key="log.id" class="hover:bg-gray-50 transition-colors duration-150">
                  <td class="px-6 py-4 whitespace-nowrap text-sm font-semibold text-gray-900">{{ log.productName }}</td>
                  <td class="px-6 py-4 whitespace-nowrap text-sm">
                    <span 
                      class="px-3 py-1 rounded-full text-xs font-semibold"
                      :class="getChangeTypeBadgeClass(log.changeType)">
                      {{ getChangeTypeText(log.changeType) }}
                    </span>
                  </td>
                  <td class="px-6 py-4 whitespace-nowrap text-sm font-semibold"
                    :class="log.changeAmount > 0 ? 'text-green-600' : 'text-red-600'">
                    {{ log.changeAmount > 0 ? '+' : '' }}{{ log.changeAmount }}
                  </td>
                  <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-700">{{ log.stockAfter }}</td>
                  <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                    {{ log.relatedOrderId ? '#' + log.relatedOrderId : '-' }}
                  </td>
                  <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ log.operator }}</td>
                  <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ formatDate(log.createdAt) }}</td>
                </tr>
                <tr v-if="stockLogs.length === 0">
                  <td colspan="7" class="px-6 py-12 text-center">
                    <div class="flex flex-col items-center justify-center text-gray-400">
                      <svg class="w-16 h-16 mb-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 17v-2m3 2v-4m3 4v-6m2 10H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"></path>
                      </svg>
                      <p class="text-lg font-medium">暂无库存流水</p>
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </main>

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
            <input v-model="employeeForm.password" type="password" class="w-full px-4 py-3 border border-gray-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent transition-all bg-gray-50/50" placeholder="请输入密码" :required="!isEditing">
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

    <div v-if="showOrderModal" class="fixed inset-0 bg-black/50 backdrop-blur-sm flex items-center justify-center z-50 p-4">
      <div class="bg-white rounded-2xl p-8 w-full max-w-2xl shadow-2xl transform transition-all animate-fade-in max-h-[90vh] overflow-y-auto">
        <h3 class="text-2xl font-bold mb-6 bg-gradient-to-r from-blue-600 to-indigo-600 bg-clip-text text-transparent">
          新建订单
        </h3>
        <div class="space-y-4">
          <div>
            <label class="block text-gray-700 text-sm font-semibold mb-2">客户名称</label>
            <input v-model="orderForm.customerName" type="text" class="w-full px-4 py-3 border border-gray-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent transition-all bg-gray-50/50" placeholder="请输入客户名称">
          </div>
          <div>
            <label class="block text-gray-700 text-sm font-semibold mb-2">备注</label>
            <input v-model="orderForm.remark" type="text" class="w-full px-4 py-3 border border-gray-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent transition-all bg-gray-50/50" placeholder="可选">
          </div>
          <div>
            <label class="block text-gray-700 text-sm font-semibold mb-2">商品明细</label>
            <OrderLineItems 
              v-model:items="orderForm.items"
              :products="products"
              @total-change="orderForm.totalAmount = $event"
            />
          </div>
          <div class="flex justify-between items-center pt-4 border-t border-gray-200">
            <div class="text-lg font-semibold text-gray-700">
              总金额: <span class="text-green-600">¥{{ orderForm.totalAmount.toFixed(2) }}</span>
            </div>
            <div class="flex gap-3">
              <button type="button" @click="showOrderModal = false" class="px-6 py-3 bg-gray-100 text-gray-700 rounded-xl hover:bg-gray-200 font-medium transition-all duration-200">
                取消
              </button>
              <button type="button" @click="createOrder" class="px-6 py-3 bg-gradient-to-r from-blue-600 to-indigo-600 text-white rounded-xl hover:from-blue-700 hover:to-indigo-700 font-medium shadow-lg hover:shadow-xl transform hover:-translate-y-0.5 transition-all duration-200">
                提交订单
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div v-if="showOrderDetailModal" class="fixed inset-0 bg-black/50 backdrop-blur-sm flex items-center justify-center z-50 p-4">
      <div class="bg-white rounded-2xl p-8 w-full max-w-2xl shadow-2xl transform transition-all animate-fade-in max-h-[90vh] overflow-y-auto">
        <div class="flex justify-between items-center mb-6">
          <h3 class="text-2xl font-bold bg-gradient-to-r from-blue-600 to-indigo-600 bg-clip-text text-transparent">
            订单详情
          </h3>
          <button @click="showOrderDetailModal = false" class="text-gray-400 hover:text-gray-600">
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"></path>
            </svg>
          </button>
        </div>
        
        <div v-if="orderDetail" class="space-y-6">
          <div class="grid grid-cols-2 gap-4 p-4 bg-gray-50 rounded-xl">
            <div>
              <p class="text-sm text-gray-500">订单号</p>
              <p class="font-semibold text-blue-600">{{ orderDetail.order.orderNo }}</p>
            </div>
            <div>
              <p class="text-sm text-gray-500">状态</p>
              <span 
                class="px-3 py-1 rounded-full text-xs font-semibold inline-block mt-1"
                :class="getStatusBadgeClass(orderDetail.order.status)">
                {{ getStatusText(orderDetail.order.status) }}
              </span>
            </div>
            <div>
              <p class="text-sm text-gray-500">客户</p>
              <p class="font-semibold text-gray-900">{{ orderDetail.order.customerName }}</p>
            </div>
            <div>
              <p class="text-sm text-gray-500">总金额</p>
              <p class="font-semibold text-green-600">¥{{ orderDetail.order.totalAmount }}</p>
            </div>
            <div class="col-span-2">
              <p class="text-sm text-gray-500">备注</p>
              <p class="text-gray-700">{{ orderDetail.order.remark || '-' }}</p>
            </div>
          </div>
          
          <div>
            <h4 class="font-semibold text-gray-800 mb-3">状态流转</h4>
            <div class="flex items-center justify-between p-4 bg-gray-50 rounded-xl">
              <div 
                v-for="(status, index) in statusFlow" 
                :key="status"
                class="flex items-center"
              >
                <div 
                  class="w-8 h-8 rounded-full flex items-center justify-center text-sm font-semibold"
                  :class="getStatusFlowClass(orderDetail.order.status, status)"
                >
                  {{ index + 1 }}
                </div>
                <span 
                  class="ml-2 text-sm font-medium"
                  :class="isStatusReached(orderDetail.order.status, status) ? 'text-gray-900' : 'text-gray-400'"
                >
                  {{ getStatusText(status) }}
                </span>
                <div 
                  v-if="index < statusFlow.length - 1"
                  class="w-16 h-1 mx-4"
                  :class="isStatusReached(orderDetail.order.status, statusFlow[index + 1]) ? 'bg-green-500' : 'bg-gray-200'"
                ></div>
              </div>
            </div>
          </div>
          
          <div>
            <h4 class="font-semibold text-gray-800 mb-3">商品明细</h4>
            <div class="bg-gray-50 rounded-xl overflow-hidden">
              <table class="min-w-full">
                <thead class="bg-gray-100">
                  <tr>
                    <th class="px-4 py-2 text-left text-xs font-bold text-gray-600">商品</th>
                    <th class="px-4 py-2 text-right text-xs font-bold text-gray-600">单价</th>
                    <th class="px-4 py-2 text-right text-xs font-bold text-gray-600">数量</th>
                    <th class="px-4 py-2 text-right text-xs font-bold text-gray-600">小计</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="item in orderDetail.items" :key="item.id" class="border-t border-gray-100">
                    <td class="px-4 py-3 text-sm">{{ item.productNameSnapshot }}</td>
                    <td class="px-4 py-3 text-sm text-right">¥{{ item.unitPriceSnapshot }}</td>
                    <td class="px-4 py-3 text-sm text-right">{{ item.quantity }}</td>
                    <td class="px-4 py-3 text-sm text-right font-semibold">¥{{ item.subtotal }}</td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
          
          <div class="flex justify-end gap-3 pt-4 border-t border-gray-200">
            <button 
              v-if="canAdvanceStatus(orderDetail.order.status)"
              @click="advanceOrderStatus(orderDetail.order)"
              class="px-6 py-2.5 bg-gradient-to-r from-green-600 to-green-700 text-white rounded-lg hover:from-green-700 hover:to-green-800 font-medium transition-all duration-200"
            >
              推进到下一状态
            </button>
            <button 
              v-if="canCancelOrder(orderDetail.order.status)"
              @click="confirmCancelOrder(orderDetail.order)"
              class="px-6 py-2.5 bg-gradient-to-r from-orange-500 to-orange-600 text-white rounded-lg hover:from-orange-600 hover:to-orange-700 font-medium transition-all duration-200"
            >
              取消订单
            </button>
            <button 
              @click="showOrderDetailModal = false"
              class="px-6 py-2.5 bg-gray-100 text-gray-700 rounded-lg hover:bg-gray-200 font-medium transition-all duration-200"
            >
              关闭
            </button>
          </div>
        </div>
      </div>
    </div>

    <ConfirmDialog v-if="deleteDialog.show"
      :title="deleteDialog.title"
      :message="deleteDialog.message"
      :confirm-text="deleteDialog.confirmText"
      cancel-text="取消"
      @confirm="handleDelete"
      @cancel="deleteDialog.show = false" />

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
import OrderLineItems from '../components/OrderLineItems.vue'

const router = useRouter()
const user = ref(JSON.parse(localStorage.getItem('user')))

const tabs = [
  { id: 'products', name: '商品管理' },
  { id: 'employees', name: '员工管理' },
  { id: 'orders', name: '订单管理' },
  { id: 'stockLogs', name: '库存流水' }
]

const activeTab = ref('products')
const searchKeyword = ref('')

const products = ref([])
const displayProducts = computed(() => products.value)
const employees = ref([])
const displayEmployees = computed(() => employees.value)
const orders = ref([])
const stockLogs = ref([])

const showModal = ref(false)
const showOrderModal = ref(false)
const showOrderDetailModal = ref(false)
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

const orderForm = reactive({
  customerName: '',
  remark: '',
  items: [{ productId: null, quantity: 1 }],
  totalAmount: 0
})

const orderDetail = ref(null)

const orderFilter = reactive({
  status: '',
  keyword: ''
})

const stockLogFilter = reactive({
  productId: null,
  changeType: ''
})

const statusFlow = ['PENDING', 'PAID', 'SHIPPED', 'COMPLETED']

const toast = reactive({
  message: '',
  type: 'success'
})

const deleteDialog = reactive({
  show: false,
  title: '',
  message: '',
  confirmText: '',
  item: null,
  type: ''
})

let debounceTimer = null

const debouncedFetchOrders = () => {
  clearTimeout(debounceTimer)
  debounceTimer = setTimeout(() => {
    fetchOrders()
  }, 300)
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

const fetchEmployees = async () => {
  try {
    const res = await api.get('/employees')
    if (res.data.code === 200) {
      employees.value = res.data.data
    }
  } catch (e) {
    console.error(e)
  }
}

const fetchOrders = async () => {
  try {
    const params = {
      page: 1,
      size: 100
    }
    if (orderFilter.status) params.status = orderFilter.status
    if (orderFilter.keyword) {
      params.orderNo = orderFilter.keyword
      params.customerName = orderFilter.keyword
    }
    const res = await api.get('/orders', { params })
    if (res.data.code === 200) {
      orders.value = res.data.data.content || []
    }
  } catch (e) {
    console.error(e)
  }
}

const fetchStockLogs = async () => {
  try {
    const params = {}
    if (stockLogFilter.productId) params.productId = stockLogFilter.productId
    if (stockLogFilter.changeType) params.changeType = stockLogFilter.changeType
    const res = await api.get('/stock-logs', { params })
    if (res.data.code === 200) {
      stockLogs.value = res.data.data || []
    }
  } catch (e) {
    console.error(e)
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
  }
}

watch(activeTab, () => {
  searchKeyword.value = ''
  if (activeTab.value === 'products') {
    fetchProducts()
  } else if (activeTab.value === 'employees') {
    fetchEmployees()
  } else if (activeTab.value === 'orders') {
    if (products.value.length === 0) {
      fetchProducts()
    }
    fetchOrders()
  } else if (activeTab.value === 'stockLogs') {
    if (products.value.length === 0) {
      fetchProducts()
    }
    fetchStockLogs()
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
      productForm.value = { ...item }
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
    toast.message = e.response?.data?.message || '操作失败，请重试'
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
  if (activeTab.value === 'products') {
    deleteDialog.title = '确认删除'
    deleteDialog.message = `确定要删除商品「${item.name}」吗？此操作无法撤销。`
    deleteDialog.confirmText = '删除'
    deleteDialog.type = 'product'
  } else {
    deleteDialog.title = '确认删除'
    deleteDialog.message = `确定要删除员工「${item.username}」吗？此操作无法撤销。`
    deleteDialog.confirmText = '删除'
    deleteDialog.type = 'employee'
  }
  deleteDialog.item = item
  deleteDialog.show = true
}

const confirmDeleteOrder = (order) => {
  deleteDialog.title = '确认删除'
  deleteDialog.message = `确定要删除订单「${order.orderNo}」吗？此操作无法撤销。`
  deleteDialog.confirmText = '删除'
  deleteDialog.item = order
  deleteDialog.type = 'order'
  deleteDialog.show = true
}

const confirmCancelOrder = (order) => {
  deleteDialog.title = '确认取消'
  deleteDialog.message = `确定要取消订单「${order.orderNo}」吗？库存将自动回补。`
  deleteDialog.confirmText = '取消订单'
  deleteDialog.item = order
  deleteDialog.type = 'cancelOrder'
  deleteDialog.show = true
}

const handleDelete = async () => {
  try {
    if (deleteDialog.type === 'product') {
      const res = await api.delete(`/products/${deleteDialog.item.id}`)
      if (res.data.code !== 200) {
        toast.message = res.data.message || '删除失败'
        toast.type = 'error'
        deleteDialog.show = false
        return
      }
      toast.message = '商品删除成功'
      fetchProducts()
    } else if (deleteDialog.type === 'employee') {
      const res = await api.delete(`/employees/${deleteDialog.item.id}`)
      if (res.data.code !== 200) {
        toast.message = res.data.message || '删除失败'
        toast.type = 'error'
        deleteDialog.show = false
        return
      }
      toast.message = '员工删除成功'
      fetchEmployees()
    } else if (deleteDialog.type === 'order') {
      const res = await api.delete(`/orders/${deleteDialog.item.id}`)
      if (res.data.code !== 200) {
        toast.message = res.data.message || '删除失败'
        toast.type = 'error'
        deleteDialog.show = false
        return
      }
      toast.message = '订单删除成功'
      fetchOrders()
      fetchStockLogs()
    } else if (deleteDialog.type === 'cancelOrder') {
      const res = await api.post(`/orders/${deleteDialog.item.id}/cancel`)
      if (res.data.code !== 200) {
        toast.message = res.data.message || '取消失败'
        toast.type = 'error'
        deleteDialog.show = false
        return
      }
      toast.message = '订单取消成功，库存已回补'
      fetchOrders()
      fetchStockLogs()
      viewOrderDetail(deleteDialog.item.id)
    }
    toast.type = 'success'
    deleteDialog.show = false
  } catch (e) {
    toast.message = e.response?.data?.message || '操作失败，请重试'
    toast.type = 'error'
    deleteDialog.show = false
  }
}

const openOrderModal = async () => {
  if (products.value.length === 0) {
    await fetchProducts()
  }
  orderForm.customerName = ''
  orderForm.remark = ''
  orderForm.items = [{ productId: null, quantity: 1 }]
  orderForm.totalAmount = 0
  showOrderModal.value = true
}

const createOrder = async () => {
  const validItems = orderForm.items.filter(item => item.productId && item.quantity > 0)
  if (validItems.length === 0) {
    toast.message = '请至少选择一个商品'
    toast.type = 'error'
    return
  }
  
  try {
    const res = await api.post('/orders', {
      customerName: orderForm.customerName,
      remark: orderForm.remark,
      items: validItems
    })
    if (res.data.code === 200) {
      toast.message = '订单创建成功'
      toast.type = 'success'
      showOrderModal.value = false
      fetchOrders()
      fetchProducts()
      fetchStockLogs()
    }
  } catch (e) {
    if (e.response?.data?.code === 409 && e.response?.data?.data) {
      const insufficientItems = e.response.data.data
      const messages = insufficientItems.map(item => 
        `${item.productName}: 请求 ${item.requested} 件，当前库存 ${item.available} 件`
      )
      toast.message = '库存不足: ' + messages.join('; ')
    } else {
      toast.message = e.response?.data?.message || '创建订单失败'
    }
    toast.type = 'error'
  }
}

const viewOrderDetail = async (id) => {
  try {
    const res = await api.get(`/orders/${id}`)
    if (res.data.code === 200) {
      orderDetail.value = res.data.data
      showOrderDetailModal.value = true
    }
  } catch (e) {
    toast.message = '获取订单详情失败'
    toast.type = 'error'
  }
}

const advanceOrderStatus = async (order) => {
  const nextStatus = getNextStatus(order.status)
  if (!nextStatus) return
  
  try {
    const res = await api.patch(`/orders/${order.id}/status`, {
      targetStatus: nextStatus
    })
    if (res.data.code === 200) {
      toast.message = `订单状态已更新为「${getStatusText(nextStatus)}」`
      toast.type = 'success'
      fetchOrders()
      viewOrderDetail(order.id)
    }
  } catch (e) {
    toast.message = e.response?.data?.message || '状态更新失败'
    toast.type = 'error'
  }
}

const getNextStatus = (current) => {
  const index = statusFlow.indexOf(current)
  if (index >= 0 && index < statusFlow.length - 1) {
    return statusFlow[index + 1]
  }
  return null
}

const canAdvanceStatus = (status) => {
  return status !== 'COMPLETED' && status !== 'CANCELLED'
}

const canCancelOrder = (status) => {
  return status === 'PENDING' || status === 'PAID' || status === 'SHIPPED'
}

const isStatusReached = (current, target) => {
  const currentIndex = statusFlow.indexOf(current)
  const targetIndex = statusFlow.indexOf(target)
  if (current === 'CANCELLED') return targetIndex <= statusFlow.indexOf('PENDING')
  return currentIndex >= targetIndex
}

const getStatusFlowClass = (current, status) => {
  if (current === 'CANCELLED') {
    if (status === 'PENDING') return 'bg-orange-500 text-white'
    return 'bg-gray-200 text-gray-500'
  }
  if (isStatusReached(current, status)) {
    return 'bg-green-500 text-white'
  }
  return 'bg-gray-200 text-gray-500'
}

const getStockBadgeClass = (product) => {
  const threshold = product.lowStockThreshold || 5
  if (product.stock <= threshold) return 'bg-red-100 text-red-800'
  if (product.stock <= 10) return 'bg-orange-100 text-orange-800'
  return 'bg-green-100 text-green-800'
}

const getStockBadgeText = (product) => {
  const threshold = product.lowStockThreshold || 5
  if (product.stock <= threshold) return `${product.stock} 低库存`
  if (product.stock <= 10) return `${product.stock} 库存紧张`
  return product.stock
}

const getStatusBadgeClass = (status) => {
  const classes = {
    PENDING: 'bg-yellow-100 text-yellow-800',
    PAID: 'bg-blue-100 text-blue-800',
    SHIPPED: 'bg-purple-100 text-purple-800',
    COMPLETED: 'bg-green-100 text-green-800',
    CANCELLED: 'bg-gray-100 text-gray-600'
  }
  return classes[status] || 'bg-gray-100 text-gray-600'
}

const getStatusText = (status) => {
  const texts = {
    PENDING: '待处理',
    PAID: '已付款',
    SHIPPED: '已发货',
    COMPLETED: '已完成',
    CANCELLED: '已取消'
  }
  return texts[status] || status
}

const getChangeTypeBadgeClass = (type) => {
  const classes = {
    ORDER_DEDUCT: 'bg-red-100 text-red-800',
    CANCEL_REFUND: 'bg-green-100 text-green-800',
    MANUAL_ADJUST: 'bg-blue-100 text-blue-800'
  }
  return classes[type] || 'bg-gray-100 text-gray-600'
}

const getChangeTypeText = (type) => {
  const texts = {
    ORDER_DEDUCT: '订单扣减',
    CANCEL_REFUND: '取消回补',
    MANUAL_ADJUST: '手动调整'
  }
  return texts[type] || type
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

onMounted(() => {
  fetchProducts()
  fetchEmployees()
})
</script>
