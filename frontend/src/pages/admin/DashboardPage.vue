<template>
  <div class="dash-grid">
    <el-card v-for="item in cards" :key="item.label" class="card">
      <div class="card-label">{{ item.label }}</div>
      <div class="card-value">{{ item.value }}</div>
    </el-card>

    <el-card class="wide-card">
      <template #header><strong>最新文章</strong></template>
      <el-table :data="dashboard?.latestPosts || []" border>
        <el-table-column prop="title" label="标题" />
        <el-table-column prop="viewCount" label="阅读量" width="100" />
        <el-table-column prop="likeCount" label="点赞" width="100" />
        <el-table-column prop="createTime" label="时间" width="180" />
      </el-table>
    </el-card>

    <el-card class="wide-card">
      <template #header><strong>热门文章</strong></template>
      <el-table :data="dashboard?.hotPosts || []" border>
        <el-table-column prop="title" label="标题" />
        <el-table-column prop="viewCount" label="阅读量" width="100" />
        <el-table-column prop="likeCount" label="点赞" width="100" />
        <el-table-column prop="commentCount" label="评论" width="100" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { dashboardApi } from '@/api/dashboard';
import type { DashboardVO } from '@/types/api';

const dashboard = ref<DashboardVO | null>(null);

const cards = computed(() => [
  { label: '用户数', value: dashboard.value?.userCount || 0 },
  { label: '文章数', value: dashboard.value?.postCount || 0 },
  { label: '评论数', value: dashboard.value?.commentCount || 0 },
  { label: '分类数', value: dashboard.value?.categoryCount || 0 },
  { label: '标签数', value: dashboard.value?.tagCount || 0 },
]);

onMounted(async () => {
  dashboard.value = await dashboardApi.get();
});
</script>

<style scoped>
.dash-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}
.card {
  border-radius: 18px;
  background: linear-gradient(135deg, #0f172a, #1e293b);
  color: #fff;
}
.card-label { font-size: 14px; color: rgba(255,255,255,.72); }
.card-value { font-size: 34px; font-weight: 800; margin-top: 10px; }
.wide-card { grid-column: span 2; border-radius: 18px; }
@media (max-width: 1100px) {
  .dash-grid { grid-template-columns: 1fr; }
  .wide-card { grid-column: span 1; }
}
</style>
