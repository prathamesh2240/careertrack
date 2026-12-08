import { createContext, useContext, useState, useCallback } from 'react';
import { authApi } from '../api/services';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    try {
      const saved = localStorage.getItem('careertrack_user');
      return saved ? JSON.parse(saved) : null;
    } catch {
      return null;
    }
  });
  const [token, setToken] = useState(() => localStorage.getItem('careertrack_token'));

  const saveSession = useCallback((authData) => {
    localStorage.setItem('careertrack_token', authData.accessToken);
    localStorage.setItem('careertrack_user', JSON.stringify(authData.user));
    setToken(authData.accessToken);
    setUser(authData.user);
  }, []);

  const login = useCallback(
    async (credentials) => {
      const data = await authApi.login(credentials);
      saveSession(data);
      return data;
    },
    [saveSession]
  );

  const register = useCallback(
    async (payload) => {
      const data = await authApi.register(payload);
      saveSession(data);
      return data;
    },
    [saveSession]
  );

  const updateUserSummary = useCallback((partial) => {
    setUser((prev) => {
      const next = { ...prev, ...partial };
      localStorage.setItem('careertrack_user', JSON.stringify(next));
      return next;
    });
  }, []);

  const logout = useCallback(() => {
    localStorage.removeItem('careertrack_token');
    localStorage.removeItem('careertrack_user');
    setToken(null);
    setUser(null);
  }, []);

  return (
    <AuthContext.Provider
      value={{
        user,
        token,
        isAuthenticated: Boolean(token),
        login,
        register,
        logout,
        updateUserSummary,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
}
