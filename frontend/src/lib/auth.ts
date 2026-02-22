import { writable, get } from 'svelte/store';
import axios from 'axios';
import { API_URL } from './config.js'

export interface AuthUser {
  token: string;
  userId: string;
  email: string;
}

function createAuthStore() {
  // Load from localStorage on init
  const stored = typeof localStorage !== 'undefined'
    ? localStorage.getItem('auth_user') : null;
  const initial: AuthUser | null = stored ? JSON.parse(stored) : null;

  const { subscribe, set } = writable<AuthUser | null>(initial);

  return {
    subscribe,
    signup: async (email: string, password: string) => {
      const res = await axios.post(`${API_URL}/api/auth/signup`, { email, password });
      const user: AuthUser = res.data;
      localStorage.setItem('auth_user', JSON.stringify(user));
      set(user);
      return user;
    },
    signin: async (email: string, password: string) => {
      const res = await axios.post(`${API_URL}/api/auth/signin`, { email, password });
      const user: AuthUser = res.data;
      localStorage.setItem('auth_user', JSON.stringify(user));
      set(user);
      return user;
    },
    signout: () => {
      localStorage.removeItem('auth_user');
      set(null);
    },
    getToken: (): string | null => {
      const user = get({ subscribe });
      return user?.token ?? null;
    }
  };
}

export const auth = createAuthStore();