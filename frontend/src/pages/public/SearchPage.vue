<template>
	<section class="search-shell">
		<el-card class="panel">
			<template #header><strong>搜索文章</strong></template>
			<div class="toolbar">
				<el-input v-model="keyword" placeholder="输入关键词后搜索标题、摘要和正文" @keyup.enter="search" />
				<el-button type="primary" @click="search">搜索</el-button>
			</div>
		</el-card>
		<PostListPage v-if="keyword || hasQuery" />
	</section>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import PostListPage from './PostListPage.vue';

const router = useRouter();
const route = useRoute();
const keyword = ref(typeof route.query.keyword === 'string' ? route.query.keyword : '');
const hasQuery = computed(() => typeof route.query.keyword === 'string' && route.query.keyword.length > 0);

function search() {
	router.push({ name: 'search', query: keyword.value ? { keyword: keyword.value } : {} });
}
</script>

<style scoped>
.search-shell { display: grid; gap: 16px; }
.panel { border-radius: 20px; }
.toolbar { display: grid; grid-template-columns: 1fr auto; gap: 12px; }
@media (max-width: 960px) { .toolbar { grid-template-columns: 1fr; } }
</style>
