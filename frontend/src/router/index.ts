import { createRouter, createWebHistory, type RouteLocationNormalized } from 'vue-router';
import PortalLayout from '@/layouts/PortalLayout.vue';
import AdminLayout from '@/layouts/AdminLayout.vue';
import { useAuthStore } from '@/stores/auth';

const routes = [
  {
    path: '/',
    component: PortalLayout,
    children: [
      { path: '', name: 'home', component: () => import('@/pages/public/HomePage.vue') },
      { path: 'posts', name: 'posts', component: () => import('@/pages/public/PostListPage.vue') },
      { path: 'post/:id', name: 'post-detail', component: () => import('@/pages/public/PostDetailPage.vue') },
      { path: 'categories', name: 'categories', component: () => import('@/pages/public/CategoryPage.vue') },
      { path: 'categories/:id', name: 'category-detail', component: () => import('@/pages/public/CategoryPage.vue') },
      { path: 'tags', name: 'tags', component: () => import('@/pages/public/TagPage.vue') },
      { path: 'tags/:id', name: 'tag-detail', component: () => import('@/pages/public/TagPage.vue') },
      { path: 'search', name: 'search', component: () => import('@/pages/public/SearchPage.vue') },
      { path: 'login', name: 'login', component: () => import('@/pages/public/LoginPage.vue') },
      { path: 'register', name: 'register', component: () => import('@/pages/public/RegisterPage.vue') },
      { path: 'profile', name: 'profile', component: () => import('@/pages/public/ProfilePage.vue'), meta: { requiresAuth: true } },
    ],
  },
  {
    path: '/admin',
    component: AdminLayout,
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      { path: '', redirect: '/admin/dashboard' },
      { path: 'dashboard', name: 'admin-dashboard', component: () => import('@/pages/admin/DashboardPage.vue') },
      { path: 'posts', name: 'admin-posts', component: () => import('@/pages/admin/PostManagePage.vue') },
      { path: 'categories', name: 'admin-categories', component: () => import('@/pages/admin/CategoryManagePage.vue') },
      { path: 'tags', name: 'admin-tags', component: () => import('@/pages/admin/TagManagePage.vue') },
      { path: 'comments', name: 'admin-comments', component: () => import('@/pages/admin/CommentManagePage.vue') },
      { path: 'users', name: 'admin-users', component: () => import('@/pages/admin/UserManagePage.vue') },
    ],
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 }),
});

router.beforeEach(async (to: RouteLocationNormalized) => {
  const authStore = useAuthStore();
  if (!authStore.ready) {
    await authStore.bootstrap();
  }
  if (to.meta.requiresAuth && !authStore.isLoggedIn) {
    return { name: 'login', query: { redirect: to.fullPath } };
  }
  if (to.meta.requiresAdmin && !authStore.isAdmin) {
    return { name: 'home' };
  }
  if ((to.name === 'login' || to.name === 'register') && authStore.isLoggedIn) {
    return { name: 'home' };
  }
  return true;
});

export default router;
