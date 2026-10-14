import { AuthResponse, User, UserProfile } from '../types';
import { request, setAuthToken } from './api';

export const authService = {
  async register(name: string, email: string, password: string, role: string): Promise<AuthResponse> {
    const res = await request<AuthResponse>('/auth/register', {
      method: 'POST',
      body: JSON.stringify({ name, email, password, role }),
    });
    if (res.token) {
      setAuthToken(res.token);
      const user: User = {
        id: res.userId || 0,
        name: res.name || name,
        email: res.email,
        role: res.role,
      };
      localStorage.setItem('hirestack_user', JSON.stringify(user));
    }
    return res;
  },

  async login(email: string, password: string): Promise<AuthResponse> {
    const res = await request<AuthResponse>('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email, password }),
    });
    if (res.token) {
      setAuthToken(res.token);
      const user: User = {
        id: res.userId || 0,
        name: res.name || email.split('@')[0],
        email: res.email,
        role: res.role,
      };
      localStorage.setItem('hirestack_user', JSON.stringify(user));
    }
    return res;
  },

  async getMe(): Promise<User | null> {
    try {
      const res = await request<AuthResponse>('/auth/me');
      const user: User = {
        id: res.userId || 0,
        name: res.name || res.email.split('@')[0],
        email: res.email,
        role: res.role,
      };
      localStorage.setItem('hirestack_user', JSON.stringify(user));
      return user;
    } catch {
      return null;
    }
  },

  async getProfile(): Promise<UserProfile> {
    return request<UserProfile>('/users/profile');
  },

  getStoredUser(): User | null {
    const data = localStorage.getItem('hirestack_user');
    if (!data) return null;
    try {
      return JSON.parse(data);
    } catch {
      return null;
    }
  },

  logout(): void {
    setAuthToken(null);
    localStorage.removeItem('hirestack_user');
  },
};
