import api from '@/utils/request';
import type { DashboardVO } from '@/types/api';

export const dashboardApi = {
  get: () => api.get('/admin/dashboard') as Promise<DashboardVO>,
};
