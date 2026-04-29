<template>
	<div class="category-page">
		<template v-if="selectedId">
			<el-button class="back-btn" plain @click="$router.push('/categories')">返回分类列表</el-button>
			<PostListPage />
		</template>
		<template v-else>
			<el-card class="panel">
				<template #header><strong>分类列表</strong></template>
				<div class="grid">
					<div v-for="item in categories" :key="item.id" class="item" @click="$router.push(`/categories/${item.id}`)">
						<div class="name">{{ item.name }}</div>
						<div class="desc">{{ item.description || '暂无描述' }}</div>
						<div class="count">文章数 {{ item.postCount || 0 }}</div>
					</div>
				</div>
			</el-card>
		</template>
	</div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { useRoute } from 'vue-router';
import PostListPage from './PostListPage.vue';
import { categoryApi } from '@/api/categories';
import type { CategoryVO } from '@/types/api';

const route = useRoute();
const categories = ref<CategoryVO[]>([]);
const selectedId = computed(() => route.params.id ? Number(route.params.id) : null);

onMounted(async () => {
	if (!selectedId.value) {
		categories.value = await categoryApi.list();
	}
});
</script>

<style scoped>
.category-page { display: grid; gap: 16px; }
.panel { border-radius: 20px; }
.grid { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 14px; }
.item {
	padding: 18px;
	border-radius: 18px;
	border: 1px solid #e2e8f0;
	background: #fff;
	cursor: pointer;
}
.name { font-weight: 800; margin-bottom: 8px; }
.desc { color: #64748b; min-height: 44px; }
.count { margin-top: 10px; color: #f97316; }
.back-btn { justify-self: start; width: fit-content; }
@media (max-width: 960px) { .grid { grid-template-columns: 1fr; } }
</style>
