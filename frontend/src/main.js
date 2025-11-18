import { createApp } from 'vue';
import App from './App.vue';
import axios from 'axios';
import router from './router';  // 引入路由配置
import ElementPlus from 'element-plus';  // 引入 Element Plus
import 'element-plus/dist/index.css';  // 引入 Element Plus 样式
import store from './store';  // 引入 Vuex store

// 设置 axios 默认的基础 URL
axios.defaults.baseURL = 'http://localhost:8080'; // 后端接口地址

// 创建 Vue 应用
createApp(App)
    .use(router)  // 注册路由
    .use(ElementPlus)  // 注册 Element Plus
    .use(store)  // 注册 Vuex
    .mount('#app');
