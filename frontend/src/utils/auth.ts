const TOKEN_KEY = 'blog_token';
const USER_KEY = 'blog_user';

export function getToken(): string {
  return localStorage.getItem(TOKEN_KEY) || '';
}

export function setToken(token: string): void {
  localStorage.setItem(TOKEN_KEY, token);
}

export function removeToken(): void {
  localStorage.removeItem(TOKEN_KEY);
}

export function getCachedUser<T = unknown>(): T | null {
  const raw = localStorage.getItem(USER_KEY);
  return raw ? JSON.parse(raw) as T : null;
}

export function setCachedUser(user: unknown): void {
  localStorage.setItem(USER_KEY, JSON.stringify(user));
}

export function removeCachedUser(): void {
  localStorage.removeItem(USER_KEY);
}
