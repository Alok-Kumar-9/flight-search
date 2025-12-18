# Flight Search System

A comprehensive enterprise-grade flight search built with Spring Boot 3.2.5 and Java 17. This system provides flight search capabilities with support for direct and multi-hop flights, automatic schedule generation, and a complete admin interface for managing flights, airports, and schedules.

## 🚀 Features

### Core Functionality
- **Flight Search**: Search flights with support for direct and multi-hop flights (up to 3 hops)
- **Multi-hop Support**: Intelligent routing with connection time validation (1-8 hours between flights)
- **Automatic Schedule Generation**: Cron job generates schedules for 6 months ahead
- **Seat Availability**: Real-time seat availability checking
- **Price Sorting**: Results sorted by total price (cheapest first)

### Enterprise Features
- **Microservice Architecture**: Clean separation of concerns with dedicated controllers and services
- **Factory Pattern**: Pluggable search processors (MySQL, Elasticsearch-ready)
- **Service Pattern**: Service interfaces with implementation classes
- **Repository Pattern**: JPA repositories for data access
- **Exception Handling**: Global exception handler with consistent error responses
- **Input Validation**: Comprehensive request validation
- **API Documentation**: OpenAPI 3.0 with Swagger UI
- **Database Partitioning**: Ready for daily partitioning on schedules table

## 📋 Prerequisites

- **Java**: 17 or higher
- **Maven**: 3.6+ 
- **MySQL**: 8.0 or higher
- **IDE**: IntelliJ IDEA, Eclipse, or VS Code (recommended)

## 🛠️ Setup Instructions

### 1. Database Setup

#### Option A: Using SQL Scripts (Recommended)
```bash
# Run the schema script
mysql -u root -p < src/main/resources/db/schema.sql

# (Optional) Load sample data
mysql -u root -p < src/main/resources/db/sample-data.sql
```

#### Option B: Using JPA Auto-Create
The application will automatically create tables if `spring.jpa.hibernate.ddl-auto=update` is set (default in application.properties).

### 2. Configuration

Update `src/main/resources/application.properties` with your database credentials:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/flight_db
spring.datasource.username=your_username
spring.datasource.password=your_password
```

### 3. Build and Run

```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### 4. Access Swagger UI

Once the application is running, access the interactive API documentation at:
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Docs**: http://localhost:8080/api-docs

## 📚 API Documentation

### Admin APIs

Base URL: `/api/admin`

#### Airport Management
- `POST /api/admin/airports` - Create airport
- `GET /api/admin/airports/{id}` - Get airport by ID
- `GET /api/admin/airports` - Get all airports
- `PUT /api/admin/airports/{id}` - Update airport
- `DELETE /api/admin/airports/{id}` - Delete airport (soft delete)

#### Flight Management
- `POST /api/admin/flights` - Create flight
- `GET /api/admin/flights/{id}` - Get flight by ID
- `GET /api/admin/flights` - Get all flights
- `PUT /api/admin/flights/{id}` - Update flight
- `DELETE /api/admin/flights/{id}` - Delete flight (soft delete)

#### Schedule Management
- `POST /api/admin/schedules` - Create schedules (generates for 6 months)
- `GET /api/admin/schedules/{id}` - Get schedule by ID
- `GET /api/admin/schedules` - Get all schedules
- `PUT /api/admin/schedules/{id}` - Update schedule
- `DELETE /api/admin/schedules/{id}` - Delete schedule (soft delete)

#### Seat Management
- `POST /api/admin/seats` - Create seat
- `GET /api/admin/seats/{id}` - Get seat by ID
- `GET /api/admin/seats` - Get all seats
- `PUT /api/admin/seats/{id}` - Update seat
- `DELETE /api/admin/seats/{id}` - Delete seat (soft delete)

### Search APIs

Base URL: `/api/search`

#### Flight Search
- `POST /api/search/flights` - Search flights

## 📖 API Examples

### 1. Create Airport

```bash
curl -X POST http://localhost:8080/api/admin/airports \
  -H "Content-Type: application/json" \
  -d '{
    "identifier": "DEL",
    "name": "Indira Gandhi International Airport",
    "city": "New Delhi",
    "country": "India",
    "latitude": 28.5562,
    "longitude": 77.1000,
    "timezone": "Asia/Kolkata"
  }'
```

### 2. Create Flight

```bash
curl -X POST http://localhost:8080/api/admin/flights \
  -H "Content-Type: application/json" \
  -d '{
    "identifier": "6E123",
    "airlineCompany": "IndiGo",
    "provider": "Direct",
    "series": "Domestic",
    "aircraftType": "A320"
  }'
```

### 3. Create Schedules

```bash
curl -X POST http://localhost:8080/api/admin/schedules \
  -H "Content-Type: application/json" \
  -d '{
    "flightId": "6E123",
    "schedules": [
      {
        "source": "DEL",
        "destination": "BOM",
        "depTime": "08:00",
        "arrivalTime": "10:30",
        "basePrice": 3500.00
      },
      {
        "source": "BOM",
        "destination": "BLR",
        "depTime": "11:00",
        "arrivalTime": "12:30",
        "basePrice": 3000.00
      }
    ],
    "frequency": "DAILY"
  }'
```

### 2. Create Seat

```bash
curl --location 'http://localhost:8080/api/admin/seats' \
--header 'Content-Type: application/json' \
--data '{
    "scheduleId": 190,
    "seatClass": "FIRST",
    "seatIdentifier": "A3",
    "isReserved": false
}'
```

This will create schedules for the next 6 months for both segments.

### 4. Search Flights

```bash
curl -X POST http://localhost:8080/api/search/flights \
  -H "Content-Type: application/json" \
  -d '{
    "source": "DEL",
    "destination": "BLR",
    "departureDate": "2025-01-15",
    "numberOfSeats": 2,
    "directOnly": false
  }'
```

**Response Example:**
```json
{
  "status": "SUCCESS",
  "message": "Found 3 flight options",
  "data": {
    "flights": [
      {
        "totalPrice": 4500.00,
        "totalDurationMinutes": 150,
        "numberOfHops": 0,
        "currency": "INR",
        "segments": [
          {
            "flightId": "AI789",
            "airline": "Air India",
            "source": "DEL",
            "destination": "BLR",
            "departureTime": "2025-01-15T09:00:00",
            "arrivalTime": "2025-01-15T11:30:00",
            "durationMinutes": 150,
            "price": 4500.00,
            "availableSeats": 6
          }
        ]
      },
      {
        "totalPrice": 6500.00,
        "totalDurationMinutes": 210,
        "numberOfHops": 1,
        "currency": "INR",
        "segments": [
          {
            "flightId": "6E123",
            "airline": "IndiGo",
            "source": "DEL",
            "destination": "BOM",
            "departureTime": "2025-01-15T08:00:00",
            "arrivalTime": "2025-01-15T10:30:00",
            "durationMinutes": 150,
            "price": 3500.00,
            "availableSeats": 6
          },
          {
            "flightId": "6E456",
            "airline": "IndiGo",
            "source": "BOM",
            "destination": "BLR",
            "departureTime": "2025-01-15T11:00:00",
            "arrivalTime": "2025-01-15T12:30:00",
            "durationMinutes": 90,
            "price": 3000.00,
            "availableSeats": 6
          }
        ]
      }
    ],
    "totalOptions": 2
  },
  "timestamp": "2025-01-15T10:30:00"
}
```

## 🏗️ Architecture

### Package Structure

```
com.demo.flight/
├── controller/          # REST controllers
│   ├── AdminController.java
│   └── SearchController.java
├── service/            # Service interfaces
│   ├── AirportService.java
│   ├── FlightService.java
│   ├── ScheduleService.java
│   ├── SearchService.java
│   └── search/         # Search processors (Factory Pattern)
│       ├── SearchProcessor.java
│       ├── MySqlSearchProcessor.java
│       ├── ElasticsearchSearchProcessor.java
│       └── SearchProcessorFactory.java
├── service/impl/       # Service implementations
│   ├── AirportServiceImpl.java
│   ├── FlightServiceImpl.java
│   ├── ScheduleServiceImpl.java
│   └── SearchServiceImpl.java
├── repository/         # JPA repositories
│   ├── AirportRepository.java
│   ├── FlightRepository.java
│   ├── ScheduleRepository.java
│   └── SeatRepository.java
├── entity/             # JPA entities
│   ├── Airport.java
│   ├── Flight.java
│   ├── Schedule.java
│   └── Seat.java
├── domain/             # DTOs
│   ├── request/        # Request DTOs
│   └── response/       # Response DTOs
├── exception/          # Exception handling
│   ├── FlightSystemException.java
│   ├── ResourceNotFoundException.java
│   ├── ValidationException.java
└── scheduler/          # Scheduled tasks
    └── ScheduleGenerationScheduler.java
```

### Design Patterns

1. **Service Pattern**: Service interfaces with implementation classes
2. **Repository Pattern**: JPA repositories for data access
3. **Factory Pattern**: Search processor factory for pluggable search implementations
4. **Builder Pattern**: Used in entities and DTOs (via Lombok)

## 🔄 Schedule Generation

The system automatically generates schedules for 6 months ahead:

1. **On Schedule Creation**: When admin creates a schedule, it generates entries for the next 6 months based on frequency (DAILY, WEEKLY, MONTHLY, YEARLY)

2. **Cron Job**: Runs every minute to check for schedules that arrived in the last hour and generates new schedules for today + 6 months

3. **Unique Constraint**: Prevents duplicate schedules (flight + route + time combination)

## 🔍 Search Algorithm

The MySQL search processor implements multi-hop flight search:

1. **Direct Flights**: Searches for direct routes
2. **1-Hop Flights**: Source → Intermediate → Destination
3. **2-Hop Flights**: Source → Int1 → Int2 → Destination
4. **3-Hop Flights**: Source → Int1 → Int2 → Int3 → Destination

**Connection Rules:**
- Minimum connection time: 1 hour
- Maximum connection time: 8 hours
- Results sorted by total price (cheapest first)

## 🧪 Testing

```bash
# Run all tests
mvn test

# Run with coverage
mvn test jacoco:report
```

## 📝 Code Quality

The project uses:
- **Lombok**: Reduces boilerplate code
- **Spotless**: Code formatting (Google Java Format)
- **JUnit**: Unit testing
- **Validation**: Jakarta Bean Validation

## 🔧 Configuration

### Application Properties

Key configuration options in `application.properties`:

```properties
# Database
spring.datasource.url=jdbc:mysql://localhost:3306/flight_db
spring.datasource.username=root
spring.datasource.password=root

# Search Processor
flight.search.processor.source=MYSQL  # Options: MYSQL, ELASTICSEARCH

# Schedule Generation
flight.schedule.months-ahead=6
flight.schedule.cron.enabled=true
```

## 🐛 Troubleshooting

### Common Issues

1. **Database Connection Error**
   - Verify MySQL is running
   - Check database credentials in `application.properties`
   - Ensure database `flight_db` exists

2. **Port Already in Use**
   - Change `server.port` in `application.properties`
   - Or stop the process using port 8080

3. **Schedule Generation Not Working**
   - Check if `@EnableScheduling` is present in main application class
   - Verify cron job is enabled in properties
   - Check application logs for errors

4. **No Search Results**
   - Ensure schedules exist for the date range
   - Check if airports are correctly configured
   - Verify seats are available for the schedules

## 📊 Database Schema

### Entity Relationships

- **Airport** ← Many **Schedule** (source)
- **Airport** ← Many **Schedule** (destination)
- **Flight** ← Many **Schedule**
- **Schedule** ← Many **Seat**

### Key Constraints

- Unique constraint on `(flight_id, source_airport_id, destination_airport_id, departure_time, arrival_time)`
- Unique constraint on `(schedule_id, seat_identifier)`
- Foreign key constraints with RESTRICT on delete

## 🚀 Production Deployment

### Recommendations

1. **Database Partitioning**: Implement daily partitioning on `schedules` table
2. **Connection Pooling**: Configure HikariCP for production load
3. **Caching**: Add Redis for frequently accessed data
4. **Monitoring**: Integrate with monitoring tools (Prometheus, Grafana)
5. **Logging**: Configure centralized logging (ELK stack)
6. **Security**: Add authentication/authorization (Spring Security)
7. **API Rate Limiting**: Implement rate limiting for public APIs

## 📄 License

This project is for demonstration purposes.

## 👥 Author

Flight System Development Team

## 📞 Support

For issues and questions, please refer to the Swagger UI documentation or check the application logs.

---

**Note**: This is an enterprise-grade implementation with production-ready features including proper error handling, validation, logging, and architectural patterns. The system is designed to handle real-world scenarios with proper scalability and maintainability considerations.

