type QueryValue = string | number | boolean | null | undefined;

type RequestOptions = {
  params?: Record<string, QueryValue>;
};

type ApiResponse<T = any> = {
  data: T;
  headers: Record<string, string>;
  status: number;
};

type ApiErrorResponse = {
  data: any;
  status: number;
};

class ApiError extends Error {
  response: ApiErrorResponse;

  constructor(message: string, response: ApiErrorResponse) {
    super(message);
    this.name = 'ApiError';
    this.response = response;
  }
}

const apiBaseUrl = (import.meta.env.VITE_API_URL || '/api/v1').replace(/\/$/, '');

function buildUrl(path: string, params?: RequestOptions['params']): string {
  const normalizedPath = path.startsWith('/') ? path : `/${path}`;
  const url = new URL(`${apiBaseUrl}${normalizedPath}`, window.location.origin);

  Object.entries(params ?? {}).forEach(([key, value]) => {
    if (value !== undefined && value !== null) url.searchParams.set(key, String(value));
  });

  return url.toString();
}

async function parseResponse(response: Response): Promise<ApiResponse<any>> {
  const text = response.status === 204 ? '' : await response.text();
  let data: any = null;

  if (text) {
    try {
      data = JSON.parse(text);
    } catch {
      data = text;
    }
  }

  const headers: Record<string, string> = {};
  response.headers.forEach((value, key) => {
    headers[key.toLowerCase()] = value;
  });

  return { data, headers, status: response.status };
}

function clearSessionAndRedirect(): void {
  localStorage.removeItem('sportx_access_token');
  localStorage.removeItem('sportx_refresh_token');
  localStorage.removeItem('sportx_user');
  if (window.location.pathname !== '/login') window.location.assign('/login');
}

async function request<T = any>(
  method: string,
  path: string,
  body?: unknown,
  options?: RequestOptions,
): Promise<ApiResponse<T>> {
  const url = buildUrl(path, options?.params);
  const headers = new Headers({ Accept: 'application/json' });
  const token = localStorage.getItem('sportx_access_token');
  if (token) headers.set('Authorization', `Bearer ${token}`);
  if (body !== undefined) headers.set('Content-Type', 'application/json');

  const init: RequestInit = {
    method,
    headers,
    ...(body === undefined ? {} : { body: JSON.stringify(body) }),
  };

  let response = await fetch(url, init);

  const isAuthRequest = /\/auth\/(login|register|google|refresh|logout)$/.test(path);
  const refreshToken = localStorage.getItem('sportx_refresh_token');
  if (response.status === 401 && !isAuthRequest && refreshToken) {
    try {
      const current = localStorage.getItem('sportx_access_token');
      const newAccessToken = current && current !== token ? current : await rotate(refreshToken);

      const retryHeaders = new Headers(init.headers);
      retryHeaders.set('Authorization', `Bearer ${newAccessToken}`);
      response = await fetch(url, { ...init, headers: retryHeaders });
    } catch {
      clearSessionAndRedirect();
    }
  }

  const result = await parseResponse(response);
  if (!response.ok) {
    const payload = result.data as { message?: string; title?: string } | null;
    throw new ApiError(payload?.message || payload?.title || response.statusText, {
      data: result.data,
      status: response.status,
    });
  }

  return result as ApiResponse<T>;
}

const api = {
  get<T = any>(path: string, options?: RequestOptions): Promise<ApiResponse<T>> {
    return request<T>('GET', path, undefined, options);
  },
  post<T = any>(path: string, body?: unknown): Promise<ApiResponse<T>> {
    return request<T>('POST', path, body);
  },
  put<T = any>(path: string, body?: unknown): Promise<ApiResponse<T>> {
    return request<T>('PUT', path, body);
  },
  patch<T = any>(path: string, body?: unknown): Promise<ApiResponse<T>> {
    return request<T>('PATCH', path, body);
  },
  delete<T = any>(path: string): Promise<ApiResponse<T>> {
    return request<T>('DELETE', path);
  },
};

export default api;

let pendingRefresh: Promise<string> | undefined;

function rotate(refreshToken: string): Promise<string> {
  if (!pendingRefresh) {
    pendingRefresh = (async () => {
      const refreshResponse = await fetch(buildUrl('/auth/refresh'), {
        method: 'POST',
        headers: { Accept: 'application/json', 'Content-Type': 'application/json' },
        body: JSON.stringify({ refreshToken }),
      });
      const refreshed = await parseResponse(refreshResponse);
      const payload = refreshed.data as { data?: { accessToken?: string; refreshToken?: string } };
      const newAccessToken = payload?.data?.accessToken;

      if (!refreshResponse.ok || !newAccessToken) throw new Error('Token refresh failed');

      if (localStorage.getItem('sportx_refresh_token') !== refreshToken) throw new Error('Session changed');
      localStorage.setItem('sportx_access_token', newAccessToken);
      if (payload.data?.refreshToken) {
        localStorage.setItem('sportx_refresh_token', payload.data.refreshToken);
      }

      return newAccessToken;
    })().finally(() => { pendingRefresh = undefined; });
  }
  return pendingRefresh;
}
