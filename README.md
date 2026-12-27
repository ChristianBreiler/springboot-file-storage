# Spring Boot File Storage System

This is a web application to upload files and manage them in a file system with subfolders through a React frontend with user authentication.



## Project Structure
* **springboot-file-storage/** 
* **frontend/**           React application (Vite)
* **backend/**            Spring Boot application

---

## Tech Stack
* **Frontend:** React JS, Tailwind CSS
* **Backend:** Spring Boot (Java 21), Maven
* **Database:** MariaDB / MySQL

---

## Authentication
* Uses JWT-based authentication

---

## Installation & Setup

### Prerequisites
* **Node.js** (v18 or higher)
* **JDK 21**
* **MariaDB/MySQL** server running
* **Docker** (optional, to run everything in containers)

# Frontend 

## 1. Backend url configuration
Open `frontend/.env` and set `VITE_BACKEND_URL` to the URL of your backend, e.g. `VITE_BACKEND_URL=http://localhost:8080`.

Run 'npm install' in your terminal to install required dependencies. Afterward, run 'npm run dev' to start the application, which should then start on 'localhost:5173.'

# Backend
The backend will start on localhost:8080.
The 'src/resources/application.properties' file holds a blueprint for all the necessary configurations for the backend app, including database configurations, security, and unique app settings.

### 1. Database Setup
The Spring Boot backend handles creating the database automatically if MariaDB is installed through the '?createDatabaseIfNotExist=true' part. 
Enter the URL, user, and password for your MariaDB database, and the application will connect and configure automatically.

### 2. File Storage Folder
The app stores files on the computer the backend is running on and automatically creates a folder called "file_storage_folder" in the home directory with a subfolder for profile pictures for users. The system prints out when starting the application if the folder was successfully created or if it already exists.
Alternatively, you can enter a custom path under 'spring.files.folder.custom.folder.path' where files will then be stored.
Default location:
- Linux/Mac: /home/<user>/file_storage_folder
- Windows: C:\Users\<user>\file_storage_folder

## 3. Frontend url configuration
Enter the URL of your frontend under 'app.frontend.url'

# Unit Tests
The backend has unit tests for the services, security services, DTO mappers and scheduled jobs. They are located in `backend/src/test/java`.

Run the commands from the `backend` folder:

```bash
# Unit tests only, no database needed
./mvnw test '-Dtest=!SpringbootFileStorageApplicationTests'

# All tests, needs a running database
./mvnw test

# A single test class
./mvnw test -Dtest=FileServiceTest
```

`SpringbootFileStorageApplicationTests` starts the whole Spring application, so it needs a running MariaDB and a configured `application.properties`. All other tests use mocks.

# Docker
Create a `.env` file in the project root:

```
DB_PASSWORD=your_password
JWT_SECRET=your_base64_key
```

Start the frontend, backend and database with:

```bash
docker compose up --build
```

The app is then available on `http://localhost:5173`.

# Deployment
* Start database
* Configure backend (application.properties)
* Run the backend (./mvnw spring-boot:run or run it through your IDE).
* Configure frontend (`VITE_BACKEND_URL` in `frontend/.env`)
* Run the frontend (npm install + npm run dev).

