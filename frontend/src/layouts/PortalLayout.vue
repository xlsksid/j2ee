<template>
  <div class="portal-shell">
    <header class="topbar">
      <div class="brand" @click="$router.push('/')">个人博客系统</div>
      <nav class="nav">
        <RouterLink to="/posts">文章</RouterLink>
        <RouterLink to="/categories">分类</RouterLink>
        <RouterLink to="/tags">标签</RouterLink>
        <RouterLink to="/search">搜索</RouterLink>
        <RouterLink v-if="auth.isLoggedIn" to="/profile">个人中心</RouterLink>
        <RouterLink v-if="auth.isAdmin" to="/admin">后台</RouterLink>
        <RouterLink v-if="!auth.isLoggedIn" to="/login">登录</RouterLink>
        <el-button v-else size="small" @click="onLogout">退出</el-button>
      </nav>
    </header>
    <main class="portal-main">
      <RouterView />
    </main>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router';
import { useAuthStore } from '@/stores/auth';
import { authApi } from '@/api/auth';

const auth = useAuthStore();
const router = useRouter();

const onLogout = async () => {
  try {
    await authApi.logout();
  } finally {
    auth.logout();
    router.push('/login');
  }
};
</script>

<style scoped>
.portal-shell {
  min-height: 100vh;
  background: linear-gradient(180deg, #0f172a 0%, #111827 260px, #f8fafc 260px);
}
.topbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 18px 32px;
  color: #fff;
}
.brand { cursor: pointer; font-weight: 800; letter-spacing: 0.08em; }
.nav { display: flex; gap: 16px; align-items: center; flex-wrap: wrap; }
.nav :deep(a) { color: rgba(255,255,255,.88); text-decoration: none; }
.nav :deep(a.router-link-active) { color: #fbbf24; }
.portal-main { padding: 24px; max-width: 1280px; margin: 0 auto; }
</style>
