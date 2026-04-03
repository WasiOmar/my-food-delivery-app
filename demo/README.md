# Food Delivery App - SOAP Backend

Java-based SOAP web service backend for a Food Delivery Application using JAX-WS (Jakarta) and SQLite database.

## Features

- **SOAP Web Services** using JAX-WS (Jakarta XML Web Services)
- **SQLite** database for persistence
- **Object-relational mapping** with JDBC
- **Transaction management** for order placement
- **JAXB** for XML serialization/deserialization
- **Document/Literal** SOAP binding style

## Project Structure

```
demo/
├── pom.xml
├── src/main/java/com/example/fooddelivery/
│   ├── model/          - Entity classes (Restaurant, MenuItem, Order, User, etc.)
│   ├── dao/            - Data Access Objects
│   ├── service/        - Business logic layer
│   ├── endpoint/       - SOAP web service endpoints
│   ├── util/           - Database connection manager
│   └── FoodDeliveryApplication.java - Main launcher
└── target/             - Compiled classes (generated)
```

## Prerequisites

- **Java 17** or higher (tested with Java 25)
- **Maven 3.6+** (for building)
- **Internet connection** (to download Maven dependencies)

## Build & Run

### 1. Install Maven

If Maven is not installed:

- **Windows**: Download from [Apache Maven](https://maven.apache.org/download.cgi)
  - Extract and add `MAVEN_HOME/bin` to PATH
  - Verify: `mvn -v`

- **macOS**: `brew install maven`
- **Linux**: `sudo apt-get install maven` (Ubuntu/Debian)

### 2. Compile the Project

```bash
cd demo
mvn clean compile
```

### 3. Run the Server

```bash
cd demo
mvn exec:java
```

Or run directly:

```bash
cd demo
java -cp "target/classes:$(mvn dependency:build-classpath -q -DincludeScope=runtime -Dmdep.outputFile=/dev/stdout)" com.example.fooddelivery.FoodDeliveryApplication
```

### 4. Verify Services are Running

The server starts with output:
```
Starting Food Delivery SOAP Services...
Restaurant Service published at: http://localhost:8080/restaurant?wsdl
Menu Service published at: http://localhost:8080/menu?wsdl
Order Service published at: http://localhost:8080/order?wsdl
Payment Service published at: http://localhost:8080/payment?wsdl
```

Open any WSDL URL in your browser or SOAP UI to test.

## SOAP Endpoints

All endpoints use:
- Namespace: `http://fooddelivery.example.com/`
- Binding: Document/Literal
- Address: `http://localhost:8080/{service}?wsdl`

### 1. RestaurantService (`/restaurant`)

Operations:
- `getRestaurants(String deliveryAddress)` → List<Restaurant>
- `registerRestaurant(Restaurant restaurant)` → boolean
- `getRestaurantDetails(int restaurantId)` → Restaurant
- `updateRestaurant(Restaurant restaurant)` → boolean
- `setRestaurantAvailability(int restaurantId, boolean isOpen)` → boolean

### 2. MenuService (`/menu`)

Operations:
- `getRestaurantMenu(int restaurantId)` → List<MenuItem>
- `manageMenu(MenuItem menuItem)` → boolean (insert/update)
- `toggleItemAvailability(int itemId)` → boolean
- `deleteMenuItem(int itemId)` → boolean

### 3. OrderService (`/order`)

Operations:
- `placeOrder(int restaurantId, int userId, String deliveryAddress, List<Integer> itemIds, List<Integer> quantities)` → OrderConfirmation
- `trackOrder(int orderId)` → OrderStatusResponse
- `getOrderHistory(int userId)` → List<Order>
- `getOrderDetails(int orderId)` → Order
- `manageOrderStatus(int orderId, String newStatus)` → boolean
- `getRestaurantOrders(int restaurantId)` → List<Order>

### 4. PaymentService (`/payment`)

Operations:
- `processPayment(int orderId, String paymentMethod)` → boolean (mock)
- `getPaymentStatus(int orderId)` → String
- `getPaymentDetails(int orderId)` → Payment

## Database

- SQLite database file: `food_delivery.db` (created automatically)
- All tables are created on first run via `DatabaseConnection.initializeDatabase()`

### Schema

```sql
restaurants (restaurant_id, name, location, cuisine_type, phone_number, opening_hours, is_open)
menu_items (item_id, restaurant_id, name, description, price, available)
addons (item_id, name, price, description)
users (user_id, name, email, password)
orders (order_id, user_id, restaurant_id, delivery_address, total_amount, order_status, payment_status, order_date)
order_items (order_item_id, order_id, item_id, quantity)
payments (payment_id, order_id, amount, payment_status, payment_method, payment_date)
```

## Frontend Integration (React)

The React frontend can call SOAP endpoints using `fetch` or `axios`.

### Example: Calling getRestaurants

```javascript
const soapEnvelope = `
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" 
                  xmlns:food="http://fooddelivery.example.com/">
   <soapenv:Header/>
   <soapenv:Body>
      <food:getRestaurants>
         <deliveryAddress>123 Main St</deliveryAddress>
      </food:getRestaurants>
   </soapenv:Body>
</soapenv:Envelope>`;

fetch('http://localhost:8080/restaurant', {
  method: 'POST',
  headers: {
    'Content-Type': 'text/xml;charset=UTF-8',
    'SOAPAction': 'http://fooddelivery.example.com/getRestaurants'
  },
  body: soapEnvelope
})
.then(response => response.text())
.then(data => {
  // Parse XML response
  const parser = new DOMParser();
  const xml = parser.parseFromString(data, 'text/xml');
  // Extract restaurants from xml...
});
```

**Note**: CORS may block browser requests. Options:
1. Configure the Java backend to add CORS headers (advanced)
2. Use a reverse proxy (e.g., Nginx) to serve frontend and backend from same origin
3. Disable CORS in browser during development (not for production)
4. Create a simple Node.js proxy between frontend and SOAP backend

## Testing with SOAP UI / Postman

1. Import WSDL: `http://localhost:8080/restaurant?wsdl`
2. Create a new SOAP request
3. Fill in parameters
4. Send request

### Sample Request (getRestaurants)

```xml
POST /restaurant HTTP/1.1
Host: localhost:8080
Content-Type: text/xml;charset=UTF-8
SOAPAction: "http://fooddelivery.example.com/getRestaurants"

<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:food="http://fooddelivery.example.com/">
   <soapenv:Header/>
   <soapenv:Body>
      <food:getRestaurants>
         <deliveryAddress>New York</deliveryAddress>
      </food:getRestaurants>
   </soapenv:Body>
</soapenv:Envelope>
```

## Troubleshooting

### Maven not found
- Ensure Maven is installed and on PATH

### Port 8080 already in use
- Change the port numbers in `FoodDeliveryApplication.java` (e.g., use 8081)

### ClassNotFoundException for jakarta.xml.bind
- Ensure JAXB dependencies are correctly declared in pom.xml
- If using Java 9+, need to add `--add-modules java.xml.bind` JVM argument (but jakarta.xml.bind should be provided by dependency)

### Database errors
- Delete `food_delivery.db` and restart to recreate schema
- Check that SQLite JDBC driver is present

### CORS errors in browser
- See "Frontend Integration" section for solutions

## Development Notes

- All SOAP operations use Document/Literal binding
- Entities are used directly as DTOs (JAXB annotations included)
- Transaction management is manual via `Connection.setAutoCommit(false)`
- For production, consider:
  - Adding authentication
  - Using a connection pool (HikariCP)
  - Deploying on a proper servlet container (Tomcat/Jetty) with JAX-WS
  - Enabling HTTPS
  - Adding proper error handling and validation

## License

This project is created for the Food Delivery App. Use as needed.
