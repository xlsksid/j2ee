import api from '@/utils/request';
import type { PageResult, UserVO } from '@/types/api';

export interface UserProfileForm {
  nickname?: string;
  email?: string;
  avatarUrl?: string;
}

export interface PasswordForm {
  currentPassword: string;
  newPassword: string;
}

export interface AdminUserForm extends UserProfileForm {
  role?: 'ADMIN' | 'USER';
  status?: boolean;
  password?: string;
}

export const userApi = {
  me: () => api.get('/users/me') as Promise<UserVO>,
  updateMe: (data: UserProfileForm) => api.put('/users/me', data) as Promise<void>,
  updatePassword: (data: PasswordForm) => api.put('/users/me/password', data) as Promise<void>,
  updateAvatar: (avatarUrl: string) => api.put('/users/me/avatar', null, { params: { avatarUrl } }) as Promise<void>,
  adminPage: (params: { page: number; size: number; keyword?: string; role?: string }) => api.get('/admin/users', { params }) as Promise<PageResult<UserVO>>,
  adminDetail: (id: number) => api.get(`/admin/users/${id}`) as Promise<UserVO>,
  adminSave: (id: number, data: AdminUserForm) => api.put(`/admin/users/${id}`, data) as Promise<void>,
  adminDelete: (id: number) => api.delete(`/admin/users/${id}`) as Promise<void>,
};
