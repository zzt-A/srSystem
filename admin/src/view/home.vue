<template>
  <a-layout>
    <the-header></the-header>
    <a-layout>
      <the-sider></the-sider>
      <a-layout :style="{ background: '#fff', padding: '24px', margin: 0, minHeight: '280px' }">
        <router-view></router-view>
      </a-layout>
    </a-layout>
  </a-layout>
</template>
<script setup>
import TheHeader from './the-header.vue';
import TheSider from './the-sider.vue';
</script>
<style scoped>
.logo {
  float: left;
  width: 120px;
  height: 31px;
  margin: 16px 24px 16px 0;
  background: rgba(255, 255, 255, 0.3);
}

.ant-row-rtl  .logo {
  float: right;
  margin: 16px 0 16px 24px;
}

.site-layout-background {
  background: #fff;
}
</style>
