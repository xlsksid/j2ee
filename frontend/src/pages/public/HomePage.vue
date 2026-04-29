<template>
  <section class="hero">
    <div class="hero-copy">
      <p class="eyebrow">课程设计 · 前后端分离 · SQL Server</p>
      <h1>个人博客系统</h1>
      <p class="lead">支持注册登录、文章发布、分类标签、二级评论、点赞阅读量、文件上传与后台管理。</p>
      <div class="hero-actions">
        <el-button type="primary" size="large" @click="$router.push('/posts')">进入文章列表</el-button>
        <el-button size="large" plain @click="$router.push('/login')">立即登录</el-button>
      </div>
    </div>
    <div class="hero-panel">
      <div class="panel-card">
        <div>文章总览</div>
        <strong>{{ stats.postCount }}</strong>
      </div>
      <div class="panel-card">
        <div>分类</div>
        <strong>{{ stats.categoryCount }}</strong>
      </div>
      <div class="panel-card">
        <div>标签</div>
        <strong>{{ stats.tagCount }}</strong>
      </div>
      <div class="panel-card">
        <div>评论</div>
        <strong>{{ stats.commentCount }}</strong>
      </div>
    </div>
  </section>

  <el-row :gutter="20" class="grid-section">
    <el-col :xs="24" :lg="16">
      <el-card class="glass-card">
        <template #header>
          <div class="section-title">最新文章</div>
        </template>
        <div class="post-grid">
          <PostCard v-for="item in latestPosts" :key="item.id" :post="item" @click="$router.push(`/post/${item.id}`)" />
        </div>
      </el-card>
    </el-col>
    <el-col :xs="24" :lg="8">
      <el-card class="glass-card side-card">
        <template #header>
          <div class="section-title">热门文章</div>
        </template>
        <div class="hot-list">
          <div v-for="item in hotPosts" :key="item.id" class="hot-item" @click="$router.push(`/post/${item.id}`)">
            <div class="hot-title">{{ item.title }}</div>
            <div class="hot-meta">阅读 {{ item.viewCount || 0 }} · 点赞 {{ item.likeCount || 0 }}</div>
          </div>
        </div>
      </el-card>
    </el-col>
  </el-row>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import PostCard from '@/components/PostCard.vue';
import { postApi } from '@/api/posts';
import { categoryApi } from '@/api/categories';
import { tagApi } from '@/api/tags';
import type { PostVO } from '@/types/api';

const stats = reactive({ postCount: 0, categoryCount: 0, tagCount: 0, commentCount: 0 });
const latestPosts = ref<PostVO[]>([]);
const hotPosts = ref<PostVO[]>([]);

onMounted(async () => {
  const [postData, categories, tags] = await Promise.all([
    postApi.list({ page: 1, size: 8 }),
    categoryApi.list(),
    tagApi.list(),
  ]);
  stats.postCount = postData.total;
  stats.categoryCount = categories.length;
  stats.tagCount = tags.length;
  stats.commentCount = postData.records.reduce((sum, item) => sum + (item.commentCount || 0), 0);
  latestPosts.value = postData.records.slice(0, 4);
  hotPosts.value = [...postData.records]
    .sort((a, b) => (b.likeCount || 0) + (b.viewCount || 0) - ((a.likeCount || 0) + (a.viewCount || 0)))
    .slice(0, 4);
});
</script>

<style scoped>
.hero {
  display: grid;
  grid-template-columns: 1.3fr 0.9fr;
  gap: 20px;
  color: #fff;
  margin-bottom: 22px;
}
.hero-copy, .hero-panel, .glass-card {
  border-radius: 24px;
  backdrop-filter: blur(18px);
}
.hero-copy {
  padding: 32px;
  background: linear-gradient(135deg, rgba(15, 23, 42, 0.96), rgba(30, 41, 59, 0.86));
  box-shadow: 0 26px 60px rgba(15, 23, 42, 0.22);
}
.eyebrow { color: #fbbf24; letter-spacing: 0.14em; text-transform: uppercase; font-size: 12px; }
.hero h1 { font-size: clamp(34px, 6vw, 64px); margin: 10px 0; }
.lead { color: rgba(226, 232, 240, 0.82); max-width: 680px; line-height: 1.9; }
.hero-actions { margin-top: 26px; display: flex; gap: 14px; flex-wrap: wrap; }
.hero-panel {
  padding: 18px;
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 14px;
  background: linear-gradient(135deg, rgba(251, 191, 36, 0.18), rgba(255, 255, 255, 0.72));
}
.panel-card {
  min-height: 120px;
  border-radius: 18px;
  padding: 18px;
  background: rgba(255, 255, 255, 0.82);
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}
.panel-card strong { font-size: 34px; color: #0f172a; }
.grid-section { margin-top: 8px; }
.glass-card { background: rgba(255, 255, 255, 0.74); border: none; }
.section-title { font-weight: 800; color: #0f172a; }
.post-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 18px; }
.hot-list { display: grid; gap: 14px; }
.hot-item {
  padding: 16px;
  border-radius: 16px;
  background: #fff;
  border: 1px solid #e2e8f0;
  cursor: pointer;
}
.hot-title { font-weight: 700; color: #0f172a; margin-bottom: 8px; }
.hot-meta { color: #64748b; font-size: 13px; }
@media (max-width: 1100px) {
  .hero { grid-template-columns: 1fr; }
  .post-grid { grid-template-columns: 1fr; }
}
</style>
