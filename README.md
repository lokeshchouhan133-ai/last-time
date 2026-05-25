# 💰 Personal Finance Manager API

A production-ready REST API for personal finance management built with **Java 17 + Spring Boot 3.2**.

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-brightgreen)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-17-blue)](https://openjdk.org/)

---

## 📋 Features

- ✅ User registration & session-based authentication  
- ✅ Full CRUD for income & expense transactions  
- ✅ Default + custom category management  
- ✅ Savings goals with automatic progress tracking  
- ✅ Monthly & yearly financial reports  
- ✅ 80%+ unit test coverage (JUnit 5 + Mockito)  
- ✅ Docker support for cloud deployment  

---

## 🛠 Tech Stack

| Component | Technology |
|-----------|-----------|
| Language | Java 17 |
| Framework | Spring Boot 3.2 |
| Security | Spring Security (Session-based) |
| Database | H2 (in-memory) |
| Build | Maven |
| Testing | JUnit 5, Mockito |
| Deploy | Docker → Render |

---

## 🚀 Local Setup

### Prerequisites
- Java 17+
- Maven 3.8+

### Run locally

```bash
# Clone the repo
git clone https://github.com/YOUR_USERNAME/personal-finance-manager.git
cd personal-finance-manager

# Run the app
mvn spring-boot:run
```

API is now live at: **http://localhost:8080/api**

### Run tests

```bash
mvn test
```

### Build JAR

```bash
mvn clean package -DskipTests
java -jar target/personal-finance-manager-1.0.0.jar
```

---

## 📡 API Reference

> Base URL: `https://YOUR-SERVICE.onrender.com/api`  
> All endpoints except `/auth/register` and `/auth/login` require a session cookie.

---

### 🔐 Authentication

#### Register
```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "user@example.com",
  "password": "password123",
  "fullName": "John Doe",
  "phoneNumber": "+1234567890"
}
```
**Response 201:**
```json
{ "message": "User registered successfully", "userId": 1 }
```

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{ "username": "user@example.com", "password": "password123" }
```
**Response 200** (sets `JSESSIONID` cookie):
```json
{ "message": "Login successful" }
```

#### Logout
```http
POST /api/auth/logout
```
**Response 200:**
```json
{ "message": "Logout successful" }
```

---

### 💸 Transactions

#### Create Transaction
```http
POST /api/transactions
{ "amount": 50000.00, "date": "2024-01-15", "category": "Salary", "description": "January Salary" }
```

#### Get Transactions (optional filters)
```http
GET /api/transactions?startDate=2024-01-01&endDate=2024-01-31&categoryId=1
```

#### Update Transaction (date cannot be changed)
```http
PUT /api/transactions/{id}
{ "amount": 60000.00, "description": "Updated salary" }
```

#### Delete Transaction
```http
DELETE /api/transactions/{id}
```

---

### 🏷 Categories

#### Get All Categories
```http
GET /api/categories
```

#### Create Custom Category
```http
POST /api/categories
{ "name": "Freelance", "type": "INCOME" }
```

#### Delete Custom Category
```http
DELETE /api/categories/{name}
```

**Default categories (cannot be deleted):**
- INCOME: `Salary`
- EXPENSE: `Food`, `Rent`, `Transportation`, `Entertainment`, `Healthcare`, `Utilities`

---

### 🎯 Savings Goals

#### Create Goal
```http
POST /api/goals
{ "goalName": "Emergency Fund", "targetAmount": 5000.00, "targetDate": "2026-01-01", "startDate": "2025-01-01" }
```
> `startDate` defaults to today if omitted.

#### Get All Goals
```http
GET /api/goals
```

#### Get Single Goal
```http
GET /api/goals/{id}
```

#### Update Goal
```http
PUT /api/goals/{id}
{ "targetAmount": 6000.00, "targetDate": "2026-06-01" }
```

#### Delete Goal
```http
DELETE /api/goals/{id}
```

---

### 📊 Reports

#### Monthly Report
```http
GET /api/reports/monthly/{year}/{month}
# Example: GET /api/reports/monthly/2024/1
```

**Response:**
```json
{
  "month": 1, "year": 2024,
  "totalIncome": { "Salary": 3000.00 },
  "totalExpenses": { "Food": 400.00, "Rent": 1200.00 },
  "netSavings": 1400.00
}
```

#### Yearly Report
```http
GET /api/reports/yearly/{year}
# Example: GET /api/reports/yearly/2024
```

---

### ⚠️ Error Codes

| Code | Meaning |
|------|---------|
| 400 | Bad Request – validation error |
| 401 | Unauthorized – not logged in |
| 403 | Forbidden – accessing another user's data |
| 404 | Not Found |
| 409 | Conflict – duplicate data |

---

## ☁️ Deployment on Render

### Step 1 — Push to GitHub

```bash
git init
git add .
git commit -m "Initial commit"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/personal-finance-manager.git
git push -u origin main
```

### Step 2 — Deploy on Render

1. Go to [https://render.com](https://render.com) → Sign up / Log in
2. Click **New → Web Service**
3. Click **Connect a repository** → select `personal-finance-manager`
4. Configure:
   - **Name:** `personal-finance-manager`
   - **Environment:** `Docker`
   - **Branch:** `main`
   - **Plan:** `Free`
5. Click **Create Web Service**
6. Wait ~5 minutes for first build

Your API will be live at:
```
https://personal-finance-manager.onrender.com/api
```

### Step 3 — Run the Test Script

```bash
bash financial_manager_tests.sh https://personal-finance-manager.onrender.com/api
```

> ⚠️ **Free tier note:** Render free services sleep after 15 minutes of inactivity. The first request after sleep takes ~30–60 seconds. This is normal — the test script handles it.

---

## 🧪 Test Coverage

```bash
mvn clean verify
# HTML report: target/site/jacoco/index.html
```

---

## 📐 Architecture

```
Controller  →  Service  →  Repository  →  H2 Database
    ↕               ↕
   DTOs         Entities
    ↕
GlobalExceptionHandler (@ControllerAdvice)
```

**Key decisions:**
- Session-based auth (no JWT) — simpler, matches Spring Security defaults
- H2 in-memory — zero-config, sufficient for this scope  
- In-memory filtering for transactions — avoids JPQL null-param edge cases
- `custom` field name on `Category` entity — avoids Lombok/Hibernate `isIs_` naming conflict
