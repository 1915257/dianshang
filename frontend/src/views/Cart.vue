<template>
  <div class="cart">
    <h1>购物车</h1>
    
    <!-- 空购物车提示 -->
    <div v-if="cartStore.items.length === 0" class="empty-cart">
      <div class="empty-icon">🛒</div>
      <p>购物车是空的</p>
      <router-link to="/products" class="btn btn-primary">去购物</router-link>
    </div>

    <!-- 购物车商品列表 -->
    <div v-else class="cart-content">
      <div class="cart-header">
        <span class="col-product">商品信息</span>
        <span class="col-price">单价</span>
        <span class="col-quantity">数量</span>
        <span class="col-subtotal">小计</span>
        <span class="col-action">操作</span>
      </div>

      <div class="cart-items">
        <div v-for="item in cartStore.items" :key="item.id" class="cart-item">
          <div class="col-product">
            <span class="product-emoji">{{ item.emoji }}</span>
            <div class="product-info">
              <h3>{{ item.name }}</h3>
              <p>{{ item.description }}</p>
            </div>
          </div>
          <div class="col-price">¥{{ item.price.toFixed(2) }}</div>
          <div class="col-quantity">
            <button class="qty-btn" @click="cartStore.decreaseQuantity(item.id)">-</button>
            <input 
              type="number" 
              :value="item.quantity" 
              @change="handleQuantityChange(item.id, $event)"
              min="1"
              :max="item.stock"
            />
            <button class="qty-btn" @click="cartStore.increaseQuantity(item.id)">+</button>
          </div>
          <div class="col-subtotal">¥{{ (item.price * item.quantity).toFixed(2) }}</div>
          <div class="col-action">
            <button class="btn btn-danger" @click="removeItem(item.id)">删除</button>
          </div>
        </div>
      </div>

      <!-- 购物车底部 -->
      <div class="cart-footer">
        <div class="footer-left">
          <button class="btn btn-danger" @click="handleClearCart">清空购物车</button>
        </div>
        <div class="footer-right">
          <div class="summary">
            <div class="summary-item">
              <span>商品总数：</span>
              <span class="value">{{ cartStore.totalItems }} 件</span>
            </div>
            <div class="summary-item total">
              <span>总价：</span>
              <span class="value">¥{{ cartStore.totalPrice.toFixed(2) }}</span>
            </div>
          </div>
          <button class="btn btn-success btn-checkout" @click="showCheckoutModal = true">结算</button>
        </div>
      </div>
    </div>

    <!-- 下单弹窗 -->
    <div v-if="showCheckoutModal" class="modal" @click.self="showCheckoutModal = false">
      <div class="modal-content">
        <h3>确认订单信息</h3>
        <form @submit.prevent="handleSubmitOrder">
          <div class="form-group">
            <label>收货人姓名 *</label>
            <input 
              v-model="orderForm.receiverName" 
              type="text" 
              placeholder="请输入收货人姓名"
              required
            />
          </div>
          <div class="form-group">
            <label>联系电话 *</label>
            <input 
              v-model="orderForm.receiverPhone" 
              type="tel" 
              placeholder="请输入联系电话"
              required
            />
          </div>
          <div class="form-group">
            <label>收货地址 *</label>
            <input 
              v-model="orderForm.receiverAddress" 
              type="text" 
              placeholder="请输入详细收货地址"
              required
            />
          </div>
          <div class="form-group">
            <label>备注</label>
            <textarea 
              v-model="orderForm.remark" 
              placeholder="如有特殊需求请备注"
              rows="3"
            ></textarea>
          </div>
          
          <div class="order-summary">
            <h4>订单商品</h4>
            <div v-for="item in cartStore.items" :key="item.id" class="summary-item-row">
              <span>{{ item.emoji }} {{ item.name }} x {{ item.quantity }}</span>
              <span>¥{{ (item.price * item.quantity).toFixed(2) }}</span>
            </div>
            <div class="summary-total">
              <span>订单总额：</span>
              <span class="total-price">¥{{ cartStore.totalPrice.toFixed(2) }}</span>
            </div>
          </div>

          <div v-if="errorMessage" class="error-message">{{ errorMessage }}</div>
          
          <div class="modal-actions">
            <button type="button" class="btn btn-default" @click="showCheckoutModal = false">取消</button>
            <button type="submit" class="btn btn-primary" :disabled="loading">
              {{ loading ? '提交中...' : '提交订单' }}
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useCartStore } from '../stores/cart'
import { useAuthStore } from '../stores/auth'
import { orderApi } from '../api/order'

const router = useRouter()
const cartStore = useCartStore()
const authStore = useAuthStore()

const showCheckoutModal = ref(false)
const loading = ref(false)
const errorMessage = ref('')

const orderForm = ref({
  receiverName: '',
  receiverPhone: '',
  receiverAddress: '',
  remark: ''
})

// 删除商品
const removeItem = (productId: number) => {
  if (confirm('确定要删除该商品吗？')) {
    cartStore.removeItem(productId)
  }
}

// 清空购物车
const handleClearCart = () => {
  if (confirm('确定要清空购物车吗？')) {
    cartStore.clearCart()
  }
}

// 处理数量变化
const handleQuantityChange = (productId: number, event: Event) => {
  const target = event.target as HTMLInputElement
  const quantity = parseInt(target.value)
  
  if (isNaN(quantity) || quantity < 1) {
    target.value = '1'
    cartStore.updateQuantity(productId, 1)
  } else {
    cartStore.updateQuantity(productId, quantity)
  }
}

// 提交订单
const handleSubmitOrder = async () => {
  errorMessage.value = ''

  if (!authStore.isLoggedIn) {
    alert('请先登录')
    router.push('/login')
    return
  }

  loading.value = true

  try {
    const orderItems = cartStore.items.map(item => ({
      productId: item.id,
      productName: item.name,
      productPrice: item.price,
      quantity: item.quantity,
      emoji: item.emoji
    }))

    const orderData = {
      receiverName: orderForm.value.receiverName,
      receiverPhone: orderForm.value.receiverPhone,
      receiverAddress: orderForm.value.receiverAddress,
      remark: orderForm.value.remark,
      orderItems: JSON.stringify(orderItems),
      totalAmount: cartStore.totalPrice
    }

    const res: any = await orderApi.createOrder(orderData)

    if (res.code === 200) {
      const order = res.data
      alert('订单提交成功！')
      cartStore.clearCart()
      showCheckoutModal.value = false
      
      // 跳转到订单成功页面或订单列表
      router.push({
        path: '/order-success',
        query: {
          orderId: order.orderNo,
          totalAmount: cartStore.totalPrice.toString(),
          itemCount: cartStore.totalItems.toString()
        }
      })
    } else {
      errorMessage.value = res.message || '订单提交失败'
    }
  } catch (error: any) {
    errorMessage.value = error.message || '订单提交失败，请重试'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.cart {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.cart h1 {
  text-align: center;
  margin-bottom: 30px;
  color: #303133;
}

.empty-cart {
  text-align: center;
  padding: 60px 20px;
}

.empty-icon {
  font-size: 80px;
  margin-bottom: 20px;
}

.empty-cart p {
  font-size: 18px;
  color: #909399;
  margin-bottom: 20px;
}

.cart-content {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.cart-header {
  display: grid;
  grid-template-columns: 2fr 1fr 1fr 1fr 1fr;
  padding: 15px 20px;
  background: #f5f7fa;
  font-weight: bold;
  color: #606266;
  border-bottom: 1px solid #ebeef5;
}

.cart-items {
  max-height: 500px;
  overflow-y: auto;
}

.cart-item {
  display: grid;
  grid-template-columns: 2fr 1fr 1fr 1fr 1fr;
  padding: 20px;
  border-bottom: 1px solid #ebeef5;
  align-items: center;
}

.cart-item:last-child {
  border-bottom: none;
}

.col-product {
  display: flex;
  align-items: center;
  gap: 15px;
}

.product-emoji {
  font-size: 40px;
}

.product-info h3 {
  font-size: 16px;
  color: #303133;
  margin-bottom: 5px;
}

.product-info p {
  font-size: 12px;
  color: #909399;
  margin: 0;
}

.col-price, .col-subtotal {
  color: #f56c6c;
  font-weight: 500;
}

.col-quantity {
  display: flex;
  align-items: center;
  gap: 5px;
}

.qty-btn {
  width: 28px;
  height: 28px;
  border: 1px solid #dcdfe6;
  background: white;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.qty-btn:hover {
  color: #409eff;
  border-color: #409eff;
}

.col-quantity input {
  width: 50px;
  height: 28px;
  text-align: center;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  font-size: 14px;
}

.col-quantity input::-webkit-outer-spin-button,
.col-quantity input::-webkit-inner-spin-button {
  -webkit-appearance: none;
  margin: 0;
}

.cart-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  background: #f5f7fa;
  border-top: 1px solid #ebeef5;
}

.footer-right {
  display: flex;
  align-items: center;
  gap: 30px;
}

.summary {
  text-align: right;
}

.summary-item {
  font-size: 14px;
  color: #606266;
  margin-bottom: 5px;
}

.summary-item.total {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
}

.summary-item.total .value {
  color: #f56c6c;
  font-size: 24px;
}

.btn-checkout {
  padding: 12px 40px;
  font-size: 16px;
}

/* Modal Styles */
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
  max-height: 90vh;
  overflow-y: auto;
}

.modal-content h3 {
  margin-bottom: 20px;
  color: #303133;
}

.form-group {
  margin-bottom: 18px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  color: #606266;
  font-weight: 500;
  font-size: 14px;
}

.form-group input,
.form-group textarea {
  width: 100%;
  padding: 10px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  font-size: 14px;
  box-sizing: border-box;
}

.form-group input:focus,
.form-group textarea:focus {
  outline: none;
  border-color: #409eff;
}

.order-summary {
  background: #f5f7fa;
  padding: 15px;
  border-radius: 4px;
  margin: 20px 0;
}

.order-summary h4 {
  margin-bottom: 10px;
  color: #303133;
}

.summary-item-row {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  border-bottom: 1px dashed #dcdfe6;
  font-size: 14px;
}

.summary-total {
  display: flex;
  justify-content: space-between;
  padding-top: 10px;
  font-weight: bold;
  font-size: 16px;
  color: #303133;
}

.total-price {
  color: #f56c6c;
  font-size: 20px;
}

.error-message {
  color: #f56c6c;
  font-size: 14px;
  margin-bottom: 15px;
  text-align: center;
}

.modal-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

.btn-default {
  padding: 10px 20px;
  border: 1px solid #dcdfe6;
  background: white;
  border-radius: 4px;
  cursor: pointer;
}

.btn-default:hover {
  border-color: #409eff;
  color: #409eff;
}

@media (max-width: 768px) {
  .cart-header {
    display: none;
  }

  .cart-item {
    grid-template-columns: 1fr;
    gap: 15px;
    padding: 15px;
  }

  .col-product {
    flex-direction: column;
    text-align: center;
  }

  .col-quantity, .col-price, .col-subtotal, .col-action {
    justify-content: center;
    text-align: center;
  }

  .cart-footer {
    flex-direction: column;
    gap: 15px;
  }

  .footer-right {
    flex-direction: column;
    width: 100%;
  }

  .summary {
    text-align: center;
    width: 100%;
  }

  .btn-checkout {
    width: 100%;
  }
}
</style>