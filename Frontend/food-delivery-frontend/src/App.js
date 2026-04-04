import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import HomePage from './pages/HomePage';
import BrowseRestaurants from './pages/BrowseRestaurants';
import RestaurantDetails from './pages/RestaurantDetails';
import RegisterUser from './pages/RegisterUser';
import LoginUser from './pages/LoginUser';
import UserProfile from './pages/UserProfile';
import RestaurantRegister from './pages/RestaurantRegister';
import RestaurantMenuManage from './pages/RestaurantMenuManage';
import Checkout from './pages/Checkout';
import AdminDashboard from './pages/AdminDashboard';
import UpdateRestaurants from './pages/UpdateRestaurants';
import EditRestaurant from './pages/EditRestaurant';
import Navbar from './components/Navbar';
import './App.css';

function ProtectedRoute({ children }) {
  const { user } = useAuth();
  return user ? children : <Navigate to="/login" />;
}

function AdminRoute({ children }) {
  const { user } = useAuth();
  if (!user) return <Navigate to="/login" />;
  if (!user.isAdmin) return <Navigate to="/" />;
  return children;
}

function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <div className="App">
          <Navbar />
          <main className="main-content">
            <Routes>
              <Route path="/" element={<HomePage />} />
              <Route path="/browse" element={<BrowseRestaurants />} />
              <Route path="/register" element={<RegisterUser />} />
              <Route path="/login" element={<LoginUser />} />
              <Route path="/restaurant/:id" element={<RestaurantDetails />} />
              <Route path="/profile" element={
                <ProtectedRoute><UserProfile /></ProtectedRoute>
              } />
              <Route path="/restaurant/register" element={
                <AdminRoute><RestaurantRegister /></AdminRoute>
              } />
              <Route path="/restaurant/:id/menu" element={
                <AdminRoute><RestaurantMenuManage /></AdminRoute>
              } />
              <Route path="/checkout" element={
                <ProtectedRoute><Checkout /></ProtectedRoute>
              } />
              <Route path="/admin" element={
                <AdminRoute><AdminDashboard /></AdminRoute>
              } />
              <Route path="/admin/restaurants" element={
                <AdminRoute><UpdateRestaurants /></AdminRoute>
              } />
              <Route path="/restaurant/:id/edit" element={
                <AdminRoute><EditRestaurant /></AdminRoute>
              } />
            </Routes>
          </main>
        </div>
      </BrowserRouter>
    </AuthProvider>
  );
}

export default App;
