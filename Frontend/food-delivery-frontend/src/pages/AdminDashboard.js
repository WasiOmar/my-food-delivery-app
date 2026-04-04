import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { soapClient } from '../utils/soapClient';

function AdminDashboard() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [message, setMessage] = useState('');

  useEffect(() => {
    // Redirect if not admin
    if (!user?.isAdmin) {
      navigate('/');
      return;
    }
    loadPendingOrders();
  }, [user, navigate]);

  const loadPendingOrders = async () => {
    setLoading(true);
    setMessage('');
    try {
      const response = await soapClient.request('admin', 'getPendingOrders', {});
      console.log('Pending orders response from backend:', response);
      console.log('Response type:', typeof response, 'Is array:', Array.isArray(response));
      // Handle different response structures
      let ordersArray = [];
      if (response) {
        if (Array.isArray(response)) {
          ordersArray = response;
        } else if (response.order) {
          ordersArray = Array.isArray(response.order) ? response.order : [response.order];
        } else if (response._text) {
          // Sometimes entire response is wrapped in _text as string that needs parsing
          try {
            ordersArray = JSON.parse(response._text);
            if (!Array.isArray(ordersArray)) {
              ordersArray = [ordersArray];
            }
          } catch (e) {
            console.error('Failed to parse _text as JSON:', e);
          }
        }
      }
      console.log('Final ordersArray:', ordersArray);
      setOrders(ordersArray);
    } catch (err) {
      console.error('Failed to load pending orders:', err);
      setMessage('Failed to load pending orders');
    } finally {
      setLoading(false);
    }
  };

  const handleApprove = async (orderId) => {
    try {
      await soapClient.request('admin', 'approveOrder', { orderId });
      // Refresh list
      loadPendingOrders();
      setMessage('Order approved!');
    } catch (err) {
      console.error('Failed to approve order:', err);
      setMessage('Failed to approve order');
    }
  };

  if (!user?.isAdmin) {
    return null; // will redirect
  }

  return (
    <div className="admin-dashboard">
      <button onClick={() => navigate('/')} className="btn-back">← Back to Home</button>
      <h1>Admin Dashboard</h1>

      {message && <div className="message">{message}</div>}

      {loading ? (
        <p>Loading pending orders...</p>
      ) : orders.length === 0 ? (
        <p>No pending orders to approve.</p>
      ) : (
        <table className="admin-table">
          <thead>
            <tr>
              <th>Order ID</th>
              <th>User</th>
              <th>Restaurant</th>
              <th>Total</th>
              <th>Status</th>
              <th>Payment</th>
              <th>Action</th>
            </tr>
          </thead>
          <tbody>
            {orders.map((order) => (
              <tr key={order.orderId}>
                <td>{order.orderId}</td>
                <td>{order.userName}</td>
                <td>{order.restaurantName}</td>
                <td>${parseFloat(order.totalAmount).toFixed(2)}</td>
                <td>{order.orderStatus}</td>
                <td>{order.paymentStatus}</td>
                <td>
                  <button
                    onClick={() => handleApprove(order.orderId)}
                    className="btn-approve"
                  >
                    Mark Delivered
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}

export default AdminDashboard;
