# Hotel Booking Backend

A comprehensive hotel booking management system built with Spring Boot that provides features for hotel management, room inventory, dynamic pricing, and booking operations.

## Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Architecture](#architecture)
- [Getting Started](#getting-started)
- [API Documentation](#api-documentation)
- [Database Schema](#database-schema)
- [Security](#security)
- [Dynamic Pricing](#dynamic-pricing)
- [Configuration](#configuration)

## Features

### Core Functionality

- **User Management**
  - User registration and authentication
  - JWT-based authentication with access and refresh tokens
  - Role-based access control (Guest, Hotel Manager)
  - User profile management

- **Hotel Management**
  - Create, update, and delete hotels
  - Activate/deactivate hotels
  - Hotel search by city and date range
  - Support for hotel amenities, photos, and contact information
  - Owner-based authorization

- **Room Management**
  - Add rooms to hotels with specific types and capacities
  - Manage room amenities and photos
  - Set base pricing for rooms
  - Automatic inventory generation for new rooms

- **Inventory System**
  - Automatic inventory generation for one year ahead
  - Daily inventory tracking for each room
  - Support for booked, reserved, and available counts
  - Inventory locking for concurrent booking prevention
  - Scheduled price updates

- **Booking System**
  - Multi-step booking process (Reserve → Add Guests → Payment)
  - Inventory reservation with pessimistic locking
  - Booking expiration (10 minutes after creation)
  - Guest management for bookings
  - Support for multiple rooms in single booking

- **Dynamic Pricing**
  - Strategy pattern implementation with multiple pricing factors:
    - Base pricing
    - Surge factor (configurable multiplier)
    - Occupancy-based pricing (20% increase when >80% occupied)
    - Urgency pricing (15% increase for bookings within 7 days)
    - Holiday pricing (25% increase on holidays)
  - Hourly automated price recalculation
  - Hotel minimum price caching for efficient searches

- **Search & Discovery**
  - Search hotels by city, date range, and room count
  - Pagination support
  - Average price calculation for date ranges
  - Availability filtering

## Tech Stack

### Backend Framework
- **Spring Boot 3.x** - Main application framework
- **Spring Security** - Authentication and authorization
- **Spring Data JPA** - Database access layer
- **Hibernate** - ORM framework

### Database
- **PostgreSQL** - Primary database
- Support for array columns for photos and amenities

### Security
- **JWT (JSON Web Tokens)** - Token-based authentication
- **BCrypt** - Password hashing

### Additional Libraries
- **ModelMapper** - DTO to Entity mapping
- **Lombok** - Boilerplate code reduction
- **Jakarta Validation** - Request validation

## Architecture

### Design Patterns

1. **Strategy Pattern** - Dynamic pricing system with composable strategies
2. **Repository Pattern** - Data access abstraction
3. **Service Layer Pattern** - Business logic separation
4. **DTO Pattern** - Data transfer between layers

### Project Structure

```
com.hotelbookingbackend
├── config                 # Configuration classes
├── controller            # REST API endpoints
├── dto                   # Data Transfer Objects
├── entity                # JPA entities
│   └── enums            # Enumeration types
├── exception            # Custom exceptions and handlers
├── repository           # Data access layer
├── security             # Security configuration and JWT
│   ├── jwt              # JWT utilities
│   └── service          # Authentication services
├── service              # Business logic
│   └── impl             # Service implementations
└── strategy             # Pricing strategy implementations
    └── impl             # Concrete pricing strategies
```

## Getting Started

### Prerequisites

- Java 17 or higher
- PostgreSQL 12 or higher
- Maven 3.6+

### Installation

1. **Clone the repository**
```bash
git clone <repository-url>
cd HotelBookingBackend
```

2. **Configure PostgreSQL**

Create a database:
```sql
CREATE DATABASE hoteldb;
```

3. **Update application properties**

Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/hoteldb
spring.datasource.username=your_username
spring.datasource.password=your_password

jwt.secretKey=your_secret_key_here
```

4. **Build the project**
```bash
mvn clean install
```

5. **Run the application**
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080/api/v1`

## API Documentation

### Authentication Endpoints

#### Sign Up
```http
POST /api/v1/auth/signup
Content-Type: application/json

{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "securePassword123"
}
```

#### Login
```http
POST /api/v1/auth/login
Content-Type: application/json

{
  "email": "john@example.com",
  "password": "securePassword123"
}

Response:
{
  "accessToken": "eyJhbGciOiJIUzI1NiIs..."
}
```
*Note: Refresh token is set as HTTP-only cookie*

### Hotel Management (Admin Only)

#### Create Hotel
```http
POST /api/v1/admin/hotel
Authorization: Bearer <token>
Content-Type: application/json

{
  "name": "Grand Plaza Hotel",
  "city": "New York",
  "photos": ["url1.jpg", "url2.jpg"],
  "amenities": ["WiFi", "Pool", "Gym"],
  "contactInfo": {
    "address": "123 Main St",
    "phoneNumber": "+1234567890",
    "email": "info@grandplaza.com",
    "location": "Downtown"
  }
}
```

#### Get All Hotels
```http
GET /api/v1/admin/hotel
Authorization: Bearer <token>
```

#### Get Hotel by ID
```http
GET /api/v1/admin/hotel/{id}
Authorization: Bearer <token>
```

#### Update Hotel
```http
PUT /api/v1/admin/hotel/{id}
Authorization: Bearer <token>
Content-Type: application/json

{
  "name": "Updated Hotel Name",
  "city": "New York",
  ...
}
```

#### Update Hotel Status
```http
PATCH /api/v1/admin/hotel/{id}/status?status=true
Authorization: Bearer <token>
```
*Note: When activating a hotel, inventory is automatically generated for all rooms*

#### Delete Hotel
```http
DELETE /api/v1/admin/hotel/{hotelId}
Authorization: Bearer <token>
```

### Room Management (Admin Only)

#### Create Room
```http
POST /api/v1/admin/hotels/{hotelId}/rooms
Authorization: Bearer <token>
Content-Type: application/json

{
  "type": "Deluxe",
  "basePrice": 150.00,
  "photos": ["room1.jpg", "room2.jpg"],
  "amenities": ["TV", "AC", "Mini Bar"],
  "totalCount": 20,
  "capacity": 2
}
```

#### Get All Rooms in Hotel
```http
GET /api/v1/admin/hotels/{hotelId}/rooms
Authorization: Bearer <token>
```

#### Get Room by ID
```http
GET /api/v1/admin/hotels/{hotelId}/rooms/{roomId}
Authorization: Bearer <token>
```

#### Delete Room
```http
DELETE /api/v1/admin/hotels/{hotelId}/rooms/{roomId}
Authorization: Bearer <token>
```

### Hotel Search (Public)

#### Search Hotels
```http
GET /api/v1/hotels/search
Content-Type: application/json

{
  "city": "New York",
  "startDate": "2025-01-15",
  "endDate": "2025-01-20",
  "roomsCount": 2,
  "page": 0,
  "size": 10
}

Response:
{
  "content": [
    {
      "id": 1,
      "name": "Grand Plaza Hotel",
      "city": "New York",
      "photos": ["url1.jpg"],
      "amenities": ["WiFi", "Pool"],
      "contactInfo": {...},
      "price": 175.50
    }
  ],
  "pageable": {...},
  "totalPages": 5,
  "totalElements": 50
}
```

#### Get Hotel Info
```http
GET /api/v1/hotels/{hotelId}/info
```

### Booking Operations (Authenticated Users)

#### Initialize Booking
```http
POST /api/v1/bookings/init
Authorization: Bearer <token>
Content-Type: application/json

{
  "hotelId": 1,
  "roomId": 5,
  "checkInDate": "2025-01-15",
  "checkOutDate": "2025-01-20",
  "roomsCount": 2
}

Response:
{
  "id": 123,
  "roomsCount": 2,
  "checkInDate": "2025-01-15",
  "checkOutDate": "2025-01-20",
  "bookingStatus": "RESERVED",
  "amount": 1050.00,
  "createdAt": "2025-12-23T10:30:00",
  "updatedAt": "2025-12-23T10:30:00"
}
```

#### Add Guests to Booking
```http
POST /api/v1/bookings/{bookingId}/addGuests
Authorization: Bearer <token>
Content-Type: application/json

[
  {
    "name": "John Doe",
    "gender": "MALE",
    "dateOfBirth": "1990-01-15"
  },
  {
    "name": "Jane Doe",
    "gender": "FEMALE",
    "dateOfBirth": "1992-05-20"
  }
]
```

## Database Schema

### Core Entities

**User**
- Stores user information and credentials
- Supports multiple roles (GUEST, HOTEL_MANAGER)
- Implements UserDetails for Spring Security

**Hotel**
- Hotel information and metadata
- Owned by a User (hotel manager)
- Contains contact information
- Active/inactive status

**Room**
- Belongs to a Hotel
- Contains type, capacity, and base price
- Photos and amenities stored as arrays

**Inventory**
- Daily inventory records for each room
- Tracks booked, reserved, and total counts
- Stores dynamic pricing and surge factors
- Unique constraint on (hotel_id, room_id, date)

**Booking**
- Customer bookings with status tracking
- Links to Hotel, Room, and User
- Many-to-many relationship with Guests
- Supports booking lifecycle states

**Guest**
- Guest information for bookings
- Can be associated with multiple bookings
- Linked to the User who created them

**HotelMinPrice**
- Cached minimum price per hotel per date
- Updated hourly by scheduled job
- Enables efficient hotel search queries

**Payment**
- Payment records for bookings
- Tracks payment status and transaction IDs

### Relationships

```
User (1) ----< (N) Hotel
Hotel (1) ----< (N) Room
Room (1) ----< (N) Inventory
Hotel (1) ----< (N) Inventory
Hotel (1) ----< (N) Booking
Room (1) ----< (N) Booking
User (1) ----< (N) Booking
Booking (N) ----< (N) Guest
User (1) ----< (N) Guest
Booking (1) ---- (1) Payment
Hotel (1) ----< (N) HotelMinPrice
```

## Security

### Authentication Flow

1. User signs up or logs in
2. Server generates JWT access token (10 minutes validity)
3. Server generates refresh token (6 months validity) - stored as HTTP-only cookie
4. Client includes access token in Authorization header for subsequent requests
5. When access token expires, client uses refresh token to get new access token

### Authorization

- **Public Endpoints**: /auth/*, /hotels/search, /hotels/{id}/info
- **Authenticated Endpoints**: /bookings/*, /users/*
- **Admin Endpoints**: /admin/** (requires HOTEL_MANAGER role)

### Security Features

- Password encryption using BCrypt
- JWT token validation on each request
- Role-based access control
- Owner-based resource authorization for hotels and rooms
- HTTP-only cookies for refresh tokens
- Pessimistic locking for inventory management

## Dynamic Pricing

The system uses a decorator pattern to apply multiple pricing strategies:

### Pricing Strategies

1. **Base Pricing**: Returns the room's base price
2. **Surge Pricing**: Multiplies price by configurable surge factor
3. **Occupancy Pricing**: Adds 20% when room occupancy exceeds 80%
4. **Urgency Pricing**: Adds 15% for bookings within 7 days
5. **Holiday Pricing**: Adds 25% on designated holidays

### Calculation Flow

```java
finalPrice = basePrice 
           × surgeFactor 
           × (occupancyMultiplier) 
           × (urgencyMultiplier) 
           × (holidayMultiplier)
```

### Scheduled Updates

- Prices are recalculated hourly using a scheduled job
- All inventory records for the next year are updated
- Hotel minimum prices are cached for efficient searches

## Configuration

### Application Properties

```properties
# Application Name
spring.application.name=HotelBookingBackend

# Database Configuration
spring.datasource.url=jdbc:postgresql://localhost:5432/hoteldb
spring.datasource.username=postgres
spring.datasource.password=your_password

# JPA Configuration
spring.jpa.hibernate.ddl-auto=update

# Server Configuration
server.servlet.context-path=/api/v1

# JWT Configuration
jwt.secretKey=your_secret_key_minimum_256_bits
```

### Environment Variables (Recommended for Production)

- `DB_URL`: Database connection URL
- `DB_USERNAME`: Database username
- `DB_PASSWORD`: Database password
- `JWT_SECRET`: Secret key for JWT signing

## Error Handling

The application provides comprehensive error handling:

- **ResourceNotFoundException**: 404 - Resource not found
- **DuplicateResourceException**: 409 - Resource already exists
- **UnAuthorisedException**: 401 - Unauthorized access
- **RoomNotAvailableException**: 400 - Room not available
- **InvalidCredentialsException**: 401 - Invalid login credentials
- **UserAlreadyExistsException**: 409 - User already registered
- **JwtException**: 401 - Invalid or expired token

All errors return structured JSON responses:

```json
{
  "message": "Error description",
  "status": false
}
```

## Scheduled Tasks

### Price Update Job
- **Schedule**: Every hour (`0 0 * * * *`)
- **Function**: Updates all inventory prices and hotel minimum prices
- **Process**: 
  1. Fetches all hotels in batches of 100
  2. Calculates dynamic prices for all inventory records
  3. Updates hotel minimum price cache

## Best Practices Implemented

- **Transaction Management**: @Transactional on service methods
- **Pessimistic Locking**: Prevents race conditions in booking
- **DTO Pattern**: Separates API layer from entity layer
- **Exception Handling**: Centralized with @RestControllerAdvice
- **Validation**: Bean validation on DTOs
- **Security**: JWT with proper expiration and refresh mechanism
- **Scheduling**: Automated background tasks for pricing
- **Pagination**: Efficient data retrieval for large datasets

## Future Enhancements

- Payment gateway integration
- Email notifications for bookings
- Review and rating system
- Advanced search filters (price range, amenities)
- Booking cancellation and refund logic
- Admin dashboard
- Analytics and reporting
- Multi-currency support
- Internationalization (i18n)

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Contact

For questions or support, please contact:

**Swadesh Chatterjee**
- Email: swadeshchatterjee512@gmail.com
- Location: Bangalore, Karnataka
- LinkedIn: [Profile](https://linkedin.com/in/swadesh-chatterjee)
- GitHub: [Profile](https://github.com/swadeshchatterjee)

---

**Note**: This is a backend API. A separate frontend application is required to interact with these endpoints.
