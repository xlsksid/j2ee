<template>
  <section class="page">
    <div class="toolbar">
      <el-input v-model="keyword" placeholder="搜索文章" class="input" clearable @keyup.enter="loadData" />
      <el-select v-model="categoryId" class="select" clearable placeholder="分类" @change="loadData">
        <el-option v-for="item in categories" :key="item.id" :label="item.name" :value="item.id" />
      </el-select>
      <el-select v-model="tagId" class="select" clearable placeholder="标签" @change="loadData">
        <el-option v-for="item in tags" :key="item.id" :label="item.name" :value="item.id" />
      </el-select>
      <el-button type="primary" @click="openDialog()">新增文章</el-button>
    </div>
    <el-table :data="list" border>
      <el-table-column prop="title" label="标题" min-width="220" />
      <el-table-column prop="categoryName" label="分类" width="120" />
      <el-table-column prop="authorName" label="作者" width="120" />
      <el-table-column prop="viewCount" label="阅读" width="90" />
      <el-table-column prop="likeCount" label="点赞" width="90" />
      <el-table-column prop="commentCount" label="评论" width="90" />
      <el-table-column prop="createTime" label="时间" width="180" />
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <el-button text @click="openDialog(row)">编辑</el-button>
          <el-button text type="danger" @click="remove(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pager"><el-pagination v-model:current-page="page" v-model:page-size="size" :total="total" layout="total, sizes, prev, pager, next" :page-sizes="[8, 10, 20]" @current-change="loadData" @size-change="loadData" /></div>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="900px" top="4vh">
      <el-form :model="form" label-position="top">
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="标题"><el-input v-model="form.title" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="分类"><el-select v-model="form.categoryId" class="w-full"><el-option v-for="item in categories" :key="item.id" :label="item.name" :value="item.id" /></el-select></el-form-item></el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="封面">
              <div class="cover-row">
                <el-input v-model="form.coverUrl" placeholder="上传或填写封面URL" />
                <el-upload :show-file-list="false" :http-request="uploadCover" accept="image/*">
                  <el-button>上传</el-button>
                </el-upload>
              </div>
            </el-form-item>
          </el-col>
          <el-col :span="12"><el-form-item label="标签"><el-select v-model="form.tagIds" multiple collapse-tags class="w-full"><el-option v-for="item in tags" :key="item.id" :label="item.name" :value="item.id" /></el-select></el-form-item></el-col>
        </el-row>
        <el-form-item label="摘要"><el-input v-model="form.summary" type="textarea" :rows="3" /></el-form-item>
        <el-form-item label="正文 Markdown"><MarkdownEditor v-model="form.content" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible=false">取消</el-button>
        <el-button type="primary" @click="save">保存并发布</el-button>
      </template>
    </el-dialog>
  </section>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import MarkdownEditor from '@/components/MarkdownEditor.vue';
import { postApi } from '@/api/posts';
import { categoryApi } from '@/api/categories';
import { tagApi } from '@/api/tags';
import { fileApi } from '@/api/files';

const list = ref<any[]>([]);
const page = ref(1);
const size = ref(10);
const total = ref(0);
const keyword = ref('');
const categoryId = ref<number | undefined>();
const tagId = ref<number | undefined>();
const categories = ref<any[]>([]);
const tags = ref<any[]>([]);
const dialogVisible = ref(false);
const dialogTitle = ref('新增文章');
const editingId = ref<number | null>(null);
const form = reactive<{ title: string; summary: string; content: string; coverUrl: string; categoryId: number | null; tagIds: number[] }>({
  title: '', summary: '', content: '', coverUrl: '', categoryId: null, tagIds: [],
});

async function loadData() {
  const data = await postApi.adminPage({ page: page.value, size: size.value, keyword: keyword.value || undefined, categoryId: categoryId.value, tagId: tagId.value, published: true });
  list.value = data.records;
  total.value = data.total;
}

async function loadMeta() {
  categories.value = await categoryApi.list();
  tags.value = await tagApi.list();
}

async function openDialog(row?: any) {
  editingId.value = row?.id || null;
  dialogTitle.value = row ? '编辑文章' : '新增文章';
  if (row?.id) {
    const detail = await postApi.adminDetail(row.id);
    form.title = detail.title;
    form.summary = detail.summary || '';
    form.content = detail.content || '';
    form.coverUrl = detail.coverUrl || '';
    form.categoryId = detail.categoryId || null;
    form.tagIds = detail.tagIds || [];
  } else {
    form.title = '';
    form.summary = '';
    form.content = '';
    form.coverUrl = '';
    form.categoryId = categories.value[0]?.id || null;
    form.tagIds = [];
  }
  dialogVisible.value = true;
}

async function save() {
  if (!form.categoryId) return;
  if (editingId.value) await postApi.update(editingId.value, form as any);
  else await postApi.save(form as any);
  ElMessage.success('保存成功');
  dialogVisible.value = false;
  await loadData();
}

async function remove(id: number) {
  await ElMessageBox.confirm('确认删除该文章？', '提示', { type: 'warning' });
  await postApi.delete(id);
  ElMessage.success('已删除');
  await loadData();
}

async function uploadCover(option: any) {
  const data = await fileApi.upload(option.file);
  form.coverUrl = data.url;
}

onMounted(async () => {
  await loadMeta();
  await loadData();
});
</script>

<style scoped>
.page { display: grid; gap: 16px; }
.toolbar { display: flex; gap: 12px; flex-wrap: wrap; }
.input, .select { max-width: 220px; }
.pager { display: flex; justify-content: flex-end; }
.cover-row { display: flex; gap: 12px; align-items: center; }
.w-full { width: 100%; }
</style>
