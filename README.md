# Food Delivery Platform

A full-stack food delivery system with **SOAP Java backend** and **React frontend**.

## Tech Stack

**Backend:** Java 17+, Jakarta JAX-WS (SOAP), SQLite, Maven  
**Frontend:** React 19, xml2js, Axios, React Router  
**Architecture:** Service-Oriented (SOA) with SOLID principles

---

## SOAP Web Services & WSDL

All services run on `http://localhost:8081`. Append `?wsdl` to view WSDL.

| Service | Endpoint | Operations |
|---------|----------|------------|
| RestaurantService | `/restaurant` | `getRestaurants`, `getRestaurantDetails`, `registerRestaurant`, `updateRestaurant`, `setRestaurantAvailability` |
| UserService | `/user` | `login`, `registerUser`, `getUserProfile`, `updateUser` |
| MenuService | `/menu` | `getRestaurantMenu`, `manageMenu`, `toggleItemAvailability`, `deleteMenuItem` |
| OrderService | `/order` | `createOrder`, `getUserOrders`, `getRestaurantOrders`, `updateOrderStatus` |
| PaymentService | `/payment` | `processPayment`, `getPaymentStatus`, `refundPayment` |
| AdminService | `/admin` | `getPendingOrders`, `approveOrder` |

---

## API Endpoints (SOAP Operations)

### RestaurantService
- `getRestaurants(deliveryAddress: String) → List<Restaurant>`
- `getRestaurantDetails(restaurantId: int) → Restaurant`
- `registerRestaurant(restaurant: Restaurant) → boolean`
- `updateRestaurant(restaurant: Restaurant) → boolean`
- `setRestaurantAvailability(restaurantId: int, isOpen: boolean) → boolean`

### UserService
- `login(username: String, password: String) → User`
- `registerUser(user: User) → boolean`
- `getUserProfile(userId: int) → User`
- `updateUser(user: User) → boolean`

### MenuService
- `getRestaurantMenu(restaurantId: int) → List<MenuItem>`
- `manageMenu(menuItem: MenuItem) → boolean` (create if itemId=0, update if >0)
- `toggleItemAvailability(itemId: int) → boolean`
- `deleteMenuItem(itemId: int) → boolean`

### OrderService
- `createOrder(order: Order) → int` (returns orderId)
- `getUserOrders(userId: int) → List<Order>`
- `getRestaurantOrders(restaurantId: int) → List<Order>`
- `updateOrderStatus(orderId: int, status: String) → boolean`

### PaymentService
- `processPayment(orderId: int, amount: double, method: String) → Payment`
- `getPaymentStatus(orderId: int) → Payment`
- `refundPayment(paymentId: int) → boolean`

### AdminService
- `getPendingOrders() → List<Order>` (orders with status="Preparing" and payment="Paid")
- `approveOrder(orderId: int) → boolean`

---

## XML Parsing & Data Transformation

### Challenges & Solutions

#### 1. Single vs Multiple Items (Array Wrapping)

**Issue:** JAXB + xml2js with `explicitArray: false` returns different structures:
- Multiple items: `{ menuItem: [{...}, {...}] }` (array)
- Single item: `{ menuItem: {...} }` (object)

**Solution** (RestaurantDetails.js, RestaurantMenuManage.js):
```javascript
const itemsSource = response.menuItem !== undefined ? response.menuItem : response;
const menuItems = Array.isArray(itemsSource)
  ? itemsSource.map(normalizeItem)
  : itemsSource
    ? [normalizeItem(itemsSource)]
    : [];
```

#### 2. Primitive Value Wrapping in `_text`

**Issue:** xml2js wraps all primitive values:
```javascript
{ price: { _text: "19.99" } }  // Not directly usable
{ available: { _text: "true" } }
```

**Solution** - Normalization function:
```javascript
const normalizeItem = (item) => {
  const extractNumber = (val) => {
    if (val && typeof val === 'object' && '_text' in val) {
      return Number(val._text);
    }
    return Number(val) || 0;
  };
  const extractBoolean = (val) => {
    if (val && typeof val === 'object' && '_text' in val) {
      const text = val._text;
      return text === '1' || text === 'true';
    }
    return val === 1 || val === true;
  };
  return {
    ...item,
    itemId: extractNumber(item.itemId),
    price: extractNumber(item.price),
    available: extractBoolean(item.available)
  };
};
```

#### 3. Namespace-Prefixed Return Elements

**Issue:** SOAP response uses different prefixes (`ns:return`, `ns2:return`, `return`), making hardcoded key lookup fail.

**Solution** (soapClient.js - dynamic lookup):
```javascript
const returnKey = Object.keys(responseElement).find(key =>
  key.toLowerCase().includes('return')
);
const returnValue = returnKey ? responseElement[returnKey] : undefined;
```

---

## Features

### Customer Features
- Browse nearby restaurants by delivery address
- View restaurant menus with real-time availability
- Shopping cart with quantity adjustments
- Checkout flow with order confirmation
- Order history tracking

### Restaurant Admin Features
- Register/edit restaurants (admin only)
- Toggle restaurant open/closed status
- Full menu CRUD: Add, Edit, Delete, Enable/Disable items
- View incoming orders

### System Admin Features
- Admin dashboard with pending order approvals
- System-wide order oversight
- User management capabilities
- Restaurant management (register/edit any restaurant)

---

## Architecture

```
┌─────────────────────────────────────────────┐
│         React Frontend (Port 3000)          │
│  Pages: RestaurantDetails, Browse, Admin,  │
│         RestaurantMenuManage, Checkout      │
└───────────────┬─────────────────────────────┘
                │ HTTP Proxy (CRA → localhost:8081)
                ▼
┌─────────────────────────────────────────────┐
│      SOAP Web Services (Port 8081)          │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐   │
│  │Restaurant│ │   User   │ │   Menu   │   │
│  │ Service  │ │ Service  │ │ Service  │   │
│  └──────────┘ └──────────┘ └──────────┘   │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐   │
│  │  Order   │ │ Payment  │ │  Admin   │   │
│  │ Service  │ │ Service  │ │ Service  │   │
│  └──────────┘ └──────────┘ └──────────┘   │
└───────────────┬─────────────────────────────┘
                │ JDBC
                ▼
┌─────────────────────────────────────────────┐
│           SQLite (food_delivery.db)         │
└─────────────────────────────────────────────┘
```

### Layers
- **Endpoint Layer:** SOAP protocol handling (`endpoint/*.java`)
- **Service Layer:** Business logic (`service/*.java`)
- **DAO Layer:** Database operations (`dao/*.java`)
- **Model Layer:** JAXB-annotated entities (`model/*.java`)

---

## Getting Started

### 1. Backend (Java)

```bash
cd demo

# Compile
mvn clean compile

# Run (publishes all SOAP endpoints)
mvn exec:java -Dexec.mainClass="com.example.fooddelivery.FoodDeliveryApplication"
```

Services start at `http://localhost:8081` with WSDL at `?wsdl`.

### 2. Frontend (React)

```bash
cd Frontend/food-delivery-frontend

# Install dependencies
npm install

# Start dev server (proxied to backend)
npm start
```

Opens at `http://localhost:3000`.

### 3. Test with Postman

**Sample SOAP Request:**

```
POST http://localhost:8081/restaurant
Content-Type: text/xml;charset=UTF-8
SOAPAction: "http://fooddelivery.example.com/getRestaurants"
```

```xml
<?xml version="1.0" encoding="UTF-8"?>
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:food="http://fooddelivery.example.com/">
  <soapenv:Header/>
  <soapenv:Body>
    <food:getRestaurants>
      <deliveryAddress>123 Main St</deliveryAddress>
    </food:getRestaurants>
  </soapenv:Body>
</soapenv:Envelope>
```

---

## Project Structure

```
C:/FoodApp/
├── demo/
│   ├── src/main/java/com/example/fooddelivery/
│   │   ├── FoodDeliveryApplication.java  # Main class
│   │   ├── endpoint/     (6 SOAP endpoints)
│   │   ├── service/      (6 business logic services)
│   │   ├── dao/          (7 DAO classes, BaseDAO)
│   │   ├── model/        (7 entity classes)
│   │   └── util/         (DatabaseConnection singleton)
│   └── pom.xml
│
├── Frontend/food-delivery-frontend/
│   ├── src/
│   │   ├── App.js                    # Routes & layout
│   │   ├── pages/                    (12 page components)
│   │   ├── components/               (3 reusable components)
│   │   ├── context/AuthContext.js    # Global auth state
│   │   └── utils/soapClient.js       # SOAP client with xml2js
│   ├── package.json
│   └── public/
│
├── food_delivery.db                   # SQLite database (auto-created)
└── README.md
```

---

## SOLID Principles

| Principle | Implementation |
|-----------|----------------|
| **Single Responsibility** | DAO = DB ops only; Service = business logic; Endpoint = SOAP only |
| **Open/Closed** | Services extendable (add new methods) without modifying existing code |
| **Liskov Substitution** | All DAOs extend `BaseDAO<T>` → interchangeable |
| **Interface Segregation** | Each endpoint exposes only relevant operations (no fat interfaces) |
| **Dependency Inversion** | Services depend on DAO abstractions, not concrete implementations |

---

## Database

### SQLite (`food_delivery.db`)

File-based relational database with **7 normalized tables** and proper foreign key relationships.

#### Tables Overview

| Table | Purpose | Key Fields |
|-------|---------|------------|
| `users` | Customer & admin accounts | username, password, email, is_admin |
| `restaurants` | Restaurant profiles | name, location, cuisine_type, is_open |
| `menu_items` | Menu items per restaurant | restaurant_id (FK), name, price, available |
| `orders` | Customer orders | user_id (FK), restaurant_id (FK), total_amount, order_status |
| `order_items` | Items within an order | order_id (FK), menu_item_id (FK), quantity |
| `payments` | Payment transactions | order_id (FK), amount, payment_status |
| `add_ons` | Optional item modifiers | item_id (FK), name, price |

#### Schema Highlights

- **Foreign keys** with cascading deletes (menu_items → restaurants)
- **Boolean flags** for availability (restaurant.is_open, menu_item.available)
- **Status tracking**: order_status ("Preparing", "Out for Delivery", "Delivered"), payment_status ("Pending", "Paid", "Refunded")
- **Price history**: order_items stores `price_at_time` to preserve original price at order moment

---

## Testing

## Testing

### Backend
```bash
cd demo
mvn test
```

### Frontend
```bash
cd Frontend/food-delivery-frontend
npm test
```

### Manual Test Checklist
- [ ] User registration/login
- [ ] Browse restaurants → view menu
- [ ] Add to cart → checkout
- [ ] Admin: approve orders
- [ ] Admin: manage restaurant & menu

---

## Key Technical Highlights

### SOAP + XML Expertise
- JAX-WS endpoint publishing with auto-generated WSDL
- JAXB annotations for XML marshalling/unmarshalling
- Document/literal wrapped binding style

### Robust XML Parsing
- Dynamic array handling (single vs multiple items)
- Primitive type extraction from `_text` wrappers
- Namespace-agnostic return value lookup
- Comprehensive normalization for boolean/number fields

### Clean Architecture
- Layered separation (DAO/Service/Endpoint)
- SOLID principles throughout
- Consistent error handling
- Singleton DB connection with shutdown hook

### Modern Frontend
- React Hooks + Context for state
- Custom SOAP client with xml2js
- Protected routes with role-based access
- Real-time cart & checkout flow

---

## Security Notes

⚠️ **For Learning/Demo Only**

- Passwords stored plaintext → use BCrypt in production
- HTTP only → add HTTPS/TLS
- No rate limiting → implement for production
- No JWT/sessions → stateless auth recommended
- WSDL public → restrict to authenticated users in production

---

## License

MIT

---

**Built by WasiOmar** • April 2026
