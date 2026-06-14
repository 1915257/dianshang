<template>
  <div class="countdown-timer">
    <div class="countdown-label">
      <span class="label-icon">⏰</span>
      <span class="label-text">{{ label }}</span>
    </div>
    <div class="countdown-display">
      <div class="time-block">
        <div class="time-value">{{ hours }}</div>
        <div class="time-unit">时</div>
      </div>
      <span class="time-separator">:</span>
      <div class="time-block">
        <div class="time-value">{{ minutes }}</div>
        <div class="time-unit">分</div>
      </div>
      <span class="time-separator">:</span>
      <div class="time-block">
        <div class="time-value">{{ seconds }}</div>
        <div class="time-unit">秒</div>
      </div>
    </div>
    <div v-if="showProgress" class="countdown-progress">
      <div class="progress-bar" :style="{ width: progressPercent + '%' }"></div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'

// 倒计时配置接口
export interface CountdownConfig {
  endTime: number // 结束时间戳（毫秒）
  label?: string // 显示标签
  showProgress?: boolean // 是否显示进度条
}

// 接收父组件传递的配置
const props = defineProps<{
  countdown: CountdownConfig
}>()

// 剩余时间（秒）
const remainingSeconds = ref(0)

// 定时器ID
let timer: number | null = null

// 计算小时
const hours = computed(() => {
  return String(Math.floor(remainingSeconds.value / 3600)).padStart(2, '0')
})

// 计算分钟
const minutes = computed(() => {
  return String(Math.floor((remainingSeconds.value % 3600) / 60)).padStart(2, '0')
})

// 计算秒
const seconds = computed(() => {
  return String(remainingSeconds.value % 60).padStart(2, '0')
})

// 显示标签
const label = computed(() => {
  return props.countdown.label || '距结束'
})

// 是否显示进度条
const showProgress = computed(() => {
  return props.countdown.showProgress !== false
})

// 计算进度百分比
const progressPercent = computed(() => {
  // 需要知道总时长才能计算进度
  // 这里简单返回一个固定值，实际应用中需要传入开始时间
  return Math.max(0, (remainingSeconds.value / 3600) * 100)
})

// 更新剩余时间
function updateRemainingTime() {
  const now = Date.now()
  const diff = Math.max(0, props.countdown.endTime - now)
  remainingSeconds.value = Math.floor(diff / 1000)
  
  // 如果倒计时结束，清除定时器
  if (remainingSeconds.value <= 0) {
    if (timer) {
      clearInterval(timer)
      timer = null
    }
  }
}

// 组件挂载时启动定时器
onMounted(() => {
  updateRemainingTime()
  timer = window.setInterval(updateRemainingTime, 1000)
})

// 组件卸载时清除定时器
onUnmounted(() => {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
})

// 监听倒计时配置变化
watch(() => props.countdown.endTime, () => {
  updateRemainingTime()
})
</script>

<style scoped>
.countdown-timer {
  background: linear-gradient(135deg, #2c3e50, #34495e);
  border-radius: 12px;
  padding: 16px 20px;
  color: white;
  text-align: center;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
}

.countdown-label {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin-bottom: 12px;
}

.label-icon {
  font-size: 18px;
}

.label-text {
  font-size: 14px;
  font-weight: 500;
  color: #ecf0f1;
}

.countdown-display {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.time-block {
  display: flex;
  flex-direction: column;
  align-items: center;
  background: rgba(255, 255, 255, 0.15);
  border-radius: 8px;
  padding: 10px 15px;
  min-width: 60px;
}

.time-value {
  font-size: 28px;
  font-weight: bold;
  font-family: 'Courier New', monospace;
  color: #f39c12;
  text-shadow: 0 0 10px rgba(243, 156, 18, 0.5);
}

.time-unit {
  font-size: 12px;
  color: #bdc3c7;
  margin-top: 4px;
}

.time-separator {
  font-size: 24px;
  font-weight: bold;
  color: #f39c12;
  animation: blink 1s infinite;
}

.countdown-progress {
  margin-top: 12px;
  height: 4px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 2px;
  overflow: hidden;
}

.progress-bar {
  height: 100%;
  background: linear-gradient(90deg, #f39c12, #e74c3c);
  border-radius: 2px;
  transition: width 1s linear;
}

@keyframes blink {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.3;
  }
}
</style>
