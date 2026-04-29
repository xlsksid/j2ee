import { defineStore } from 'pinia';
import { authApi } from '@/api/auth';
import type { LoginResponseVO, UserVO } from '@/types/api';
import { clearStoredUser, clearToken, getStoredUser, setStoredUser, setToken, getToken } from '@/utils/storage';

interface AuthState {
  token: string;
  user: UserVO | null;
  ready: boolean;
}

export const useAuthStore = defineStore('auth', {
  state: (): AuthState => ({
    token: getToken(),
    user: getStoredUser<UserVO>(),
    ready: false,
  }),
  getters: {
    isLoggedIn: (state) => Boolean(state.token),
    isAdmin: (state) => state.user?.role === 'ADMIN',
  },
  actions: {
    async bootstrap() {
      if (!this.token) {
        this.ready = true;
        return;
      }
      if (!this.user) {
        try {
          const user = await authApi.me() as UserVO;
          this.user = user;
          setStoredUser(user);
        } catch {
          this.logout();
        }
      }
      this.ready = true;
    },
    async login(username: string, password: string) {
      const data = await authApi.login({ username, password }) as LoginResponseVO;
      this.token = data.token;
      this.user = data.user;
      setToken(data.token);
      setStoredUser(data.user);
      return data;
    },
    async register(payload: { username: string; password: string; email?: string; nickname?: string }) {
      await authApi.register(payload);
    },
    async fetchMe() {
      const user = await authApi.me() as UserVO;
      this.user = user;
      setStoredUser(user);
      return user;
    },
    logout() {
      this.token = '';
      this.user = null;
      this.ready = true;
      clearToken();
      clearStoredUser();
    },
  },
});
