# Internship Tracker

A full-stack application for organizing internship opportunities and monitoring application progress.

The application uses a React dashboard, a Spring Boot REST API, and PostgreSQL persistence. Users can save internship opportunities, review application statistics, open application links, and delete records that are no longer needed.

## Features

- Add internship opportunities
- View all saved internships
- Track application status
- Record company, position, location, deadline, and applied date
- Store application URLs and personal notes
- Delete internship records
- Edit existing internships and update their statuses
- Search by company, position, or location
- Filter by status and sort by creation time, company, or deadline
- View automatically calculated dashboard statistics
- Preserve data in PostgreSQL after refreshing or restarting the application
- Display loading, success, validation, and error messages
- Responsive interface for desktop and smaller screens

## Application Statuses

The dashboard supports these application stages:

- `SAVED`
- `APPLIED`
- `ASSESSMENT`
- `INTERVIEW`
- `OFFER`
- `REJECTED`
- `WITHDRAWN`

## Technology Stack

### Frontend

- React
- JavaScript
- Vite
- CSS
- Fetch API
- ESLint

### Backend

- Java
- Spring Boot
- Spring Web
- Spring Data JPA
- Bean Validation
- Maven

### Database and Testing

- PostgreSQL
- JUnit
- Mockito
- Spring Boot Test
- Testcontainers
- Docker

## Architecture

```text
React Dashboard
       |
       | HTTP / JSON
       v
Spring Boot REST API
       |
       | Spring Data JPA / Hibernate
       v
PostgreSQL Database
```

The frontend sends HTTP requests to the backend. The backend validates the request, processes the application logic, and uses Spring Data JPA to read or modify records in PostgreSQL. The backend returns JSON responses that React uses to update the dashboard.

## Project Structure

```text
internship-tracker/
├── backend/
│   ├── Dockerfile
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   └── resources/
│   │   └── test/
│   ├── pom.xml
│   └── mvnw.cmd
├── frontend/
│   ├── Dockerfile
│   ├── nginx.conf
│   ├── src/
│   │   ├── App.jsx
│   │   ├── App.css
│   │   ├── index.css
│   │   └── main.jsx
│   ├── package.json
│   ├── package-lock.json
│   └── vite.config.js
├── k8s/
├── docker-compose.yml
├── .gitignore
└── README.md
```

## REST API

| Method | Endpoint | Purpose |
|---|---|---|
| `GET` | `/api/internships` | Retrieve all internships |
| `POST` | `/api/internships` | Create a new internship |
| `GET` | `/api/internships/{id}` | Retrieve one internship |
| `PUT` | `/api/internships/{id}` | Update an internship |
| `DELETE` | `/api/internships/{id}` | Delete an internship |

The backend runs locally at:

```text
http://localhost:8080
```

The frontend runs locally at:

```text
http://localhost:5173
```

## Running the Application

### Requirements

Install the following software:

- Java
- Maven or the included Maven Wrapper
- Node.js and npm
- PostgreSQL
- Docker Desktop for integration tests

### 1. Clone the repository

```powershell
git clone https://github.com/jonwilla/internship-tracker.git
cd internship-tracker
```

### 2. Configure PostgreSQL

Create the PostgreSQL database required by the backend and configure the database connection in the backend application settings.

Provide the database password through the `DB_PASSWORD` environment variable instead of committing it to Git:

```powershell
$securePassword = Read-Host "Enter PostgreSQL password" -AsSecureString
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new('', $securePassword).Password
```

Never commit database passwords or `.env` files.

### 3. Start the backend

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

The REST API will start at:

```text
http://localhost:8080
```

### 4. Start the frontend

Open another PowerShell terminal:

```powershell
cd frontend
npm install
npm run dev
```

Open the displayed Vite address, normally:

```text
http://localhost:5173
```

## Testing

### Backend tests

Start Docker Desktop before running the Testcontainers integration tests.

From the `backend` directory:

```powershell
.\mvnw.cmd test
```

Verified project result:

```text
Tests run: 16
Failures: 0
Errors: 0
Skipped: 0
BUILD SUCCESS
```

### Frontend linting

From the `frontend` directory:

```powershell
npm run lint
```

### Frontend production build

```powershell
npm run build
```

The generated `frontend/dist` directory is excluded from Git.

## Run with Docker Compose

Docker Compose builds the frontend and backend, starts PostgreSQL, waits for
health checks, and stores database files in a named volume.

```powershell
Copy-Item .env.example .env
```

Edit `.env` and replace the example password, then run:

```powershell
docker compose up --build -d
docker compose ps
```

Open `http://localhost:5173`. The API health endpoint is available at
`http://localhost:8080/api/health`.

Verify persistence by adding a record, restarting the services, and confirming
the record remains:

```powershell
docker compose restart
```

Stop the application without deleting its database volume:

```powershell
docker compose down
```

## Kubernetes Manifests

The `k8s` directory contains deployments and services for the React frontend,
Spring Boot backend, and PostgreSQL, plus health probes and persistent storage.
Before deployment, replace the example secret and publish the two application
images named in `backend.yaml` and `frontend.yaml`.

Pushing the `v1.0.0` Git tag runs the image-publishing workflow and creates the
two GitHub Container Registry images referenced by the manifests.

Validate and deploy with:

```powershell
kubectl kustomize k8s
kubectl apply -k k8s
kubectl get all -n internship-tracker
```

`secret.example.yaml` is a development template only. Use your cluster's secret
manager for a real deployment.

## Git Safety

The root `.gitignore` excludes:

- IntelliJ `.idea` directories
- `*.iml` files
- Environment and secret files
- `frontend/node_modules`
- `frontend/dist`
- `backend/target`

## Current Project Status

The following workflows have been implemented and verified:

- React-to-Spring Boot communication
- Spring Boot-to-PostgreSQL communication
- Internship creation
- Internship retrieval
- Internship deletion
- Internship editing and status updates
- Search, filtering, sorting, and result counts
- Persistent records after browser refresh
- Dashboard statistics
- Frontend validation
- Backend automated tests
- Frontend linting and production build
- Multi-stage Docker builds and Docker Compose orchestration
- Kubernetes deployment, service, health-probe, and storage manifests
- GitHub Actions for continuous integration and tagged container-image publishing

## Possible Future Improvements

- Add authentication and user accounts
- Add deadline reminders
- Add dashboard screenshots

## Author

Jonny Williams

GitHub: [jonwilla](https://github.com/jonwilla)
