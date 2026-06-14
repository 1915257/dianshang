<template>
  <div class="order-success">
    <div class="success-icon">✓</div>
    <h1>下单成功！</h1>
    <p>感谢您的购买，您的订单已提交成功。</p>
    <div class="order-info" v-if="orderInfo">
      <h3>订单信息</h3>
      <div class="info-item">
        <span class="label">订单编号：</span>
        <span class="value">{{ orderInfo.orderId }}</span>
      </div>
      <div class="info-item">
        <span class="label">订单金额：</span>
        <span class="value price">¥{{ orderInfo.totalAmount.toFixed(2) }}</span>
      </div>
      <div class="info-item">
        <span class="label">商品数量：</span>
        <span class="value">{{ orderInfo.itemCount }} 件</span>
      </div>
      <div class="info-item">
        <span class="label">下单时间：</span>
        <span class="value">{{ orderInfo.orderTime }}</span>
      </div>
    </div>
    <div class="tips">
      <h4>温馨提示</h4>
      <ul>
        <li>请妥善保管订单编号，以便查询物流信息</li>
        <li>商品将在 1-3 个工作日内发出</li>
        <li>如有疑问，请联系客服</li>
      </ul>
    </div>
    <div class="actions">
      <router-link to="/products" class="btn btn-primary">继续购物</router-link>
      <router-link to="/" class="btn btn-success">返回首页</router-link>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'

interface OrderInfo {
  orderId: string
  totalAmount: number
  itemCount: number
  orderTime: string
}

const route = useRoute()
const orderInfo = ref<OrderInfo | null>(null)

onMounted(() => {
  // 从路由参数获取订单信息
  if (route.query.orderId) {
    orderInfo.value = {
      orderId: route.query.orderId as string,
      totalAmount: parseFloat(route.query.totalAmount as string) || 0,
      itemCount: parseInt(route.query.itemCount as string) || 0,
      orderTime: route.query.orderTime as string || new Date().toLocaleString('zh-CN')
    }
  }
})
</script>

<style scoped>
.order-success {
  text-align: center;
  padding: 40px 20px;
  max-width: 600px;
  margin: 0 auto;
}

.success-icon {
  width: 100px;
  height: 100px;
  background-color: #67c23a;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
  font-size: 50px;
  color: white;
  animation: scale-in 0.5s ease-out;
}

@keyframes scale-in {
  0% {
    transform: scale(0);
    opacity: 0;
  }
  100% {
    transform: scale(1);
    opacity: 1;
  }
}

.order-success h1 {
  font-size: 32px;
  color: #67c23a;
  margin-bottom: 15px;
}

.order-success > p {
  font-size: 16px;
  color: #606266;
  margin-bottom: 30px;
}

.order-info {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 30px;
  text-align: left;
}

.order-info h3 {
  font-size: 18px;
  color: #303133;
  margin-bottom: 15px;
  text-align: center;
}

.info-item {
  display: flex;
  justify-content: space-between;
  padding: 10px 0;
  border-bottom: 1px dashed #dcdfe6;
}

.info-item:last-child {
  border-bottom: none;
}

.label {
  color: #909399;
}

.value {
  color: #303133;
  font-weight: 500;
}

.value.price {
  color: #f56c6c;
  font-size: 18px;
}

.tips {
  background: #fdf6ec;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 30px;
  text-align: left;
}

.tips h4 {
  font-size: 16px;
  color: #e6a23c;
  margin-bottom: 10px;
}

.tips ul {
  margin: 0;
  padding-left: 20px;
}

.tips li {
  color: #909399;
  font-size: 14px;
  line-height: 1.8;
}

.actions {
  display: flex;
  gap: 15px;
  justify-content: center;
}
</style>