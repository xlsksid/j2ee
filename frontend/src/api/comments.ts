import api from '@/utils/request';
import type { CommentVO, PageResult } from '@/types/api';

export interface CommentForm {
  parentId?: number | null;
  content: string;
}

export const commentApi = {
  listByPost: (postId: number) => api.get(`/posts/${postId}/comments`) as Promise<CommentVO[]>,
  add: (postId: number, data: CommentForm) => api.post(`/posts/${postId}/comments`, data) as Promise<void>,
  delete: (commentId: number) => api.delete(`/comments/${commentId}`) as Promise<void>,
  adminPage: (params: { page: number; size: number; keyword?: string }) => api.get('/admin/comments', { params }) as Promise<PageResult<CommentVO>>,
  adminDelete: (commentId: number) => api.delete(`/admin/comments/${commentId}`) as Promise<void>,
};
