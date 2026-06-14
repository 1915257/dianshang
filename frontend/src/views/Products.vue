<template>
  <div class="products">
    <h1>商品列表</h1>
    
    <!-- 筛选工具栏 -->
    <div class="filter-bar">
      <div class="filter-group">
        <label>商品分类：</label>
        <select v-model="selectedCategory" @change="handleCategoryChange">
          <option value="">全部</option>
          <option v-for="cat in categories" :key="cat" :value="cat">{{ cat }}</option>
        </select>
      </div>
      
      <div class="filter-group">
        <button 
          class="btn btn-outline" 
          @click="currentPage = 1; loadProducts()"
        >
          刷新
        </button>
      </div>
    </div>
    
    <!-- 加载状态 -->
    <div v-if="loading" class="loading">
      <span>加载中...</span>
    </div>
    
    <!-- 错误提示 -->
    <div v-if="error" class="error">
      {{ error }}
    </div>
    
    <!-- 商品网格 -->
    <div v-if="!loading && !error" class="product-grid">
      <div v-for="product in products" :key="product.id" class="product-card">
        <div class="product-image">{{ getProductEmoji(product.category) }}</div>
        <h3>{{ product.name }}</h3>
        <p class="product-desc">{{ product.description || '暂无描述' }}</p>
        <div class="product-category" v-if="product.category">
          {{ product.category }}
        </div>
        <div class="product-price">¥{{ formatPrice(product.price) }}</div>
        <div class="product-stock">库存: {{ product.stock }}</div>
        <button 
          class="btn btn-primary" 
          @click="addToCart(product)"
          :disabled="product.stock <= 0"
        >
          {{ product.stock > 0 ? '加入购物车' : '已售罄' }}
        </button>
      </div>
      
      <!-- 空状态 -->
      <div v-if="products.length === 0" class="empty-state">
        <p>暂无商品</p>
      </div>
    </div>
    
    <!-- 分页组件 -->
    <div v-if="!loading && !error && pageInfo.total > 0" class="pagination">
      <div class="pagination-info">
        共 {{ pageInfo.total }} 条记录，当前第 {{ currentPage }} / {{ pageInfo.pages }} 页
      </div>
      <div class="pagination-controls">
        <button 
          class="btn btn-outline btn-sm" 
          @click="goToPage(1)"
          :disabled="currentPage === 1"
        >
          首页
        </button>
        <button 
          class="btn btn-outline btn-sm" 
          @click="goToPage(currentPage - 1)"
          :disabled="currentPage === 1"
        >
          上一页
        </button>
        
        <!-- 页码按钮 -->
        <button 
          v-for="page in visiblePages" 
          :key="page"
          class="btn btn-sm"
          :class="{ 'btn-primary': page === currentPage, 'btn-outline': page !== currentPage }"
          @click="goToPage(page)"
        >
          {{ page }}
        </button>
        
        <button 
          class="btn btn-outline btn-sm" 
          @click="goToPage(currentPage + 1)"
          :disabled="currentPage === pageInfo.pages"
        >
          下一页
        </button>
        <button 
          class="btn btn-outline btn-sm" 
          @click="goToPage(pageInfo.pages)"
          :disabled="currentPage === pageInfo.pages"
        >
          末页
        </button>
      </div>
      
      <div class="page-size-selector">
        <label>每页显示：</label>
        <select v-model="pageSize" @change="handlePageSizeChange">
          <option :value="5">5条</option>
          <option :value="10">10条</option>
          <option :value="20">20条</option>
        </select>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { useCartStore } from '../stores/cart'
import { getProductsByCategory } from '../api/product'
import type { Product, PageInfo } from '../types'

// 初始化store
const cartStore = useCartStore()

// 状态变量
const products = ref<Product[]>([])
const loading = ref(false)
const error = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const selectedCategory = ref('')
const categories = ref<string[]>(['手机', '电脑', '数码', '服饰', '食品', '图书'])

// 分页信息
const pageInfo = ref<PageInfo>({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  pages: 0
})

// 计算可见的页码
const visiblePages = computed(() => {
  const pages: number[] = []
  const total = pageInfo.value.pages
  const current = currentPage.value
  
  if (total <= 5) {
    // 总页数小于等于5，显示所有页码
    for (let i = 1; i <= total; i++) {
      pages.push(i)
    }
  } else {
    // 总页数大于5，显示当前页附近的页码
    let start = Math.max(1, current - 2)
    let end = Math.min(total, start + 4)
    
    if (end - start < 4) {
      start = Math.max(1, end - 4)
    }
    
    for (let i = start; i <= end; i++) {
      pages.push(i)
    }
  }
  
  return pages
})

/**
 * 加载商品列表
 */
async function loadProducts() {
  try {
    loading.value = true
    error.value = ''
    
    console.log(`📦 [Products] 加载商品，第${currentPage.value}页，每页${pageSize.value}条`)
    
    // 先尝试调用API
    const response = await getProductsByCategory(
      selectedCategory.value,
      currentPage.value,
      pageSize.value
    )
    
    // 检查API返回是否成功且有数据
    if (response.code === 200 && response.data && response.data.length > 0) {
      products.value = response.data
      pageInfo.value = response.pageInfo || {
        pageNum: currentPage.value,
        pageSize: pageSize.value,
        total: response.data.length,
        pages: 1
      }
      
      console.log(`📦 [Products] API加载成功，共${pageInfo.value.total}条，${pageInfo.value.pages}页`)
    } else {
      // API返回空数据，使用Mock数据
      console.log(`📦 [Products] API返回空数据，使用Mock数据`)
      products.value = getMockProducts()
      pageInfo.value = {
        pageNum: 1,
        pageSize: pageSize.value,
        total: getMockProducts().length,
        pages: 1
      }
    }
  } catch (err: any) {
    // API调用失败，使用Mock数据
    console.error('❌ [Products] API调用失败，使用Mock数据:', err)
    products.value = getMockProducts()
    pageInfo.value = {
      pageNum: 1,
      pageSize: pageSize.value,
      total: getMockProducts().length,
      pages: 1
    }
  } finally {
    loading.value = false
  }
}

/**
 * 获取Mock数据（当API不可用时）
 */
function getMockProducts(): Product[] {
  const mockData = [
    { id: 1, name: 'iPhone 15', description: '苹果最新款手机', price: 5999, stock: 100, category: '手机', emoji: '📱' },
    { id: 2, name: 'MacBook Pro', description: '苹果笔记本电脑', price: 12999, stock: 50, category: '电脑', emoji: '💻' },
    { id: 3, name: 'AirPods Pro', description: '降噪无线耳机', price: 1899, stock: 200, category: '数码', emoji: '🎧' },
    { id: 4, name: 'iPad Air', description: '轻薄平板电脑', price: 4599, stock: 80, category: '电脑', emoji: '📲' },
    { id: 5, name: 'Apple Watch', description: '智能运动手表', price: 2999, stock: 150, category: '数码', emoji: '⌚' },
    { id: 6, name: '机械键盘', description: '青轴手感键盘', price: 399, stock: 300, category: '数码', emoji: '⌨️' },
    { id: 7, name: '无线鼠标', description: '人体工学鼠标', price: 199, stock: 250, category: '数码', emoji: '🖱️' },
    { id: 8, name: '运动T恤', description: '透气运动衫', price: 129, stock: 500, category: '服饰', emoji: '👕' },
    { id: 9, name: '运动鞋', description: '轻便跑步鞋', price: 459, stock: 200, category: '服饰', emoji: '👟' },
    { id: 10, name: '零食大礼包', description: '多种零食组合', price: 89, stock: 1000, category: '食品', emoji: '🍪' }
  ]
  
  // 根据分类筛选
  if (selectedCategory.value) {
    return mockData.filter(p => p.category === selectedCategory.value)
  }
  
  return mockData
}

/**
 * 分类改变事件
 */
function handleCategoryChange() {
  currentPage.value = 1
  loadProducts()
}

/**
 * 页面大小改变事件
 */
function handlePageSizeChange() {
  currentPage.value = 1
  loadProducts()
}

/**
 * 跳转到指定页
 */
function goToPage(page: number) {
  if (page < 1 || page > pageInfo.value.pages || page === currentPage.value) {
    return
  }
  currentPage.value = page
  loadProducts()
}

/**
 * 添加到购物车
 */
function addToCart(product: Product) {
  cartStore.addItem(product)
  alert(`${product.name} 已添加到购物车！`)
}

/**
 * 根据分类获取emoji
 */
function getProductEmoji(category?: string): string {
  const emojiMap: Record<string, string> = {
    '手机': '📱',
    '电脑': '💻',
    '数码': '📷',
    '服饰': '👕',
    '食品': '🍪',
    '图书': '📚'
  }
  return emojiMap[category || ''] || '📦'
}

/**
 * 格式化价格
 */
function formatPrice(price: number): string {
  return price.toFixed(2)
}

// 组件挂载时加载数据
onMounted(() => {
  loadProducts()
})
</script>

<style scoped>
.products {
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;
}

.products h1 {
  text-align: center;
  margin-bottom: 30px;
  color: #303133;
}

/* 筛选工具栏 */
.filter-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding: 15px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.filter-group {
  display: flex;
  align-items: center;
  gap: 10px;
}

.filter-group label {
  font-weight: 500;
  color: #606266;
}

.filter-group select {
  padding: 8px 12px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  font-size: 14px;
  min-width: 120px;
}

.filter-group select:focus {
  outline: none;
  border-color: #409eff;
}

/* 加载状态 */
.loading {
  text-align: center;
  padding: 40px;
  color: #409eff;
  font-size: 16px;
}

/* 错误提示 */
.error {
  text-align: center;
  padding: 20px;
  margin-bottom: 20px;
  background: #fef0f0;
  border: 1px solid #fde2e2;
  border-radius: 4px;
  color: #f56c6c;
}

/* 商品网格 */
.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.product-card {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  text-align: center;
  transition: transform 0.3s, box-shadow 0.3s;
}

.product-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
}

.product-image {
  font-size: 60px;
  margin-bottom: 15px;
}

.product-card h3 {
  font-size: 18px;
  color: #303133;
  margin-bottom: 10px;
}

.product-desc {
  font-size: 14px;
  color: #909399;
  margin-bottom: 10px;
  min-height: 40px;
}

.product-category {
  display: inline-block;
  padding: 4px 12px;
  background: #ecf5ff;
  color: #409eff;
  border-radius: 12px;
  font-size: 12px;
  margin-bottom: 10px;
}

.product-price {
  font-size: 24px;
  font-weight: bold;
  color: #f56c6c;
  margin-bottom: 5px;
}

.product-stock {
  font-size: 14px;
  color: #909399;
  margin-bottom: 15px;
}

.product-card button {
  width: 100%;
}

.product-card button:disabled {
  background-color: #c0c4cc;
  cursor: not-allowed;
}

/* 空状态 */
.empty-state {
  grid-column: 1 / -1;
  text-align: center;
  padding: 60px 20px;
  color: #909399;
}

/* 分页组件 */
.pagination {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 15px;
  padding: 20px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.pagination-info {
  font-size: 14px;
  color: #606266;
}

.pagination-controls {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  justify-content: center;
}

.page-size-selector {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 10px;
}

.page-size-selector select {
  padding: 6px 10px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
}

/* 按钮样式 */
.btn {
  padding: 10px 20px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
}

.btn-outline {
  background: white;
  border: 1px solid #dcdfe6;
  color: #606266;
}

.btn-outline:hover {
  border-color: #409eff;
  color: #409eff;
}

.btn-outline:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn-primary {
  background: #409eff;
  color: white;
}

.btn-primary:hover {
  background: #66b1ff;
}

.btn-sm {
  padding: 6px 12px;
  font-size: 13px;
  min-width: 40px;
}
</style>
