import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { soapClient } from '../utils/soapClient';

function RestaurantMenuManage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [menu, setMenu] = useState([]);
  const [form, setForm] = useState({
    itemId: 0,
    name: '',
    description: '',
    price: '',
    available: true
  });
  const [message, setMessage] = useState('');
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    loadMenu();
  }, [id]);

  const loadMenu = async () => {
    setLoading(true);
    try {
      const response = await soapClient.request('menu', 'getRestaurantMenu', {
        restaurantId: id
      });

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
      if (response) {
        console.log('Menu response from backend:', response);
        // Determine the source of menu items: either response.menuItem if it exists, or response itself
        const itemsSource = response.menuItem !== undefined ? response.menuItem : response;
        console.log('itemsSource:', itemsSource);
        if (Array.isArray(itemsSource)) {
          menuItems = itemsSource.map(normalizeItem);
        } else if (itemsSource) {
          menuItems = [normalizeItem(itemsSource)];
        }
      } else {
        console.log('response is null/undefined');
      }
      console.log('Final menuItems:', menuItems);
      setMenu(menuItems);
    } catch (err) {
      console.error('Failed to load menu:', err);
      setMessage('Failed to load menu');
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setMessage('');
    setLoading(true);

    try {
      const payload = {
        menuItem: {
          ...form,
          itemId: form.itemId > 0 ? form.itemId : 0,
          restaurantId: parseInt(id),
          price: parseFloat(form.price)
        }
      };

      await soapClient.request('menu', 'manageMenu', payload);
      setMessage(form.itemId > 0 ? 'Item updated!' : 'Item added!');
      setForm({ itemId: 0, name: '', description: '', price: '', available: true });
      loadMenu();
    } catch (err) {
      setMessage('Error: ' + (err.message || 'Save failed'));
    } finally {
      setLoading(false);
    }
  };

  const handleDelete = async (itemId) => {
    if (!window.confirm('Are you sure you want to delete this item?')) return;
    setLoading(true);
    try {
      await soapClient.request('menu', 'deleteMenuItem', { itemId });
      setMessage('Item deleted');
      loadMenu();
    } catch (err) {
      setMessage('Delete failed');
    } finally {
      setLoading(false);
    }
  };

  const handleToggle = async (itemId, currentStatus) => {
    setLoading(true);
    try {
      await soapClient.request('menu', 'toggleItemAvailability', { itemId });
      loadMenu();
    } catch (err) {
      setMessage('Toggle failed');
    } finally {
      setLoading(false);
    }
  };

  const editItem = (item) => {
    // Determine availability from various formats
    let isAvailable = false;
    if (typeof item.available === 'boolean') isAvailable = item.available;
    else if (typeof item.available === 'number') isAvailable = item.available === 1;
    else if (typeof item.available === 'string') isAvailable = item.available === '1' || item.available.toLowerCase() === 'true';
    else if (item.available && typeof item.available === 'object' && item.available._text) {
      const txt = item.available._text;
      isAvailable = txt === '1' || txt === 'true';
    }

    setForm({
      itemId: item.itemId,
      name: item.name,
      description: item.description || '',
      price: item.price.toString(),
      available: isAvailable
    });
    window.scrollTo(0, 0);
  };

  const resetForm = () => {
    setForm({ itemId: 0, name: '', description: '', price: '', available: true });
  };

  if (loading && menu.length === 0) return <div className="loading">Loading menu...</div>;

  return (
    <div className="menu-manage">
      <button onClick={() => navigate('/')} className="btn-back">← Back to Home</button>

      <h1>Manage Menu - Restaurant #{id}</h1>

      <div className="form-section">
        <h2>{form.itemId ? 'Edit Menu Item' : 'Add New Menu Item'}</h2>
        <form onSubmit={handleSubmit}>
          <input
            type="text"
            placeholder="Item Name"
            value={form.name}
            onChange={(e) => setForm({ ...form, name: e.target.value })}
            required
          />
          <textarea
            placeholder="Description"
            value={form.description}
            onChange={(e) => setForm({ ...form, description: e.target.value })}
          />
          <input
            type="number"
            step="0.01"
            placeholder="Price ($)"
            value={form.price}
            onChange={(e) => setForm({ ...form, price: e.target.value })}
            required
          />
          <label className="checkbox-label">
            <input
              type="checkbox"
              checked={form.available}
              onChange={(e) => setForm({ ...form, available: e.target.checked })}
            />
            Available for ordering
          </label>
          <div className="form-actions">
            <button type="submit" disabled={loading}>
              {loading ? 'Saving...' : (form.itemId > 0 ? 'Update Item' : 'Add Item')}
            </button>
            {form.itemId > 0 && (
              <button type="button" onClick={resetForm} className="btn-secondary">
                Cancel Edit
              </button>
            )}
          </div>
        </form>
      </div>

      {message && <div className={`message ${message.includes('Error') || message.includes('failed') ? 'error' : 'success'}`}>{message}</div>}

      <div className="menu-list">
        <h2>Current Menu Items ({menu.length})</h2>
        {menu.length === 0 ? (
          <p className="empty-message">No menu items yet. Add your first item above!</p>
        ) : (
          <div className="menu-grid">
            {menu.map((item) => (
              <div key={item.itemId} className="menu-item-card">
                <div className="item-info">
                  <h3>{item.name}</h3>
                  <p>{item.description}</p>
                  <p className="price">${parseFloat(item.price).toFixed(2)}</p>
                  <span className={`badge ${item.available ? 'badge-available' : 'badge-unavailable'}`}>
                    {item.available ? 'Available' : 'Unavailable'}
                  </span>
                </div>
                <div className="item-actions">
                  <button onClick={() => editItem(item)} className="btn-edit">
                    Edit
                  </button>
                  <button
                    onClick={() => handleToggle(item.itemId, item.available)}
                    className="btn-toggle"
                  >
                    {item.available ? 'Disable' : 'Enable'}
                  </button>
                  <button
                    onClick={() => handleDelete(item.itemId)}
                    className="btn-delete"
                  >
                    Delete
                  </button>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}

export default RestaurantMenuManage;
