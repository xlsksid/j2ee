<template>
  <section class="page">
    <div class="toolbar">
      <el-input v-model="keyword" placeholder="搜索用户" class="input" clearable @keyup.enter="loadData" />
      <el-select v-model="role" clearable placeholder="角色" class="select" @change="loadData">
        <el-option label="管理员" value="ADMIN" />
        <el-option label="普通用户" value="USER" />
      </el-select>
      <el-button type="primary" @click="loadData">搜索</el-button>
    </div>
    <el-table :data="list" border>
      <el-table-column prop="username" label="用户名" width="150" />
      <el-table-column prop="nickname" label="昵称" width="150" />
      <el-table-column prop="email" label="邮箱" min-width="180" />
      <el-table-column prop="role" label="角色" width="100" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status ? 'success' : 'danger'">{{ row.status ? '启用' : '禁用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <el-button text @click="openDialog(row)">编辑</el-button>
          <el-button text type="danger" @click="remove(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pager"><el-pagination v-model:current-page="page" v-model:page-size="size" :total="total" layout="total, prev, pager, next" @current-change="loadData" /></div>

    <el-dialog v-model="dialogVisible" title="编辑用户" width="560px">
      <el-form :model="form" label-position="top">
        <el-form-item label="昵称"><el-input v-model="form.nickname" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
        <el-form-item label="头像 URL"><el-input v-model="form.avatarUrl" /></el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.role">
            <el-option label="管理员" value="ADMIN" />
            <el-option label="普通用户" value="USER" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态"><el-switch v-model="form.status" /></el-form-item>
        <el-form-item label="重置密码">
          <el-input v-model="form.password" placeholder="留空表示不修改" type="password" show-password />
        </el-form-item>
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
import { userApi } from '@/api/users';

const list = ref<any[]>([]);
const page = ref(1);
const size = ref(10);
const total = ref(0);
const keyword = ref('');
const role = ref('');
const dialogVisible = ref(false);
const editingId = ref<number | null>(null);
const form = reactive<{ nickname: string; email: string; avatarUrl: string; role: 'ADMIN' | 'USER'; status: boolean; password: string }>({
  nickname: '', email: '', avatarUrl: '', role: 'USER', status: true, password: '',
});

async function loadData() {
  const data = await userApi.adminPage({ page: page.value, size: size.value, keyword: keyword.value || undefined, role: role.value || undefined });
  list.value = data.records;
  total.value = data.total;
}

function openDialog(row: any) {
  editingId.value = row.id;
  form.nickname = row.nickname || '';
  form.email = row.email || '';
  form.avatarUrl = row.avatarUrl || '';
  form.role = row.role || 'USER';
  form.status = Boolean(row.status);
  form.password = '';
  dialogVisible.value = true;
}

async function save() {
  if (editingId.value == null) return;
  await userApi.adminSave(editingId.value, form);
  ElMessage.success('保存成功');
  dialogVisible.value = false;
  await loadData();
}

async function remove(id: number) {
  await ElMessageBox.confirm('确认删除该用户？', '提示', { type: 'warning' });
  await userApi.adminDelete(id);
  ElMessage.success('已删除');
  await loadData();
}

onMounted(loadData);
</script>

<style scoped>
.page { display: grid; gap: 16px; }
.toolbar { display: flex; gap: 12px; }
.input, .select { max-width: 220px; }
.pager { display: flex; justify-content: flex-end; }
</style>
