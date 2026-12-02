# Schedula Pro - Appointment & Booking Scheduler

[![Docker](https://img.shields.io/badge/Docker-Ready-2496ED?logo=docker&logoColor=white)](https://www.docker.com/)
[![React](https://img.shields.io/badge/React-18.3-61DAFB?logo=react&logoColor=black)](https://react.dev/)
[![Node.js](https://img.shields.io/badge/Node.js-20.x-339933?logo=node.js&logoColor=white)](https://nodejs.org/)
[![Express](https://img.shields.io/badge/Express-4.21-000000?logo=express&logoColor=white)](https://expressjs.com/)
[![MongoDB Atlas](https://img.shields.io/badge/MongoDB-Atlas-47A248?logo=mongodb&logoColor=white)](https://www.mongodb.com/atlas)
[![Tailwind CSS](https://img.shields.io/badge/TailwindCSS-3.4-38B2AC?logo=tailwind-css&logoColor=white)](https://tailwindcss.com/)
[![AWS](https://img.shields.io/badge/AWS-EC2%20%7C%20ECS-FF9900?logo=amazon-aws&logoColor=white)](https://aws.amazon.com/)

A production-ready full-stack **Appointment & Booking Scheduler** web application engineered for clinics, salons, wellness spas, and professional studios. Built with React (Vite), Node.js (Express), MongoDB Atlas (Mongoose), and Docker containerization.

---

## Table of Contents
1. [Core Features](#core-features)
2. [Project Architecture](#project-architecture)
3. [Double-Booking Prevention Logic](#double-booking-prevention-logic)
4. [Database Models & Schemas](#database-models--schemas)
5. [REST API Documentation](#rest-api-documentation)
6. [Local Development Setup](#local-development-setup)
7. [Running with Docker Compose](#running-with-docker-compose)
8. [MongoDB Atlas Setup Guide](#mongodb-atlas-setup-guide)
9. [AWS Deployment Guide (EC2 + Ubuntu 24.04 LTS)](#aws-deployment-guide-ec2--ubuntu-2404-lts)
10. [Alternative: AWS ECR + ECS (Fargate) Deployment](#alternative-aws-ecr--ecs-fargate-deployment)
11. [SSL / HTTPS Configuration (Let's Encrypt / Certbot)](#ssl--https-configuration-lets-encrypt--certbot)
12. [Troubleshooting & FAQs](#troubleshooting--faqs)

---

## Core Features

- **Slot Overlap Defense**: Zero double-booking algorithm for staff members. Any active (`Scheduled`) overlap triggers an explicit `409 Conflict` with clear conflict metadata.
- **Auto-Calculated End Times**: When selecting a service and start time, end time is automatically computed based on the service's `durationMinutes`.
- **Live Operations Dashboard**: High-level KPI summary cards (Today's appointments, scheduled, completed, cancelled, clients, estimated revenue) and a fast-toggle Today's schedule.
- **Full CRUD Entity Management**:
  - **Appointments**: Filterable by Date, Status, and Staff; Create, Edit, Quick-Status, and Delete modals.
  - **Clients**: Full directory search (name, email, phone), profile editor, and client appointment history view.
  - **Services**: Catalog configuration for duration, pricing, category, and active/inactive toggle.
- **Docker Production Pipeline**: Multi-stage Nginx frontend build, non-root Alpine backend, integrated healthcheck, and reverse-proxy architecture.
- **Cloud Resilient**: Auto-reconnect MongoDB Atlas lifecycle, graceful shutdown hooks (`SIGINT`/`SIGTERM`), rate limiting, Helmet headers, and CORS security.

---

## Project Architecture

```
.
├── backend/
│   ├── src/
│   │   ├── config/
│   │   │   └── db.js                 # MongoDB Atlas connection & retry logic
│   │   ├── controllers/
│   │   │   ├── appointmentController.js # CRUD & double-booking prevention logic
│   │   │   ├── clientController.js      # Client directory & history logic
│   │   │   ├── dashboardController.js   # KPI aggregation & today's schedule
│   │   │   └── serviceController.js     # Service catalog & validation
│   │   ├── middleware/
│   │   │   ├── errorHandler.js          # Centralized error handler
│   │   │   └── validator.js             # ObjectId validation
│   │   ├── models/
│   │   │   ├── Appointment.js           # Appointment schema & compound indexes
│   │   │   ├── Client.js                # Client schema & text indexes
│   │   │   └── Service.js               # Service schema & category indexes
│   │   ├── routes/
│   │   │   ├── appointmentRoutes.js     # /api/appointments
│   │   │   ├── clientRoutes.js          # /api/clients
│   │   │   ├── dashboardRoutes.js       # /api/dashboard
│   │   │   ├── healthRoutes.js          # /api/health
│   │   │   └── serviceRoutes.js         # /api/services
│   │   ├── scripts/
│   │   │   └── seed.js                  # Database seeder with realistic test data
│   │   └── server.js                    # Express app, security, rate limit & shutdown
│   ├── .dockerignore
│   ├── .env.example
│   ├── Dockerfile                       # Node.js Alpine production container (non-root)
│   └── package.json
│
├── frontend/
│   ├── src/
│   │   ├── api/
│   │   │   └── client.js                # API client with error handling
│   │   ├── components/
│   │   │   ├── ConfirmDialog.jsx        # Reusable modal confirmation
│   │   │   ├── EmptyState.jsx           # Clean fallback UI
│   │   │   ├── LoadingSpinner.jsx       # Standardized loading indicator
│   │   │   ├── Modal.jsx                # Accessible popup modal
│   │   │   └── Navbar.jsx               # Navigation bar with live DB health indicator
│   │   ├── context/
│   │   │   └── ToastContext.jsx         # Floating toast notification system
│   │   ├── pages/
│   │   │   ├── AppointmentsPage.jsx     # Booking scheduler, filters & overlap alerts
│   │   │   ├── ClientsPage.jsx          # Client records & historical appointments
│   │   │   ├── DashboardPage.jsx        # KPI metrics & Today's interactive roster
│   │   │   └── ServicesPage.jsx         # Services catalog & active toggle
│   │   ├── App.jsx                      # Main application view manager
│   │   ├── index.css                    # Tailwind CSS directives
│   │   └── main.jsx                     # Root React mount
│   ├── .dockerignore
│   ├── .env.example
│   ├── Dockerfile                       # Multi-stage: Node build -> Nginx Alpine
│   ├── index.html
│   ├── nginx.conf                       # Reverse proxy for /api/ & React SPA routing
│   ├── package.json
│   ├── postcss.config.js
│   ├── tailwind.config.js
│   └── vite.config.js
│
├── .env.example                         # Root environment variables template
├── deploy-aws.sh                        # Automated deployment script for AWS EC2
├── docker-compose.yml                   # Container orchestration & custom bridge network
└── README.md                            # Comprehensive production guide
```

---

## Double-Booking Prevention Logic

To protect staff members from overlapping appointments, the backend checks for conflicts in `appointmentController.js`:

Two time intervals $[Start_A, End_A]$ and $[Start_B, End_B]$ intersect if and only if:
$$Start_A < End_B \quad \text{AND} \quad End_A > Start_B$$

### Conflict Query
```javascript
const conflict = await Appointment.findOne({
  _id: { $ne: excludeAppointmentId }, // Excludes current appointment on update
  staffName: staffName.trim(),
  status: 'Scheduled',                // Only scheduled appointments block slots
  appointmentDate: { $lt: newEndTime },
  endTime: { $gt: newStartTime }
}).populate('client service');
```

When a conflict is found:
- HTTP Status: `409 Conflict`
- Payload: Includes readable conflict message and details of the conflicting appointment.
- Frontend: Displays an alert banner highlighting the conflicting client name and time range.

---

## Database Models & Schemas

### 1. Service
| Field | Type | Description |
|---|---|---|
| `name` | String | Required, trimmed, e.g. "General Consultation" |
| `category` | String | Required, trimmed, e.g. "Medical / Wellness" |
| `durationMinutes` | Number | Required, minimum 5, e.g. 30, 45, 60 |
| `price` | Number | Required, non-negative, e.g. 65 |
| `isActive` | Boolean | Default `true`, controls booking availability |
| `timestamps` | Date | `createdAt` and `updatedAt` |

### 2. Client
| Field | Type | Description |
|---|---|---|
| `fullName` | String | Required, trimmed |
| `email` | String | Required, unique, lowercase, validated format |
| `phone` | String | Required, trimmed, e.g. "+1 (555) 234-5678" |
| `notes` | String | Optional client preferences or history |
| `timestamps` | Date | `createdAt` and `updatedAt` |

### 3. Appointment
| Field | Type | Description |
|---|---|---|
| `client` | ObjectId | Ref `Client`, required |
| `service` | ObjectId | Ref `Service`, required |
| `staffName` | String | Required, default "General Staff" |
| `appointmentDate` | Date | Required start date and time |
| `endTime` | Date | Auto-calculated: `appointmentDate + durationMinutes` |
| `status` | String | Enum: `['Scheduled', 'Completed', 'Cancelled', 'No-Show']` |
| `notes` | String | Optional appointment remarks |
| `timestamps` | Date | `createdAt` and `updatedAt` |

---

## REST API Documentation

### Health Check
- **`GET /api/health`**
  - **Returns**: `200 OK` (when MongoDB Atlas is connected) or `503 Service Unavailable`
  ```json
  {
    "status": "healthy",
    "timestamp": "2026-11-25T06:50:00.000Z",
    "uptimeSeconds": 1284,
    "database": {
      "state": "connected",
      "connected": true
    },
    "environment": "production"
  }
  ```

### Dashboard Stats
- **`GET /api/dashboard/stats`**
  - **Returns**: Real-time counts for today, scheduled, completed, cancelled, clients, realized revenue, projected revenue, and today's schedule roster.

### Services Endpoints
- **`GET /api/services`**: List all services. Filter by `?active=true` or `?category=Dental`.
- **`GET /api/services/:id`**: Get single service.
- **`POST /api/services`**: Create new service.
  ```json
  {
    "name": "Teeth Whitening Express",
    "category": "Dental",
    "durationMinutes": 45,
    "price": 130,
    "isActive": true
  }
  ```
- **`PUT /api/services/:id`**: Update existing service.
- **`DELETE /api/services/:id`**: Delete service (blocked if scheduled appointments depend on it).

### Clients Endpoints
- **`GET /api/clients`**: Search clients by keyword `?search=john`.
- **`GET /api/clients/:id`**: Get client profile.
- **`GET /api/clients/:id/appointments`**: Retrieve full chronological booking history for a specific client.
- **`POST /api/clients`**: Register a client.
  ```json
  {
    "fullName": "Sophia Martinez",
    "email": "sophia.m@example.com",
    "phone": "+1 (555) 234-5678",
    "notes": "Prefers morning appointments."
  }
  ```
- **`PUT /api/clients/:id`**: Update client details.
- **`DELETE /api/clients/:id`**: Delete client and associated appointment history.

### Appointments Endpoints
- **`GET /api/appointments`**: Filterable by `date` (YYYY-MM-DD), `status`, `staffName`, `clientId`, `serviceId`.
- **`GET /api/appointments/:id`**: Detailed appointment information.
- **`POST /api/appointments`**: Book an appointment with overlap protection.
  ```json
  {
    "client": "674421b8b233a042e88a0001",
    "service": "674421b8b233a042e88a0002",
    "staffName": "Dr. Sarah Reed",
    "appointmentDate": "2026-11-26T10:00:00.000Z",
    "status": "Scheduled",
    "notes": "Routine follow-up"
  }
  ```
- **`PUT /api/appointments/:id`**: Edit appointment (recalculates end time and verifies overlap).
- **`PATCH /api/appointments/:id/status`**: Fast status update (`['Scheduled', 'Completed', 'Cancelled', 'No-Show']`).
- **`DELETE /api/appointments/:id`**: Cancel/delete appointment.

---

## Local Development Setup

### Prerequisites
- Node.js (v18.x, v20.x, or v22.x)
- MongoDB Atlas cluster URI or local MongoDB instance

### Step 1: Clone and Configure Environment
```bash
git clone <repository-url>
cd appointment-scheduler

# Configure backend environment
cp .env.example .env
```
Edit `.env` and set your MongoDB Atlas connection string:
```ini
PORT=5000
MONGODB_URI=mongodb+srv://<username>:<password>@cluster0.xxxxx.mongodb.net/booking_scheduler?retryWrites=true&w=majority
CORS_ORIGIN=http://localhost:5173,http://localhost
VITE_API_BASE_URL=/api
```

### Step 2: Install Backend & Run Seed
```bash
cd backend
npm install
npm run seed     # Populates services, clients, and appointments
npm run dev      # Starts Express on http://localhost:5000
```

### Step 3: Install Frontend & Run Dev Server
In a separate terminal:
```bash
cd frontend
npm install
npm run dev      # Starts Vite on http://localhost:5173
```
Open **http://localhost:5173** in your browser.

---

## Running with Docker Compose

Running the entire stack with Docker Compose builds the multi-stage Nginx frontend and Alpine Node backend:

```bash
# 1. Ensure .env exists with your MongoDB Atlas URI
cp .env.example .env
nano .env

# 2. Build and launch containers
docker compose up --build -d

# 3. View live status
docker compose ps

# 4. Populate sample data into MongoDB Atlas via the backend container
docker compose exec backend npm run seed

# 5. Access the application
# Frontend (Web UI): http://localhost
# Backend Health:    http://localhost:5000/api/health
```

To stop containers:
```bash
docker compose down
```

---

## MongoDB Atlas Setup Guide

1. Log in to [MongoDB Atlas](https://cloud.mongodb.com/).
2. **Create a Database User**:
   - Go to **Database Access** -> **Add New Database User**.
   - Select **Password** authentication. Set username (e.g. `scheduler_admin`) and a secure password.
   - Database User Privileges: `Read and write to any database`.
3. **Configure Network Access (IP Whitelist)**:
   - Go to **Network Access** -> **Add IP Address**.
   - For initial testing: Click `Allow Access from Anywhere` (`0.0.0.0/0`).
   - For production: Add your AWS EC2 **Elastic IP address** (e.g. `54.210.xx.xx/32`).
4. **Obtain Connection String**:
   - Go to **Database** -> Click **Connect** on your cluster.
   - Choose **Drivers** (Node.js).
   - Copy connection string and replace `<password>`:
     `mongodb+srv://scheduler_admin:<password>@cluster0.xxxxx.mongodb.net/booking_scheduler?retryWrites=true&w=majority`

---

## AWS Deployment Guide (EC2 + Ubuntu 24.04 LTS)

### Step 1: Launch EC2 Instance
- **AMI**: Ubuntu Server 24.04 LTS (HVM), SSD Volume Type.
- **Instance Type**: `t3.small` or `t3.micro` (t3.small recommended for production builds).
- **Key Pair**: Select or create an SSH `.pem` key pair.

### Step 2: Configure EC2 Security Group
Configure inbound rules:
| Type | Protocol | Port Range | Source | Description |
|---|---|---|---|---|
| SSH | TCP | 22 | Your IP (or 0.0.0.0/0) | Remote shell access |
| HTTP | TCP | 80 | 0.0.0.0/0 | Web traffic (Nginx) |
| HTTPS | TCP | 443 | 0.0.0.0/0 | Secure web traffic |
| Custom TCP | TCP | 5000 | (Optional) | Direct backend API debugging |

### Step 3: Allocate an Elastic IP
1. Go to AWS EC2 Console -> **Network & Security** -> **Elastic IPs**.
2. Click **Allocate Elastic IP address**.
3. Select the IP -> **Actions** -> **Associate Elastic IP address** -> Select your EC2 instance.
4. **Important**: Add this Elastic IP to **MongoDB Atlas Network Access** (`<ELASTIC_IP>/32`).

### Step 4: Deploy Using Automated Helper Script
Connect to your EC2 instance:
```bash
ssh -i your-key.pem ubuntu@<YOUR_ELASTIC_IP>
```

Clone the repository and run the automated deployment script:
```bash
git clone <repository-url> app
cd app

# Ensure deploy script is executable
chmod +x deploy-aws.sh

# Run the deployment engine
sudo ./deploy-aws.sh
```

The script automatically:
1. Updates Ubuntu packages and installs Docker Engine & Docker Compose plugin.
2. Configures UFW firewall rules for ports `22`, `80`, and `443`.
3. Copies and prompts for your `.env` configuration.
4. Builds and runs the Docker containers in detached mode.
5. Performs container health check verification.
6. Prompts to run the database seed script.

---

## Alternative: AWS ECR + ECS (Fargate) Deployment

For serverless container deployment without managing EC2 instances:

### 1. Build and Push to AWS ECR
```bash
# Authenticate Docker to AWS ECR
aws ecr get-login-password --region us-east-1 | docker login --username AWS --password-stdin <AWS_ACCOUNT_ID>.dkr.ecr.us-east-1.amazonaws.com

# Create repositories
aws ecr create-repository --repository-name scheduler-backend
aws ecr create-repository --repository-name scheduler-frontend

# Build & Push Backend
docker build -t scheduler-backend ./backend
docker tag scheduler-backend:latest <AWS_ACCOUNT_ID>.dkr.ecr.us-east-1.amazonaws.com/scheduler-backend:latest
docker push <AWS_ACCOUNT_ID>.dkr.ecr.us-east-1.amazonaws.com/scheduler-backend:latest

# Build & Push Frontend
docker build -t scheduler-frontend ./frontend
docker tag scheduler-frontend:latest <AWS_ACCOUNT_ID>.dkr.ecr.us-east-1.amazonaws.com/scheduler-frontend:latest
docker push <AWS_ACCOUNT_ID>.dkr.ecr.us-east-1.amazonaws.com/scheduler-frontend:latest
```

### 2. Configure ECS Task Definition & ALB
- **Launch Type**: Fargate (Serverless).
- **Environment Variables**: Add `MONGODB_URI` via AWS Systems Manager Parameter Store or AWS Secrets Manager.
- **Application Load Balancer (ALB)**:
  - **HTTP/HTTPS Listener**: Forward traffic to frontend target group (port 80).
  - Path pattern `/api/*`: Forward traffic to backend target group (port 5000).
  - **Health Check Path**: Set backend target group health check path to `/api/health` with `200` success code.

---

## SSL / HTTPS Configuration (Let's Encrypt / Certbot)

To secure your custom domain (e.g., `scheduler.yourdomain.com`) on EC2:

1. Map your domain's **DNS A Record** to your EC2 **Elastic IP**.
2. Install Certbot on EC2:
   ```bash
   sudo apt-get install -y certbot python3-certbot-nginx
   ```
3. Generate SSL certificate:
   ```bash
   sudo certbot certonly --standalone -d scheduler.yourdomain.com
   ```
4. Mount the generated certificates into the frontend container or use an Nginx reverse proxy on the host machine.
5. Set up auto-renewal via cron:
   ```bash
   sudo certbot renew --dry-run
   ```

---

## Troubleshooting & FAQs

### 1. "Slot Conflict: Staff already has an active appointment" (409)
- **Cause**: An active `Scheduled` appointment overlaps with the chosen date/time for that staff member.
- **Solution**: Select a different staff member, change the start time, or mark the conflicting appointment as `Completed` or `Cancelled`.

### 2. Backend Healthcheck returns 503
- **Cause**: The backend cannot reach MongoDB Atlas.
- **Remedy**:
  - Verify `MONGODB_URI` in `.env`.
  - Check **MongoDB Atlas Network Access** to ensure the EC2 public IP or current machine IP is whitelisted.
  - Verify database credentials in the connection string.

### 3. Docker Permission Denied on EC2
- Run `sudo usermod -aG docker $USER` followed by `newgrp docker` or log out and reconnect SSH.

---

## License
MIT License. Free to use for commercial and private projects.
