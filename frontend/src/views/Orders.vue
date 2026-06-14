<template>
  <div class="orders">
    <div class="orders-header">
      <h1>我的订单</h1>
      <div class="filter-tabs">
        <button 
          :class="{ active: currentStatus === '' }"
          @click="filterByStatus('')"
        >
          全部
        </button>
        <button 
          :class="{ active: currentStatus === 'PENDING' }"
          @click="filterByStatus('PENDING')"
        >
          待发货
        </button>
        <button 
          :class="{ active: currentStatus === 'SHIPPED' }"
          @click="filterByStatus('SHIPPED')"
        >
          已发货
        </button>
        <button 
          :class="{ active: currentStatus === 'COMPLETED' }"
          @click="filterByStatus('COMPLETED')"
        >
          已完成
        </button>
        <button 
          :class="{ active: currentStatus === 'CANCELLED' }"
          @click="filterByStatus('CANCELLED')"
        >
          已取消
        </button>
      </div>
    </div>

    <div v-if="loading" class="loading">加载中...</div>
    
    <div v-else-if="orders.length === 0" class="empty-orders">
      <div class="empty-icon">📋</div>
      <p>暂无订单</p>
      <router-link to="/products" class="btn btn-primary">去购物</router-link>
    </div>

    <div v-else class="orders-list">
      <div v-for="order in orders" :key="order.id" class="order-card">
        <div class="order-header">
          <div class="order-info">
            <span class="order-no">订单号：{{ order.orderNo }}</span>
            <span class="order-time">{{ formatDate(order.createdAt) }}</span>
          </div>
          <div class="order-status" :class="getStatusClass(order.status)">
            {{ getStatusText(order.status) }}
          </div>
        </div>

        <div class="order-items">
          <div v-for="item in order.orderItems" :key="item.id" class="order-item">
            <div class="item-info">
              <span class="item-name">{{ item.productName }}</span>
              <span class="item-price">¥{{ item.productPrice.toFixed(2) }}</span>
            </div>
            <div class="item-quantity">x{{ item.quantity }}</div>
            <div class="item-subtotal">¥{{ item.subtotal.toFixed(2) }}</div>
          </div>
        </div>

        <div class="order-footer">
          <div class="order-total">
            订单总额：<span class="total-price">¥{{ order.totalAmount.toFixed(2) }}</span>
          </div>
          <div class="order-actions">
            <button 
              v-if="order.status === 'PENDING'"
              class="btn btn-danger"
              @click="handleCancel(order.id)"
            >
              取消订单
            </button>
            <button 
              class="btn btn-primary"
              @click="viewDetail(order)"
            >
              查看详情
            </button>
          </div>
        </div>

        <div class="order-address">
          <strong>收货信息：</strong>
          {{ order.receiverName }}，{{ order.receiverPhone }}，{{ order.receiverAddress }}
        </div>
      </div>
    </div>

    <div v-if="totalPages > 1" class="pagination">
      <button 
        :disabled="pageNum <= 1"
        @click="changePage(pageNum - 1)"
      >
        上一页
      </button>
      <span class="page-info">{{ pageNum }} / {{ totalPages }}</span>
      <button 
        :disabled="pageNum >= totalPages"
        @click="changePage(pageNum + 1)"
      >
        下一页
      </button>
    </div>

    <div v-if="showDetailModal" class="modal" @click.self="showDetailModal = false">
      <div class="modal-content">
        <h3>订单详情</h3>
        <div v-if="selectedOrder" class="order-detail">
          <p><strong>订单号：</strong>{{ selectedOrder.orderNo }}</p>
          <p><strong>订单状态：</strong>{{ getStatusText(selectedOrder.status) }}</p>
          <p><strong>下单时间：</strong>{{ formatDate(selectedOrder.createdAt) }}</p>
          <p><strong>收货人：</strong>{{ selectedOrder.receiverName }}</p>
          <p><strong>联系电话：</strong>{{ selectedOrder.receiverPhone }}</p>
          <p><strong>收货地址：</strong>{{ selectedOrder.receiverAddress }}</p>
          <div class="detail-items">
            <h4>商品清单：</h4>
            <div v-for="item in selectedOrder.orderItems" :key="item.id" class="detail-item">
              <span>{{ item.productName }} - ¥{{ item.productPrice }} x {{ item.quantity }}</span>
              <span>小计：¥{{ item.subtotal }}</span>
            </div>
          </div>
          <p class="detail-total">
            <strong>订单总额：</strong>¥{{ selectedOrder.totalAmount.toFixed(2) }}
          </p>
          <p v-if="selectedOrder.remark"><strong>备注：</strong>{{ selectedOrder.remark }}</p>
        </div>
        <button class="btn btn-primary" @click="showDetailModal = false">关闭</button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { orderApi, type Order } from '../api/order'
import { useAuthStore } from '../stores/auth'
import { useRouter } from 'vue-router'

const router = useRouter()
const authStore = useAuthStore()

const orders = ref<Order[]>([])
const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(10)
const totalPages = ref(1)
const currentStatus = ref('')
const showDetailModal = ref(false)
const selectedOrder = ref<Order | null>(null)

const loadOrders = async () => {
  if (!authStore.isLoggedIn) {
    router.push('/login')
    return
  }

  loading.value = true
  try {
    const res: any = await orderApi.getUserOrders({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      status: currentStatus.value || undefined
    })

    if (res.code === 200) {
      orders.value = res.data
      totalPages.value = res.pageInfo?.pages || 1
    }
  } catch (error) {
    console.error('加载订单失败', error)
  } finally {
    loading.value = false
  }
}

const filterByStatus = (status: string) => {
  currentStatus.value = status
  pageNum.value = 1
  loadOrders()
}

const changePage = (newPage: number) => {
  pageNum.value = newPage
  loadOrders()
}

const viewDetail = async (order: Order) => {
  try {
    const res: any = await orderApi.getOrderById(order.id)
    if (res.code === 200) {
      selectedOrder.value = res.data
      showDetailModal.value = true
    }
  } catch (error) {
    console.error('获取订单详情失败', error)
  }
}

const handleCancel = async (orderId: number) => {
  if (!confirm('确定要取消该订单吗？')) {
    return
  }

  try {
    await orderApi.cancelOrder(orderId)
    alert('订单已取消')
    loadOrders()
  } catch (error: any) {
    alert(error.message || '取消订单失败')
  }
}

const formatDate = (dateStr: string) => {
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

const getStatusText = (status: string) => {
  const statusMap: Record<string, string> = {
    'PENDING': '待发货',
    'SHIPPED': '已发货',
    'COMPLETED': '已完成',
    'CANCELLED': '已取消'
  }
  return statusMap[status] || status
}

const getStatusClass = (status: string) => {
  const classMap: Record<string, string> = {
    'PENDING': 'status-pending',
    'SHIPPED': 'status-shipped',
    'COMPLETED': 'status-completed',
    'CANCELLED': 'status-cancelled'
  }
  return classMap[status] || ''
}

onMounted(() => {
  loadOrders()
})
</script>

<style scoped>
.orders {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.orders-header {
  margin-bottom: 30px;
}

.orders-header h1 {
  margin-bottom: 20px;
  color: #303133;
}

.filter-tabs {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.filter-tabs button {
  padding: 8px 16px;
  border: 1px solid #dcdfe6;
  background: white;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.filter-tabs button:hover {
  color: #409eff;
  border-color: #409eff;
}

.filter-tabs button.active {
  background: #409eff;
  color: white;
  border-color: #409eff;
}

.loading {
  text-align: center;
  padding: 60px;
  color: #909399;
}

.empty-orders {
  text-align: center;
  padding: 60px 20px;
}

.empty-icon {
  font-size: 80px;
  margin-bottom: 20px;
}

.empty-orders p {
  font-size: 18px;
  color: #909399;
  margin-bottom: 20px;
}

.orders-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.order-card {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  padding: 20px;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 15px;
  border-bottom: 1px solid #ebeef5;
}

.order-info {
  display: flex;
  gap: 20px;
}

.order-no {
  font-weight: 500;
  color: #303133;
}

.order-time {
  color: #909399;
  font-size: 14px;
}

.order-status {
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 14px;
}

.status-pending {
  background: #fdf6ec;
  color: #e6a23c;
}

.status-shipped {
  background: #ecf5ff;
  color: #409eff;
}

.status-completed {
  background: #f0f9eb;
  color: #67c23a;
}

.status-cancelled {
  background: #f4f4f5;
  color: #909399;
}

.order-items {
  padding: 15px 0;
}

.order-item {
  display: flex;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px dashed #ebeef5;
}

.order-item:last-child {
  border-bottom: none;
}

.item-info {
  flex: 1;
}

.item-name {
  color: #606266;
}

.item-price {
  color: #909399;
  font-size: 14px;
  margin-left: 10px;
}

.item-quantity {
  width: 80px;
  text-align: center;
  color: #909399;
}

.item-subtotal {
  width: 100px;
  text-align: right;
  color: #f56c6c;
  font-weight: 500;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 15px;
  border-top: 1px solid #ebeef5;
}

.total-price {
  font-size: 20px;
  color: #f56c6c;
  font-weight: bold;
}

.order-actions {
  display: flex;
  gap: 10px;
}

.order-address {
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px dashed #ebeef5;
  color: #909399;
  font-size: 14px;
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 20px;
  margin-top: 30px;
}

.pagination button {
  padding: 8px 16px;
  border: 1px solid #dcdfe6;
  background: white;
  border-radius: 4px;
  cursor: pointer;
}

.pagination button:disabled {
  cursor: not-allowed;
  opacity: 0.5;
}

.page-info {
  color: #606266;
}

.modal {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  padding: 30px;
  border-radius: 8px;
  max-width: 600px;
  width: 90%;
  max-height: 80vh;
  overflow-y: auto;
}

.modal-content h3 {
  margin-bottom: 20px;
  color: #303133;
}

.order-detail p {
  margin: 10px 0;
  color: #606266;
}

.detail-items {
  margin: 15px 0;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 4px;
}

.detail-items h4 {
  margin-bottom: 10px;
  color: #303133;
}

.detail-item {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  border-bottom: 1px dashed #dcdfe6;
}

.detail-item:last-child {
  border-bottom: none;
}

.detail-total {
  font-size: 18px;
  color: #f56c6c;
  font-weight: bold;
  margin-top: 15px;
}
</style>