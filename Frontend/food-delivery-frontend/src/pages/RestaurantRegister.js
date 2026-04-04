import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { soapClient } from '../utils/soapClient';

function RestaurantRegister() {
  const [name, setName] = useState('');
  const [location, setLocation] = useState('');
  const [cuisineType, setCuisineType] = useState('');
  const [phoneNumber, setPhoneNumber] = useState('');
  const [openingHours, setOpeningHours] = useState('');
  const [error, setError] = useState('');
  const [success, setSuccess] = useState(false);
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      const response = await soapClient.request('restaurant', 'registerRestaurant', {
        restaurant: {
          name,
          location,
          cuisineType,
          phoneNumber,
          openingHours,
          isOpen: true
        }
      });

      if (response === true || response === 'true') {
        setSuccess(true);
        setTimeout(() => {
          navigate('/');
        }, 1500);
      } else {
        setError('Failed to register restaurant');
      }
    } catch (err) {
      setError('Error: ' + (err.message || 'Unknown error'));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-container">
      <div className="auth-card">
        <h2>Register New Restaurant</h2>
        {error && <div className="error-message">{error}</div>}
        {success && <div className="success-message">Restaurant registered successfully! Redirecting...</div>}
        <form onSubmit={handleSubmit}>
          <input
            type="text"
            placeholder="Restaurant Name"
            value={name}
            onChange={(e) => setName(e.target.value)}
            required
          />
          <input
            type="text"
            placeholder="Location"
            value={location}
            onChange={(e) => setLocation(e.target.value)}
            required
          />
          <input
            type="text"
            placeholder="Cuisine Type (e.g., Italian, Chinese, American)"
            value={cuisineType}
            onChange={(e) => setCuisineType(e.target.value)}
            required
          />
          <input
            type="tel"
            placeholder="Phone Number"
            value={phoneNumber}
            onChange={(e) => setPhoneNumber(e.target.value)}
            required
          />
          <input
            type="text"
            placeholder="Opening Hours (e.g., 9:00 AM - 11:00 PM)"
            value={openingHours}
            onChange={(e) => setOpeningHours(e.target.value)}
            required
          />
          <button type="submit" disabled={loading}>
            {loading ? 'Registering...' : 'Register Restaurant'}
          </button>
        </form>
        <button onClick={() => navigate('/')} className="btn-secondary">
          Cancel
        </button>
      </div>
    </div>
  );
}

export default RestaurantRegister;
