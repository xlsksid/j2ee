import api from '@/utils/request';
import type { CategoryVO, PageResult } from '@/types/api';

export interface CategoryForm {
  name: string;
  description?: string;
  sort?: number;
}

export const categoryApi = {
  list: () => api.get('/categories') as Promise<CategoryVO[]>,
  detail: (id: number) => api.get(`/categories/${id}`) as Promise<CategoryVO>,
  posts: (id: number, params: { page: number; size: number }) => api.get(`/categories/${id}/posts`, { params }) as Promise<PageResult<any>>,
  adminPage: (params: { page: number; size: number; keyword?: string }) => api.get('/admin/categories', { params }) as Promise<PageResult<CategoryVO>>,
  save: (data: CategoryForm) => api.post('/admin/categories', data) as Promise<void>,
  update: (id: number, data: CategoryForm) => api.put(`/admin/categories/${id}`, data) as Promise<void>,
  delete: (id: number) => api.delete(`/admin/categories/${id}`) as Promise<void>,
};
