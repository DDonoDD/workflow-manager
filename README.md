# WorkFlow Manager

WorkFlow Manager is a backend application developed with Spring Boot and PostgreSQL to manage customers, products, materials, work orders and quotations in a galvanic processing business.

The application provides REST APIs, JWT-based authentication, role-based authorization and automated quotation calculations.

## Technologies

- Java 21
- Spring Boot 4.2.1
- Spring Data JPA
- Hibernate
- PostgreSQL
- Spring Security
- JSON Web Token (JWT)
- Maven

## Main Features

### User Management and Security

- User registration and authentication.
- JWT token generation and validation.
- Password encryption using BCrypt.
- Role-based access control.
- Three user roles: ADMIN, MANAGER and OPERATOR.
- User profile management and profile photo upload.

### Customer Management

- Customer registration and management.
- Customer search and duplicate checks.

### Product and Material Management

- Product and category management.
- Material catalogue management.
- SKU and category validation.

### Work Order Management

- Work order creation, modification and deletion.
- Customer association.
- Automatic delivery date calculation.
- Filtering by status, customer and date.
- Dynamic sorting.
- Order statistics and total amount calculations.

### Quotation Management

- Quotation creation and management.
- Addition and removal of quotation items.
- Automatic calculation of material, labour and additional costs.
- Configurable profit margin.
- Automatic 13% surcharge on precious metal costs.
- Quotation issue, acceptance and rejection.

### Additional Features

- Notifications management.
- Work item and quality control management.
- External API integration for Italian holidays and precious metal prices.

## Database

The application uses PostgreSQL and Spring Data JPA.

The database includes entities for users, customers, products, categories, materials, work orders, quotations, notifications and work items.

The work item model implements inheritance using the JOINED strategy.

## Requirements

Before running the application, make sure you have installed:

- Java JDK 21.
- PostgreSQL.
- Git (optional).

## Database Configuration

Create a PostgreSQL database named:

`workflow_manager`

Configure the database credentials using environment variables.

The application expects the following variable:

`DB_PASSWORD`

The database connection is configured in:

`src/main/resources/application.properties`

## Running the Application

Clone the repository:

```bash
git clone https://github.com/DDonoDD/workflow-manager.git
```

Open the project directory:

```bash
cd workflow-manager
```

Set the database password environment variable.

PowerShell:

```powershell
$env:DB_PASSWORD="your_database_password"
```

Run the application using the Maven Wrapper:

```powershell
.\mvnw.cmd spring-boot:run
```

The backend will start locally on:

`http://localhost:8080`

## API Authentication

Most application endpoints require a valid JWT token.

To access protected endpoints:

1. Register a user or log in.
2. Retrieve the JWT token.
3. Include the token in the Authorization header.

Example:

```http
Authorization: Bearer YOUR_JWT_TOKEN
```

Access permissions depend on the assigned user role.

## API Testing

The REST APIs can be tested using Postman.

Requests require the appropriate HTTP method, endpoint, request body and authentication token where applicable.

## Project Structure

```text
workflow-manager/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── it/workflowmanager/
│   │   │       ├── config/
│   │   │       ├── controller/
│   │   │       ├── service/
│   │   │       ├── repository/
│   │   │       ├── entity/
│   │   │       ├── dto/
│   │   │       ├── exception/
│   │   │       └── integration/
│   │   └── resources/
│   │       └── application.properties
│   └── test/
├── uploads/
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

## Author

Developed as a final project for the EPICODE Computer Engineering and Artificial Intelligence programme.