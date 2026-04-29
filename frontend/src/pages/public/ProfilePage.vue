<template>
  <div class="profile-grid">
    <el-card class="panel">
      <template #header><strong>个人资料</strong></template>
      <el-form :model="profile" label-position="top">
        <el-form-item label="头像">
          <div class="avatar-row">
            <el-avatar :size="72" :src="profile.avatarUrl">{{ avatarText }}</el-avatar>
            <el-upload :show-file-list="false" :http-request="uploadAvatar" accept="image/*">
              <el-button>上传头像</el-button>
            </el-upload>
          </div>
        </el-form-item>
        <el-form-item label="昵称"><el-input v-model="profile.nickname" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="profile.email" /></el-form-item>
        <el-button type="primary" :loading="savingProfile" @click="saveProfile">保存资料</el-button>
      </el-form>
    </el-card>

    <el-card class="panel">
      <template #header><strong>修改密码</strong></template>
      <el-form :model="passwordForm" label-position="top">
        <el-form-item label="当前密码"><el-input v-model="passwordForm.currentPassword" type="password" show-password /></el-form-item>
        <el-form-item label="新密码"><el-input v-model="passwordForm.newPassword" type="password" show-password /></el-form-item>
        <el-button type="warning" :loading="savingPassword" @click="savePassword">修改密码</el-button>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue';
import { ElMessage } from 'element-plus';
import { fileApi } from '@/api/files';
import { userApi } from '@/api/users';
import { useAuthStore } from '@/stores/auth';

const auth = useAuthStore();
const profile = reactive({ nickname: '', email: '', avatarUrl: '' });
const passwordForm = reactive({ currentPassword: '', newPassword: '' });
const savingProfile = ref(false);
const savingPassword = ref(false);

const avatarText = computed(() => (profile.nickname || auth.user?.username || '?').slice(0, 1));

onMounted(async () => {
  const data = await userApi.me();
  profile.nickname = data.nickname || '';
  profile.email = data.email || '';
  profile.avatarUrl = data.avatarUrl || '';
});

async function saveProfile() {
  savingProfile.value = true;
  try {
    await userApi.updateMe(profile);
    await auth.fetchMe();
    ElMessage.success('资料已更新');
  } finally {
    savingProfile.value = false;
  }
}

async function savePassword() {
  savingPassword.value = true;
  try {
    await userApi.updatePassword(passwordForm);
    passwordForm.currentPassword = '';
    passwordForm.newPassword = '';
    ElMessage.success('密码已修改');
  } finally {
    savingPassword.value = false;
  }
}

async function uploadAvatar(option: any) {
  const data = await fileApi.upload(option.file);
  profile.avatarUrl = data.url;
  await userApi.updateAvatar(data.url);
  await auth.fetchMe();
  ElMessage.success('头像已更新');
}
</script>

<style scoped>
.profile-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 20px;
}
.panel { border-radius: 20px; }
.avatar-row { display: flex; align-items: center; gap: 14px; }
@media (max-width: 960px) { .profile-grid { grid-template-columns: 1fr; } }
</style>
