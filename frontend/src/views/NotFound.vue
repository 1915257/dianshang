<template>
  <div class="not-found">
    <div class="error-code">404</div>
    <h1>页面未找到</h1>
    <p>抱歉，您访问的页面不存在或已被移除。</p>
    <div class="actions">
      <router-link to="/" class="btn btn-primary">返回首页</router-link>
      <router-link to="/products" class="btn btn-success">浏览商品</router-link>
    </div>
  </div>
</template>

<script setup lang="ts">
</script>

<style scoped>
.not-found {
  text-align: center;
  padding: 80px 20px;
}

.error-code {
  font-size: 120px;
  font-weight: bold;
  color: #409eff;
  line-height: 1;
  margin-bottom: 20px;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.1);
}

.not-found h1 {
  font-size: 32px;
  color: #303133;
  margin-bottom: 15px;
}

.not-found p {
  font-size: 16px;
  color: #909399;
  margin-bottom: 30px;
}

.actions {
  display: flex;
  gap: 15px;
  justify-content: center;
}
</style>