import React from 'react';
import { useNavigate } from 'react-router-dom';

function HomePage() {
  const navigate = useNavigate();

  return (
    <div className="home-page welcome-page">
      <div className="welcome-content">
        <h1>🍽️ MyFoodApp</h1>
        <p className="tagline">Your favorite food, delivered to your door</p>
        <div className="features">
          <h3>Features</h3>
          <ul>
            <li>🔍 Find restaurants near you</li>
            <li>📱 Place orders online</li>
            <li>📍 Track your order status</li>
            <li>💳 Secure payments</li>
            <li>👨‍🍳 Restaurant management tools</li>
            <li>📋 Order tracking</li>
            <li>👤 User profiles</li>
          </ul>
        </div>
        <button onClick={() => navigate('/browse')} className="btn-browse">
          Browse Restaurants
        </button>
      </div>
    </div>
  );
}

export default HomePage;
