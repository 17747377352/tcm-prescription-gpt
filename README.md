# tcm-prescription-gpt

Single-repo project for the TCM prescription platform. Current modules:

- `patient-web`: patient-side app built with Vue 3 + Vite
- `admin-web`: admin-side app built with Vue 3 + Vite
- `backend-service`: Spring Boot + MyBatis + MySQL backend

Current implemented business flow:

- `docs/current-flow.md`

## Project structure

```text
.
├─patient-web
├─admin-web
└─backend-service
```

## Frontend

### Patient web

```bash
cd patient-web
npm install
npm run dev
```

### Admin web

```bash
cd admin-web
npm install
npm run dev
```

## Backend

Backend stack:

- JDK 1.8
- Spring Boot 2.7.x
- MyBatis
- MySQL 8.x

### 1. Initialize database

The backend uses one database:

- `tcm_prescription`

Initialization script:

- `backend-service/sql/tcm_prescription_init.sql`

Example:

```sql
source backend-service/sql/tcm_prescription_init.sql;
```

### 2. Configure datasource

Config file:

- `backend-service/src/main/resources/application.yml`

Default datasource:

```yaml
spring:
  datasource:
    url: jdbc:mysql://127.0.0.1:3306/tcm_prescription?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai
    username: root
    password: root
```

### 3. Start backend

```bash
cd backend-service
mvn spring-boot:run
```

### 4. Admin login

Default admin account from the init SQL:

- username: `admin`
- password: `Admin@123456`

Login endpoint:

```http
POST /api/admin/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "Admin@123456"
}
```

Use the returned JWT in admin requests:

```http
Authorization: Bearer <token>
```

## Current backend modules

- `system`: health check, admin auth, user-role-permission APIs
- `patient`: patient profiles
- `consultation`: consultation records
- `herb`: herb base info and contraindications
- `prescription`: prescriptions, items, review records

## Current admin auth model

- JWT-based admin login
- RBAC tables: user, role, permission, user-role, role-permission
- JWT blacklist table for logout invalidation
- Annotation-based permission checks on admin APIs

## Verified

- `patient-web`: `npm run build`
- `admin-web`: `npm run build`
- `backend-service`: `mvn -DskipTests compile`
- `backend-service`: `mvn test`
