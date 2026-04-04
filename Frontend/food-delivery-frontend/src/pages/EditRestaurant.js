import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { soapClient } from '../utils/soapClient';

function EditRestaurant() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [form, setForm] = useState({
    name: '',
    location: '',
    cuisineType: '',
    phoneNumber: '',
    openingHours: '',
    isOpen: true
  });
  const [loading, setLoading] = useState(true);
  const [message, setMessage] = useState('');

  useEffect(() => {
    loadRestaurant();
  }, [id]);

  const loadRestaurant = async () => {
    setLoading(true);
    try {
      const response = await soapClient.request('restaurant', 'getRestaurantDetails', {
        restaurantId: parseInt(id)
      });
      setForm({
        name: response.name,
        location: response.location,
        cuisineType: response.cuisineType,
        phoneNumber: response.phoneNumber,
        openingHours: response.openingHours,
        isOpen: response.isOpen
      });
      setMessage('');
    } catch (err) {
      console.error(err);
      setMessage('Failed to load restaurant');
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setMessage('');
    try {
      await soapClient.request('restaurant', 'updateRestaurant', {
        restaurant: {
          restaurantId: parseInt(id),
          ...form
        }
      });
      setMessage('Restaurant updated successfully!');
      setTimeout(() => navigate('/admin/restaurants'), 1500);
    } catch (err) {
      setMessage('Error: ' + (err.message || 'Update failed'));
    } finally {
      setLoading(false);
    }
  };

  const handleChange = (e) => {
    const { name, value, type, checked } = e.target;
    setForm({
      ...form,
      [name]: type === 'checkbox' ? checked : value
    });
  };

  if (loading && !form.name) return <div className="loading">Loading...</div>;

  return (
    <div className="edit-restaurant">
      <button onClick={() => navigate(-1)} className="btn-back">← Back</button>
      <h1>Edit Restaurant</h1>
      {message && <div className={`message ${message.includes('Error') || message.includes('failed') ? 'error' : 'success'}`}>{message}</div>}
      <form onSubmit={handleSubmit} className="form-section">
        <input
          type="text"
          name="name"
          placeholder="Restaurant Name"
          value={form.name}
          onChange={handleChange}
          required
        />
        <input
          type="text"
          name="location"
          placeholder="Location"
          value={form.location}
          onChange={handleChange}
          required
        />
        <input
          type="text"
          name="cuisineType"
          placeholder="Cuisine Type (e.g., Italian, Chinese)"
          value={form.cuisineType}
          onChange={handleChange}
          required
        />
        <input
          type="tel"
          name="phoneNumber"
          placeholder="Phone Number"
          value={form.phoneNumber}
          onChange={handleChange}
          required
        />
        <input
          type="text"
          name="openingHours"
          placeholder="Opening Hours (e.g., 9AM - 11PM)"
          value={form.openingHours}
          onChange={handleChange}
          required
        />
        <label className="checkbox-label">
          <input
            type="checkbox"
            name="isOpen"
            checked={form.isOpen}
            onChange={handleChange}
          />
          Currently Open
        </label>
        <button type="submit" disabled={loading}>
          {loading ? 'Saving...' : 'Save Changes'}
        </button>
      </form>
    </div>
  );
}

export default EditRestaurant;
