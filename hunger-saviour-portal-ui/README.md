# Hunger Saviour Portal UI

A full-stack restaurant management and food delivery platform connecting restaurant owners with customers. The application enables restaurant owners to manage menus, process customer orders, and track sales, while allowing customers to browse restaurants, place orders, and track deliveries.

## 📖 Project Overview

**Hunger Saviour** is a comprehensive full-stack application built with a modern tech stack, designed to streamline restaurant operations and enhance the food ordering experience. The system consists of a responsive Angular frontend and a Spring Boot Java backend with robust API design.

## 🛠 Technology Stack

### Frontend
- **Framework**: Angular 16 with TypeScript
- **UI Components**: Angular Material, Bootstrap 5
- **State Management**: RxJS with Observables
- **Routing**: Angular Router with feature modules
- **HTTP Client**: Interceptors for authentication and error handling

### Backend
- **Framework**: Spring Boot 3.x with Java 17
- **Architecture**: RESTful API with API Gateway pattern
- **Security**: Token-based authentication, JWT validation
- **Database**: MySQL with JPA/Hibernate
- **Messaging**: Apache Kafka for real-time event processing
- **Build Tool**: Maven

### Development Tools
- **Lombok**: Reducing boilerplate code
- **Swagger/OpenAPI**: API documentation
- **Docker**: Containerization (planned)
- **CI/CD**: Maven/Gradle workflows

## 🚀 Key Features

### Customer Features
- **Restaurant Browsing**: Browse restaurants by location, rating, and menu types
- **Interactive Menus**: View detailed menu items with descriptions and pricing
- **Shopping Cart**: Add/remove items, calculate totals, persist selections
- **Order History**: Track past orders and their status
- **User Authentication**: Secure login/logout with protected routes

### Restaurant Features
- **Menu Management**: Add, update, and remove menu items
- **Order Processing**: Receive and manage customer orders
- **Revenue Tracking**: Monitor sales and order statistics

### Technical Features
- **Real-time Updates**: Kafka integration for event-driven architecture
- **Centralized Error Handling**: Spring RestControllerAdvice for consistent error responses
- **Input Validation**: Bean Validation (@NotBlank, @Validated) on all DTOs
- **Responsive Design**: Mobile-first approach compatible with all devices

## 📦 Getting Started

### Prerequisites
- Node.js (v18 or higher)
- Angular CLI (`npm install -g @angular/cli`)
- Java JDK 17 or higher
- Maven
- MySQL database
- Apache Kafka (optional, for event features)

### Installation

#### Frontend
```bash
# Navigate to frontend directory
cd hunger-saviour-portal-ui

# Install dependencies
npm install

# Start development server
ng serve

# Access the application
# http://localhost:4200/
```

#### Backend
```bash
# Navigate to backend directory
cd hunger-saviour-portal-api

# Build the project
mvn clean install

# Run the application
mvn spring-boot:run

# API will be available at
# http://localhost:8080/api/
```

### Database Setup
1. Create a MySQL database named `hunger_saviour`
2. Update `src/main/resources/application.properties` with your database credentials
3. Execute the SQL schema (migrations managed via Hibernate/DDL-auto)

## 📁 Project Structure

```
hunger-saviour-portal-ui/        # Angular Frontend
├── src/app/                     # Angular components and modules
│   ├── auth/                    # Authentication module
│   ├── dashboard/               # Restaurant/customer dashboard
│   ├── dashboard/               # Restaurant management
│   ├── model/                   # TypeScript interfaces
│   ├── services/                # HTTP services
│   └── shared/                  # Shared modules and guards
├── angular.json                # Angular CLI configuration
├── package.json                # Dependencies and scripts
└── tsconfig.json               # TypeScript configuration

hunger-saviour-portal-api/       # Spring Boot Backend
├── api-gateway/                # API Gateway module
├── infrastructure/             # Kafka and system configs
├── src/main/java/              # Java source code
│   └── com/hunger/saviour/portal/  # Package structure
│       ├── dto/               # Data Transfer Objects
│       ├── exception/         # Custom exceptions
│       ├── handler/           # Exception handlers
│       ├── model/             # JPA entities
│       ├── repository/        # Spring Data JPA repositories
│       ├── service/           # Business logic services
│       └── controller/        # REST controllers
└── src/main/resources/         # Application configuration
```

## 🔌 API Endpoints

### Authentication
- `POST /api/auth/login` - User login
- `POST /api/auth/logout` - User logout

### Restaurant Management
- `GET /api/restaurants` - List all restaurants
- `GET /api/restaurants/{id}` - Get restaurant details
- `GET /api/restaurants/search` - Search restaurants

### Orders
- `POST /api/orders` - Create new order
- `GET /api/orders/{id}` - Get order details
- `GET /api/orders/user/{username}` - Get user's orders

### Menu Items
- `GET /api/menus/{restaurantId}` - Get restaurant menu
- `POST /api/menus` - Add menu item (restaurant)

## 🏗 Architecture

```
┌────────────────────────────────────────────────────────────┐
│                    HUNGER SAVOUR SYSTEM                     │
├─────────────────────┬─────────────────────┬─────────────┤
│     Frontend        │     API Gateway     │   Backend   │
│   (Angular 16)      │   (Spring Boot)     │  (Java 17)  │
├─────────────────────┼─────────────────────┼─────────────┤
│   UI Components     │   REST API Endpoints│  JPA/Hibernate│
│   RxJS State Mgmt   │   JWT Authentication│  MySQL DB     │
│   Material Design   │   Exception Handling│  Kafka Msg   │
└─────────────────────┴─────────────────────┴─────────────┘
```

## 🎯 Development Scripts

### Frontend (`package.json`)
```json
{
  "scripts": {
    "ng": "ng",
    "start": "ng serve",
    "build": "ng build",
    "watch": "ng build --watch --configuration development",
    "test": "ng test"
  }
}
```

### Backend (`Maven`)
```bash
# Clean and build
mvn clean install

# Run in development mode
mvn spring-boot:run

# Run tests
mvn test

# Generate API documentation
mvn springdoc:openapi-ui
```

## 📊 Code Quality

- **Linting**: TSLint/ESLint configured
- **Formatting**: Prettier integration
- **Type Safety**: Full TypeScript typings
- **Validation**: Bean Validation annotations on DTOs
- **Error Handling**: Centralized exception management

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 📞 Contact

**Ragheb El-Sayed** - Project Lead  
GitHub: [@raghebelsaidi4](https://github.com/raghebelsaidi4)

---

**Hunger Saviour** - Transforming restaurant operations through technology 🍽️