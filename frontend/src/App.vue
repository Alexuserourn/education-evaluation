<template>
  <div id="app">
    <el-container>
      <el-header>
        <div class="header">
          <span>工程教育评估平台</span>
          <!-- 登出按钮 -->
          <el-button
              type="text"
              class="logout-button"
              :icon="LogoutIcon"
              @click="logout"
          >
            登出
          </el-button>
        </div>
      </el-header>
      <el-main>
        <router-view />  <!-- 路由组件渲染位置 -->
      </el-main>
      <el-footer class="footer">
        © 2025 工程教育评估平台
      </el-footer>
    </el-container>
  </div>
</template>

<script>
import { useRouter } from 'vue-router';
import { ArrowRight } from '@element-plus/icons-vue';  // 导入箭头右图标

export default {
  name: 'App',
  setup() {
    const router = useRouter();
    const LogoutIcon = ArrowRight;  // 使用绑定的箭头右图标

    // 登出功能：清除用户信息并跳转到登录页面
    const logout = () => {
      // 清除本地存储的用户信息
      localStorage.removeItem('studentId');  // 使用 localStorage 来保存用户信息

      // 跳转到登录页面
      router.push({ name: 'Login' });
    };

    return {
      logout,
      LogoutIcon,
    };
  }
};
</script>

<style>
#app {
  font-family: 'Arial', sans-serif;
  height: 100%;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 24px;
  font-weight: bold;
  line-height: 60px;
  color: white;
  background-color: #42b983;
  padding: 0 20px;
}

.footer {
  text-align: center;
  background-color: #f1f1f1;
  padding: 10px;
}


el-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
}
</style>
