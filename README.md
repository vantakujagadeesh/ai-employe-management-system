# 🤖 AI-Powered Employee Management System

A modern "Smart HR" REST API built with **Spring Boot 2.7, Java 17, and OpenAI**. 
It transforms a standard CRUD application into an intelligent system capable of understanding natural language and automating HR tasks.

## 🌟 Key Features

### 🧠 AI Features (New!)
- **Natural Language Querying (`/api/ai/query`)**: Ask questions about your employee data in plain English (e.g. *"Who has the highest salary in IT?"*). The AI translates this to a safe SQL query and returns the answer.
- **Performance Review Generator (`/api/ai/employee/{id}/review`)**: Auto-generates a professional, structured draft for a performance review tailored to that employee's role.
- **Salary Recommendation (`/api/ai/employee/{id}/salary-rec`)**: Analyzes an employee's salary against their department average and provides AI-driven compensation advice.
- Built-in SQL safety guardrails to prevent AI from executing dangerous queries.

### 💼 Standard Features
- Full CRUD operations for Employee data
- Filter Employees (Salary > 50000)
- Sort Employees by Salary
- Async processing using `CompletableFuture`
- Functional programming using Streams & Lambdas

---

## 🛠️ Tech Stack

- **Backend:** Java 17, Spring Boot 2.7.x
- **Database:** MySQL, JDBC Template
- **AI Integration:** OpenAI API (Chat Completions) via Spring `RestTemplate`
- **Build Tool:** Maven

---

## 🚀 Getting Started

### 1. Database Setup

Create the database and table in MySQL:

```sql
CREATE DATABASE employee_db;
USE employee_db;

CREATE TABLE employees (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100),
    department VARCHAR(100),
    salary DOUBLE
);
```

### 2. Configure OpenAI API Key
Set your OpenAI API key in `src/main/resources/application.yml` or export it as an environment variable:
```bash
export AI_API_KEY=sk-your-key-here
```

### 3. Run the Application
```bash
mvn spring-boot:run
```
*The server will start on `http://localhost:8080`*

---

## 🧪 Testing the AI Endpoints

Once the application is running, you can test the AI features using `curl` or Postman:

**Ask a question about the HR data:**
```bash
curl -X POST http://localhost:8080/api/ai/query \
  -H "Content-Type: application/json" \
  -d '{"question": "What is the average salary in the Engineering department?"}'
```

**Generate a performance review:**
```bash
curl http://localhost:8080/api/ai/employee/1/review
```