import api from '@/utils/request';
import type { PageResult, TagVO } from '@/types/api';

export interface TagForm {
  name: string;
}

export const tagApi = {
  list: () => api.get('/tags') as Promise<TagVO[]>,
  detail: (id: number) => api.get(`/tags/${id}`) as Promise<TagVO>,
  posts: (id: number, params: { page: number; size: number }) => api.get(`/tags/${id}/posts`, { params }) as Promise<PageResult<any>>,
  adminPage: (params: { page: number; size: number; keyword?: string }) => api.get('/admin/tags', { params }) as Promise<PageResult<TagVO>>,
  save: (data: TagForm) => api.post('/admin/tags', data) as Promise<void>,
  update: (id: number, data: TagForm) => api.put(`/admin/tags/${id}`, data) as Promise<void>,
  delete: (id: number) => api.delete(`/admin/tags/${id}`) as Promise<void>,
};
