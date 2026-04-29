<template>
  <section class="page">
    <div class="toolbar">
      <el-input v-model="keyword" placeholder="搜索评论内容" class="input" clearable @keyup.enter="loadData" />
      <el-button type="primary" @click="loadData">搜索</el-button>
    </div>
    <el-table :data="list" border>
      <el-table-column prop="content" label="评论内容" min-width="240" />
      <el-table-column label="用户" width="160">
        <template #default="{ row }">{{ row.user?.nickname || row.user?.username }}</template>
      </el-table-column>
      <el-table-column prop="postId" label="文章ID" width="100" />
      <el-table-column prop="createTime" label="时间" width="180" />
      <el-table-column label="操作" width="100">
        <template #default="{ row }">
          <el-button text type="danger" @click="remove(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pager"><el-pagination v-model:current-page="page" v-model:page-size="size" :total="total" layout="total, prev, pager, next" @current-change="loadData" /></div>
  </section>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { ElMessageBox } from 'element-plus';
import { commentApi } from '@/api/comments';

const list = ref<any[]>([]);
const page = ref(1);
const size = ref(10);
const total = ref(0);
const keyword = ref('');

async function loadData() {
  const data = await commentApi.adminPage({ page: page.value, size: size.value, keyword: keyword.value || undefined });
  list.value = data.records;
  total.value = data.total;
}

async function remove(id: number) {
  await ElMessageBox.confirm('确认删除该评论？', '提示', { type: 'warning' });
  await commentApi.adminDelete(id);
  await loadData();
}

onMounted(loadData);
</script>

<style scoped>
.page { display: grid; gap: 16px; }
.toolbar { display: flex; gap: 12px; }
.input { max-width: 280px; }
.pager { display: flex; justify-content: flex-end; }
</style>
