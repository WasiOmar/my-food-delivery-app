import React from 'react';
import { Link } from 'react-router-dom';

function RestaurantCard({ restaurant }) {
  return (
    <div className="restaurant-card">
      <h3>{restaurant.name}</h3>
      <p className="cuisine">{restaurant.cuisineType}</p>
      <p className="location">📍 {restaurant.location}</p>
      <p className="status">
        {restaurant.isOpen === '1' || restaurant.isOpen === true ? '🟢 Open' : '🔴 Closed'}
      </p>
      <Link to={`/restaurant/${restaurant.restaurantId}`} className="btn-view">
        View Details
      </Link>
    </div>
  );
}

export default RestaurantCard;
