<template>
  <div class="site-shell">
    <header class="topbar">
      <div class="brand" @click="$router.push('/')">
        <span class="brand-mark">B</span>
        <div>
          <div class="brand-title">个人博客系统</div>
          <div class="brand-subtitle">Vue3 + Spring Boot 课程设计</div>
        </div>
      </div>
      <nav class="nav-links">
        <RouterLink to="/posts">文章</RouterLink>
        <RouterLink to="/search">搜索</RouterLink>
        <RouterLink to="/profile">个人中心</RouterLink>
        <RouterLink to="/admin/dashboard">后台</RouterLink>
      </nav>
      <div class="nav-actions">
        <template v-if="auth.user">
          <el-avatar :src="auth.user.avatarUrl" :size="32">{{ auth.user.nickname?.slice(0, 1) || auth.user.username.slice(0, 1) }}</el-avatar>
          <span class="nickname">{{ auth.user.nickname || auth.user.username }}</span>
          <el-button text @click="logout">退出</el-button>
        </template>
        <template v-else>
          <el-button text @click="$router.push('/login')">登录</el-button>
          <el-button type="primary" @click="$router.push('/register')">注册</el-button>
        </template>
      </div>
    </header>
    <main class="main-content">
      <RouterView />
    </main>
    <footer class="footer">个人博客系统 · 可用于课程设计答辩演示</footer>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router';
import { useAuthStore } from '@/stores/auth';

const router = useRouter();
const auth = useAuthStore();

function logout() {
  auth.logout();
  router.push('/login');
}
</script>

<style scoped>
.site-shell {
  min-height: 100vh;
  background:
    radial-gradient(circle at top left, rgba(255, 178, 102, 0.28), transparent 30%),
    radial-gradient(circle at top right, rgba(66, 133, 244, 0.16), transparent 26%),
    linear-gradient(180deg, #0f172a 0%, #111827 18%, #f7f3eb 18%, #f7f3eb 100%);
}
.topbar {
  height: 72px;
  padding: 0 28px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: #f8fafc;
}
.brand {
  display: flex;
  align-items: center;
  gap: 14px;
  cursor: pointer;
}
.brand-mark {
  width: 44px;
  height: 44px;
  display: grid;
  place-items: center;
  border-radius: 14px;
  background: linear-gradient(135deg, #ff9f1c, #fb5607);
  color: #fff;
  font-weight: 800;
  box-shadow: 0 18px 40px rgba(251, 86, 7, 0.34);
}
.brand-title {
  font-size: 18px;
  font-weight: 700;
}
.brand-subtitle {
  font-size: 12px;
  color: rgba(248, 250, 252, 0.68);
}
.nav-links {
  display: flex;
  gap: 20px;
}
.nav-links a {
  color: rgba(248, 250, 252, 0.86);
  text-decoration: none;
}
.nav-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}
.nickname {
  color: #e2e8f0;
}
.main-content {
  min-height: calc(100vh - 132px);
  padding: 28px;
}
.footer {
  padding: 18px 28px 24px;
  color: rgba(15, 23, 42, 0.62);
  text-align: center;
}
@media (max-width: 960px) {
  .topbar {
    height: auto;
    padding: 16px;
    gap: 12px;
    flex-wrap: wrap;
  }
  .nav-links {
    flex-wrap: wrap;
  }
}
</style>
