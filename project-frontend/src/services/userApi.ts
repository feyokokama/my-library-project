import api from './api';
import type { User } from '../types/User';

export const userApi = {
  

  // GET /users - list all users (admin only) with optional sorting
  getAllUsers: async (sortBy: 'nickname' | 'joinedAt' = 'joinedAt', direction: 'asc' | 'desc' = 'asc'): Promise<User[]> => {
    const response = await api.get<User[]>('/users', {
      params: { sortBy, direction }
    });
    return response.data;
  },


   // GET /user-info or /user-info/{identifier} - get info for a user
  getUserInfo: async (identifier?: string): Promise<User> => {
    const endpoint = identifier ? `/user-info/${identifier}` : '/user-info';
    console.log(`📤 Fetching user from: ${endpoint}`);
    const response = await api.get<User>(endpoint);
    console.log('📥 User info response:', response.data);
    return response.data;
  },

  // GET /user-info/me - get current logged-in user with nickname
  getCurrentUser: async (): Promise<User> => {
    console.log('📤 Fetching current user from: /user-info/me');
    const response = await api.get<User>('/user-info/me');
    console.log('📥 Current user response:', response.data);
    return response.data;
  },

  // NEW: Unified settings update
  updateUserSettings: async (settings: {
    dashboardVisible?: boolean;
    booksVisible?: boolean;
    profileVisible?: boolean;
    nickname?: string;
    userId?: string;
  }): Promise<User> => {
    console.log('📤 Updating user settings with:', settings);
    const response = await api.patch<User>('/user/settings', null, {
      params: settings
    });
    console.log('📥 Settings update response:', response.data);
    return response.data;
  },

  // PATCH /profile/nickname - update nickname
  updateNickname: async (nickname: string): Promise<void> => {
    await api.patch('/profile/nickname', null, {
      params: { nickname } // this adds ?nickname=newNick
    });
  },

  // PATCH /user/dashboard-visibility - toggle dashboard visibility
  updateDashboardVisibility: async (value: boolean): Promise<void> => {
    await api.patch('/user/dashboard-visibility', null, {
      params: { visible: value }  // match backend @RequestParam boolean visible
    });
  },

  // PATCH /user/books-visibility - toggle books visibility
  updateBooksVisibility: async (value: boolean): Promise<void> => {
    await api.patch('/user/books-visibility', null, {
      params: { visible: value }  // match backend @RequestParam boolean visible
    });
  },

  // PATCH /user/profile-visibility - toggle profile visibility
  updateProfileVisibility: async (value: boolean): Promise<void> => {
    await api.patch('/user/profile-visibility', null, {
      params: { visible: value }  // match backend @RequestParam boolean visible
    });
  },





  // GET /user/by-nickname/{nickname} (optional)
  getUserByNickname: async (nickname: string): Promise<User> => {
    const response = await api.get<User>(`/user/by-nickname/${encodeURIComponent(nickname)}`);
    return response.data;
  }
};

export default userApi;
