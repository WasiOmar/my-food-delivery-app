import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { soapClient } from '../utils/soapClient';

function Checkout() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [cart, setCart] = useState([]);
  const [deliveryAddress, setDeliveryAddress] = useState('');
  const [paymentMethod, setPaymentMethod] = useState('Credit Card');
  const [loading, setLoading] = useState(false);
  const [orderResult, setOrderResult] = useState(null);
  const [error, setError] = useState('');
  const [restaurantInfo, setRestaurantInfo] = useState(null);

  useEffect(() => {
    const savedCart = localStorage.getItem('checkoutCart');
    const savedRestaurant = localStorage.getItem('restaurantInfo');

    if (!savedCart) {
      navigate('/');
      return;
    }

    setCart(JSON.parse(savedCart));
    if (savedRestaurant) {
      setRestaurantInfo(JSON.parse(savedRestaurant));
    }
  }, [navigate]);

  const total = cart.reduce((sum, item) => sum + parseFloat(item.price) * item.quantity, 0);

  const handlePlaceOrder = async () => {
    if (!deliveryAddress.trim()) {
      setError('Please enter delivery address');
      return;
    }

    setLoading(true);
    setError('');
    try {
      const itemIds = cart.map(item => item.itemId);
      const quantities = cart.map(item => item.quantity);

      const response = await soapClient.request('order', 'placeOrder', {
        restaurantId: parseInt(restaurantInfo?.id || cart[0].restaurantId),
        userId: user.userId,
        deliveryAddress,
        itemIds,
        quantities
      });

      setOrderResult(response);

      // Process payment automatically (mock)
      try {
        await soapClient.request('payment', 'processPayment', {
          orderId: parseInt(response.orderId),
          paymentMethod
        });
      } catch (paymentErr) {
        console.warn('Payment processing failed:', paymentErr);
      }

      localStorage.removeItem('checkoutCart');
      localStorage.removeItem('restaurantInfo');
      setCart([]);
    } catch (err) {
      setError('Order failed: ' + (err.message || 'Unknown error'));
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  if (orderResult) {
    return (
      <div className="checkout-success">
        <div className="success-card">
          <h1>✅ Order Placed Successfully!</h1>
          <div className="order-confirmation">
            <p><strong>Order ID:</strong> {orderResult.orderId}</p>
            <p><strong>Status:</strong> {orderResult.message}</p>
            <p><strong>Estimated Delivery:</strong> {orderResult.estimatedDeliveryTime}</p>
          </div>
          <div className="actions">
            <button onClick={() => navigate('/profile')} className="btn-primary">
              View My Orders
            </button>
            <button onClick={() => navigate('/')} className="btn-secondary">
              Back to Home
            </button>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="checkout">
      <button onClick={() => navigate(-1)} className="btn-back">← Back</button>

      <h1>Checkout</h1>

      {error && <div className="error-message">{error}</div>}

      <div className="checkout-grid">
        <div className="order-summary">
          <h2>Order Summary</h2>
          {restaurantInfo && (
            <p className="restaurant-name">From: {restaurantInfo.name}</p>
          )}
          <ul className="cart-items">
            {cart.map(item => (
              <li key={item.itemId}>
                <span>{item.name} x {item.quantity}</span>
                <span>${(parseFloat(item.price) * item.quantity).toFixed(2)}</span>
              </li>
            ))}
          </ul>
          <div className="cart-total">
            <strong>Total: ${total.toFixed(2)}</strong>
          </div>
        </div>

        <div className="checkout-form">
          <h2>Delivery Details</h2>
          <form onSubmit={(e) => { e.preventDefault(); handlePlaceOrder(); }}>
            <input
              type="text"
              placeholder="Delivery Address"
              value={deliveryAddress}
              onChange={(e) => setDeliveryAddress(e.target.value)}
              required
            />

            <h3>Payment Method</h3>
            <select
              value={paymentMethod}
              onChange={(e) => setPaymentMethod(e.target.value)}
            >
              <option value="Credit Card">Credit Card</option>
              <option value="Cash on Delivery">Cash on Delivery</option>
              <option value="PayPal">PayPal</option>
            </select>

            <button type="submit" className="btn-place-order" disabled={loading}>
              {loading ? 'Placing Order...' : `Place Order - $${total.toFixed(2)}`}
            </button>
          </form>
        </div>
      </div>
    </div>
  );
}

export default Checkout;
