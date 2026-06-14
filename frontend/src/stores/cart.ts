import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { Product, CartItem } from '../types'

export const useCartStore = defineStore('cart', () => {
  // 购物车商品列表
  const items = ref<CartItem[]>([])

  // 计算属性：购物车商品总数量
  const totalItems = computed(() => {
    return items.value.reduce((total, item) => total + item.quantity, 0)
  })

  // 计算属性：购物车总价
  const totalPrice = computed(() => {
    return items.value.reduce((total, item) => total + item.price * item.quantity, 0)
  })

  // 添加商品到购物车
  function addItem(product: Product) {
    const existingItem = items.value.find(item => item.id === product.id)
    
    if (existingItem) {
      // 如果商品已存在，增加数量
      if (existingItem.quantity < product.stock) {
        existingItem.quantity++
      } else {
        alert('商品库存不足')
        return false
      }
    } else {
      // 如果商品不存在，添加新商品
      items.value.push({
        ...product,
        quantity: 1
      })
    }
    
    saveToLocalStorage()
    return true
  }

  // 从购物车移除商品
  function removeItem(productId: number) {
    const index = items.value.findIndex(item => item.id === productId)
    if (index > -1) {
      items.value.splice(index, 1)
      saveToLocalStorage()
    }
  }

  // 更新商品数量
  function updateQuantity(productId: number, quantity: number) {
    const item = items.value.find(item => item.id === productId)
    if (item) {
      if (quantity <= 0) {
        removeItem(productId)
      } else {
        item.quantity = quantity
        saveToLocalStorage()
      }
    }
  }

  // 增加商品数量
  function increaseQuantity(productId: number) {
    const item = items.value.find(item => item.id === productId)
    if (item) {
      item.quantity++
      saveToLocalStorage()
    }
  }

  // 减少商品数量
  function decreaseQuantity(productId: number) {
    const item = items.value.find(item => item.id === productId)
    if (item) {
      if (item.quantity > 1) {
        item.quantity--
        saveToLocalStorage()
      } else {
        removeItem(productId)
      }
    }
  }

  // 清空购物车
  function clearCart() {
    items.value = []
    saveToLocalStorage()
  }

  // 保存到本地存储
  function saveToLocalStorage() {
    localStorage.setItem('cart', JSON.stringify(items.value))
  }

  // 从本地存储加载
  function loadFromLocalStorage() {
    const savedCart = localStorage.getItem('cart')
    if (savedCart) {
      try {
        items.value = JSON.parse(savedCart)
      } catch (e) {
        console.error('Failed to load cart from localStorage:', e)
        items.value = []
      }
    }
  }

  // 初始化时加载购物车数据
  loadFromLocalStorage()

  return {
    items,
    totalItems,
    totalPrice,
    addItem,
    removeItem,
    updateQuantity,
    increaseQuantity,
    decreaseQuantity,
    clearCart
  }
})