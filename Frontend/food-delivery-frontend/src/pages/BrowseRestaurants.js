import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import RestaurantCard from '../components/RestaurantCard';
import { soapClient } from '../utils/soapClient';

function BrowseRestaurants() {
  const [address, setAddress] = useState('');
  const [restaurants, setRestaurants] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const navigate = useNavigate();

  const searchRestaurants = async () => {
    if (!address.trim()) return;

    setLoading(true);
    setError('');
    try {
      const response = await soapClient.request('restaurant', 'getRestaurants', {
        deliveryAddress: address
      });
      const normalized = Array.isArray(response) ? response : (response ? [response] : []);
      setRestaurants(normalized);
    } catch (err) {
      setError('Failed to fetch restaurants. Please try again.');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const handleKeyPress = (e) => {
    if (e.key === 'Enter') searchRestaurants();
  };

  return (
    <div className="browse-page">
      <div className="search-section">
        <h1>Find Restaurants</h1>
        <div className="search-box">
          <input
            type="text"
            placeholder="Enter your delivery address..."
            value={address}
            onChange={(e) => setAddress(e.target.value)}
            onKeyPress={handleKeyPress}
          />
          <button onClick={searchRestaurants} disabled={loading}>
            {loading ? 'Searching...' : 'Search'}
          </button>
        </div>
      </div>

      {error && <div className="error-message">{error}</div>}

      {restaurants.length > 0 && (
        <div className="results-info">
          Found {restaurants.length} restaurant{restaurants.length !== 1 ? 's' : ''}
        </div>
      )}

      <div className="restaurant-list">
        {restaurants.map((restaurant) => (
          <RestaurantCard key={restaurant.restaurantId} restaurant={restaurant} />
        ))}
      </div>

      {restaurants.length === 0 && !loading && !error && (
        <div className="empty-state">
          <p>Enter an address to see available restaurants</p>
        </div>
      )}
    </div>
  );
}

export default BrowseRestaurants;
