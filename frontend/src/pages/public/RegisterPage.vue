<template>
  <div class="auth-page">
    <section class="auth-panel hero">
      <p class="eyebrow">Join Us</p>
      <h1>注册新账号</h1>
      <p>支持用户名、密码、邮箱和昵称，注册后即可登录体验完整功能。</p>
    </section>
    <section class="auth-panel form">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent>
        <el-form-item label="用户名" prop="username"><el-input v-model="form.username" /></el-form-item>
        <el-form-item label="密码" prop="password"><el-input v-model="form.password" type="password" show-password /></el-form-item>
        <el-form-item label="邮箱" prop="email"><el-input v-model="form.email" /></el-form-item>
        <el-form-item label="昵称" prop="nickname"><el-input v-model="form.nickname" /></el-form-item>
        <el-button type="primary" class="submit" :loading="loading" @click="submit">注册</el-button>
        <div class="links">
          <span @click="$router.push('/login')">已有账号？去登录</span>
        </div>
      </el-form>
    </section>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue';
import type { FormInstance, FormRules } from 'element-plus';
import { useRouter } from 'vue-router';
import { useAuthStore } from '@/stores/auth';

const router = useRouter();
const auth = useAuthStore();
const formRef = ref<FormInstance>();
const loading = ref(false);
const form = reactive({ username: '', password: '', email: '', nickname: '' });
const rules: FormRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
};

async function submit() {
  await formRef.value?.validate();
  loading.value = true;
  try {
    await auth.register(form);
    router.push('/login');
  } finally {
    loading.value = false;
  }
}
</script>

<style scoped>
.auth-page {
  min-height: calc(100vh - 80px);
  display: grid;
  grid-template-columns: 1.1fr 0.9fr;
  gap: 20px;
  align-items: center;
}
.auth-panel {
  border-radius: 28px;
  background: rgba(255, 255, 255, 0.9);
  box-shadow: 0 24px 60px rgba(15, 23, 42, 0.08);
  padding: 32px;
}
.hero {
  background: linear-gradient(135deg, #0f172a, #1f2937);
  color: #fff;
}
.eyebrow { color: #fbbf24; letter-spacing: 0.16em; text-transform: uppercase; }
.hero h1 { font-size: clamp(32px, 5vw, 52px); margin: 12px 0; }
.form { max-width: 520px; justify-self: end; width: 100%; }
.submit { width: 100%; margin-top: 8px; }
.links { margin-top: 16px; display: flex; justify-content: space-between; color: #2563eb; cursor: pointer; }
@media (max-width: 960px) { .auth-page { grid-template-columns: 1fr; } .form { justify-self: stretch; } }
</style>
