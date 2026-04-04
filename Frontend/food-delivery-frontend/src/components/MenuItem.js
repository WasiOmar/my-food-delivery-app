import React from 'react';

function MenuItem({ item, onAddToCart, quantity, onChangeQuantity }) {
  // Convert various formats to boolean
  let isAvailable = false;
  if (typeof item.available === 'boolean') {
    isAvailable = item.available;
  } else if (typeof item.available === 'number') {
    isAvailable = item.available === 1;
  } else if (typeof item.available === 'string') {
    isAvailable = item.available === '1' || item.available.toLowerCase() === 'true';
  } else if (item.available && typeof item.available === 'object' && item.available._text) {
    const text = item.available._text;
    isAvailable = text === '1' || text === 'true';
  }

  return (
    <div className="menu-item">
      <div className="item-header">
        <h4>{item.name}</h4>
        <span className="price">${parseFloat(item.price).toFixed(2)}</span>
      </div>
      {item.description && <p className="description">{item.description}</p>}
      <p className="availability">
        {isAvailable ? '✅ Available' : '❌ Not Available'}
      </p>
      {isAvailable && (
        <div className="item-actions">
          <button
            onClick={() => onChangeQuantity(item.itemId, quantity - 1)}
            disabled={quantity <= 0}
            className="btn-qty"
          >
            −
          </button>
          <span className="quantity">{quantity}</span>
          <button
            onClick={() => onChangeQuantity(item.itemId, quantity + 1)}
            className="btn-qty"
          >
            +
          </button>
          <button
            onClick={() => onAddToCart(item)}
            className="btn-add"
          >
            Add to Cart
          </button>
        </div>
      )}
    </div>
  );
}

export default MenuItem;
