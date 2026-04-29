import api from '@/utils/request';
import type { UploadVO } from '@/types/api';

export const fileApi = {
  upload: (file: File) => {
    const formData = new FormData();
    formData.append('file', file);
    return api.post('/files/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    }) as Promise<UploadVO>;
  },
};
