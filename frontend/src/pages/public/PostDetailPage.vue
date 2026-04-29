<template>
  <section class="detail-shell" v-if="post">
    <article class="post-hero">
      <img v-if="post.coverUrl" :src="post.coverUrl" class="cover" alt="cover" />
      <div class="content">
        <div class="meta">{{ post.categoryName || '未分类' }} · {{ post.createTime?.slice(0, 10) }}</div>
        <h1>{{ post.title }}</h1>
        <div class="stats">
          <span>阅读 {{ post.viewCount || 0 }}</span>
          <span>点赞 {{ post.likeCount || 0 }}</span>
          <span>评论 {{ post.commentCount || 0 }}</span>
        </div>
        <div class="actions">
          <el-button type="primary" @click="toggleLike">{{ post.liked ? '取消点赞' : '点赞' }}</el-button>
          <el-button @click="$router.back()">返回</el-button>
        </div>
      </div>
    </article>

    <el-row :gutter="20" class="body-grid">
      <el-col :xs="24" :lg="16">
        <MarkdownPreview :content="post.content" />

        <el-card class="comment-card">
          <template #header>
            <div class="card-title">评论区</div>
          </template>
          <div class="comment-form">
            <el-input v-model="commentText" type="textarea" :rows="4" placeholder="写下你的评论" />
            <div class="comment-actions">
              <el-button type="primary" :disabled="!commentText.trim()" @click="submitComment">发表评论</el-button>
              <el-button v-if="replyParentId" @click="clearReply">取消回复</el-button>
            </div>
          </div>

          <div class="comment-list">
            <div v-for="item in comments" :key="item.id" class="comment-item">
              <div class="comment-head">
                <div class="comment-user">
                  <el-avatar :size="34" :src="item.user?.avatarUrl">{{ avatarText(item.user?.nickname || item.user?.username) }}</el-avatar>
                  <div>
                    <div class="name">{{ item.user?.nickname || item.user?.username }}</div>
                    <div class="time">{{ item.createTime }}</div>
                  </div>
                </div>
                <div class="ops">
                  <el-button text @click="replyTo(item.id)">回复</el-button>
                  <el-button text type="danger" @click="removeComment(item.id)">删除</el-button>
                </div>
              </div>
              <div class="comment-content">{{ item.content }}</div>

              <div v-if="item.children?.length" class="children">
                <div v-for="child in item.children" :key="child.id" class="child-item">
                  <div class="comment-user">
                    <el-avatar :size="28" :src="child.user?.avatarUrl">{{ avatarText(child.user?.nickname || child.user?.username) }}</el-avatar>
                    <div>
                      <div class="name">{{ child.user?.nickname || child.user?.username }} <span v-if="child.replyUser">回复 {{ child.replyUser.nickname || child.replyUser.username }}</span></div>
                      <div class="time">{{ child.createTime }}</div>
                    </div>
                  </div>
                  <div class="comment-content">{{ child.content }}</div>
                  <div class="child-ops">
                    <el-button text @click="replyTo(item.id)">回复</el-button>
                    <el-button text type="danger" @click="removeComment(child.id)">删除</el-button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="8">
        <el-card class="side-card">
          <template #header><div class="card-title">文章标签</div></template>
          <div class="tags">
            <el-tag v-for="tag in post.tagNames || []" :key="tag" type="warning" effect="light">{{ tag }}</el-tag>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </section>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { useRoute } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import MarkdownPreview from '@/components/MarkdownPreview.vue';
import { postApi } from '@/api/posts';
import { commentApi } from '@/api/comments';
import type { CommentVO, PostDetailVO } from '@/types/api';
import { useAuthStore } from '@/stores/auth';

const route = useRoute();
const auth = useAuthStore();
const post = ref<PostDetailVO | null>(null);
const comments = ref<CommentVO[]>([]);
const commentText = ref('');
const replyParentId = ref<number | null>(null);

async function loadData() {
  const id = Number(route.params.id);
  post.value = await postApi.detail(id);
  comments.value = await commentApi.listByPost(id);
}

async function toggleLike() {
  if (!auth.isLoggedIn) {
    ElMessage.warning('请先登录');
    return;
  }
  if (!post.value) return;
  if (post.value.liked) {
    await postApi.unlike(post.value.id);
  } else {
    await postApi.like(post.value.id);
  }
  await loadData();
}

async function submitComment() {
  if (!auth.isLoggedIn) {
    ElMessage.warning('请先登录');
    return;
  }
  if (!post.value) return;
  await commentApi.add(post.value.id, { parentId: replyParentId.value, content: commentText.value.trim() });
  commentText.value = '';
  replyParentId.value = null;
  await loadData();
}

function replyTo(parentId: number) {
  replyParentId.value = parentId;
}

function clearReply() {
  replyParentId.value = null;
}

async function removeComment(commentId: number) {
  await ElMessageBox.confirm('确认删除这条评论吗？', '提示', { type: 'warning' });
  await commentApi.delete(commentId);
  await loadData();
}

function avatarText(text?: string) {
  return (text || '?').slice(0, 1);
}

onMounted(loadData);
</script>

<style scoped>
.detail-shell { display: grid; gap: 18px; }
.post-hero {
  display: grid;
  grid-template-columns: 1fr 1.2fr;
  gap: 18px;
  padding: 18px;
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.76);
  box-shadow: 0 20px 50px rgba(15, 23, 42, 0.08);
}
.cover { width: 100%; height: 100%; min-height: 280px; object-fit: cover; border-radius: 20px; }
.content { padding: 12px; }
.meta { color: #f97316; font-weight: 700; }
.content h1 { font-size: clamp(26px, 5vw, 42px); margin: 10px 0 14px; }
.stats, .actions, .tags { display: flex; gap: 12px; flex-wrap: wrap; }
.body-grid { margin-top: 10px; }
.comment-card, .side-card { margin-top: 18px; border-radius: 22px; }
.card-title { font-weight: 800; }
.comment-form { display: grid; gap: 12px; margin-bottom: 16px; }
.comment-actions { display: flex; gap: 10px; justify-content: flex-end; }
.comment-list { display: grid; gap: 16px; }
.comment-item, .child-item {
  background: #fff;
  border: 1px solid #e2e8f0;
  border-radius: 18px;
  padding: 14px;
}
.comment-head, .comment-user { display: flex; justify-content: space-between; gap: 12px; align-items: center; }
.comment-user { justify-content: flex-start; }
.name { font-weight: 700; }
.time, .comment-content { color: #64748b; }
.comment-content { margin-top: 10px; line-height: 1.8; }
.children { margin-top: 12px; display: grid; gap: 12px; padding-left: 18px; border-left: 3px solid #e2e8f0; }
.child-ops, .ops { display: flex; gap: 10px; }
@media (max-width: 960px) {
  .post-hero { grid-template-columns: 1fr; }
}
</style>
