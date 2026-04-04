import React, { useState, useEffect } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { soapClient } from '../utils/soapClient';

function UpdateRestaurants() {
  const [restaurants, setRestaurants] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    loadRestaurants();
  }, []);

  const loadRestaurants = async () => {
    setLoading(true);
    setError('');
    try {
      // Get all restaurants by passing empty address
      const response = await soapClient.request('restaurant', 'getRestaurants', {
        deliveryAddress: ''
      });
      const normalized = Array.isArray(response) ? response : (response ? [response] : []);
      setRestaurants(normalized);
    } catch (err) {
      console.error('Failed to load restaurants:', err);
      setError('Failed to load restaurants');
    } finally {
      setLoading(false);
    }
  };

  if (loading) return <div className="loading">Loading restaurants...</div>;
  if (error) return <div className="error-message">{error}</div>;

  return (
    <div className="admin-restaurants">
      <button onClick={() => navigate(-1)} className="btn-back">← Back</button>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '20px' }}>
        <h1>Update Restaurants</h1>
        <Link to="/restaurant/register" className="btn-add">Add New Restaurant</Link>
      </div>

      {restaurants.length === 0 ? (
        <p>No restaurants found.</p>
      ) : (
        <table className="admin-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>Name</th>
              <th>Location</th>
              <th>Cuisine</th>
              <th>Phone</th>
              <th>Hours</th>
              <th>Status</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {restaurants.map(r => (
              <tr key={r.restaurantId}>
                <td>{r.restaurantId}</td>
                <td>{r.name}</td>
                <td>{r.location}</td>
                <td>{r.cuisineType}</td>
                <td>{r.phoneNumber}</td>
                <td>{r.openingHours}</td>
                <td>{r.isOpen ? '🟢 Open' : '🔴 Closed'}</td>
                <td>
                  <Link to={`/restaurant/${r.restaurantId}/menu`} className="btn-menu">
                    Manage Menu
                  </Link>
                  <Link to={`/restaurant/${r.restaurantId}/edit`} className="btn-edit">
                    Edit Info
                  </Link>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}

export default UpdateRestaurants;
