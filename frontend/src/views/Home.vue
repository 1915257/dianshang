<template>
  <div class="home">
    <h1>欢迎来到电商平台</h1>
    <p>这是一个现代化的电商平台，提供优质的购物体验。</p>
    <div class="features">
      <div class="feature-card">
        <h3>🛒 便捷购物</h3>
        <p>轻松浏览和购买商品</p>
      </div>
      <div class="feature-card">
        <h3>🚚 快速配送</h3>
        <p>全国范围内快速送达</p>
      </div>
      <div class="feature-card">
        <h3>💯 品质保证</h3>
        <p>所有商品品质有保障</p>
      </div>
    </div>
    <router-link to="/products" class="btn btn-primary">开始购物</router-link>
  </div>
</template>

<script setup lang="ts">
</script>

<style scoped>
.home {
  text-align: center;
  padding: 40px 20px;
}

.home h1 {
  font-size: 36px;
  color: #303133;
  margin-bottom: 20px;
}

.home p {
  font-size: 18px;
  color: #606266;
  margin-bottom: 40px;
}

.features {
  display: flex;
  justify-content: center;
  gap: 30px;
  margin-bottom: 40px;
  flex-wrap: wrap;
}

.feature-card {
  background: #f5f7fa;
  padding: 30px;
  border-radius: 8px;
  width: 250px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.feature-card h3 {
  font-size: 20px;
  margin-bottom: 10px;
  color: #409eff;
}

.feature-card p {
  font-size: 14px;
  color: #909399;
  margin: 0;
}
</style>