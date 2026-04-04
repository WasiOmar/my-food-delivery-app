import React, { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import { soapClient } from '../utils/soapClient';

function UserProfile() {
  const { user } = useAuth();
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    if (user?.userId) {
      loadProfile();
    }
  }, [user]);

  const loadProfile = async () => {
    try {
      const response = await soapClient.request('user', 'getUserProfile', {
        userId: user.userId
      });
      // Normalize orderHistory to always be an array
      if (response?.orderHistory && !Array.isArray(response.orderHistory)) {
        response.orderHistory = [response.orderHistory];
      }
      setProfile(response);
    } catch (err) {
      setError('Failed to load profile');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  if (loading) return <div className="loading">Loading profile...</div>;
  if (error) return <div className="error-message">{error}</div>;

  return (
    <div className="user-profile">
      <h1>My Profile</h1>
      <div className="profile-card">
        <p><strong>👤 Name:</strong> {profile?.name}</p>
        <p><strong>📧 Email:</strong> {profile?.email}</p>
        <p><strong>🆔 User ID:</strong> {profile?.userId}</p>
      </div>

      <div className="order-history">
        <h2>Order History</h2>
        {profile?.orderHistory?.length > 0 ? (
          <div className="orders-list">
            {profile.orderHistory.map((order) => (
              <div key={order.orderId} className="order-card">
                <div className="order-header">
                  <strong>Order #{order.orderId}</strong>
                  <span className={`status status-${order.orderStatus?.toLowerCase().replace(' ', '-')}`}>
                    {order.orderStatus}
                  </span>
                </div>
                <p><strong>Restaurant:</strong> {order.restaurantName || 'N/A'}</p>
                <p><strong>Delivery Address:</strong> {order.deliveryAddress}</p>
                <p><strong>Total:</strong> ${parseFloat(order.totalAmount).toFixed(2)}</p>
                <p><strong>Payment:</strong> {order.paymentStatus}</p>
                <p><strong>Date:</strong> {order.orderDate}</p>
                {order.items && order.items.length > 0 && (
                  <div className="order-items">
                    <strong>Items:</strong>
                    <ul>
                      {order.items.map((item, idx) => (
                        <li key={idx}>
                          {item.menuItem?.name || 'Item'} x {item.quantity}
                          {item.menuItem?.price && ` - $${(parseFloat(item.menuItem.price) * item.quantity).toFixed(2)}`}
                        </li>
                      ))}
                    </ul>
                  </div>
                )}
              </div>
            ))}
          </div>
        ) : (
          <div className="empty-state">
            <p>No orders yet. Start ordering! 🍕</p>
            <button onClick={() => window.history.back()} className="btn-primary">
              Browse Restaurants
            </button>
          </div>
        )}
      </div>
    </div>
  );
}

export default UserProfile;
