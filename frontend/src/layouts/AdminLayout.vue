<template>
  <div class="admin-shell">
    <aside class="sidebar">
      <div class="admin-brand" @click="backHome">
        <div class="logo">A</div>
        <div>
          <div class="title">管理后台</div>
          <div class="sub">Blog Admin Console</div>
        </div>
      </div>
      <el-menu router :default-active="$route.path" class="menu" background-color="transparent" text-color="#dbe4ff" active-text-color="#ffffff">
        <el-menu-item index="/admin/dashboard">仪表盘</el-menu-item>
        <el-menu-item index="/admin/posts">文章管理</el-menu-item>
        <el-menu-item index="/admin/categories">分类管理</el-menu-item>
        <el-menu-item index="/admin/tags">标签管理</el-menu-item>
        <el-menu-item index="/admin/comments">评论管理</el-menu-item>
        <el-menu-item index="/admin/users">用户管理</el-menu-item>
      </el-menu>
    </aside>
    <section class="workspace">
      <header class="workspace-header">
        <div class="breadcrumb">后台管理</div>
        <div class="header-right">
          <span>{{ auth.user?.nickname || auth.user?.username }}</span>
          <el-button size="small" @click="backHome">返回门户</el-button>
          <el-button size="small" type="danger" plain @click="onLogout">退出登录</el-button>
        </div>
      </header>
      <div class="workspace-body">
        <RouterView />
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router';
import { authApi } from '@/api/auth';
import { useAuthStore } from '@/stores/auth';

const router = useRouter();
const auth = useAuthStore();

async function onLogout() {
  try {
    await authApi.logout();
  } finally {
    auth.logout();
    router.push('/login');
  }
}

function backHome() {
  router.push('/');
}
</script>

<style scoped>
.admin-shell { display: flex; min-height: 100vh; background: #f3f4f6; }
.sidebar {
  width: 240px;
  background: #0f172a;
  color: #fff;
  padding: 24px 18px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.title { font-size: 20px; font-weight: 800; margin-bottom: 12px; }
.admin-brand { display: flex; align-items: center; gap: 12px; cursor: pointer; }
.logo {
  width: 44px;
  height: 44px;
  border-radius: 14px;
  background: linear-gradient(135deg, #22c55e, #14b8a6);
  display: grid;
  place-items: center;
  font-weight: 800;
}
.sub { color: rgba(219, 228, 255, 0.65); font-size: 12px; }
.sidebar :deep(a) { color: rgba(255,255,255,.82); text-decoration: none; padding: 10px 12px; border-radius: 10px; }
.sidebar :deep(a.router-link-active) { background: rgba(255,255,255,.12); color: #fbbf24; }
.menu { border-right: none; }
.workspace { flex: 1; padding: 18px; }
.workspace-header {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  margin-bottom: 18px;
  border-radius: 18px;
  background: rgba(15, 23, 42, 0.08);
}
.breadcrumb { font-size: 18px; font-weight: 700; color: #0f172a; }
.header-right { display: flex; align-items: center; gap: 10px; }
.workspace-body {
  min-height: calc(100vh - 120px);
  border-radius: 20px;
  background: #ffffff;
  color: #0f172a;
  padding: 20px;
}
@media (max-width: 960px) {
  .admin-shell { flex-direction: column; }
  .sidebar { width: auto; }
}
</style>
