<template>
  <div class="product-detail">
    <!-- 商品图片区域 -->
    <div class="product-image-section">
      <div class="main-image">
        {{ product.emoji }}
      </div>
    </div>
    
    <!-- 商品信息区域 -->
    <div class="product-info-section">
      <!-- 促销标签 -->
      <div class="promo-tags">
        <PromoTag 
          v-for="(promo, index) in promoList" 
          :key="index" 
          :promo-info="promo" 
        />
      </div>
      
      <!-- 商品名称 -->
      <h1 class="product-name">{{ product.name }}</h1>
      
      <!-- 商品描述 -->
      <p class="product-desc">{{ product.description }}</p>
      
      <!-- 价格信息 -->
      <div class="price-section">
        <span class="original-price" v-if="product.originalPrice">
          ¥{{ formatPrice(product.originalPrice) }}
        </span>
        <span class="current-price">¥{{ formatPrice(product.price) }}</span>
        <span class="discount-badge" v-if="discountPercent">省{{ discountPercent }}%</span>
      </div>
      
      <!-- 倒计时组件 -->
      <CountdownTimer :countdown="countdownConfig" />
      
      <!-- 商品属性 -->
      <div class="product-attrs">
        <div class="attr-item">
          <span class="attr-label">库存:</span>
          <span class="attr-value" :class="{ 'low-stock': product.stock < 10 }">
            {{ product.stock }}件
          </span>
        </div>
        <div class="attr-item">
          <span class="attr-label">分类:</span>
          <span class="attr-value">{{ product.category }}</span>
        </div>
        <div class="attr-item">
          <span class="attr-label">销量:</span>
          <span class="attr-value">{{ product.sales }}件</span>
        </div>
      </div>
      
      <!-- 操作按钮 -->
      <div class="action-buttons">
        <button class="btn btn-secondary" @click="addToCart">
          🛒 加入购物车
        </button>
        <button class="btn btn-primary" @click="buyNow">
          立即购买
        </button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import PromoTag, { type PromoInfo } from '../components/PromoTag.vue'
import CountdownTimer, { type CountdownConfig } from '../components/CountdownTimer.vue'
import { useCartStore } from '../stores/cart'

// 商品信息接口
interface ProductDetail {
  id: number
  name: string
  description: string
  price: number
  originalPrice?: number
  stock: number
  category: string
  sales: number
  emoji: string
}

// 初始化store
const cartStore = useCartStore()

// 商品数据（模拟数据，实际应从API获取）
const product = ref<ProductDetail>({
  id: 1,
  name: 'iPhone 15 Pro Max',
  description: '全新A17 Pro芯片，钛金属设计，专业级相机系统，支持USB-C接口',
  price: 8999,
  originalPrice: 9999,
  stock: 50,
  category: '手机',
  sales: 12345,
  emoji: '📱'
})

// 促销信息列表（父组件传递给子组件）
const promoList = ref<PromoInfo[]>([
  { type: 'flash', value: '秒杀中', description: '限时特价' },
  { type: 'discount', value: '直降1000元' },
  { type: 'coupon', value: '满5000减300' }
])

// 倒计时配置（父组件传递给子组件）
const countdownConfig = ref<CountdownConfig>({
  endTime: Date.now() + 3 * 60 * 60 * 1000, // 3小时后结束
  label: '秒杀倒计时',
  showProgress: true
})

// 计算折扣百分比
const discountPercent = computed(() => {
  if (product.value.originalPrice && product.value.originalPrice > product.value.price) {
    const discount = ((product.value.originalPrice - product.value.price) / product.value.originalPrice * 100)
    return Math.round(discount)
  }
  return null
})

// 格式化价格
function formatPrice(price: number): string {
  return price.toFixed(2)
}

// 添加到购物车
function addToCart() {
  cartStore.addItem({
    id: product.value.id,
    name: product.value.name,
    description: product.value.description,
    price: product.value.price,
    stock: product.value.stock,
    emoji: product.value.emoji,
    category: product.value.category
  })
  alert(`${product.value.name} 已添加到购物车！`)
}

// 立即购买
function buyNow() {
  alert(`正在跳转到结算页面...\n商品：${product.value.name}\n价格：¥${product.value.price}`)
}
</script>

<style scoped>
.product-detail {
  display: flex;
  gap: 40px;
  padding: 30px;
  max-width: 1200px;
  margin: 0 auto;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.1);
}

/* 商品图片区域 */
.product-image-section {
  flex: 1;
}

.main-image {
  font-size: 200px;
  text-align: center;
  padding: 40px;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  border-radius: 16px;
}

/* 商品信息区域 */
.product-info-section {
  flex: 1.2;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 促销标签 */
.promo-tags {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

/* 商品名称 */
.product-name {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
  margin: 0;
}

/* 商品描述 */
.product-desc {
  font-size: 15px;
  color: #606266;
  line-height: 1.6;
  margin: 0;
}

/* 价格区域 */
.price-section {
  display: flex;
  align-items: baseline;
  gap: 12px;
  flex-wrap: wrap;
}

.original-price {
  font-size: 18px;
  color: #909399;
  text-decoration: line-through;
}

.current-price {
  font-size: 36px;
  font-weight: bold;
  color: #f56c6c;
}

.discount-badge {
  padding: 4px 10px;
  background: #fff7e6;
  color: #e6a23c;
  border-radius: 4px;
  font-size: 13px;
  font-weight: 500;
}

/* 商品属性 */
.product-attrs {
  display: flex;
  gap: 24px;
  flex-wrap: wrap;
  padding-top: 10px;
}

.attr-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.attr-label {
  font-size: 14px;
  color: #909399;
}

.attr-value {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
}

.attr-value.low-stock {
  color: #f56c6c;
}

/* 操作按钮 */
.action-buttons {
  display: flex;
  gap: 16px;
  margin-top: auto;
}

.btn {
  flex: 1;
  padding: 16px 24px;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-primary {
  background: linear-gradient(135deg, #ff6b6b, #ee5a24);
  color: white;
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 107, 107, 0.4);
}

.btn-secondary {
  background: #f5f7fa;
  color: #303133;
  border: 1px solid #dcdfe6;
}

.btn-secondary:hover {
  background: #eef2f7;
}

/* 响应式布局 */
@media (max-width: 768px) {
  .product-detail {
    flex-direction: column;
  }
  
  .main-image {
    font-size: 120px;
    padding: 20px;
  }
  
  .product-name {
    font-size: 22px;
  }
  
  .current-price {
    font-size: 28px;
  }
}
</style>
