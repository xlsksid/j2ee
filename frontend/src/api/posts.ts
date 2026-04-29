import api from '@/utils/request';
import type { PageResult, PostDetailVO, PostVO } from '@/types/api';

export interface PostForm {
  title: string;
  summary?: string;
  content: string;
  coverUrl?: string;
  categoryId: number;
  tagIds?: number[];
}

export const postApi = {
  list: (params: { page: number; size: number; keyword?: string; categoryId?: number; tagId?: number; authorId?: number }) => api.get('/posts', { params }) as Promise<PageResult<PostVO>>,
  detail: (id: number) => api.get(`/posts/${id}`) as Promise<PostDetailVO>,
  adminDetail: (id: number) => api.get(`/admin/posts/${id}`) as Promise<PostDetailVO>,
  like: (id: number) => api.post(`/posts/${id}/like`) as Promise<void>,
  unlike: (id: number) => api.delete(`/posts/${id}/like`) as Promise<void>,
  adminPage: (params: { page: number; size: number; keyword?: string; categoryId?: number; tagId?: number; authorId?: number; published?: boolean }) => api.get('/admin/posts', { params }) as Promise<PageResult<PostVO>>,
  save: (data: PostForm) => api.post('/admin/posts', data) as Promise<number>,
  update: (id: number, data: PostForm) => api.put(`/admin/posts/${id}`, data) as Promise<void>,
  delete: (id: number) => api.delete(`/admin/posts/${id}`) as Promise<void>,
};
