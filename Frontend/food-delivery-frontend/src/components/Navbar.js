import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <nav className="navbar">
      <Link to="/" className="logo">🍔 Food Delivery</Link>
      <div className="nav-links">
        <Link to="/browse">Browse Restaurants</Link>
        {user ? (
          <>
            <span className="welcome">Hello, {user.name}</span>
            <Link to="/profile">Profile</Link>
            {user.isAdmin && <Link to="/admin">Admin Dashboard</Link>}
            {user.isAdmin && <Link to="/admin/restaurants">Update Restaurants</Link>}
            {user.isAdmin && <Link to="/restaurant/register">Register Restaurant</Link>}
            <button onClick={handleLogout} className="btn-logout">Logout</button>
          </>
        ) : (
          <>
            <Link to="/login">Login</Link>
            <Link to="/register" className="btn-register">Register</Link>
          </>
        )}
      </div>
    </nav>
  );
}

export default Navbar;
