import React, { createContext, useContext, useState, useEffect } from 'react';
import { setAuthToken } from '../services/apiService';

const AuthContext = createContext();

async function readAuthResponse(response, action) {
  const text = await response.text();
  let data = null;
  if (text.trim()) {
    try {
      data = JSON.parse(text);
    } catch {
      if (!response.ok) {
        throw new Error(`${action} service returned an unexpected response (HTTP ${response.status}). Make sure the Spring Boot backend is running.`);
      }
      throw new Error(`${action} service returned an unreadable response. Please try again.`);
    }
  }

  if (!response.ok) {
    const fieldErrors = data?.errors && typeof data.errors === 'object'
      ? Object.entries(data.errors).map(([field, message]) => `${field}: ${message}`).join('; ')
      : '';
    throw new Error(
      [data?.detail || data?.message || data?.title, fieldErrors].filter(Boolean).join(' — ') ||
      `${action} failed (HTTP ${response.status}). Make sure the Spring Boot backend is running.`,
    );
  }
  return data;
}

export const useAuth = () => useContext(AuthContext);

export const AuthProvider = ({ children }) => {
  const [token, setToken] = useState(() => {
    if (typeof window !== 'undefined') {
      const stored = localStorage.getItem('agri_token');
      return stored || sessionStorage.getItem('agri_token');
    }
    return null;
  });
  const [user, setUser] = useState(() => {
    if (typeof window === 'undefined') return null;
    try { return JSON.parse(localStorage.getItem('agri_user') || 'null'); }
    catch { return null; }
  });
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    const loadToken = () => {
      if (typeof window !== 'undefined') {
        const stored = localStorage.getItem('agri_token');
        if (stored) {
          setToken(stored);
          setAuthToken(stored);
        }
      }
      setIsLoading(false);
    };

    loadToken();

    const checkAuth = setInterval(() => {
      if (!token) {
        setUser(null);
      }
    }, 30000);

    return () => clearInterval(checkAuth);
  }, [token]);

  const login = async (credentials) => {
    let response;
    try {
      response = await fetch('/api/v1/auth/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(credentials),
      });
    } catch {
      throw new Error('Cannot reach the login service. Make sure Spring Boot is running on port 8080.');
    }

    const data = await readAuthResponse(response, 'Login');
    if (!data?.accessToken) {
      throw new Error('Login service did not return a sign-in token. Please try again or check the backend.');
    }

    setToken(data.accessToken);
    localStorage.setItem('agri_token', data.accessToken);
    setAuthToken(data.accessToken);
    setUser(data.user);
    localStorage.setItem('agri_user', JSON.stringify(data.user));
  };

  const register = async (userData) => {
    let response;
    try {
      response = await fetch('/api/v1/auth/register', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(userData),
      });
    } catch {
      throw new Error('Cannot reach the registration service. Make sure Spring Boot is running on port 8080.');
    }

    const data = await readAuthResponse(response, 'Registration');

    // Registration does not issue a token; the user signs in afterwards.
    if (data.accessToken) {
      setToken(data.accessToken);
      localStorage.setItem('agri_token', data.accessToken);
      setAuthToken(data.accessToken);
      setUser(data.user);
      localStorage.setItem('agri_user', JSON.stringify(data.user));
    }
  };

  const logout = () => {
    setToken(null);
    setUser(null);
    setAuthToken(null);
    localStorage.removeItem('agri_token');
    localStorage.removeItem('agri_user');
    sessionStorage.removeItem('agri_token');
  };

  const isAuthenticated = !!token;

  if (isLoading) {
    return <div className="min-h-screen flex items-center justify-center">Loading...</div>;
  }

  return (
    <AuthContext.Provider
      value={{ token, user, isLoading, login, register, logout, isAuthenticated }}
    >
      {children}
    </AuthContext.Provider>
  );
};
