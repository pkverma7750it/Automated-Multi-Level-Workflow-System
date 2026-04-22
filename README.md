🚀 Automated Multi-Level Workflow Approval System

[![Java](https://img.shields.io/badge/Java-17-blue.svg)](https://java.com)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.1.5-brightgreen.svg)](https://spring.io)
[![React](https://img.shields.io/badge/React-18-blue.svg)](https://reactjs.org)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue.svg)](https://postgresql.org)
[![JWT](https://img.shields.io/badge/JWT-Authentication-orange.svg)](https://jwt.io)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)
[![GitHub stars](https://img.shields.io/github/stars/pkverma7750it/Automated-Multi-Level-Workflow-System)](https://github.com/pkverma7750it/Automated-Multi-Level-Workflow-System/stargazers)
[![GitHub forks](https://img.shields.io/github/forks/pkverma7750it/Automated-Multi-Level-Workflow-System)](https://github.com/pkverma7750it/Automated-Multi-Level-Workflow-System/network)

## 📋 Overview

A **production-ready**, **enterprise-grade** multi-level document approval workflow system with JWT authentication, real-time task management, and beautiful React frontend.

### 🎯 Why This System?

| Problem | Solution |
|---------|----------|
| Manual approval processes | ✅ Automated workflow engine |
| No audit trail | ✅ Complete audit logging |
| Slow email chains | ✅ Real-time task dashboard |
| No visibility | ✅ Analytics & reporting |
| Security concerns | ✅ JWT authentication |

## ✨ Features

| Feature | Status | Description |
|---------|--------|-------------|
| 🔐 JWT Authentication | ✅ | Secure login/register with token-based auth |
| 📝 Multi-level Approvals | ✅ | 4 levels: Manager → Director → VP → Finance |
| 💬 Comments System | ✅ | Add comments during approve/reject |
| 📧 Email Notifications | ✅ | Automatic emails for task assignments |
| 🎨 Modern UI | ✅ | React Material-UI dashboard |
| 🗄️ Database Persistence | ✅ | PostgreSQL with Hibernate |
| 🐳 Docker Support | ✅ | Easy deployment with containers |
| 📊 Real-time Updates | ✅ | Auto-refresh every 5 seconds |
| 🔍 Audit Trail | ✅ | Complete action history |

## 🏗️ Approval Flow Architecture

```mermaid
graph LR
    A[Submit Document] --> B[Level 1<br/>Manager Approval]
    B --> C[Level 2<br/>Director Approval]
    C --> D[Level 3<br/>VP Finance Approval]
    D --> E[Level 4<br/>Finance Processing]
    E --> F[Complete ✅]
    
    style A fill:#4CAF50
    style F fill:#4CAF50
    style B fill:#FF9800
    style C fill:#FF9800
    style D fill:#FF9800
    style E fill:#FF9800
🚀 Quick Start (One Command)
bash
git clone https://github.com/pkverma7750it/Automated-Multi-Level-Workflow-System.git
cd Automated-Multi-Level-Workflow-System
docker-compose up -d
Access: http://localhost:3000
Demo Login: john / password123

📦 Manual Setup
Prerequisites
Java 17+

Node.js 18+

PostgreSQL 16+ (or Docker)

Maven

Backend Setup
bash
# Start PostgreSQL (optional, Docker handles this)
docker-compose up -d postgres

# Run Spring Boot
mvn spring-boot:run
# API runs on: http://localhost:8080
Frontend Setup
bash
cd frontend
npm install
npm start
# App runs on: http://localhost:3000
🐳 Docker Deployment
bash
# Development environment
docker-compose up -d

# Production environment
docker-compose -f docker-compose.prod.yml up -d

# View logs
docker-compose logs -f

# Stop all services
docker-compose down

# Stop and remove volumes (clears data)
docker-compose down -v
📡 API Endpoints
Authentication
Method	Endpoint	Description
POST	/api/auth/register	Register new user
POST	/api/auth/login	Login user
Workflow Management
Method	Endpoint	Description
POST	/api/multi-workflows/start	Submit new document
GET	/api/multi-workflows	Get all workflows
GET	/api/multi-workflows/{id}	Get workflow by ID
GET	/api/multi-workflows/tasks/pending	Get pending tasks
POST	/api/multi-workflows/tasks/{id}/approve	Approve task
POST	/api/multi-workflows/tasks/{id}/reject	Reject task
GET	/api/health	Health check
🗄️ Database Schema
sql
-- Workflows table
CREATE TABLE workflows (
    id BIGSERIAL PRIMARY KEY,
    document_name VARCHAR(255) NOT NULL,
    amount DECIMAL(15,2),
    status VARCHAR(50),
    current_level INTEGER,
    total_levels INTEGER,
    initiated_by VARCHAR(255),
    started_at TIMESTAMP,
    completed_at TIMESTAMP
);

-- Tasks table
CREATE TABLE tasks (
    id BIGSERIAL PRIMARY KEY,
    task_id VARCHAR(255) UNIQUE NOT NULL,
    name VARCHAR(255),
    status VARCHAR(50),
    assignee VARCHAR(255),
    level INTEGER,
    workflow_id BIGINT REFERENCES workflows(id)
);

-- Users table
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(255) UNIQUE NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50)
);
🔧 Environment Variables
Create .env file:

env
# Database
DB_PASSWORD=your_strong_password

# JWT
JWT_SECRET=your_super_secret_jwt_key_min_256_bits

# Email (optional)
EMAIL_USERNAME=your_email@gmail.com
EMAIL_PASSWORD=your_app_password
EMAIL_ENABLED=false

# MinIO (optional)
MINIO_USER=admin
MINIO_PASSWORD=admin123
📁 Project Structure
text
Automated-Multi-Level-Workflow-System/
├── src/main/java/com/workflow/
│   ├── controller/          # REST API endpoints
│   ├── service/             # Business logic
│   ├── repository/          # Database access
│   ├── entity/              # JPA entities
│   ├── config/              # Security & CORS
│   ├── dto/                 # Data transfer objects
│   └── security/            # JWT & auth filters
├── frontend/
│   ├── src/
│   │   ├── pages/           # React components
│   │   │   ├── Dashboard.tsx
│   │   │   ├── Login.tsx
│   │   │   └── SubmitDocument.tsx
│   │   ├── services/        # API calls
│   │   └── components/      # Reusable UI
│   ├── public/              # Static files
│   └── package.json
├── docker-compose.yml       # Development setup
├── docker-compose.prod.yml  # Production setup
├── Dockerfile               # Backend container
├── pom.xml                  # Maven dependencies
└── README.md               # This file
🛠️ Tech Stack
Backend
Technology	Version	Purpose
Java	17	Core language
Spring Boot	3.1.5	Framework
Spring Security	6.1.5	Authentication
JWT	0.11.5	Token management
PostgreSQL	16	Database
Hibernate	6.2	ORM
Maven	3.9+	Build tool
Frontend
Technology	Version	Purpose
React	18	UI framework
TypeScript	5.x	Type safety
Material-UI	5.x	Component library
Axios	1.x	HTTP client
React Router	6.x	Navigation
🤝 Contributing
Fork the repository

Create feature branch (git checkout -b feature/amazing)

Commit changes (git commit -m 'Add amazing feature')

Push to branch (git push origin feature/amazing)

Open a Pull Request

📄 License
MIT © 2024 Pawan Kumar

🙏 Acknowledgments
Spring Boot team for amazing framework

React team for great UI library

All contributors and users

📞 Contact
Author: Pawan Kumar

GitHub: @pkverma7750it

Project Link: https://github.com/pkverma7750it/Automated-Multi-Level-Workflow-System

<div align="center">
⭐ Star this repository if it helped you!
Built with ❤️ using Spring Boot & React

Report Bug · Request Feature

</div> ```
