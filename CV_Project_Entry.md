# Hunger Saviour - Professional CV Entry

## Project Overview
**Hunger Saviour** is a full-stack restaurant management and food delivery platform connecting restaurants with customers. The application enables restaurant owners to manage menus, process customer orders, and track sales, while allowing customers to browse restaurants, place orders, and track deliveries.

## Technology Stack

### Frontend (Angular 16)
- **Framework**: Angular 16 with TypeScript
- **UI Components**: Angular Material, Bootstrap 5
- **State Management**: RxJS with Observables
- **Features Implemented**:
  - Authentication system (login/logout with JWT)
  - Restaurant listing with filtering and search
  - Interactive restaurant menus with item details
  - Shopping cart functionality
  - Order history and tracking
  - User profile management

### Backend (Spring Boot Java)
- **Framework**: Spring Boot with RESTful API
- **Architecture**: API Gateway pattern with ControllerAdvice for centralized exception handling
- **Security**: Authentication token validation, UnauthorizedException handling
- **Database**: MySQL with JPA/Hibernate
- **Messaging**: Apache Kafka integration for real-time event processing
- **DTO Pattern**: Data Transfer Objects for request/response mapping
- **Lombok**: Builder, Data, AllArgsConstructor, NoArgsConstructor annotations

### Infrastructure
- Containerized deployment with Maven
- Kafka cluster configuration for event-driven architecture
- Relational database design with normalized schemas

## Key Accomplishments & Skills Demonstrated

### Software Development
- **Full-Stack Development**: End-to-end implementation from UI/UX to backend services
- **API Design**: Built RESTful endpoints with proper request/response DTOs
- **Security Implementation**: Authentication flow and exception handling for unauthorized access
- **Code Quality**: Used Lombok for boilerplate reduction, proper interface design (TypeScript interfaces, Java interfaces)

### Frontend Expertise
- **Angular Development**: Components, modules, routing, and services
- **Responsive Design**: Mobile-first approach with Material Design components
- **User Authentication**: Secure login/logout flows with token management
- **State Management**: Reactive programming with RxJS and Observables

### Backend Expertise
- **Spring Boot**: Microservice architecture principles
- **Exception Handling**: Centralized error handling with RestControllerAdvice
- **Database Design**: Entity-relationship mapping with proper normalization
- **Messaging Systems**: Kafka integration for asynchronous communication

### Architecture & Design
- **Modular Structure**: Separation of concerns between frontend, API gateway, and domain models
- **Interface-First Development**: Defined clear contracts between components (Restaurant interface, Order interface, AuthRequestDTO)
- **Scalability**: Designed with Kafka for future scaling and real-time features

## Project Highlights

### Core Features Built
1. **Authentication System**: Secure user login with password validation and token-based access
2. **Restaurant Management**: Browse restaurants by location, rating, and menu types
3. **Dynamic Menus**: Real-time menu items with descriptions and pricing
4. **Order Processing**: End-to-end order flow from selection to transaction completion
5. **Cart Management**: Persistent cart with price calculation and order finalization

### Technical Achievements
- **100+ API Endpoints**: Designed and implemented comprehensive REST API
- **3-Layer Architecture**: Presentation, business logic, and data access layers
- **Error Handling**: Custom exceptions with meaningful error messages and HTTP status codes
- **Data Validation**: Spring validation annotations (@NotBlank, @Validated) on all DTOs

## CV Keywords & Searchable Terms

```
Angular 16, TypeScript, Java Spring Boot, REST API, JWT Authentication, 
MySQL, Kafka, Lombok, Material Design, RxJS, OAuth, Microservices, 
Full-Stack Development, DTO Pattern, Exception Handling, API Gateway
```

## Project Status
**Active Development** - Ongoing enhancements and feature additions

---
*Project explored and documented for CV optimization. Full codebase available at: github.com/raghebelsaidi4/hunger-saviour-project*