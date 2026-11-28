

import api from './api';

export const getDrivers = async () => (await api.get('/ms1/drivers')).data;
export const createDriver = async (data) => (await api.post('/ms1/drivers', data)).data;

/**
 * Register a new account.
 * POST /ms1/signup
 */
export const signup = async (username, password, role = 'USER') => {
  const response = await api.post('/ms1/signup', { username, password, role }, { skipAuth: true });
  return response.data;
  // Success: { message, username, role }
};

/**
 * Sign in and receive a JWT.
 * POST /ms1/signin
 */
export const signin = async (username, password) => {
  const response = await api.post('/ms1/signin', { username, password }, { skipAuth: true });
  return response.data;
  // Success: { token: "...", username: "...", role: "USER"|"ADMIN" }
};

/**
 * Decode the JWT payload without verification (client-side display only).
 * Real validation happens on the backend on every protected request.
 */
export const parseJWT = (token) => {
  try {
    const base64Url = token.split('.')[1];
    const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
    const json = decodeURIComponent(
      atob(base64)
        .split('')
        .map((c) => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2))
        .join('')
    );
    return JSON.parse(json);
    // Returns: { sub: username, userId: number, role: "USER"|"DRIVER"|"ADMIN", iat, exp }
  } catch {
    return null;
  }
};

/**
 * Persist auth state to localStorage after a successful signin.
 * AuthResponse fields: token, username, role (USER, DRIVER or ADMIN)
 * userId comes from the JWT payload.
 */
export const storeAuth = (authResponse) => {
  const { token, username, role } = authResponse;
  localStorage.setItem('token', token);
  localStorage.setItem('username', username);
  localStorage.setItem('role', role);

  // Extract userId from JWT payload
  const payload = parseJWT(token);
  if (payload?.userId != null) {
    localStorage.setItem('userId', String(payload.userId));
  }
};

/**
 * Remove all auth data from localStorage (logout).
 */
export const clearAuth = () => {
  localStorage.removeItem('token');
  localStorage.removeItem('username');
  localStorage.removeItem('role');
  localStorage.removeItem('userId');
};

/**
 * Read current auth state from localStorage.
 */
export const getAuthState = () => ({
  ...(() => {
    const token = localStorage.getItem('token');
    const payload = token ? parseJWT(token) : null;
    if (!payload?.exp || payload.exp * 1000 <= Date.now()) {
      clearAuth();
      return { token: null, username: null, role: null, userId: null };
    }
    return {
      token,
      username: localStorage.getItem('username'),
      role: localStorage.getItem('role'),
      userId: localStorage.getItem('userId'),
    };
  })(),
});
