import { ApiError } from '../types';

const API_BASE = '/api';

export function getAuthToken(): string | null {
  return localStorage.getItem('hirestack_token');
}

export function setAuthToken(token: string | null): void {
  if (token) {
    localStorage.setItem('hirestack_token', token);
  } else {
    localStorage.removeItem('hirestack_token');
  }
}

export async function request<T>(
  endpoint: string,
  options: RequestInit = {}
): Promise<T> {
  const token = getAuthToken();
  const headers = new Headers(options.headers || {});

  if (!headers.has('Content-Type') && !(options.body instanceof FormData)) {
    headers.set('Content-Type', 'application/json');
  }

  if (token) {
    headers.set('Authorization', `Bearer ${token}`);
  }

  const response = await fetch(`${API_BASE}${endpoint}`, {
    ...options,
    headers,
  });

  const contentType = response.headers.get('content-type');
  const isJson = contentType && contentType.includes('application/json');
  const data = isJson ? await response.json() : await response.text();

  if (!response.ok) {
    if (response.status === 401 && !endpoint.includes('/auth/login')) {
      // Token might be expired or invalid
      setAuthToken(null);
      localStorage.removeItem('hirestack_user');
      window.dispatchEvent(new Event('auth:unauthorized'));
    }

    const error: ApiError = typeof data === 'object' && data !== null
      ? data
      : {
          status: response.status,
          message: typeof data === 'string' && data.length > 0 ? data : 'Request failed',
        };
    throw error;
  }

  return data as T;
}
