import api from '@/utils/request';
import type { LoginResponseVO } from '@/types/api';

export interface LoginForm {
  username: string;
  password: string;
}

export interface RegisterForm {
  username: string;
  password: string;
  email?: string;
  nickname?: string;
}

export const authApi = {
  login: (data: LoginForm) => api.post('/auth/login', data) as Promise<LoginResponseVO>,
  register: (data: RegisterForm) => api.post('/auth/register', data) as Promise<void>,
  logout: () => api.post('/auth/logout') as Promise<void>,
  me: () => api.get('/auth/me') as Promise<unknown>,
};
