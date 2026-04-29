<template>
  <section class="page">
    <div class="toolbar">
      <el-input v-model="keyword" placeholder="搜索分类" class="input" clearable @keyup.enter="loadData" />
      <el-button type="primary" @click="openDialog()">新增分类</el-button>
    </div>
    <el-table :data="list" border>
      <el-table-column prop="name" label="名称" />
      <el-table-column prop="description" label="描述" />
      <el-table-column prop="sort" label="排序" width="90" />
      <el-table-column prop="postCount" label="文章数" width="100" />
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <el-button text @click="openDialog(row)">编辑</el-button>
          <el-button text type="danger" @click="remove(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pager"><el-pagination v-model:current-page="page" v-model:page-size="size" :total="total" layout="total, prev, pager, next" @current-change="loadData" /></div>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="520px">
      <el-form :model="form" label-position="top">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible=false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </section>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { categoryApi } from '@/api/categories';

const list = ref<any[]>([]);
const page = ref(1);
const size = ref(10);
const total = ref(0);
const keyword = ref('');
const dialogVisible = ref(false);
const dialogTitle = ref('新增分类');
const editingId = ref<number | null>(null);
const form = reactive<{ name: string; description: string; sort: number }>({ name: '', description: '', sort: 0 });

async function loadData() {
  const data = await categoryApi.adminPage({ page: page.value, size: size.value, keyword: keyword.value || undefined });
  list.value = data.records;
  total.value = data.total;
}

function openDialog(row?: any) {
  editingId.value = row?.id || null;
  dialogTitle.value = row ? '编辑分类' : '新增分类';
  form.name = row?.name || '';
  form.description = row?.description || '';
  form.sort = row?.sort || 0;
  dialogVisible.value = true;
}

async function save() {
  if (editingId.value) await categoryApi.update(editingId.value, form);
  else await categoryApi.save(form);
  ElMessage.success('保存成功');
  dialogVisible.value = false;
  await loadData();
}

async function remove(id: number) {
  await ElMessageBox.confirm('确认删除该分类？', '提示', { type: 'warning' });
  await categoryApi.delete(id);
  ElMessage.success('已删除');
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
