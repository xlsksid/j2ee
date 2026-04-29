<template>
  <article class="card" @click="$emit('click')">
    <img v-if="post.coverUrl" :src="post.coverUrl" class="cover" alt="cover" />
    <div class="body">
      <div class="meta">
        <span>{{ post.categoryName || '未分类' }}</span>
        <span>{{ post.createTime?.slice(0, 10) }}</span>
      </div>
      <h3 class="title">{{ post.title }}</h3>
      <p class="summary">{{ post.summary || '暂无摘要' }}</p>
      <div class="footer">
        <span>阅读 {{ post.viewCount || 0 }}</span>
        <span>点赞 {{ post.likeCount || 0 }}</span>
        <span>评论 {{ post.commentCount || 0 }}</span>
      </div>
    </div>
  </article>
</template>

<script setup lang="ts">
import type { PostVO } from '@/types/api';

defineProps<{ post: PostVO }>();
defineEmits<{ click: [] }>();
</script>

<style scoped>
.card {
  background: rgba(255, 255, 255, 0.92);
  border: 1px solid rgba(148, 163, 184, 0.2);
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 18px 40px rgba(15, 23, 42, 0.08);
  cursor: pointer;
  transition: transform .18s ease, box-shadow .18s ease;
}
.card:hover { transform: translateY(-4px); box-shadow: 0 26px 60px rgba(15, 23, 42, 0.12); }
.cover { width: 100%; height: 190px; object-fit: cover; display: block; }
.body { padding: 18px; }
.meta, .footer { display: flex; gap: 12px; flex-wrap: wrap; color: #64748b; font-size: 13px; }
.title { margin: 10px 0; font-size: 18px; color: #0f172a; }
.summary { color: #475569; min-height: 48px; line-height: 1.7; }
.footer { margin-top: 12px; }
</style>
