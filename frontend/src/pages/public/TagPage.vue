<template>
	<div class="tag-page">
		<template v-if="selectedId">
			<el-button class="back-btn" plain @click="$router.push('/tags')">返回标签列表</el-button>
			<PostListPage />
		</template>
		<template v-else>
			<el-card class="panel">
				<template #header><strong>标签列表</strong></template>
				<div class="grid">
					<div v-for="item in tags" :key="item.id" class="item" @click="$router.push(`/tags/${item.id}`)">
						<el-tag type="warning" effect="light">{{ item.name }}</el-tag>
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
import { tagApi } from '@/api/tags';
import type { TagVO } from '@/types/api';

const route = useRoute();
const tags = ref<TagVO[]>([]);
const selectedId = computed(() => route.params.id ? Number(route.params.id) : null);

onMounted(async () => {
	if (!selectedId.value) {
		tags.value = await tagApi.list();
	}
});
</script>

<style scoped>
.tag-page { display: grid; gap: 16px; }
.panel { border-radius: 20px; }
.grid { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 14px; }
.item {
	padding: 18px;
	border-radius: 18px;
	border: 1px solid #e2e8f0;
	background: #fff;
	cursor: pointer;
	display: flex;
	flex-direction: column;
	gap: 10px;
}
.count { color: #64748b; }
.back-btn { justify-self: start; width: fit-content; }
@media (max-width: 960px) { .grid { grid-template-columns: 1fr 1fr; } }
</style>
