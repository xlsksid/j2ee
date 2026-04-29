<template>
  <section class="page-card">
    <div class="toolbar">
      <el-input v-model="keyword" class="input" placeholder="搜索标题、摘要、正文" clearable @keyup.enter="loadData" />
      <el-select v-model="categoryId" clearable placeholder="分类" class="select" @change="loadData">
        <el-option v-for="item in categories" :key="item.id" :label="item.name" :value="item.id" />
      </el-select>
      <el-select v-model="tagId" clearable placeholder="标签" class="select" @change="loadData">
        <el-option v-for="item in tags" :key="item.id" :label="item.name" :value="item.id" />
      </el-select>
      <el-button type="primary" @click="loadData">搜索</el-button>
    </div>

    <el-empty v-if="!posts.length && !loading" description="暂无文章" />
    <div v-else class="list-grid">
      <PostCard v-for="item in posts" :key="item.id" :post="item" @click="goDetail(item.id)" />
    </div>

    <div class="pager">
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="size"
        :total="total"
        :page-sizes="[6, 10, 12, 20]"
        layout="total, sizes, prev, pager, next, jumper"
        background
        @current-change="loadData"
        @size-change="loadData"
      />
    </div>
  </section>
</template>

<script setup lang="ts">
import { onMounted, ref, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import PostCard from '@/components/PostCard.vue';
import { postApi } from '@/api/posts';
import { categoryApi } from '@/api/categories';
import { tagApi } from '@/api/tags';
import type { CategoryVO, PostVO, TagVO } from '@/types/api';

const route = useRoute();
const router = useRouter();

const posts = ref<PostVO[]>([]);
const total = ref(0);
const page = ref(1);
const size = ref(10);
const loading = ref(false);
const keyword = ref('');
const categoryId = ref<number | undefined>(undefined);
const tagId = ref<number | undefined>(undefined);
const categories = ref<CategoryVO[]>([]);
const tags = ref<TagVO[]>([]);

async function loadData() {
  loading.value = true;
  try {
    const params: { page: number; size: number; keyword?: string; categoryId?: number; tagId?: number } = {
      page: page.value,
      size: size.value,
    };
    if (keyword.value) params.keyword = keyword.value;
    if (categoryId.value) params.categoryId = categoryId.value;
    if (tagId.value) params.tagId = tagId.value;

    if ((route.name === 'category' || route.name === 'category-detail') && route.params.id) {
      params.categoryId = Number(route.params.id);
    }
    if ((route.name === 'tag' || route.name === 'tag-detail') && route.params.id) {
      params.tagId = Number(route.params.id);
    }
    if (route.name === 'search' && typeof route.query.keyword === 'string') {
      params.keyword = route.query.keyword;
    }

    const data = await postApi.list(params);
    posts.value = data.records;
    total.value = data.total;
  } finally {
    loading.value = false;
  }
}

function goDetail(id: number) {
  router.push(`/post/${id}`);
}

onMounted(async () => {
  const [catList, tagList] = await Promise.all([categoryApi.list(), tagApi.list()]);
  categories.value = catList;
  tags.value = tagList;
  if (route.name === 'search' && typeof route.query.keyword === 'string') {
    keyword.value = route.query.keyword;
  }
  if ((route.name === 'category' || route.name === 'category-detail') && route.params.id) {
    categoryId.value = Number(route.params.id);
  }
  if ((route.name === 'tag' || route.name === 'tag-detail') && route.params.id) {
    tagId.value = Number(route.params.id);
  }
  await loadData();
});

watch(() => route.fullPath, async () => {
  page.value = 1;
  await loadData();
});
</script>

<style scoped>
.page-card {
  background: rgba(255, 255, 255, 0.7);
  border-radius: 24px;
  padding: 20px;
  box-shadow: 0 20px 50px rgba(15, 23, 42, 0.08);
}
.toolbar {
  display: grid;
  grid-template-columns: 1.5fr 220px 220px auto;
  gap: 12px;
  margin-bottom: 18px;
}
.list-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 18px;
}
.pager { display: flex; justify-content: flex-end; margin-top: 18px; }
@media (max-width: 960px) {
  .toolbar, .list-grid { grid-template-columns: 1fr; }
  .pager { justify-content: center; }
}
</style>
