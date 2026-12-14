import { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { api, getStoredToken, setStoredToken } from '../services/api';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [recruiter, setRecruiter] = useState(null);
  const [loading, setLoading] = useState(true);

  const loadMe = useCallback(async () => {
    if (!getStoredToken()) {
      setRecruiter(null);
      setLoading(false);
      return;
    }
    try {
      const me = await api.auth.me();
      setRecruiter(me);
    } catch {
      setStoredToken(null);
      setRecruiter(null);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadMe();
  }, [loadMe]);

  const login = async (email, password) => {
    const res = await api.auth.login({ email, password });
    setStoredToken(res.token);
    setRecruiter(res.recruiter);
    return res.recruiter;
  };

  const register = async (fullName, email, companyName, password) => {
    const res = await api.auth.register({ fullName, email, companyName, password });
    setStoredToken(res.token);
    setRecruiter(res.recruiter);
    return res.recruiter;
  };

  const logout = () => {
    setStoredToken(null);
    setRecruiter(null);
  };

  return (
    <AuthContext.Provider value={{ recruiter, loading, login, register, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
}
