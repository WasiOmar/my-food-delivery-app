import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import MenuItem from '../components/MenuItem';
import { soapClient } from '../utils/soapClient';

function RestaurantDetails() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [restaurant, setRestaurant] = useState(null);
  const [menu, setMenu] = useState([]);
  const [cart, setCart] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    loadData();
  }, [id]);

  const loadData = async () => {
    setLoading(true);
    setError('');
    try {
      const [restRes, menuRes] = await Promise.all([
        soapClient.request('restaurant', 'getRestaurantDetails', { restaurantId: id }),
        soapClient.request('menu', 'getRestaurantMenu', { restaurantId: id })
      ]);
      setRestaurant(restRes);

      // Extract and normalize menuItem array
      const normalizeItem = (item) => {
        // Convert available to boolean
        let avail = false;
        if (typeof item.available === 'boolean') {
          avail = item.available;
        } else if (typeof item.available === 'number') {
          avail = item.available === 1;
        } else if (typeof item.available === 'string') {
          avail = item.available === '1' || item.available.toLowerCase() === 'true';
        } else if (item.available && typeof item.available === 'object') {
          const text = item.available._text || item.available._;
          if (text) {
            avail = text === '1' || text === 'true';
          }
        }
        return { ...item, available: avail };
      };

      let menuItems = [];
      if (menuRes) {
        console.log('menuRes from backend:', menuRes);
        // Determine the source of menu items: either menuRes.menuItem if it exists, or menuRes itself
        const itemsSource = menuRes.menuItem !== undefined ? menuRes.menuItem : menuRes;
        console.log('itemsSource:', itemsSource);
        if (Array.isArray(itemsSource)) {
          menuItems = itemsSource.map(normalizeItem);
        } else if (itemsSource) {
          menuItems = [normalizeItem(itemsSource)];
        }
      } else {
        console.log('menuRes is null/undefined');
      }
      console.log('Final menuItems:', menuItems);
      setMenu(menuItems);
    } catch (err) {
      setError('Failed to load restaurant details');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const addToCart = (item) => {
    setCart([...cart, { ...item, quantity: 1 }]);
  };

  const updateQuantity = (itemId, newQty) => {
    if (newQty < 1) {
      setCart(cart.filter(item => item.itemId !== itemId));
    } else {
      setCart(cart.map(item =>
        item.itemId === itemId ? { ...item, quantity: newQty } : item
      ));
    }
  };

  const total = cart.reduce((sum, item) => sum + parseFloat(item.price) * item.quantity, 0);

  const handleCheckout = () => {
    localStorage.setItem('checkoutCart', JSON.stringify(cart));
    localStorage.setItem('restaurantInfo', JSON.stringify({
      id: restaurant.restaurantId,
      name: restaurant.name
    }));
    navigate('/checkout');
  };

  if (loading) return <div className="loading">Loading...</div>;
  if (error) return <div className="error-message">{error}</div>;

  return (
    <div className="restaurant-details">
      <button onClick={() => navigate('/')} className="btn-back">← Back to Restaurants</button>

      <div className="restaurant-info">
        <h1>{restaurant?.name}</h1>
        <div className="info-grid">
          <p><strong>📍 Location:</strong> {restaurant?.location}</p>
          <p><strong>🍴 Cuisine:</strong> {restaurant?.cuisineType}</p>
          <p><strong>📞 Phone:</strong> {restaurant?.phoneNumber}</p>
          <p><strong>🕐 Hours:</strong> {restaurant?.openingHours}</p>
          <p className={restaurant?.isOpen ? 'status-open' : 'status-closed'}>
            {restaurant?.isOpen ? '🟢 Currently Open' : '🔴 Currently Closed'}
          </p>
        </div>
      </div>

      <div className="menu-section">
        <h2>Menu</h2>
        {menu.length === 0 ? (
          <p>No menu items available</p>
        ) : (
          <div className="menu-grid">
            {menu.map((item) => (
              <MenuItem
                key={item.itemId}
                item={item}
                quantity={cart.find(c => c.itemId === item.itemId)?.quantity || 0}
                onChangeQuantity={(id, qty) => updateQuantity(id, qty)}
                onAddToCart={addToCart}
              />
            ))}
          </div>
        )}
      </div>

      {cart.length > 0 && (
        <div className="cart-summary">
          <h3>Your Cart</h3>
          <ul>
            {cart.map(item => (
              <li key={item.itemId}>
                {item.name} x {item.quantity} = ${(parseFloat(item.price) * item.quantity).toFixed(2)}
              </li>
            ))}
          </ul>
          <div className="cart-total">
            <strong>Total: ${total.toFixed(2)}</strong>
          </div>
          <button onClick={handleCheckout} className="btn-checkout">
            Proceed to Checkout
          </button>
        </div>
      )}
    </div>
  );
}

export default RestaurantDetails;
