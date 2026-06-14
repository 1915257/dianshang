<template>
  <div class="promo-tag" :class="[promoType, { 'is-active': isActive }]">
    <span class="promo-icon">{{ promoIcon }}</span>
    <span class="promo-text">{{ promoText }}</span>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'

// 促销类型定义
export type PromoType = 'discount' | 'flash' | 'coupon' | 'bundle' | 'new'

// 促销信息接口
export interface PromoInfo {
  type: PromoType
  value: string
  description?: string
}

// 接收父组件传递的促销信息
const props = defineProps<{
  promoInfo: PromoInfo
}>()

// 是否激活状态（促销进行中）
const isActive = computed(() => true)

// 根据促销类型获取图标
const promoIcon = computed(() => {
  const iconMap: Record<PromoType, string> = {
    discount: '🔥',
    flash: '⚡',
    coupon: '🎟️',
    bundle: '🎁',
    new: '✨'
  }
  return iconMap[props.promoInfo.type] || '🎯'
})

// 根据促销类型获取显示文本
const promoText = computed(() => {
  const { type, value, description } = props.promoInfo
  
  const typeLabels: Record<PromoType, string> = {
    discount: '限时折扣',
    flash: '秒杀',
    coupon: '优惠券',
    bundle: '套餐优惠',
    new: '新品'
  }
  
  const baseText = typeLabels[type] || '促销'
  
  if (value) {
    return `${baseText} ${value}`
  }
  
  if (description) {
    return `${baseText} ${description}`
  }
  
  return baseText
})
</script>

<style scoped>
.promo-tag {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 14px;
  font-weight: 500;
  color: white;
  white-space: nowrap;
  transition: all 0.3s ease;
}

.promo-tag.is-active {
  animation: pulse 2s infinite;
}

.promo-icon {
  font-size: 14px;
}

.promo-text {
  font-size: 13px;
}

/* 不同促销类型的样式 */
.promo-tag.discount {
  background: linear-gradient(135deg, #ff6b6b, #ee5a24);
}

.promo-tag.flash {
  background: linear-gradient(135deg, #ff4757, #c0392b);
  animation: flash 1s infinite;
}

.promo-tag.coupon {
  background: linear-gradient(135deg, #a29bfe, #6c5ce7);
}

.promo-tag.bundle {
  background: linear-gradient(135deg, #00b894, #00cec9);
}

.promo-tag.new {
  background: linear-gradient(135deg, #fd79a8, #e84393);
}

/* 动画效果 */
@keyframes pulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.02);
  }
}

@keyframes flash {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.7;
  }
}
</style>
