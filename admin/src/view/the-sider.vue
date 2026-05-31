<template>
  <a-layout-sider width="200" style="background: #fff">
    <a-menu
        v-model:selectedKeys="selectedKeys"
        v-model:openKeys="openKeys"
        mode="inline"
        :style="{ height: '100%', borderRight: 0 }"
    >
      <a-menu-item key="/home/welcome">
        <router-link to="/home/welcome">
          <CoffeeOutlined />
          <span>欢迎使用</span>
        </router-link>
      </a-menu-item>
      <a-menu-item key="/home/filetrans">
        <router-link to="/home/filetrans">
          <VideoCameraOutlined />
          <span>语音识别</span>
        </router-link>
      </a-menu-item>
      <a-menu-item key="/home/member">
        <router-link to="/home/member">
          <UserOutlined />
          <span>会员管理</span>
        </router-link>
      </a-menu-item>
      <a-menu-item key="/home/order">
        <router-link to="/home/order">
          <ShoppingCartOutlined />
          <span>订单管理</span>
        </router-link>
      </a-menu-item>
      <a-menu-item key="/home/help">
        <router-link to="/home/help">
          <QuestionCircleOutlined />
          <span>帮助文档</span>
        </router-link>
      </a-menu-item>
    </a-menu>
  </a-layout-sider>
</template>

<script setup>
import { ref, watch } from 'vue';
import {useRouter} from "vue-router";
import { CoffeeOutlined, QuestionCircleOutlined, VideoCameraOutlined, UserOutlined, ShoppingCartOutlined } from '@ant-design/icons-vue';

const selectedKeys = ref(['/home/filetrans']);
const openKeys = ref(['sub1']);
const router = useRouter();

watch(() => router.currentRoute.value.path, (newValue, oldValue) => {
  console.log('watch', newValue, oldValue);
  selectedKeys.value=[];
  selectedKeys.value.push(newValue);
}, {immediate:true})
</script>
