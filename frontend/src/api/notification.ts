import request from '@/utils/request'

export const notificationApi = {
  getNotifications: () => request.get<any, any[]>('/notifications'),
}
