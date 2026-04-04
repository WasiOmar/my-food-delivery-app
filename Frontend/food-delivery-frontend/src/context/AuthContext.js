import React, { createContext, useState, useContext } from 'react';
import { soapClient } from '../utils/soapClient';

const AuthContext = createContext({});

export const useAuth = () => useContext(AuthContext);

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(() => {
    const saved = localStorage.getItem('user');
    return saved ? JSON.parse(saved) : null;
  });

  const login = async (email, password) => {
    try {
      let response = await soapClient.request('user', 'authenticateUser', { email, password });

      // If response is wrapped in { user: {...} }, unwrap it
      if (response && typeof response === 'object' && 'user' in response && response.user && response.user.userId) {
        response = response.user;
      }

      if (response && response.userId) {
        const userData = {
          userId: parseInt(response.userId),
          name: response.name,
          email: response.email,
          isAdmin: response.isAdmin || false
        };
        setUser(userData);
        localStorage.setItem('user', JSON.stringify(userData));
        return { success: true };
      }
      return { success: false, message: 'Invalid credentials' };
    } catch (error) {
      console.error('Login error:', error);
      return { success: false, message: error.message };
    }
  };

  const register = async (name, email, password) => {
    try {
      const response = await soapClient.request('user', 'registerUser', {
        user: { name, email, password }
      });

      if (response) {
        const userId = parseInt(response);
        const userData = { userId, name, email };
        setUser(userData);
        localStorage.setItem('user', JSON.stringify(userData));
        return { success: true };
      }
      return { success: false, message: 'Registration failed' };
    } catch (error) {
      return { success: false, message: error.message };
    }
  };

  const logout = () => {
    setUser(null);
    localStorage.removeItem('user');
  };

  return (
    <AuthContext.Provider value={{ user, login, register, logout }}>
      {children}
    </AuthContext.Provider>
  );
};
