# JobConnect – Job Portal Management System

JobConnect is a backend-driven job portal application developed using Java and Spring Boot. It connects job seekers and employers through RESTful APIs and provides role-based functionality for managing job postings, applications, and recruitment activities.

## 🚀 Technologies Used

- Java
- Spring Boot
- Spring Security
- Spring Data JPA
- Hibernate
- PostgreSQL
- JWT Authentication
- BCrypt Password Hashing
- Maven

## ✨ Features

### Authentication & Authorization
- User registration and login.
- JWT-based authentication.
- Role-based access control (Admin, Employer, Job Seeker).
- Password encryption using BCrypt.
- Email verification and password reset.

### Job Management
- Create, update, and manage job postings.
- Search and filter available jobs.
- Pagination for job listings.
- Manage job application statuses.

### Job Seeker Features
- Browse and search jobs.
- Apply for available positions.
- Upload and download resumes.
- Save jobs for future reference.
- Track application status.

### Employer Features
- Create and manage job postings.
- View applications received.
- Track candidate application statuses.

### Additional Features
- Email notifications.
- DTO-based data transfer.
- Input validation.
- Global exception handling.
- Relational database management using PostgreSQL.

## 🏗️ Project Architecture

The application follows a layered architecture:

- Controller – Handles incoming HTTP requests.
- Service – Contains business logic.
- Repository – Handles database operations.
- Entity – Represents database tables.
- DTO – Transfers data between application layers.
- Security – Handles authentication and authorization.
- Exception – Manages application errors.

## ⚙️ Getting Started

### Prerequisites

- Java 21
- Maven
- PostgreSQL
- IntelliJ IDEA or any Java IDE

### Installation

1. Clone the repository:

   ```bash
  git clone https://github.com/Rohit-28-stack/JobConnect.git
   ```

2. Navigate to the project directory:

   ```bash
   cd jobconnect
   ```

3. Configure your PostgreSQL database and update the application configuration.

4. Configure your email credentials if email functionality is enabled.

5. Run the application:

   ```bash
   mvn spring-boot:run
   ```

## 🔐 Environment Configuration

Configure your database, JWT secret, and email credentials through environment variables or your local application configuration.

Do not commit passwords, API keys, JWT secrets, or other sensitive credentials to GitHub.

## 📡 API Documentation

The application exposes RESTful APIs for:

- Authentication
- User Management
- Job Management
- Job Applications
- Resume Management

Refer to the controller classes for available endpoints and request details.

## 👨‍💻 Author

Rohit Sayaji Surve

- GitHub: https://github.com/Rohit-28-stack
- LinkedIn: https://www.linkedin.com/in/rohit-surve28
