# MST ONE Backend API & Architecture Documentation

This document provides a comprehensive specification of the backend services, database schema, security mechanisms, and REST API endpoints built within the **MST ONE (`mstone`)** service.

---

## 1. System Overview & Technology Stack

- **Runtime & Language**: Java 17 (Eclipse Temurin / HotSpot)
- **Framework**: Spring Boot 4.1.2 (Spring Framework 7.0.10)
- **Persistence**: Spring Data JPA / Hibernate 7.4.x
- **Database Engine**: PostgreSQL (Production / Supabase), H2 in-memory mode for unit testing
- **Schema Management**: Flyway DB Migration (`V1` through `V27`)
- **Security & Authentication**: Spring Security (Stateless Session) with JJWT (`io.jsonwebtoken` 0.12.6)
- **Utilities**: Project Lombok, Jackson JSON Annotations (`@JsonProperty`, `@JsonAlias`)
- **Base URL**: `http://localhost:8080`
- **Standard Envelope**: All API endpoints return a unified [`ApiResponse`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/dto/ApiResponse.java) wrapper:
  ```json
  {
    "success": true,
    "message": "Operation status description",
    "data": { ... }
  }
  ```

---

## 2. Database Schema & Architecture

The database is managed strictly via Flyway migrations located in [src/main/resources/db/migration](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/resources/db/migration).

### 2.1 Entity Relationship Diagram

```mermaid
erDiagram
    departments ||--o{ employees : "assigns (department_id) ON DELETE SET NULL"
    users ||--o{ user_roles : "has (user_id)"
    roles ||--o{ user_roles : "assigned (role_id)"
    users ||--|| user_employees : "1-to-1 login link (user_id)"
    employees ||--|| user_employees : "1-to-1 profile link (employee_id)"
    
    employees ||--o{ leave_balances : "owns annual credits"
    leave_types ||--o{ leave_balances : "categorizes credits"
    
    employees ||--o{ leave_requests : "submits"
    leave_types ||--o{ leave_requests : "specifies policy"
    employees ||--o{ leave_requests : "reviewed_by"
    
    leave_requests ||--o{ leave_approvals : "approval stages"
    employees ||--o{ leave_approvals : "decided by (approver_id)"
    
    employees ||--o{ leave_transactions : "audit ledger"
    leave_types ||--o{ leave_transactions : "affected leave type"
    leave_requests ||--o{ leave_transactions : "linked request"
    
    leave_requests ||--o{ leave_history : "state transitions"
    
    warehouses ||--o{ storage_locations : "contains (warehouse_id)"
    item_categories ||--o{ items : "categorizes (category_id)"
    units_of_measure ||--o{ items : "measured by (unit_id)"
    items ||--o{ item_assets : "asset units (item_id)"
    items ||--o{ inventory_balances : "stock levels (item_id)"
    storage_locations ||--o{ inventory_balances : "location stock (location_id)"
    items ||--o{ inventory_movements : "audit records (item_id)"
    
    warehouses ||--o{ stock_receipts : "delivered to (warehouse_id)"
    stock_receipts ||--o{ stock_receipt_items : "line items (stock_receipt_id)"
    items ||--o{ stock_receipt_items : "received item (item_id)"
    storage_locations ||--o{ stock_receipt_items : "placed in (storage_location_id)"
    stock_receipt_items ||--o{ stock_receipt_assets : "registered asset tags (stock_receipt_item_id)"
    item_assets ||--o{ stock_receipt_assets : "links created asset (item_asset_id)"
    
    employees ||--o{ stock_issuances : "issued_to / issued_by"
    departments ||--o{ stock_issuances : "issuance department (department_id)"
    stock_issuances ||--o{ stock_issuance_items : "issued lines (issuance_id)"
    items ||--o{ stock_issuance_items : "issued item (item_id)"
    item_assets ||--o{ stock_issuance_items : "assigned asset (asset_id)"
    storage_locations ||--o{ stock_issuance_items : "issued from (location_id)"
    
    stock_issuances ||--o{ stock_returns : "originating issuance (issuance_id)"
    employees ||--o{ stock_returns : "returned_by / received_by"
    stock_returns ||--o{ stock_return_items : "returned lines (stock_return_id)"
    items ||--o{ stock_return_items : "returned item (item_id)"
    item_assets ||--o{ stock_return_items : "returned asset (asset_id)"
    storage_locations ||--o{ stock_return_items : "returned into (location_id)"

    warehouses ||--o{ stock_transfers : "source / destination warehouse"
    employees ||--o{ stock_transfers : "transferred_by / approved_by"
    stock_transfers ||--o{ stock_transfer_items : "transfer lines (transfer_id)"
    items ||--o{ stock_transfer_items : "transferred item (item_id)"
    item_assets ||--o{ stock_transfer_items : "transferred asset (asset_id)"
    storage_locations ||--o{ stock_transfer_items : "from_location / to_location"

    warehouses ||--o{ inventory_adjustments : "conducted in (warehouse_id)"
    employees ||--o{ inventory_adjustments : "adjusted_by / approved_by"
    inventory_adjustments ||--o{ inventory_adjustment_items : "adjusted lines (adjustment_id)"
    items ||--o{ inventory_adjustment_items : "adjusted item (item_id)"
    item_assets ||--o{ inventory_adjustment_items : "adjusted asset (asset_id)"
    storage_locations ||--o{ inventory_adjustment_items : "counted at (location_id)"
```

---

### 2.2 Database Tables & Columns

#### 1. `departments` ([`Department.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/model/Department.java))
| Column | Type | Constraints / Defaults | Description |
|---|---|---|---|
| `id` | `UUID` | `PRIMARY KEY`, `DEFAULT gen_random_uuid()` | Primary Key |
| `dept_name` | `VARCHAR(120)` | `NOT NULL`, `UNIQUE` | Department title |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Creation timestamp |

#### 2. `employees` ([`Employees.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/model/Employees.java))
| Column | Type | Constraints / Defaults | Description |
|---|---|---|---|
| `id` | `UUID` | `PRIMARY KEY`, `DEFAULT gen_random_uuid()` | Primary Key |
| `employee_number` | `VARCHAR(40)` | `NOT NULL`, `UNIQUE` | Unique employee code/number |
| `first_name` | `VARCHAR(80)` | `NOT NULL` | First name |
| `middle_name` | `VARCHAR(80)` | `NOT NULL`, `DEFAULT ''` | Middle name |
| `last_name` | `VARCHAR(80)` | `NOT NULL` | Last name |
| `email` | `VARCHAR(255)` | `NULLABLE`, `UNIQUE` | Optional company email address |
| `contact_number` | `VARCHAR(30)` | `NULLABLE` | Telephone / mobile number |
| `department_id` | `UUID` | `NULLABLE`, `FK -> departments(id) ON DELETE SET NULL` | Assigned department |
| `role` | `VARCHAR(50)` | `NOT NULL`, `DEFAULT ''` | Job role / title designation |
| `hire_date` | `DATE` | `NOT NULL` | Employment start date |
| `employment_status` | `VARCHAR(30)` | `NOT NULL`, `DEFAULT 'ACTIVE'`, `CHECK in ('ACTIVE','ON_LEAVE','INACTIVE')` | Active status |
| `employment_classification` | `VARCHAR` | `NULLABLE` | Classification (e.g. `REGULAR`, `PROBATIONARY`) |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Record created timestamp |
| `updated_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Record updated timestamp |

#### 3. `roles` ([`Roles.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/model/Roles.java))
| Column | Type | Constraints / Defaults | Description |
|---|---|---|---|
| `id` | `BIGSERIAL` | `PRIMARY KEY` | Auto-incrementing numeric ID |
| `role_name` | `VARCHAR(50)` | `NOT NULL`, `UNIQUE` | Role name (e.g. `ADMIN`, `EMPLOYEE`, `HR_ADMIN`) |
| `description` | `VARCHAR(255)` | `NULLABLE` | Detailed description of access permissions |

#### 4. `users` ([`Users.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/model/Users.java))
| Column | Type | Constraints / Defaults | Description |
|---|---|---|---|
| `id` | `UUID` | `PRIMARY KEY`, `DEFAULT gen_random_uuid()` | Primary Key |
| `username` | `VARCHAR(50)` | `NOT NULL`, `UNIQUE` | Login username |
| `email` | `VARCHAR(150)` | `NOT NULL`, `UNIQUE` | Account email |
| `password_hash` | `VARCHAR(255)` | `NOT NULL` | BCrypt-hashed password |
| `first_name` | `VARCHAR(100)` | `NULLABLE` | Account first name |
| `last_name` | `VARCHAR(100)` | `NULLABLE` | Account last name |
| `middle_name` | `VARCHAR(100)` | `NULLABLE` | Account middle name |
| `is_active` | `BOOLEAN` | `NOT NULL`, `DEFAULT TRUE` | Active account toggle |
| `is_locked` | `BOOLEAN` | `NOT NULL`, `DEFAULT FALSE` | Lockout state flag |
| `failed_login_attempts` | `INTEGER` | `NOT NULL`, `DEFAULT 0` | Counter for invalid sign-ins |
| `last_login` | `TIMESTAMP` | `NULLABLE` | Timestamp of last authentication |
| `created_at` | `TIMESTAMP` | `NOT NULL`, `DEFAULT CURRENT_TIMESTAMP` | Account created timestamp |
| `updated_at` | `TIMESTAMP` | `NOT NULL`, `DEFAULT CURRENT_TIMESTAMP` | Account updated timestamp |

#### 5. `user_roles` ([`User_Roles.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/model/User_Roles.java))
| Column | Type | Constraints / Defaults | Description |
|---|---|---|---|
| `id` | `BIGSERIAL` | `PRIMARY KEY` | Primary Key |
| `user_id` | `UUID` | `NOT NULL`, `FK -> users(id)` | Linked user account |
| `role_id` | `BIGINT` | `NOT NULL`, `FK -> roles(id)` | Assigned role |
- **Constraint**: `UNIQUE (user_id, role_id)`

#### 6. `user_employees` ([`UserEmployee.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/model/UserEmployee.java))
| Column | Type | Constraints / Defaults | Description |
|---|---|---|---|
| `user_id` | `UUID` | `PRIMARY KEY`, `FK -> users(id) ON DELETE CASCADE` | Login account link |
| `employee_id` | `UUID` | `NOT NULL`, `UNIQUE`, `FK -> employees(id) ON DELETE CASCADE` | 1-to-1 Employee profile link |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Link creation timestamp |

#### 7. `leave_types` ([`LeaveType.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/model/LeaveType.java))
| Column | Type | Constraints / Defaults | Description |
|---|---|---|---|
| `id` | `UUID` | `PRIMARY KEY`, `DEFAULT gen_random_uuid()` | Primary Key |
| `code` | `VARCHAR(30)` | `UNIQUE` | Code identifier (`VACATION`, `SICK`, `EMERGENCY`, `UNPAID`) |
| `name` | `VARCHAR(100)` | `NOT NULL`, `UNIQUE` | Display name |
| `description` | `TEXT` | `NULLABLE` | Leave policy summary |
| `default_entitlement` | `NUMERIC(5,2)`| `NULLABLE` | Default allocated days per year |
| `requires_advance_notice` | `BOOLEAN` | `NOT NULL`, `DEFAULT FALSE` | True if advance filing is mandatory |
| `advance_notice_days` | `INTEGER` | `NOT NULL`, `DEFAULT 0` | Required notice window (e.g. 7 days) |
| `requires_document` | `BOOLEAN` | `NOT NULL`, `DEFAULT FALSE` | Supporting documentation requirement |
| `is_paid` | `BOOLEAN` | `NOT NULL`, `DEFAULT TRUE` | Paid vs unpaid leave policy |
| `is_active` | `BOOLEAN` | `NOT NULL`, `DEFAULT TRUE` | Availability flag |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Creation timestamp |
| `updated_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Last policy update |

#### 8. `leave_balances` ([`LeaveBalance.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/model/LeaveBalance.java))
| Column | Type | Constraints / Defaults | Description |
|---|---|---|---|
| `id` | `UUID` | `PRIMARY KEY`, `DEFAULT gen_random_uuid()` | Primary Key |
| `employee_id` | `UUID` | `NOT NULL`, `FK -> employees(id) ON DELETE CASCADE` | Target employee |
| `leave_type_id` | `UUID` | `NOT NULL`, `FK -> leave_types(id) ON DELETE CASCADE` | Leave category |
| `leave_year` | `INTEGER` | `NOT NULL` | Calendar year of entitlement |
| `entitled_days` | `NUMERIC(5,2)`| `NOT NULL`, `DEFAULT 0.00` | Granted quota (e.g. 5.00) |
| `used_days` | `NUMERIC(5,2)`| `NOT NULL`, `DEFAULT 0.00` | Approved & consumed leave days |
| `reserved_days` | `NUMERIC(5,2)`| `NOT NULL`, `DEFAULT 0.00` | Pending approval reserved credits |
| `adjustment_days` | `NUMERIC(5,2)`| `NOT NULL`, `DEFAULT 0.00` | Manual credit adjustments by HR |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Creation timestamp |
| `updated_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Last update timestamp |
- **Formula**: `Available = Entitled + Adjustment - Used - Reserved`
- **Constraint**: `UNIQUE (employee_id, leave_type_id, leave_year)`

#### 9. `leave_requests` ([`LeaveRequest.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/model/LeaveRequest.java))
| Column | Type | Constraints / Defaults | Description |
|---|---|---|---|
| `id` | `UUID` | `PRIMARY KEY`, `DEFAULT gen_random_uuid()` | Primary Key |
| `request_number` | `VARCHAR(40)` | `UNIQUE` | Generated human-readable code (e.g. `LR-2026-B817A32F`) |
| `employee_id` | `UUID` | `NOT NULL`, `FK -> employees(id)` | Applicant employee |
| `leave_type_id` | `UUID` | `NOT NULL`, `FK -> leave_types(id)` | Applied leave type |
| `start_date` | `DATE` | `NOT NULL` | First date of leave |
| `end_date` | `DATE` | `NOT NULL` | Last date of leave (`end_date >= start_date`) |
| `requested_days`| `NUMERIC(5,2)`| `NOT NULL`, `DEFAULT 0.00` | Computed leave duration |
| `reason` | `TEXT` | `NULLABLE` | Applicant remarks |
| `status` | `VARCHAR(30)` | `NOT NULL`, `DEFAULT 'DRAFT'` | Workflow state (`DRAFT`, `PENDING_SUPERVISOR`, `PENDING_HR`, `PENDING_MANAGEMENT`, `APPROVED`, `REJECTED`, `CANCELLED`) |
| `submitted_at` | `TIMESTAMPTZ` | `NULLABLE` | Timestamp of submission |
| `cancelled_at` | `TIMESTAMPTZ` | `NULLABLE` | Timestamp of cancellation |
| `cancellation_reason` | `TEXT` | `NULLABLE` | Reason for withdrawal |
| `reviewed_by` | `UUID` | `NULLABLE`, `FK -> employees(id)` | Final reviewer |
| `reviewed_at` | `TIMESTAMPTZ` | `NULLABLE` | Timestamp of final decision |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Creation timestamp |
| `updated_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Last update timestamp |

#### 10. `leave_approvals` ([`LeaveApproval.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/model/LeaveApproval.java))
| Column | Type | Constraints / Defaults | Description |
|---|---|---|---|
| `id` | `UUID` | `PRIMARY KEY`, `DEFAULT gen_random_uuid()` | Primary Key |
| `leave_request_id` | `UUID` | `NOT NULL`, `FK -> leave_requests(id) ON DELETE CASCADE` | Target leave application |
| `approver_id` | `UUID` | `NOT NULL`, `FK -> employees(id)` | Reviewer employee |
| `approval_stage` | `VARCHAR(30)` | `NOT NULL` | Stage (`SUPERVISOR`, `HR`, `MANAGEMENT`) |
| `decision` | `VARCHAR(30)` | `NOT NULL` | State (`PENDING`, `APPROVED`, `REJECTED`) |
| `remarks` | `TEXT` | `NULLABLE` | Reviewer notes |
| `decided_at` | `TIMESTAMPTZ` | `NULLABLE` | Decision timestamp |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Record created timestamp |

#### 11. `leave_transactions` ([`LeaveTransaction.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/model/LeaveTransaction.java))
| Column | Type | Constraints / Defaults | Description |
|---|---|---|---|
| `id` | `UUID` | `PRIMARY KEY`, `DEFAULT gen_random_uuid()` | Primary Key |
| `employee_id` | `UUID` | `NOT NULL`, `FK -> employees(id) ON DELETE CASCADE` | Employee ledger account |
| `leave_type_id` | `UUID` | `NOT NULL`, `FK -> leave_types(id)` | Credit type affected |
| `leave_request_id` | `UUID` | `NULLABLE`, `FK -> leave_requests(id) ON DELETE SET NULL` | Linked request (if applicable) |
| `transaction_type` | `VARCHAR(30)` | `NOT NULL` | Action (`GRANT`, `DEDUCTION`, `ADJUSTMENT`, `REVERSAL`) |
| `days` | `NUMERIC(5,2)`| `NOT NULL` | Credit amount delta |
| `remarks` | `TEXT` | `NULLABLE` | Audit justification |
| `created_by` | `UUID` | `NOT NULL` | Actor identifier |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Ledger entry timestamp |

#### 12. `leave_history` ([`LeaveHistory.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/model/LeaveHistory.java))
| Column | Type | Constraints / Defaults | Description |
|---|---|---|---|
| `id` | `UUID` | `PRIMARY KEY`, `DEFAULT gen_random_uuid()` | Primary Key |
| `leave_request_id` | `UUID` | `NOT NULL`, `FK -> leave_requests(id) ON DELETE CASCADE` | Target leave application |
| `performed_by` | `UUID` | `NOT NULL` | Actor UUID |
| `action` | `VARCHAR(50)` | `NOT NULL` | Action (`CREATED`, `SUBMITTED`, `APPROVED`, `REJECTED`, `CANCELLED`) |
| `old_status` | `VARCHAR(30)` | `NULLABLE` | Previous state |
| `new_status` | `VARCHAR(30)` | `NOT NULL` | Target state |
| `remarks` | `TEXT` | `NULLABLE` | Audit explanation |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Event timestamp |

---

## 3. Security, Authentication & Identity Resolution

### 3.1 Authentication Workflow
1. User submits credentials to `POST /api/auth/login`.
2. [`AuthService.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/service/AuthService.java) validates credentials and matches BCrypt password hashes.
3. [`JwtTokenProvider.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/security/JwtTokenProvider.java) issues an HS256-signed JWT token embedding the `userId` in `sub` and `email` claim.

### 3.2 Secure Identity Resolution
- The application enforces the strict rule: **Frontend clients never send applicant `employeeId` to identify themselves**.
- [`CurrentUserResolver.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/security/CurrentUserResolver.java) extracts the authenticated `userId` from the `Authorization: Bearer <token>` header, queries [`UserEmployeeService`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/service/UserEmployeeService.java) via the `user_employees` mapping table, and securely loads the employee profile.
- Developer / testing overrides are also supported via `X-User-Id` and `X-Employee-Id` headers.

---

## 4. Complete REST API Endpoint Directory

### 4.1 Authentication & Accounts (`/api/auth`)
Controller: [`AuthController.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/controller/AuthController.java)

| Method | Endpoint | Request Body / Params | Response Data | Notes |
|---|---|---|---|---|
| `POST` | `/api/auth/signup` | `SignupRequest` (`email`, `password`, `username`, `firstName`, `lastName`, `middleName`, `role` / `access_type`) | [`AuthResponse`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/dto/AuthResponse.java) | Hashes password, assigns role in `user_roles`, and generates JWT. |
| `POST` | `/api/auth/login` | `LoginRequest` (`email`, `password`) | [`AuthResponse`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/dto/AuthResponse.java) | Authenticates credentials, resets failure counters, updates `last_login`, returns JWT. |
| `POST` | `/api/auth/change-password` | `ChangePasswordRequest` (`currentPassword`, `newPassword`, `confirmPassword`) | `null` | **Self-service change password** for authenticated user. Validates current password, minimum 6 characters, mismatch checks, and updates password hash. |

---

### 4.2 Users Management (`/api/users`)
Controller: [`UsersController.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/controller/UsersController.java)

| Method | Endpoint | Description | Response Data |
|---|---|---|---|
| `GET` | `/api/users` | List all registered user accounts with mapped `access_type` | `List<UserResponse>` |
| `GET` | `/api/users/me` | Get current logged-in user account profile | `UserResponse` |
| `GET` | `/api/users/{id}` | Get single user account by UUID | `UserResponse` |
| `POST` | `/api/users/change-password` | Self-service change password for current authenticated user | `null` |
| `POST` | `/api/users/{id}/reset-password` | **Admin password reset** for specified user (requires Software Engineer / Admin) | `null` |
| `DELETE`| `/api/users/{idOrUsername}` | Delete user account by UUID or username | `null` (deletes user and associated `user_roles`) |

---

### 4.3 Roles Management (`/api/roles`)
Controller: [`RolesController.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/controller/RolesController.java)

| Method | Endpoint | Description | Request / Params | Response Data |
|---|---|---|---|---|
| `GET` | `/api/roles` | List all roles | `?namesOnly=false` *(default)* returns entities; `?namesOnly=true` returns string array | `List<Roles>` or `List<String>` |
| `GET` | `/api/roles/{id}` | Get role by numeric ID | None | `Roles` entity |
| `POST` | `/api/roles` | Create new role | `RoleRequest` (`roleName`, `access_type`, `description`) | `Roles` entity |
| `DELETE`| `/api/roles/{id}` | Delete role by numeric ID | None | `null` (cleans up linked `user_roles`) |

---

### 4.4 Departments Management (`/api/departments`)
Controller: [`DepartmentsController.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/controller/DepartmentsController.java)

| Method | Endpoint | Description | Request / Params | Response Data |
|---|---|---|---|---|
| `GET` | `/api/departments` | List all departments | None | `List<Department>` |
| `POST` | `/api/departments` | Create new department | `DepartmentRequest` (`deptName`) | `Department` entity |
| `DELETE`| `/api/departments/{id}` | Delete department by UUID | None | `null` (nullifies employee references) |

---

### 4.5 Employees Management (`/api/employees`)
Controller: [`EmployeesController.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/controller/EmployeesController.java)

| Method | Endpoint | Description | Request / Params | Response Data |
|---|---|---|---|---|
| `GET` | `/api/employees` | List all employees | None | `List<EmployeeResponse>` *(returns `deptName`, `gender`, `employment_classification`)* |
| `GET` | `/api/employees/{id}` | Get employee by UUID | None | `EmployeeResponse` |
| `POST` | `/api/employees` | Create employee record | `EmployeeCreateRequest` *(optional `gender`: `MALE`/`FEMALE`)* | `EmployeeResponse` |
| `PUT` | `/api/employees/{id}` | Update employee profile | `EmployeeUpdateRequest` *(accepts `gender`, `employment_classification`)* | `EmployeeResponse` |
| `DELETE`| `/api/employees/{id}` | Delete employee profile | None | `null` (cascades/unlinks related records) |

---

### 4.6 Leave Management (`/api/leave`)
The Leave module is organized cleanly across three dedicated controllers:
- **`LeaveRequestController.java`**: Applications creation, drafts, lifecycle submission, cancellation, request lookup, and department leave calendars.
- **`LeaveBalanceController.java`**: Employee personal balance queries (`/me`) and administrative balance overviews (`/admin/balances`).
- **`LeaveApprovalController.java`**: Pending approval queues and multi-stage decisions (`/approve`, `/reject`).

#### Leave Requests & Calendar (`LeaveRequestController`)
| Method | Endpoint | Description | Request / Params | Response Data |
|---|---|---|---|---|
| `GET` | `/api/leave/types` | List available leave categories | None | `List<LeaveTypeResponse>` |
| `GET` | `/api/leave/requests/me` | View authenticated user's submitted applications | None | `List<LeaveRequestResponse>` |
| `POST` | `/api/leave/requests` | Create leave application in **Draft** state | `LeaveCreateRequest` (`leaveTypeCode`, `startDate`, `endDate`, `requestedDays`, `reason`) | `LeaveRequestResponse` |
| `POST` | `/api/leave/requests/{id}/submit` | Submit draft application *(validates notice & reserves credits)* | None | `LeaveRequestResponse` |
| `POST` | `/api/leave/requests/{id}/cancel` | Cancel application *(releases reserved or reverses used credits)* | `LeaveCancellationRequest` (`reason`) | `LeaveRequestResponse` |
| `GET` | `/api/leave/requests/{id}` | View full application details with approvals and audit trail | None | `LeaveRequestDetailResponse` |
| `GET` | `/api/leave/calendar` | View approved leave calendar | `?startDate=2026-01-01&endDate=2026-12-31&departmentId=...` | `List<LeaveCalendarItem>` |

#### Leave Balances (`LeaveBalanceController`)
| Method | Endpoint | Description | Request / Params | Response Data |
|---|---|---|---|---|
| `GET` | `/api/leave/balances/me` | View authenticated user's current leave balances | `?year=2026` *(optional)* | `List<LeaveBalanceResponse>` |
| `GET` | `/api/leave/admin/balances` | HR balance management & organization overview | `?year=2026&employeeId=...&leaveTypeId=...` | `List<LeaveBalanceResponse>` |

#### Leave Approvals (`LeaveApprovalController`)
| Method | Endpoint | Description | Request / Params | Response Data |
|---|---|---|---|---|
| `GET` | `/api/leave/approvals/pending` | View queue of pending approvals | `?stage=SUPERVISOR` or `?approverId=...` *(optional)* | `List<LeaveApprovalResponse>` |
| `POST` | `/api/leave/approvals/{id}/approve` | Approve stage *(advances to next approver or finalizes)* | `ApprovalDecisionRequest` (`remarks`) | `LeaveRequestResponse` |
| `POST` | `/api/leave/approvals/{id}/reject` | Reject application *(frees reserved credits)* | `ApprovalDecisionRequest` (`remarks`) | `LeaveRequestResponse` |

#### Leave Validation & Error Handling
- **`InsufficientLeaveBalanceException`** (`HTTP 400 Bad Request`):
  - Automatically triggered during both application creation (`POST /api/leave/requests`) and submission (`POST /api/leave/requests/{id}/submit`) whenever:
    1. An employee's leave balance is completely used up (`availableDays <= 0`).
    2. An employee's requested duration exceeds their available credits (`availableDays < requestedDays`).
- **`InvalidLeaveRequestException`** (`HTTP 400 Bad Request` / `404 Not Found`):
  - Triggered when mandatory dates are missing, end date precedes start date, advance notice rules are breached (e.g., vacation leave requires 7 calendar days), or invalid state transitions are attempted.

---

## 5. Seeded Leave Policies Configuration

| Policy Code | Name | Entitlement | Notice Required | Notice Days | Paid | Documentation |
|---|---|---|---|---|---|---|
| **`VACATION`** | Vacation Leave | 5.00 days / year | Yes | 7 calendar days | Yes | Company policy |
| **`SICK`** | Sick Leave | 5.00 days / year | No | 0 days (retrospective supported) | Yes | Configurable |
| **`EMERGENCY`** | Emergency Leave | 0.00 days / year | No | 0 days | Yes | Management policy |
| **`UNPAID`** | Leave Without Pay | 0.00 days | No | 0 days | No | Applicable when credits depleted |

---

## 6. Inventory & Asset Management System (Phase 1 – Foundation)

### 6.1 Database Architecture
The Inventory and Asset Management System provides full tracking of company assets, consumables, spare parts, tools, and office supplies across plant warehouses and storage locations.

#### 13. `item_categories` ([`ItemCategory.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/model/ItemCategory.java))
| Column | Type | Constraints / Defaults | Description |
|---|---|---|---|
| `id` | `UUID` | `PRIMARY KEY`, `DEFAULT gen_random_uuid()` | Primary Key |
| `category_code` | `VARCHAR(50)` | `NOT NULL`, `UNIQUE` | e.g. `CONSUMABLES`, `SPARE_PARTS`, `OFFICE_SUPPLIES`, `TOOLS_EQUIPMENT`, `COMPANY_ASSETS`, `PRODUCTION_SUPPLIES` |
| `category_name` | `VARCHAR(100)` | `NOT NULL` | Display name |
| `description` | `TEXT` | `NULLABLE` | Category description |
| `is_active` | `BOOLEAN` | `NOT NULL`, `DEFAULT TRUE` | Active status flag |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Creation timestamp |
| `updated_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Last update timestamp |

#### 14. `units_of_measure` ([`UnitOfMeasure.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/model/UnitOfMeasure.java))
| Column | Type | Constraints / Defaults | Description |
|---|---|---|---|
| `id` | `UUID` | `PRIMARY KEY`, `DEFAULT gen_random_uuid()` | Primary Key |
| `unit_code` | `VARCHAR(30)` | `NOT NULL`, `UNIQUE` | e.g. `PCS`, `BOX`, `KG`, `LTR`, `GAL`, `PAIR`, `ROLL`, `SET`, `PACK` |
| `unit_name` | `VARCHAR(100)` | `NOT NULL` | Full display name (e.g. Pieces, Box, Kilogram) |
| `description` | `TEXT` | `NULLABLE` | Explanation |
| `is_active` | `BOOLEAN` | `NOT NULL`, `DEFAULT TRUE` | Active status flag |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Creation timestamp |
| `updated_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Last update timestamp |

#### 15. `warehouses` ([`Warehouse.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/model/Warehouse.java))
| Column | Type | Constraints / Defaults | Description |
|---|---|---|---|
| `id` | `UUID` | `PRIMARY KEY`, `DEFAULT gen_random_uuid()` | Primary Key |
| `warehouse_code` | `VARCHAR(50)` | `NOT NULL`, `UNIQUE` | e.g. `WH-MAIN`, `WH-PROD`, `WH-ADMIN` |
| `warehouse_name` | `VARCHAR(100)` | `NOT NULL` | Display name (Main Warehouse, Production Area, Administration) |
| `description` | `TEXT` | `NULLABLE` | Purpose / scope |
| `is_active` | `BOOLEAN` | `NOT NULL`, `DEFAULT TRUE` | Active status flag |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Creation timestamp |
| `updated_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Last update timestamp |

#### 16. `storage_locations` ([`StorageLocation.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/model/StorageLocation.java))
| Column | Type | Constraints / Defaults | Description |
|---|---|---|---|
| `id` | `UUID` | `PRIMARY KEY`, `DEFAULT gen_random_uuid()` | Primary Key |
| `warehouse_id` | `UUID` | `NOT NULL`, `FK -> warehouses(id) ON DELETE CASCADE` | Parent warehouse |
| `location_code` | `VARCHAR(50)` | `NOT NULL`, `UNIQUE` | e.g. `LOC-RM-A`, `LOC-SLAUGHTER`, `LOC-ACCOUNTING` |
| `location_name` | `VARCHAR(100)` | `NOT NULL` | Display room/area name |
| `description` | `TEXT` | `NULLABLE` | Location description |
| `is_active` | `BOOLEAN` | `NOT NULL`, `DEFAULT TRUE` | Active status flag |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Creation timestamp |
| `updated_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Last update timestamp |

#### 17. `items` ([`Item.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/model/Item.java))
| Column | Type | Constraints / Defaults | Description |
|---|---|---|---|
| `id` | `UUID` | `PRIMARY KEY`, `DEFAULT gen_random_uuid()` | Primary Key |
| `item_code` | `VARCHAR(50)` | `NOT NULL`, `UNIQUE` | Unique inventory SKU / code |
| `item_name` | `VARCHAR(150)` | `NOT NULL` | Item title |
| `description` | `TEXT` | `NULLABLE` | Specifications |
| `category_id` | `UUID` | `NOT NULL`, `FK -> item_categories(id)` | Classification |
| `unit_id` | `UUID` | `NOT NULL`, `FK -> units_of_measure(id)` | Unit of measure |
| `tracking_type` | `VARCHAR(30)` | `NOT NULL`, `DEFAULT 'QUANTITY'` | `QUANTITY` or `INDIVIDUAL` |
| `minimum_stock` | `NUMERIC(12,2)`| `NOT NULL`, `DEFAULT 0.00` | Reorder alert threshold |
| `reorder_quantity`| `NUMERIC(12,2)`| `NOT NULL`, `DEFAULT 0.00` | Suggested replenishment batch size |
| `unit_cost` | `NUMERIC(12,2)`| `NOT NULL`, `DEFAULT 0.00` | Reference cost |
| `is_active` | `BOOLEAN` | `NOT NULL`, `DEFAULT TRUE` | Active status flag |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Creation timestamp |
| `updated_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Last update timestamp |

#### 18. `item_assets` ([`ItemAsset.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/model/ItemAsset.java))
| Column | Type | Constraints / Defaults | Description |
|---|---|---|---|
| `id` | `UUID` | `PRIMARY KEY`, `DEFAULT gen_random_uuid()` | Primary Key |
| `item_id` | `UUID` | `NOT NULL`, `FK -> items(id) ON DELETE CASCADE` | Parent item master record |
| `asset_tag` | `VARCHAR(50)` | `NOT NULL`, `UNIQUE` | Unique company asset sticker tag (e.g. `AST-2026-0015`) |
| `serial_number` | `VARCHAR(100)`| `NULLABLE` | Manufacturer serial number |
| `brand` | `VARCHAR(100)`| `NULLABLE` | Manufacturer brand (e.g. CAS, Dell) |
| `model` | `VARCHAR(100)`| `NULLABLE` | Model number/name |
| `acquisition_date`| `DATE` | `NULLABLE` | Date acquired |
| `acquisition_cost`| `NUMERIC(12,2)`| `NULLABLE` | Purchase cost |
| `condition` | `VARCHAR(50)` | `NOT NULL`, `DEFAULT 'GOOD'` | `GOOD`, `FAIR`, `DAMAGED`, `UNDER_MAINTENANCE`, `RETIRED` |
| `asset_status` | `VARCHAR(50)` | `NOT NULL`, `DEFAULT 'AVAILABLE'` | `AVAILABLE`, `ISSUED`, `UNDER_REPAIR`, `DISPOSED` |
| `current_location_id` | `UUID` | `NULLABLE`, `FK -> storage_locations(id) ON DELETE SET NULL` | Current room/area placement |
| `assigned_to_employee_id` | `UUID` | `NULLABLE`, `FK -> employees(id) ON DELETE SET NULL` | Current responsible employee |
| `remarks` | `TEXT` | `NULLABLE` | Maintenance / assignment notes |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Creation timestamp |
| `updated_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Last update timestamp |

#### 19. `inventory_balances` ([`InventoryBalance.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/model/InventoryBalance.java))
| Column | Type | Constraints / Defaults | Description |
|---|---|---|---|
| `id` | `UUID` | `PRIMARY KEY`, `DEFAULT gen_random_uuid()` | Primary Key |
| `item_id` | `UUID` | `NOT NULL`, `FK -> items(id) ON DELETE CASCADE` | Target inventory item |
| `location_id` | `UUID` | `NOT NULL`, `FK -> storage_locations(id) ON DELETE CASCADE` | Specific storage room / floor |
| `quantity_on_hand`| `NUMERIC(12,2)`| `NOT NULL`, `DEFAULT 0.00`, `CHECK (quantity_on_hand >= 0)` | Physical quantity in location |
| `quantity_reserved`| `NUMERIC(12,2)`| `NOT NULL`, `DEFAULT 0.00`, `CHECK (quantity_reserved >= 0)` | Reserved for pending issuances |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Creation timestamp |
| `updated_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Last update timestamp |
- **Formula**: `Available = quantity_on_hand - quantity_reserved`
- **Constraint**: `UNIQUE (item_id, location_id)`

#### 20. `inventory_movements` ([`InventoryMovement.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/model/InventoryMovement.java))
| Column | Type | Constraints / Defaults | Description |
|---|---|---|---|
| `id` | `UUID` | `PRIMARY KEY`, `DEFAULT gen_random_uuid()` | Primary Key |
| `item_id` | `UUID` | `NOT NULL`, `FK -> items(id) ON DELETE CASCADE` | Item affected |
| `from_location_id`| `UUID` | `NULLABLE`, `FK -> storage_locations(id) ON DELETE SET NULL` | Source location |
| `to_location_id` | `UUID` | `NULLABLE`, `FK -> storage_locations(id) ON DELETE SET NULL` | Destination location |
| `movement_type` | `VARCHAR(30)` | `NOT NULL` | `OPENING_STOCK`, `TRANSFER`, `RECEIPT`, `ISSUE`, `RETURN`, `ADJUSTMENT` |
| `reference_id` | `UUID` | `NULLABLE` | Related transaction ID |
| `reference_number`| `VARCHAR(100)`| `NULLABLE` | Reference tracking number (e.g. `OPN-...`) |
| `quantity` | `NUMERIC(12,2)`| `NOT NULL` | Quantity moved |
| `unit_cost` | `NUMERIC(12,2)`| `NULLABLE` | Purchase / reference unit cost |
| `performed_by` | `UUID` | `NULLABLE`, `FK -> employees(id) ON DELETE SET NULL` | Performing employee |
| `movement_date` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Transaction timestamp |
| `remarks` | `TEXT` | `NULLABLE` | Movement justification |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Audit record creation timestamp |

#### 21. `stock_receipts` ([`StockReceipt.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/model/StockReceipt.java))
| Column | Type | Constraints / Defaults | Description |
|---|---|---|---|
| `id` | `UUID` | `PRIMARY KEY`, `DEFAULT gen_random_uuid()` | Primary Key |
| `receipt_number` | `VARCHAR(50)` | `NOT NULL`, `UNIQUE` | Unique GRN code (e.g. `GRN-2026-0001`) |
| `supplier_name` | `VARCHAR(150)` | `NOT NULL` | Supplier or vendor business name |
| `supplier_contact` | `VARCHAR(100)` | `NULLABLE` | Vendor phone/email/rep contact |
| `supplier_id` | `UUID` | `NULLABLE` | Optional supplier reference ID |
| `purchase_order_id` | `UUID` | `NULLABLE` | Optional PO reference ID |
| `purchase_order_number`| `VARCHAR(100)`| `NULLABLE` | PO reference number |
| `delivery_date` | `DATE` | `NOT NULL` | Date physical shipment arrived |
| `delivery_receipt_number`| `VARCHAR(100)`| `NULLABLE` | Vendor Delivery Receipt (DR) # |
| `invoice_number` | `VARCHAR(100)` | `NULLABLE` | Sales Invoice (SI) # |
| `warehouse_id` | `UUID` | `NOT NULL`, `FK -> warehouses(id)` | Target receiving warehouse |
| `received_by` | `UUID` | `NULLABLE`, `FK -> employees(id) ON DELETE SET NULL` | Warehouse receiver employee |
| `purchased_by` | `UUID` | `NULLABLE`, `FK -> employees(id) ON DELETE SET NULL` | Purchasing officer employee |
| `status` | `VARCHAR(20)` | `NOT NULL`, `DEFAULT 'DRAFT'` | `DRAFT`, `RECEIVED`, `CANCELLED` |
| `total_amount` | `NUMERIC(14,2)`| `NOT NULL`, `DEFAULT 0.00` | Total cost of accepted items |
| `notes` | `TEXT` | `NULLABLE` | Receiving remarks / observations |
| `confirmed_at` | `TIMESTAMPTZ` | `NULLABLE` | Timestamp when confirmed to stock |
| `confirmed_by` | `UUID` | `NULLABLE`, `FK -> employees(id) ON DELETE SET NULL` | User/employee who confirmed receipt |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Draft creation timestamp |
| `updated_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Last update timestamp |

#### 22. `stock_receipt_items` ([`StockReceiptItem.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/model/StockReceiptItem.java))
| Column | Type | Constraints / Defaults | Description |
|---|---|---|---|
| `id` | `UUID` | `PRIMARY KEY`, `DEFAULT gen_random_uuid()` | Primary Key |
| `stock_receipt_id` | `UUID` | `NOT NULL`, `FK -> stock_receipts(id) ON DELETE CASCADE` | Parent stock receipt header |
| `item_id` | `UUID` | `NOT NULL`, `FK -> items(id)` | Received inventory item SKU |
| `location_id` | `UUID` | `NOT NULL`, `FK -> storage_locations(id)` | Bin/shelf/room location |
| `ordered_quantity` | `NUMERIC(12,2)`| `NULLABLE` | PO ordered quantity |
| `delivered_quantity` | `NUMERIC(12,2)`| `NOT NULL` | Total quantity physically delivered |
| `accepted_quantity` | `NUMERIC(12,2)`| `NOT NULL` | Quantity accepted into inventory |
| `rejected_quantity` | `NUMERIC(12,2)`| `NOT NULL`, `DEFAULT 0.00` | Damaged / rejected quantity |
| `unit_cost` | `NUMERIC(12,2)`| `NOT NULL`, `DEFAULT 0.00` | Agreed cost per unit |
| `remarks` | `TEXT` | `NULLABLE` | Inspection notes, defect descriptions |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Item creation timestamp |

#### 23. `stock_receipt_assets` ([`StockReceiptAsset.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/model/StockReceiptAsset.java))
| Column | Type | Constraints / Defaults | Description |
|---|---|---|---|
| `id` | `UUID` | `PRIMARY KEY`, `DEFAULT gen_random_uuid()` | Primary Key |
| `stock_receipt_item_id` | `UUID` | `NOT NULL`, `FK -> stock_receipt_items(id) ON DELETE CASCADE` | Parent line item |
| `item_asset_id` | `UUID` | `NULLABLE`, `FK -> item_assets(id) ON DELETE SET NULL` | Linked asset record once confirmed |
| `asset_tag` | `VARCHAR(100)` | `NOT NULL` | Unique company asset code/tag |
| `serial_number` | `VARCHAR(100)` | `NULLABLE` | Manufacturer serial number |
| `brand` | `VARCHAR(100)` | `NULLABLE` | Brand name |
| `model` | `VARCHAR(100)` | `NULLABLE` | Model name/number |
| `condition` | `VARCHAR(20)` | `NOT NULL`, `DEFAULT 'BRAND_NEW'` | `BRAND_NEW`, `GOOD`, `FAIR`, `POOR`, `DAMAGED` |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Tag registration timestamp |

#### 24. `stock_issuances` ([`StockIssuance.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/model/StockIssuance.java))
| Column | Type | Constraints / Defaults | Description |
|---|---|---|---|
| `id` | `UUID` | `PRIMARY KEY`, `DEFAULT gen_random_uuid()` | Primary Key |
| `issuance_number` | `VARCHAR(50)` | `NOT NULL`, `UNIQUE` | Unique issuance tracking code (e.g. `ISS-2026-0001`) |
| `issued_to_employee_id`| `UUID` | `NOT NULL`, `FK -> employees(id) ON DELETE RESTRICT` | Recipient employee / custodian |
| `issued_by_employee_id`| `UUID` | `NOT NULL`, `FK -> employees(id) ON DELETE RESTRICT` | Warehouse officer who issued stock |
| `department_id` | `UUID` | `NULLABLE`, `FK -> departments(id) ON DELETE SET NULL` | Assigned department |
| `issuance_date` | `DATE` | `NOT NULL`, `DEFAULT CURRENT_DATE` | Date issued |
| `purpose` | `TEXT` | `NULLABLE` | Purpose or project justification |
| `status` | `VARCHAR(30)` | `NOT NULL`, `DEFAULT 'DRAFT'` | `DRAFT`, `ISSUED`, `PARTIALLY_RETURNED`, `RETURNED`, `CANCELLED` |
| `remarks` | `TEXT` | `NULLABLE` | Additional notes |
| `confirmed_at` | `TIMESTAMPTZ` | `NULLABLE` | Timestamp when confirmed to stock |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Record creation timestamp |
| `updated_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Last update timestamp |

#### 25. `stock_issuance_items` ([`StockIssuanceItem.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/model/StockIssuanceItem.java))
| Column | Type | Constraints / Defaults | Description |
|---|---|---|---|
| `id` | `UUID` | `PRIMARY KEY`, `DEFAULT gen_random_uuid()` | Primary Key |
| `issuance_id` | `UUID` | `NOT NULL`, `FK -> stock_issuances(id) ON DELETE CASCADE` | Parent issuance header |
| `item_id` | `UUID` | `NOT NULL`, `FK -> items(id)` | Target inventory item |
| `asset_id` | `UUID` | `NULLABLE`, `FK -> item_assets(id) ON DELETE SET NULL` | Specific equipment unit tag (if individual tracking) |
| `location_id` | `UUID` | `NOT NULL`, `FK -> storage_locations(id)` | Source storage location issued from |
| `quantity_issued` | `NUMERIC(12,2)`| `NOT NULL`, `CHECK (quantity_issued > 0)` | Quantity issued |
| `quantity_returned`| `NUMERIC(12,2)`| `NOT NULL`, `DEFAULT 0.00`, `CHECK (quantity_returned <= quantity_issued)` | Quantity returned so far |
| `condition_on_release`| `VARCHAR(20)`| `NOT NULL`, `DEFAULT 'GOOD'` | Condition upon issuance |
| `remarks` | `TEXT` | `NULLABLE` | Line item remarks |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Creation timestamp |
| `updated_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Last update timestamp |

#### 26. `stock_returns` ([`StockReturn.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/model/StockReturn.java))
| Column | Type | Constraints / Defaults | Description |
|---|---|---|---|
| `id` | `UUID` | `PRIMARY KEY`, `DEFAULT gen_random_uuid()` | Primary Key |
| `return_number` | `VARCHAR(50)` | `NOT NULL`, `UNIQUE` | Unique return tracking code (e.g. `RET-2026-0001`) |
| `issuance_id` | `UUID` | `NULLABLE`, `FK -> stock_issuances(id) ON DELETE SET NULL` | Linked issuance (if applicable) |
| `returned_by_employee_id`| `UUID` | `NOT NULL`, `FK -> employees(id) ON DELETE RESTRICT` | Returning employee |
| `received_by_employee_id`| `UUID` | `NOT NULL`, `FK -> employees(id) ON DELETE RESTRICT` | Warehouse officer receiving return |
| `return_date` | `DATE` | `NOT NULL`, `DEFAULT CURRENT_DATE` | Actual return date |
| `remarks` | `TEXT` | `NULLABLE` | Return remarks |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Creation timestamp |
| `updated_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Last update timestamp |

#### 27. `stock_return_items` ([`StockReturnItem.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/model/StockReturnItem.java))
| Column | Type | Constraints / Defaults | Description |
|---|---|---|---|
| `id` | `UUID` | `PRIMARY KEY`, `DEFAULT gen_random_uuid()` | Primary Key |
| `stock_return_id` | `UUID` | `NOT NULL`, `FK -> stock_returns(id) ON DELETE CASCADE` | Parent return header |
| `issuance_item_id` | `UUID` | `NULLABLE`, `FK -> stock_issuance_items(id) ON DELETE SET NULL` | Linked issuance line item |
| `item_id` | `UUID` | `NOT NULL`, `FK -> items(id)` | Returned inventory item |
| `asset_id` | `UUID` | `NULLABLE`, `FK -> item_assets(id) ON DELETE SET NULL` | Linked asset record |
| `location_id` | `UUID` | `NOT NULL`, `FK -> storage_locations(id)` | Destination location accepted into |
| `quantity_returned`| `NUMERIC(12,2)`| `NOT NULL`, `CHECK (quantity_returned > 0)` | Quantity returned |
| `condition_on_return`| `VARCHAR(20)`| `NOT NULL`, `DEFAULT 'GOOD'` | `GOOD`, `FAIR`, `DAMAGED`, `UNDER_MAINTENANCE`, `RETIRED` |
| `accepted_back_to_inventory`| `BOOLEAN` | `NOT NULL`, `DEFAULT true` | If true, increments on-hand stock |
| `remarks` | `TEXT` | `NULLABLE` | Damage notes, return remarks |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Creation timestamp |

#### 28. `stock_transfers` ([`StockTransfer.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/model/StockTransfer.java))
| Column | Type | Constraints / Defaults | Description |
|---|---|---|---|
| `id` | `UUID` | `PRIMARY KEY`, `DEFAULT gen_random_uuid()` | Primary Key |
| `transfer_number` | `VARCHAR(50)` | `NOT NULL`, `UNIQUE` | Unique transfer identifier (e.g. `TRN-2026-0001`) |
| `source_warehouse_id` | `UUID` | `NOT NULL`, `FK -> warehouses(id) ON DELETE RESTRICT` | Originating warehouse |
| `destination_warehouse_id` | `UUID` | `NOT NULL`, `FK -> warehouses(id) ON DELETE RESTRICT` | Target destination warehouse |
| `transfer_date` | `DATE` | `NOT NULL`, `DEFAULT CURRENT_DATE` | Planned / execution date |
| `requested_by` | `UUID` | `NULLABLE`, `FK -> employees(id) ON DELETE SET NULL` | Requesting personnel |
| `approved_by` | `UUID` | `NULLABLE`, `FK -> employees(id) ON DELETE SET NULL` | Authorizing manager |
| `transferred_by` | `UUID` | `NOT NULL`, `FK -> employees(id) ON DELETE RESTRICT` | Dispatching warehouse officer |
| `received_by` | `UUID` | `NULLABLE`, `FK -> employees(id) ON DELETE SET NULL` | Receiving warehouse officer |
| `status` | `VARCHAR(30)` | `NOT NULL`, `DEFAULT 'DRAFT'` | `DRAFT`, `IN_TRANSIT`, `COMPLETED`, `CANCELLED` |
| `purpose` | `VARCHAR(255)`| `NULLABLE` | Transfer justification / department allocation |
| `remarks` | `TEXT` | `NULLABLE` | Transfer notes |
| `confirmed_at` | `TIMESTAMPTZ` | `NULLABLE` | Timestamp when transfer was confirmed and balances updated |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Creation timestamp |
| `updated_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Last update timestamp |

#### 29. `stock_transfer_items` ([`StockTransferItem.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/model/StockTransferItem.java))
| Column | Type | Constraints / Defaults | Description |
|---|---|---|---|
| `id` | `UUID` | `PRIMARY KEY`, `DEFAULT gen_random_uuid()` | Primary Key |
| `transfer_id` | `UUID` | `NOT NULL`, `FK -> stock_transfers(id) ON DELETE CASCADE` | Parent transfer header |
| `item_id` | `UUID` | `NOT NULL`, `FK -> items(id)` | Transferred inventory item SKU |
| `from_location_id` | `UUID` | `NOT NULL`, `FK -> storage_locations(id)` | Originating location inside source warehouse |
| `to_location_id` | `UUID` | `NOT NULL`, `FK -> storage_locations(id)` | Target destination location inside target warehouse |
| `asset_id` | `UUID` | `NULLABLE`, `FK -> item_assets(id) ON DELETE SET NULL` | Transferred asset unit (for individual equipment) |
| `quantity` | `NUMERIC(12,2)`| `NOT NULL`, `CHECK (quantity > 0)` | Quantity transferred |
| `remarks` | `TEXT` | `NULLABLE` | Line item remarks |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Creation timestamp |

#### 30. `inventory_adjustments` ([`InventoryAdjustment.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/model/InventoryAdjustment.java))
| Column | Type | Constraints / Defaults | Description |
|---|---|---|---|
| `id` | `UUID` | `PRIMARY KEY`, `DEFAULT gen_random_uuid()` | Primary Key |
| `adjustment_number` | `VARCHAR(50)` | `NOT NULL`, `UNIQUE` | Unique adjustment code (e.g. `ADJ-2026-0001`) |
| `warehouse_id` | `UUID` | `NOT NULL`, `FK -> warehouses(id) ON DELETE RESTRICT` | Target facility |
| `adjustment_date` | `DATE` | `NOT NULL`, `DEFAULT CURRENT_DATE` | Physical inventory count date |
| `adjusted_by` | `UUID` | `NOT NULL`, `FK -> employees(id) ON DELETE RESTRICT` | Counter / adjusting employee |
| `approved_by` | `UUID` | `NULLABLE`, `FK -> employees(id) ON DELETE SET NULL` | Approving warehouse supervisor |
| `reason` | `VARCHAR(50)` | `NOT NULL`, `DEFAULT 'PHYSICAL_COUNT'` | `PHYSICAL_COUNT`, `DAMAGED`, `EXPIRED`, `SHRINKAGE`, `FOUND`, `SYSTEM_CORRECTION` |
| `status` | `VARCHAR(30)` | `NOT NULL`, `DEFAULT 'DRAFT'` | `DRAFT`, `APPROVED`, `CANCELLED` |
| `remarks` | `TEXT` | `NULLABLE` | Reconciliation notes |
| `approved_at` | `TIMESTAMPTZ` | `NULLABLE` | Timestamp when approved and balances reconciled |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Creation timestamp |
| `updated_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Last update timestamp |

#### 31. `inventory_adjustment_items` ([`InventoryAdjustmentItem.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/model/InventoryAdjustmentItem.java))
| Column | Type | Constraints / Defaults | Description |
|---|---|---|---|
| `id` | `UUID` | `PRIMARY KEY`, `DEFAULT gen_random_uuid()` | Primary Key |
| `adjustment_id` | `UUID` | `NOT NULL`, `FK -> inventory_adjustments(id) ON DELETE CASCADE` | Parent adjustment header |
| `item_id` | `UUID` | `NOT NULL`, `FK -> items(id)` | Adjusted item SKU |
| `location_id` | `UUID` | `NOT NULL`, `FK -> storage_locations(id)` | Specific bin / rack where count took place |
| `asset_id` | `UUID` | `NULLABLE`, `FK -> item_assets(id) ON DELETE SET NULL` | Adjusted asset unit (if applicable) |
| `book_quantity` | `NUMERIC(12,2)`| `NOT NULL`, `DEFAULT 0.00` | System on-hand quantity prior to count |
| `physical_quantity`| `NUMERIC(12,2)`| `NOT NULL`, `CHECK (physical_quantity >= 0)`| Actual physically counted quantity |
| `discrepancy_quantity`| `NUMERIC(12,2)`| `NOT NULL`, `DEFAULT 0.00` | Delta (`physical_quantity - book_quantity`) |
| `unit_cost` | `NUMERIC(12,2)`| `NOT NULL`, `DEFAULT 0.00` | Valuation unit cost |
| `notes` | `TEXT` | `NULLABLE` | Item condition or root cause note |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Creation timestamp |

---

### 6.2 Inventory REST API Directory (`/api/inventory`)
Controller: [`InventoryController.java`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/java/com/mstiniofoodplant/mstone/controller/InventoryController.java)

#### Categories & Units
| Method | Endpoint | Description | Request / Params | Access |
|---|---|---|---|---|
| `GET` | `/api/inventory/categories` | List item categories | `?activeOnly=true` *(optional)* | All authorized |
| `GET` | `/api/inventory/categories/{id}` | Get category by UUID | None | All authorized |
| `POST` | `/api/inventory/categories` | Create category | `ItemCategoryRequest` | Inventory, CEO, COO, Dev |
| `PUT` | `/api/inventory/categories/{id}` | Update category | `ItemCategoryRequest` | Inventory, CEO, COO, Dev |
| `DELETE`| `/api/inventory/categories/{id}` | Delete category | None | Inventory, CEO, COO, Dev |
| `GET` | `/api/inventory/units` | List units of measure | `?activeOnly=true` *(optional)* | All authorized |
| `GET` | `/api/inventory/units/{id}` | Get unit by UUID | None | All authorized |
| `POST` | `/api/inventory/units` | Create unit | `UnitOfMeasureRequest` | Inventory, CEO, COO, Dev |
| `PUT` | `/api/inventory/units/{id}` | Update unit | `UnitOfMeasureRequest` | Inventory, CEO, COO, Dev |
| `DELETE`| `/api/inventory/units/{id}` | Delete unit | None | Inventory, CEO, COO, Dev |

#### Warehouses & Storage Locations
| Method | Endpoint | Description | Request / Params | Access |
|---|---|---|---|---|
| `GET` | `/api/inventory/warehouses` | List warehouses | `?activeOnly=true` *(optional)* | All authorized |
| `GET` | `/api/inventory/warehouses/{id}` | Get warehouse with its storage locations | None | All authorized |
| `POST` | `/api/inventory/warehouses` | Create warehouse | `WarehouseRequest` | Inventory, CEO, COO, Dev |
| `PUT` | `/api/inventory/warehouses/{id}` | Update warehouse | `WarehouseRequest` | Inventory, CEO, COO, Dev |
| `DELETE`| `/api/inventory/warehouses/{id}` | Delete warehouse | None | Inventory, CEO, COO, Dev |
| `GET` | `/api/inventory/locations` | List storage locations | `?warehouseId=...&activeOnly=true` | All authorized |
| `GET` | `/api/inventory/locations/{id}` | Get storage location | None | All authorized |
| `POST` | `/api/inventory/locations` | Create storage location | `StorageLocationRequest` | Inventory, CEO, COO, Dev |
| `PUT` | `/api/inventory/locations/{id}` | Update storage location | `StorageLocationRequest` | Inventory, CEO, COO, Dev |
| `DELETE`| `/api/inventory/locations/{id}` | Delete storage location | None | Inventory, CEO, COO, Dev |

#### Item Masterlist & Individual Assets
| Method | Endpoint | Description | Request / Params | Access |
|---|---|---|---|---|
| `GET` | `/api/inventory/items` | Search item masterlist with stock aggregation | `?categoryId=...&trackingType=...&isActive=...&search=...&lowStockOnly=true` | All authenticated roles *(read-only)* |
| `GET` | `/api/inventory/items/{id}` | Get single item with on-hand & reserved stock | None | All authenticated roles *(read-only)* |
| `POST` | `/api/inventory/items` | Create new item SKU | `ItemCreateRequest` *(auto-generates `item_code` if omitted)* | Inventory, CEO, COO, Dev |
| `PUT` | `/api/inventory/items/{id}` | Update item details | `ItemUpdateRequest` | Inventory, CEO, COO, Dev |
| `DELETE`| `/api/inventory/items/{id}` | Deactivate item | None | Inventory, CEO, COO, Dev |
| `GET` | `/api/inventory/assets` | Search individual equipment / assets | `?itemId=...&status=...&employeeId=...&locationId=...&search=...` | All authorized |
| `GET` | `/api/inventory/assets/{id}` | Get single asset record | None | All authorized |
| `POST` | `/api/inventory/assets` | Register individual asset with tag & serial # | `ItemAssetCreateRequest` | Inventory, CEO, COO, Dev |
| `PUT` | `/api/inventory/assets/{id}` | Update asset condition / location / custodian | `ItemAssetUpdateRequest` | Inventory, CEO, COO, Dev |
| `DELETE`| `/api/inventory/assets/{id}` | Delete asset record | None | Inventory, CEO, COO, Dev |

#### Stock Balances & Movements
| Method | Endpoint | Description | Request / Params | Access |
|---|---|---|---|---|
| `GET` | `/api/inventory/balances` | Query balances per item and location | `?itemId=...&locationId=...&warehouseId=...` | All authorized |
| `GET` | `/api/inventory/balances/low-stock` | View items at or below reorder threshold | None | All authorized |
| `POST` | `/api/inventory/balances/opening-stock` | Initialize opening stock (updates balance & writes movement audit) | `OpeningStockRequest` (`itemId`, `locationId`, `quantity`, `unitCost`, `remarks`) | Inventory, CEO, COO, Dev |
| `GET` | `/api/inventory/movements` | Query stock movement audit ledger | `?itemId=...&movementType=...&startDate=...&endDate=...` | All authorized |

#### Stock Receiving (Phase 2)
| Method | Endpoint | Description | Request / Params | Access |
|---|---|---|---|---|
| `GET` | `/api/inventory/receipts` | List receiving transactions with filters | `?warehouseId=...&status=...&supplierName=...&startDate=...&endDate=...&search=...` | All authorized |
| `GET` | `/api/inventory/receipts/{id}` | Get stock receipt detail with items & asset tags | None | All authorized |
| `POST` | `/api/inventory/receipts` | Create new receiving transaction (**DRAFT** status, does NOT increase inventory balances) | `StockReceiptCreateRequest` | Inventory, CEO, COO, Dev |
| `PUT` | `/api/inventory/receipts/{id}` | Update draft receiving transaction and line items | `StockReceiptUpdateRequest` | Inventory, CEO, COO, Dev |
| `POST` | `/api/inventory/receipts/{id}/confirm` | **Confirm stock receipt** into warehouse: updates inventory balances (`quantity_on_hand`), creates `item_assets` for individual items, and writes `RECEIPT` audit ledger | None (uses authenticated employee) | Inventory, CEO, COO, Dev |
| `POST` | `/api/inventory/receipts/{id}/cancel` | Cancel draft receiving transaction | `?reason=...` *(optional)* | Inventory, CEO, COO, Dev |
| `DELETE`| `/api/inventory/receipts/{id}` | Delete receiving transaction (allowed only if DRAFT) | None | Inventory, CEO, COO, Dev |

#### Stock Issuance, Returns & Equipment Accountability (Phase 3)
| Method | Endpoint | Description | Request / Params | Access |
|---|---|---|---|---|
| `GET` | `/api/inventory/issuances` | List issuance transactions with filters | `?status=...&employeeId=...&departmentId=...&startDate=...&endDate=...&search=...` | All authorized |
| `GET` | `/api/inventory/issuances/{id}` | Get stock issuance detail with line items & assets | None | All authorized |
| `POST` | `/api/inventory/issuances` | Create new stock issuance (**DRAFT** status, does NOT deduct stock yet) | `StockIssuanceCreateRequest` | Inventory, CEO, COO, Dev |
| `PUT` | `/api/inventory/issuances/{id}` | Update draft issuance details and items | `StockIssuanceUpdateRequest` | Inventory, CEO, COO, Dev |
| `POST` | `/api/inventory/issuances/{id}/confirm` | **Confirm stock issuance**: deducts physical on-hand stock (`quantity_on_hand`), assigns equipment asset to employee, and writes `ISSUE` audit movement ledger | None (uses authenticated employee) | Inventory, CEO, COO, Dev |
| `POST` | `/api/inventory/issuances/{id}/cancel` | Cancel draft issuance transaction | `?reason=...` *(optional)* | Inventory, CEO, COO, Dev |
| `DELETE`| `/api/inventory/issuances/{id}` | Delete draft issuance transaction (allowed only if DRAFT) | None | Inventory, CEO, COO, Dev |
| `GET` | `/api/inventory/returns` | List return transactions with filters | `?issuanceId=...&returnedByEmployeeId=...&startDate=...&endDate=...&search=...` | All authorized |
| `GET` | `/api/inventory/returns/{id}` | Get stock return detail | None | All authorized |
| `POST` | `/api/inventory/returns` | **Process stock return**: increments on-hand stock if accepted, unassigns asset from employee, updates asset condition/status, updates issuance status (`PARTIALLY_RETURNED` / `RETURNED`), and writes `RETURN` audit ledger | `StockReturnCreateRequest` | Inventory, CEO, COO, Dev |
| `GET` | `/api/inventory/issuances/employee/{employeeId}/active-assets` | Query all active equipment assets currently in possession of employee | None | All authorized |
| `GET` | `/api/inventory/issuances/employee/{employeeId}/history` | Query complete issuance transaction history for an employee | None | All authorized |

#### Stock Transfers & Adjustments (Phase 4)
| Method | Endpoint | Description | Request / Params | Access |
|---|---|---|---|---|
| `GET` | `/api/inventory/transfers` | List stock transfers with filters | `?status=...&sourceWarehouseId=...&destinationWarehouseId=...&startDate=...&endDate=...&search=...` | All authorized |
| `GET` | `/api/inventory/transfers/{id}` | Get stock transfer detail with line items & assets | None | All authorized |
| `POST` | `/api/inventory/transfers` | Create stock transfer (**DRAFT** status, does NOT move stock yet) | `StockTransferCreateRequest` | Inventory, CEO, COO, Dev |
| `PUT` | `/api/inventory/transfers/{id}` | Update draft stock transfer details and items | `StockTransferUpdateRequest` | Inventory, CEO, COO, Dev |
| `POST` | `/api/inventory/transfers/{id}/confirm` | **Confirm stock transfer**: deducts on-hand stock at source location, adds on-hand stock at destination location, relocates individual assets, and writes `TRANSFER` movement ledger | None (uses authenticated employee) | Inventory, CEO, COO, Dev |
| `POST` | `/api/inventory/transfers/{id}/cancel` | Cancel draft stock transfer | `?reason=...` *(optional)* | Inventory, CEO, COO, Dev |
| `DELETE`| `/api/inventory/transfers/{id}` | Delete draft stock transfer (allowed only if DRAFT) | None | Inventory, CEO, COO, Dev |
| `GET` | `/api/inventory/adjustments` | List physical count & stock adjustments with filters | `?status=...&warehouseId=...&reason=...&startDate=...&endDate=...&search=...` | All authorized |
| `GET` | `/api/inventory/adjustments/{id}` | Get adjustment detail with book/physical quantities & discrepancy | None | All authorized |
| `POST` | `/api/inventory/adjustments` | Create physical inventory adjustment (**DRAFT** status, does NOT alter balances yet) | `InventoryAdjustmentCreateRequest` | Inventory, CEO, COO, Dev |
| `PUT` | `/api/inventory/adjustments/{id}` | Update draft inventory adjustment and counted items | `InventoryAdjustmentUpdateRequest` | Inventory, CEO, COO, Dev |
| `POST` | `/api/inventory/adjustments/{id}/approve` | **Approve inventory adjustment**: updates on-hand balances to physically counted quantities, records asset status updates (damaged/disposed), and writes `ADJUSTMENT` movement ledger | None (uses authenticated employee) | Inventory, CEO, COO, Dev |
| `POST` | `/api/inventory/adjustments/{id}/cancel` | Cancel draft inventory adjustment | `?reason=...` *(optional)* | Inventory, CEO, COO, Dev |
| `DELETE`| `/api/inventory/adjustments/{id}` | Delete draft inventory adjustment (allowed only if DRAFT) | None | Inventory, CEO, COO, Dev |

#### Dashboard, Reports & Excel/CSV Exports (Phase 5)
| Method | Endpoint | Description | Request / Params | Access |
|---|---|---|---|---|
| `GET` | `/api/inventory/dashboard` | Executive KPI dashboard: stock totals, valuation, alert counts, asset status breakdown, latest 10 activities, and past 6-month receiving/issuance trends | None | All authorized |
| `GET` | `/api/inventory/dashboard/low-stock-alerts` | Filtered list of items at or below reorder threshold with location stock distribution | `?alertLevel=CRITICAL` or `?alertLevel=LOW` *(optional)* | All authorized |
| `GET` | `/api/inventory/reports/valuation` | Detailed valuation breakdown grouped by Category and SKU (quantity on hand, unit cost, total value) | None | All authorized |
| `GET` | `/api/inventory/reports/accountability` | Company equipment accountability report grouped by Employee and Department | `?departmentId=...` *(optional)* | All authorized |
| `GET` | `/api/inventory/reports/export/valuation` | Download full inventory valuation report as UTF-8 CSV (Excel compatible) | None | All authorized |
| `GET` | `/api/inventory/reports/export/movements` | Download complete inventory movement audit ledger as CSV | `?startDate=...&endDate=...&movementType=...` | All authorized |
| `GET` | `/api/inventory/reports/export/receiving` | Download warehouse delivery receiving history as CSV | `?startDate=...&endDate=...` | All authorized |
| `GET` | `/api/inventory/reports/export/issuance` | Download employee & department material issuance report as CSV | `?startDate=...&endDate=...` | All authorized |

---

## 7. Role-Based Notifications System

The Notifications module provides a real-time alerting and task inbox for all personnel across MS Tinio Food Plant. Notifications are strictly segmented by **role** and **employee ownership**:

- **Employee**: Receives personal self-service notifications (e.g. leave application approved or rejected, equipment issued or returned).
- **Supervisor**: Receives departmental actionable notifications (e.g. Stage 1 leave approval requests for subordinates).
- **HR**: Receives Stage 2 leave verification requests and employee onboarding notifications.
- **CEO**: Receives executive-level notifications (e.g. Stage 3 executive leave approvals, critical plant alerts).
- **COO**: Receives operational alerts, inter-warehouse transfers, and physical inventory count discrepancy adjustments.
- **Inventory**: Receives warehouse delivery notifications, stock issuances, and automated low-stock / out-of-stock threshold alerts.
- **Finance**: Receives confirmed stock receipts with delivery amounts and purchasing totals.
- **Software Engineer / ADMIN**: Superuser accounts with full visibility across personal and functional notifications.

### 7.1 Database Architecture

Managed via [`V21__create_notifications_table.sql`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/resources/db/migration/V21__create_notifications_table.sql):

- **`notifications`**: Stores direct personal notifications (`recipient_employee_id`) or role broadcast notifications (`target_role`).
- **`notification_reads`**: Per-user read tracking ledger (`notification_id`, `employee_id`, `read_at`) allowing role notifications broadcast to groups (e.g. all Supervisors or Inventory custodians) to have independent unread badges for each employee.

### 7.2 Endpoints Summary

| Method | Endpoint | Description | Request / Query Params | Who Has Access |
|---|---|---|---|---|
| `GET` | `/api/notifications` | Fetch visible notifications for current user | `?unreadOnly=true` *(optional)*<br>`?limit=20` *(optional)* | Authenticated User |
| `GET` | `/api/notifications/unread-count` | Fetch badge count of unread notifications | None | Authenticated User |
| `POST` | `/api/notifications/{id}/read` | Mark specific notification as read | None | Authenticated User |
| `POST` | `/api/notifications/read-all` | Mark all visible notifications as read | None | Authenticated User |
| `POST` | `/api/notifications` | Manually dispatch a notification | `NotificationCreateRequest` body | Authenticated User / Superuser |
| `DELETE`| `/api/notifications/{id}` | Delete notification | None | Recipient Employee or Superuser |

---

### 7.3 Request & Response Schemas

#### 1. Fetch My Notifications
- **Method / URL**: `GET /api/notifications?unreadOnly=false&limit=10`
- **Headers**: `Authorization: Bearer <JWT>`
- **Response `200 OK`**:
```json
{
  "success": true,
  "message": "Notifications retrieved successfully",
  "data": [
    {
      "id": "e4210d7a-cfb3-4f18-bb59-aa85933230a1",
      "recipientEmployeeId": "11111111-1111-1111-1111-111111111111",
      "recipientEmployeeName": "Juan Dela Cruz",
      "targetRole": null,
      "title": "Leave Application Approved",
      "message": "Your Vacation Leave application for 3.0 days has been approved.",
      "notificationType": "LEAVE_APPROVAL",
      "priority": "MEDIUM",
      "actionUrl": "/leave/requests/11111111-1111-1111-1111-111111111111",
      "referenceId": "LV-2026-0001",
      "referenceType": "LEAVE_REQUEST",
      "isRead": false,
      "readAt": null,
      "createdAt": "2026-11-23T13:30:00"
    },
    {
      "id": "f5321e8b-dfc4-4e29-cc60-bb96044341b2",
      "recipientEmployeeId": null,
      "recipientEmployeeName": null,
      "targetRole": "CEO",
      "title": "Leave Request Pending Executive Approval",
      "message": "Leave application LV-2026-0002 from Maria Santos is awaiting final Executive sign-off.",
      "notificationType": "LEAVE_REQUEST",
      "priority": "HIGH",
      "actionUrl": "/leave/approvals",
      "referenceId": "LV-2026-0002",
      "referenceType": "LEAVE_REQUEST",
      "isRead": false,
      "readAt": null,
      "createdAt": "2026-11-23T13:25:00"
    }
  ]
}
```

#### 2. Fetch Unread Count
- **Method / URL**: `GET /api/notifications/unread-count`
- **Headers**: `Authorization: Bearer <JWT>`
- **Response `200 OK`**:
```json
{
  "success": true,
  "message": "Unread count retrieved successfully",
  "data": {
    "unreadCount": 3
  }
}
```

#### 3. Mark Single Notification As Read
- **Method / URL**: `POST /api/notifications/{id}/read`
- **Headers**: `Authorization: Bearer <JWT>`
- **Response `200 OK`**:
```json
{
  "success": true,
  "message": "Notification marked as read",
  "data": {
    "id": "e4210d7a-cfb3-4f18-bb59-aa85933230a1",
    "isRead": true,
    "readAt": "2026-11-23T13:35:10"
  }
}
```

#### 4. Mark All As Read
- **Method / URL**: `POST /api/notifications/read-all`
- **Headers**: `Authorization: Bearer <JWT>`
- **Response `200 OK`**:
```json
{
  "success": true,
  "message": "All notifications marked as read",
  "data": {
    "updatedCount": 3
  }
}
```

#### 5. Dispatch / Create Notification
- **Method / URL**: `POST /api/notifications`
- **Headers**: `Authorization: Bearer <JWT>`
- **Request Body**:
```json
{
  "targetRole": "INVENTORY",
  "title": "Low Stock Threshold Alert",
  "message": "Item Nitrile Food Gloves (BOX-100) has fallen below minimum reorder point (15 remaining, minimum 20).",
  "notificationType": "STOCK_ALERT",
  "priority": "HIGH",
  "actionUrl": "/inventory/dashboard/low-stock-alerts",
  "referenceId": "SKU-PROD-001",
  "referenceType": "ITEM"
}
```
- **Response `201 Created`**:
```json
{
  "success": true,
  "message": "Notification dispatched successfully",
  "data": {
    "id": "7a30b42c-2918-40fa-8025-a50d2cf34567",
    "recipientEmployeeId": null,
    "targetRole": "INVENTORY",
    "title": "Low Stock Threshold Alert",
    "message": "Item Nitrile Food Gloves (BOX-100) has fallen below minimum reorder point (15 remaining, minimum 20).",
    "notificationType": "STOCK_ALERT",
    "priority": "HIGH",
    "actionUrl": "/inventory/dashboard/low-stock-alerts",
    "referenceId": "SKU-PROD-001",
    "referenceType": "ITEM",
    "isRead": false,
    "readAt": null,
    "createdAt": "2026-11-23T13:36:00"
  }
}
```

---

## 8. Production Management Module (Phase 1 – Production Foundation)

The **Production Management Module** manages chicken slaughterhouse and dressing plant operations for MS Tinio Food Plant.
- **Line 1 Rated Capacity**: 2,000 heads/hour (8 operating production hours/day).
- **Core Architecture**: The operational unit of truth is the **Daily Production Order** (`production_orders`), planned via **Production Schedules** (`production_schedules`).

### 8.1 Roles and Separation of Duties

| Role | Operational Scope & Permissions | Enforced Permission Rules |
|---|---|---|
| **Production Supervisor** | Creates daily production schedules, assigns Line Leaders, generates production orders, reviews and validates submitted orders. | Can return submitted orders for correction; can authorize reopening of finalized orders with logged reason. |
| **Line Leader** | Executes daily production, starts/completes operations, submits completed orders for review. | **CRITICAL RULE**: A Line Leader **cannot** validate their own production order. |
| **QA Personnel** | Records defect reasons, inspections, FCB/FCC classifications, and product disposition (Phase 5). | Can record inspections prior to order locking. |
| **COO & CEO** | Executive oversight and KPI monitoring. | Read-only access by default across production orders and schedules. |
| **System Admin** | Unrestricted system maintenance and superuser access. | Can configure master settings and override permissions. |

---

### 8.2 Database Schema (Flyway V23, V39 & V40)

Managed via [`V23__create_production_foundation_tables.sql`](file:///C:/Users/rafra/OneDrive/Desktop/MST%20One/api/src/main/resources/db/migration/V23__create_production_foundation_tables.sql), [`V39__update_production_schedules_personnel.sql`](file:///C:/Users/rafra/OneDrive/Desktop/MST%20One/api/src/main/resources/db/migration/V39__update_production_schedules_personnel.sql), and [`V40__add_employee_gender_and_schedule_assignments.sql`](file:///C:/Users/rafra/OneDrive/Desktop/MST%20One/api/src/main/resources/db/migration/V40__add_employee_gender_and_schedule_assignments.sql):

#### 1. `production_schedules`
- `id`: UUID (Primary Key)
- `schedule_number`: VARCHAR(50) UNIQUE (e.g. `SCH-2026-0001`)
- `production_date`: DATE NOT NULL
- `target_heads`: INTEGER NOT NULL (> 0)
- `planned_start`, `planned_end`: TIME
- `production_line`: VARCHAR(50) (Default `'Line 1'`)
- `receiving_leader_id`: UUID (FK -> `employees.id`)
- `supervisor_id`: UUID (FK -> `employees.id`)
- `dirty_qa_id`: UUID (FK -> `employees.id`)
- `clean_qa_id`: UUID (FK -> `employees.id`)
- `status`: VARCHAR(30) (`DRAFT`, `SCHEDULED`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`)
- `remarks`: TEXT
- `created_by`: UUID (FK -> `employees.id`)
- `created_at`, `updated_at`: TIMESTAMPTZ

#### 1b. `production_schedule_assignments`
- `id`: UUID (Primary Key)
- `schedule_id`: UUID NOT NULL (FK -> `production_schedules.id` ON DELETE CASCADE)
- `area`: VARCHAR(30) NOT NULL (`DIRTY_AREA`, `CLEAN_AREA`)
- `station`: VARCHAR(50) NOT NULL (`ProductionScheduleStation` enum — 22 Dirty Area stations / 40 slots, 8 Clean Area stations / 19 slots)
- `employee_id`: UUID NOT NULL (FK -> `employees.id` ON DELETE CASCADE, UNIQUE per `schedule_id`)
- `created_at`, `updated_at`: TIMESTAMP

#### 2. `production_orders`
- `id`: UUID (Primary Key)
- `order_number`: VARCHAR(50) UNIQUE (e.g. `PROD-2026-0001`)
- `schedule_id`: UUID (FK -> `production_schedules.id`)
- `production_date`: DATE NOT NULL
- `production_line`: VARCHAR(50) (Default `'Line 1'`)
- `target_heads`: INTEGER NOT NULL (> 0)
- `actual_heads_processed`: INTEGER NOT NULL (Default 0)
- `line_leader_id`: UUID (FK -> `employees.id`)
- `supervisor_id`: UUID (FK -> `employees.id`)
- `status`: VARCHAR(30) (`DRAFT`, `SCHEDULED`, `IN_PROGRESS`, `COMPLETED`, `PENDING_VALIDATION`, `RETURNED`, `VALIDATED`, `CLOSED`)
- `started_at`, `completed_at`, `submitted_at`, `validated_at`, `closed_at`: TIMESTAMPTZ
- `submitted_by`, `validated_by`, `closed_by`: UUID (FK -> `employees.id`)
- `notes`: TEXT
- `created_at`, `updated_at`: TIMESTAMPTZ

#### 3. `production_order_reviews`
- `id`: UUID (Primary Key)
- `production_order_id`: UUID (FK -> `production_orders.id` ON DELETE CASCADE)
- `reviewer_id`: UUID (FK -> `employees.id`)
- `action`: VARCHAR(30) (`SUBMITTED`, `RETURNED`, `VALIDATED`, `CLOSED`, `REOPENED`)
- `comments`: TEXT
- `reviewed_at`: TIMESTAMPTZ NOT NULL DEFAULT now()

#### 4. `production_audit_logs`
- `id`: UUID (Primary Key)
- `production_order_id`: UUID (FK -> `production_orders.id` ON DELETE CASCADE)
- `entity_name`: VARCHAR(50) NOT NULL
- `entity_id`: UUID NOT NULL
- `action`: VARCHAR(30) NOT NULL (`CREATE`, `UPDATE`, `START`, `COMPLETE`, `SUBMIT`, `RETURN`, `VALIDATE`, `CLOSE`, `REOPEN`)
- `performed_by`: UUID (FK -> `employees.id`)
- `details`: TEXT
- `timestamp`: TIMESTAMPTZ NOT NULL DEFAULT now()

---

### 8.3 Endpoints Directory

#### Production Schedules (`/api/production/schedules`)
| Method | Endpoint | Description | Request / Query Params | Who Has Access |
|---|---|---|---|---|
| `GET` | `/api/production/schedules/stations` | List all 30 Dirty & Clean Area stations with required headcounts & gender rules | None | Production Viewers |
| `POST` | `/api/production/schedules` | Create planned production schedule | `ProductionScheduleCreateRequest` (`receivingLeaderId`, `supervisorId`, `dirtyQaId`, `cleanQaId`, optional `assignments`) | Production Supervisor, System Admin |
| `GET` | `/api/production/schedules` | List schedules with optional filters | `?status=...&startDate=...&endDate=...&receivingLeaderId=...&supervisorId=...&dirtyQaId=...&cleanQaId=...` | Production Viewers |
| `GET` | `/api/production/schedules/{id}` | Get schedule detail by ID (includes `assignments` & `staffingSummary`) | None | Production Viewers |
| `PUT` | `/api/production/schedules/{id}` | Update schedule targets & assignments | `ProductionScheduleUpdateRequest` (`receivingLeaderId`, `supervisorId`, `dirtyQaId`, `cleanQaId`, optional `assignments`) | Production Supervisor, System Admin |
| `GET` | `/api/production/schedules/{id}/assignments` | Get grouped Dirty Area & Clean Area roster for a schedule | None | Production Viewers |
| `PUT` | `/api/production/schedules/{id}/assignments` | Replace full Dirty/Clean Area member roster for a schedule | `List<ProductionScheduleAssignmentRequest>` | Production Supervisor, System Admin |
| `POST` | `/api/production/schedules/{id}/assignments` | Add a single member assignment to a schedule | `ProductionScheduleAssignmentRequest` (`station`, `employeeId`) | Production Supervisor, System Admin |
| `DELETE` | `/api/production/schedules/{id}/assignments/{assignmentId}` | Remove a single member assignment from a schedule | None | Production Supervisor, System Admin |
| `POST` | `/api/production/schedules/{id}/cancel` | Cancel planned schedule | `{"reason": "..."}` *(optional)* | Production Supervisor, System Admin |
| `POST` | `/api/production/schedules/{id}/generate-order` | **Generate Daily Production Order** from schedule | None | Production Supervisor, System Admin |

#### Daily Production Orders (`/api/production/orders`)
| Method | Endpoint | Description | Request / Query Params | Who Has Access |
|---|---|---|---|---|
| `POST` | `/api/production/orders` | Create production order directly | `ProductionOrderCreateRequest` | Line Leader, Supervisor, Admin |
| `GET` | `/api/production/orders` | List production orders with optional filters | `?status=...&startDate=...&endDate=...&lineLeaderId=...&supervisorId=...` | Production Viewers |
| `GET` | `/api/production/orders/{id}` | Get order details with review history & progress | None | Production Viewers |
| `PUT` | `/api/production/orders/{id}` | Update order targets/notes (locked once validated) | `ProductionOrderUpdateRequest` | Line Leader, Supervisor, Admin |
| `POST` | `/api/production/orders/{id}/start` | Transition order status to **IN_PROGRESS** | None | Line Leader, Supervisor, Admin |
| `POST` | `/api/production/orders/{id}/complete` | Transition order status to **COMPLETED** | None | Line Leader, Supervisor, Admin |
| `POST` | `/api/production/orders/{id}/submit` | Line Leader submits order to **PENDING_VALIDATION** | `{"comments": "..."}` *(optional)* | Line Leader, Supervisor, Admin |
| `POST` | `/api/production/orders/{id}/return` | Supervisor returns order for corrections (**RETURNED**) | `{"comments": "..."}` | Production Supervisor, Admin |
| `POST` | `/api/production/orders/{id}/validate` | **Supervisor validates order** (**VALIDATED**) *(Line Leader cannot self-validate!)* | `{"comments": "..."}` | Production Supervisor, Admin |
| `POST` | `/api/production/orders/{id}/close` | Finalize & lock order permanently (**CLOSED**) | `{"comments": "..."}` | Production Supervisor, Admin |
| `POST` | `/api/production/orders/{id}/reopen` | Authorized reopening of validated/closed order | `{"reason": "..."}` *(required)* | Production Supervisor, Admin |
| `GET` | `/api/production/orders/{id}/reviews` | Get review & validation history | None | Production Viewers |
| `GET` | `/api/production/orders/{id}/audit-logs` | Get immutable audit trail entries | None | Production Viewers |

---

### 8.4 Phase 2 – Live Chicken Receiving

Live chicken receiving is recorded **per individual delivery truck** by the Line Leader upon arrival at the MS Tinio Food Plant dock.

#### 1. Core Operating Principles & Allowances
- **No Daily Lump Sums**: Each truck delivery is an independent record (`live_chicken_receipts`) linked to the Daily Production Order (`production_orders`).
- **Standard Allowance Rates**:
  - DOA (Dead on Arrival) allowance: 0.33% (`0.003300`) of delivered birds.
  - DAA (Dead After Arrival) allowance: 0.33% (`0.003300`) of accepted birds.
- **Formulas**:
  $$\text{DOA Allowance} = \text{round}(\text{Delivered Heads} \times 0.0033)$$
  $$\text{Accepted Heads} = \text{Delivered Heads} - \text{Actual DOA}$$
  $$\text{DAA Allowance} = \text{round}(\text{Accepted Heads} \times 0.0033)$$
  $$\text{Available for Processing} = \text{Accepted Heads} - \text{Actual DAA}$$
  $$\text{Average Live Weight (kg)} = \frac{\text{Net Live Weight (kg)}}{\text{Delivered Heads}}$$
- **Threshold Exceeded Flags**:
  - `doaExceeded`: `true` if $\text{Actual DOA} > \text{DOA Allowance Heads}$
  - `daaExceeded`: `true` if $\text{Actual DAA} > \text{DAA Allowance Heads}$
- **DOA & DAA Excluded from Processing / Dressing**: DOA and DAA birds are never eligible to be processed or dressed. Whenever truck receiving records exist for a production order, cumulative hourly log heads (`ProductionHourlyLogService`), daily output processed and dressed/classified heads (`ProductionOutputService`), order submission/validation (`ProductionOrderService`), supervisor validation (`ProductionValidationService`, `RECEIVING_COMPARISON` critical blocking check), and dressed chicken custody handover/confirmation (`BirdStockCustodyService`) are strictly capped at total `availableHeads` (`deliveredHeads - actualDoa - actualDaa`).
- **Lock Protection**: Receiving records cannot be created, modified, or deleted once the parent Daily Production Order has been `CLOSED`.
- **Audit Logging**: Every create, update, and delete action writes an immutable record to `production_audit_logs`.

---

#### 2. Database Schema (Flyway V24, V25, V34, V35, V36 & V37)

Managed via [`V24__create_live_chicken_receipts_table.sql`](file:///C:/Users/rafra/OneDrive/Desktop/MST%20One/api/src/main/resources/db/migration/V24__create_live_chicken_receipts_table.sql), [`V25__add_live_chicken_receipt_extra_fields.sql`](file:///C:/Users/rafra/OneDrive/Desktop/MST%20One/api/src/main/resources/db/migration/V25__add_live_chicken_receipt_extra_fields.sql), [`V34__update_live_chicken_receipt_delivery_fields.sql`](file:///C:/Users/rafra/OneDrive/Desktop/MST%20One/api/src/main/resources/db/migration/V34__update_live_chicken_receipt_delivery_fields.sql), [`V35__add_small_unhanged_and_mortality_weights.sql`](file:///C:/Users/rafra/OneDrive/Desktop/MST%20One/api/src/main/resources/db/migration/V35__add_small_unhanged_and_mortality_weights.sql), [`V36__remove_unloading_times_from_live_chicken_receipts.sql`](file:///C:/Users/rafra/OneDrive/Desktop/MST%20One/api/src/main/resources/db/migration/V36__remove_unloading_times_from_live_chicken_receipts.sql), and [`V37__add_birds_per_coop_to_live_chicken_receipts.sql`](file:///C:/Users/rafra/OneDrive/Desktop/MST%20One/api/src/main/resources/db/migration/V37__add_birds_per_coop_to_live_chicken_receipts.sql):

##### `live_chicken_receipts`
- `id`: UUID (Primary Key)
- `receiving_number`: VARCHAR(50) UNIQUE (e.g. `LCR-2026-0001`)
- `production_order_id`: UUID NOT NULL (FK -> `production_orders.id` ON DELETE CASCADE)
- `supplier_name`: VARCHAR(150) NOT NULL
- `farm_origin`: VARCHAR(150)
- `plate_number`: VARCHAR(50) NOT NULL
- `driver_name`: VARCHAR(100)
- `truck_seal_number`: VARCHAR(100)
- `trucking_company`: VARCHAR(150)
- `helper_1`: VARCHAR(100) *(optional)*
- `helper_2`: VARCHAR(100) *(optional)*
- `total_coops`: INTEGER (CHECK >= 0)
- `birds_per_coop`: INTEGER (CHECK >= 0)
- `broiler_age`: INTEGER (CHECK > 0, age in days)
- `trip_number`: VARCHAR(100)
- `heads_withdrawn_from_broiler`: INTEGER (CHECK >= 0)
- `broiler_address`: TEXT
- `pen_number`: VARCHAR(50)
- `sex`: VARCHAR(10) (CHECK `M`, `F`, or `M/F`)
- `feeds_withdrawal_time`: TIMESTAMPTZ
- `bavi_departure_time`: TIMESTAMPTZ
- `farm_arrival_time`: TIMESTAMPTZ
- `loading_start_time`: TIMESTAMPTZ
- `loading_end_time`: TIMESTAMPTZ
- `farm_departure_time`: TIMESTAMPTZ
- `bavi_arrival_time`: TIMESTAMPTZ
- `weighing_time`: TIMESTAMPTZ
- `hanging_time`: TIMESTAMPTZ
- `number_of_harvesters`: INTEGER (CHECK >= 0)
- `arrival_time`: TIMESTAMPTZ NOT NULL DEFAULT now()
- `delivered_heads`: INTEGER NOT NULL (> 0)
- `actual_doa`: INTEGER NOT NULL DEFAULT 0
- `doa_weight_kg`: NUMERIC(12, 2) NOT NULL DEFAULT 0.00 (CHECK >= 0)
- `accepted_heads`: INTEGER NOT NULL
- `actual_daa`: INTEGER NOT NULL DEFAULT 0
- `daa_weight_kg`: NUMERIC(12, 2) NOT NULL DEFAULT 0.00 (CHECK >= 0)
- `small_unhanged_heads`: INTEGER NOT NULL DEFAULT 0 (CHECK >= 0)
- `small_unhanged_weight_kg`: NUMERIC(12, 2) NOT NULL DEFAULT 0.00 (CHECK >= 0)
- `available_heads`: INTEGER NOT NULL
- `net_live_weight_kg`: NUMERIC(12, 2) NOT NULL (> 0)
- `average_live_weight_kg`: NUMERIC(8, 3) NOT NULL
- `doa_allowance_rate`: NUMERIC(8, 6) NOT NULL DEFAULT 0.003300
- `doa_allowance_heads`: INTEGER NOT NULL DEFAULT 0
- `daa_allowance_rate`: NUMERIC(8, 6) NOT NULL DEFAULT 0.003300
- `daa_allowance_heads`: INTEGER NOT NULL DEFAULT 0
- `doa_exceeded`: BOOLEAN NOT NULL DEFAULT false
- `daa_exceeded`: BOOLEAN NOT NULL DEFAULT false
- `remarks`: TEXT
- `received_by`: UUID (FK -> `employees.id`)
- `created_at`, `updated_at`: TIMESTAMPTZ

---

#### 3. Endpoints Directory (`/api/production/receiving`)

| Method | Endpoint | Description | Request / Query Params | Who Has Access |
|---|---|---|---|---|
| `POST` | `/api/production/receiving` | Record a new incoming truck delivery | `LiveChickenReceiptCreateRequest` | Line Leader, Supervisor, Admin |
| `GET` | `/api/production/receiving` | List receiving records with filters | `?orderId=...&supplierName=...&plateNumber=...&startDate=...&endDate=...` | Production Viewers |
| `GET` | `/api/production/receiving/{id}` | Get truck delivery receipt details | None | Production Viewers |
| `PUT` | `/api/production/receiving/{id}` | Update truck delivery receipt & recalculate | `LiveChickenReceiptUpdateRequest` | Line Leader, Supervisor, Admin |
| `DELETE` | `/api/production/receiving/{id}` | Delete a receiving record (locked when closed) | None | Line Leader, Supervisor, Admin |
| `GET` | `/api/production/receiving/order/{orderId}/summary` | **Aggregated receiving summary** for Daily Production Order | None | Production Viewers |

---

#### 4. Example Payloads & Responses

##### A. Record Incoming Delivery (`POST /api/production/receiving`)
- **Headers**: `Authorization: Bearer <JWT>`, `Content-Type: application/json`
- **Request Body**:
```json
{
  "productionOrderId": "e4f8d5a1-7c9b-4e12-8f3a-9d2c1e4b5a6f",
  "supplierName": "Bounty Fresh Farms",
  "farmOrigin": "Bulacan Farm 3",
  "plateNumber": "ABC-1234",
  "driverName": "Mang Jose",
  "truckSealNumber": "SEAL-99881",
  "truckingCompany": "Trans-Agri Logistics Inc.",
  "helper1": "Kiko",
  "helper2": "Noli",
  "totalCoops": 500,
  "birdsPerCoop": 10,
  "broilerAge": 32,
  "tripNumber": "TRIP-01",
  "headsWithdrawnFromBroiler": 5020,
  "broilerAddress": "Brgy. San Isidro, Santa Maria, Bulacan",
  "penNumber": "Pen 4",
  "sex": "M/F",
  "feedsWithdrawalTime": "2026-11-25T18:00:00",
  "baviDepartureTime": "2026-11-25T22:00:00",
  "farmArrivalTime": "2026-11-25T23:30:00",
  "loadingStartTime": "2026-11-26T00:00:00",
  "loadingEndTime": "2026-11-26T02:15:00",
  "farmDepartureTime": "2026-11-26T02:30:00",
  "baviArrivalTime": "2026-11-26T04:15:00",
  "weighingTime": "2026-11-26T04:45:00",
  "hangingTime": "2026-11-26T05:30:00",
  "numberOfHarvesters": 12,
  "arrivalTime": "2026-11-26T06:00:00",
  "deliveredHeads": 5000,
  "actualDoa": 15,
  "doaWeightKg": 25.50,
  "actualDaa": 12,
  "daaWeightKg": 20.40,
  "smallUnhangedHeads": 8,
  "smallUnhangedWeightKg": 9.60,
  "netLiveWeightKg": 8500.00,
  "remarks": "Smooth delivery, birds healthy and alert."
}
```
- **Response `201 Created`**:
```json
{
  "success": true,
  "message": "Live chicken receiving record created successfully",
  "data": {
    "id": "c1f7b820-21a4-4f2a-8991-6cbbcf82b012",
    "receivingNumber": "LCR-2026-0001",
    "productionOrderId": "e4f8d5a1-7c9b-4e12-8f3a-9d2c1e4b5a6f",
    "productionOrderNumber": "PROD-2026-0001",
    "supplierName": "Bounty Fresh Farms",
    "farmOrigin": "Bulacan Farm 3",
    "plateNumber": "ABC-1234",
    "driverName": "Mang Jose",
    "truckSealNumber": "SEAL-99881",
    "truckingCompany": "Trans-Agri Logistics Inc.",
    "helper1": "Kiko",
    "helper2": "Noli",
    "totalCoops": 500,
    "birdsPerCoop": 10,
    "broilerAge": 32,
    "tripNumber": "TRIP-01",
    "headsWithdrawnFromBroiler": 5020,
    "broilerAddress": "Brgy. San Isidro, Santa Maria, Bulacan",
    "penNumber": "Pen 4",
    "sex": "M/F",
    "feedsWithdrawalTime": "2026-11-25T18:00:00",
    "baviDepartureTime": "2026-11-25T22:00:00",
    "farmArrivalTime": "2026-11-25T23:30:00",
    "loadingStartTime": "2026-11-26T00:00:00",
    "loadingEndTime": "2026-11-26T02:15:00",
    "farmDepartureTime": "2026-11-26T02:30:00",
    "baviArrivalTime": "2026-11-26T04:15:00",
    "weighingTime": "2026-11-26T04:45:00",
    "hangingTime": "2026-11-26T05:30:00",
    "numberOfHarvesters": 12,
    "arrivalTime": "2026-11-26T06:00:00",
    "deliveredHeads": 5000,
    "actualDoa": 15,
    "doaWeightKg": 25.50,
    "doaAllowanceRate": 0.003300,
    "doaAllowanceHeads": 17,
    "doaExceeded": false,
    "actualDoaRatePercent": 0.3,
    "acceptedHeads": 4985,
    "actualDaa": 12,
    "daaWeightKg": 20.40,
    "daaAllowanceRate": 0.003300,
    "daaAllowanceHeads": 16,
    "daaExceeded": false,
    "actualDaaRatePercent": 0.241,
    "smallUnhangedHeads": 8,
    "smallUnhangedWeightKg": 9.60,
    "availableHeads": 4973,
    "netLiveWeightKg": 8500.00,
    "averageLiveWeightKg": 1.700,
    "remarks": "Smooth delivery, birds healthy and alert.",
    "receivedById": "b2f6b820-11a4-4f2a-8991-6cbbcf82b099",
    "receivedByName": "Juan LineLeader",
    "createdAt": "2026-11-26T07:05:00",
    "updatedAt": "2026-11-26T07:05:00"
  }
}
```

##### B. Order Receiving Summary (`GET /api/production/receiving/order/{orderId}/summary`)
- **Headers**: `Authorization: Bearer <JWT>`
- **Response `200 OK`**:
```json
{
  "success": true,
  "message": "Receiving summary retrieved successfully",
  "data": {
    "productionOrderId": "e4f8d5a1-7c9b-4e12-8f3a-9d2c1e4b5a6f",
    "productionOrderNumber": "PROD-2026-0001",
    "productionDate": "2026-11-26",
    "totalTrucks": 2,
    "totalDeliveredHeads": 8000,
    "totalActualDoa": 40,
    "totalDoaWeightKg": 68.00,
    "totalDoaAllowanceHeads": 27,
    "totalAcceptedHeads": 7960,
    "totalActualDaa": 20,
    "totalDaaWeightKg": 34.00,
    "totalDaaAllowanceHeads": 26,
    "totalSmallUnhangedHeads": 15,
    "totalSmallUnhangedWeightKg": 18.00,
    "totalAvailableHeads": 7940,
    "totalNetLiveWeightKg": 13600.00,
    "overallAverageLiveWeightKg": 1.700,
    "overallDoaRatePercent": 0.5,
    "overallDaaRatePercent": 0.251,
    "totalDoaExceededTrucks": 1,
    "totalDaaExceededTrucks": 0,
    "trucks": [ ... ]
  }
}
```

---

### 8.5 Phase 3 – Hourly Production Monitoring

> **⚠️ Temporarily Disabled (Under Development):** Hourly Production Monitoring is currently disabled via `app.features.hourly-monitoring.enabled=${HOURLY_MONITORING_ENABLED:false}`. All `/api/production/hourly-logs/**` and `/api/production/reports/hourly-production*` endpoints currently return **`503 Service Unavailable`** with `"Hourly Production Monitoring is currently under development and temporarily unavailable."`, `hourly-production` is omitted from `/api/production/reports/types`, and validation/dashboards skip missing-hourly alerts until the feature is re-enabled (`HOURLY_MONITORING_ENABLED=true`).

The Line Leader records hourly production logs across standard 8-hour production shifts. Rated capacity for Line 1 is 2,000 heads/hour.

#### 1. Core Operating Principles & Formulas
- **Time Slots**: Each record (`production_hourly_logs`) represents a specific hourly time window (e.g. `07:00 - 08:00`).
- **Overlap Prevention**: Enforces strict unique and non-overlapping interval constraints per daily production order (`start_time < end_time` and no overlapping ranges).
- **Target and Variance Formulas**:
  $$\text{Variance Heads} = \text{Actual Heads} - \text{Target Heads}$$
  $$\text{Variance Percentage} = \frac{\text{Actual Heads} - \text{Target Heads}}{\text{Target Heads}} \times 100\%$$
  $$\text{Target Achievement Rate} = \frac{\text{Actual Heads}}{\text{Target Heads}} \times 100\%$$
- **Statuses Supported**:
  - `RECORDED`: Active production during this hour.
  - `BREAK`: Scheduled lunch/sanitation break ($\text{Target} = 0, \text{Actual} = 0$).
  - `STOPPED`: Production halted/halted during this period.
  - `PENDING`: Pre-generated shift template slot awaiting actual input.
- **Automatic Parent Order Synchronization**:
  - Whenever an hourly log is created, updated, or deleted, `production_orders.actual_heads_processed` is automatically synchronized with $\sum \text{actual\_heads}$ for all active logs.
- **Missing Interval Detection**:
  - Analyzes the planned shift operating window (e.g. `07:00` to `16:00`), detecting unrecorded gaps before the first hour, between consecutive hours, remaining time before shift end, and any slots remaining in `PENDING` state.
- **Lock Protection**:
  - Logs cannot be added, modified, or removed once the parent production order is `CLOSED`.

---

#### 2. Database Schema (Flyway V26)

Managed via [`V26__create_production_hourly_logs_table.sql`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/resources/db/migration/V26__create_production_hourly_logs_table.sql):

##### `production_hourly_logs`
- `id`: UUID (Primary Key)
- `production_order_id`: UUID NOT NULL (FK -> `production_orders.id` ON DELETE CASCADE)
- `time_slot_label`: VARCHAR(50) (e.g. `07:00 - 08:00`)
- `start_time`: TIME NOT NULL
- `end_time`: TIME NOT NULL
- `target_heads`: INTEGER NOT NULL DEFAULT 2000 CHECK (target_heads >= 0)
- `actual_heads`: INTEGER NOT NULL DEFAULT 0 CHECK (actual_heads >= 0)
- `variance_heads`: INTEGER NOT NULL DEFAULT 0
- `variance_percentage`: NUMERIC(6, 2)
- `target_achievement_rate`: NUMERIC(6, 2)
- `status`: VARCHAR(30) NOT NULL DEFAULT 'RECORDED' CHECK (`RECORDED`, `BREAK`, `STOPPED`, `PENDING`)
- `remarks`: TEXT
- `recorded_by`: UUID (FK -> `employees.id`)
- `created_at`, `updated_at`: TIMESTAMPTZ
- Constraints: `start_time < end_time`, UNIQUE(`production_order_id`, `start_time`, `end_time`)

---

#### 3. Endpoints Directory (`/api/production/hourly-logs`)

| Method | Endpoint | Description | Request / Query Params | Who Has Access |
|---|---|---|---|---|
| `POST` | `/api/production/hourly-logs` | Record an hourly production entry | `HourlyLogCreateRequest` | Line Leader, Supervisor, Admin |
| `GET` | `/api/production/hourly-logs` | List hourly logs with optional filters | `?orderId=...&status=...&startTime=...&endTime=...` | Production Viewers |
| `GET` | `/api/production/hourly-logs/{id}` | Get hourly log detail by ID | None | Production Viewers |
| `PUT` | `/api/production/hourly-logs/{id}` | Update hourly production log entry | `HourlyLogUpdateRequest` | Line Leader, Supervisor, Admin |
| `DELETE` | `/api/production/hourly-logs/{id}` | Delete hourly production log entry | None | Line Leader, Supervisor, Admin |
| `GET` | `/api/production/hourly-logs/order/{orderId}` | **Order hourly monitoring & missing intervals summary** | None | Production Viewers |
| `POST` | `/api/production/hourly-logs/order/{orderId}/generate-slots` | **Pre-generate shift hourly slots** with scheduled break | `?shiftStart=07:00&operatingHours=8&breakIndex=4` | Line Leader, Supervisor, Admin |

---

#### 4. Example Payloads & Responses

##### A. Record Hourly Log (`POST /api/production/hourly-logs`)
- **Headers**: `Authorization: Bearer <JWT>`, `Content-Type: application/json`
- **Request Body**:
```json
{
  "productionOrderId": "e4f8d5a1-7c9b-4e12-8f3a-9d2c1e4b5a6f",
  "startTime": "07:00:00",
  "endTime": "08:00:00",
  "timeSlotLabel": "07:00 - 08:00",
  "targetHeads": 2000,
  "actualHeads": 1950,
  "status": "RECORDED",
  "remarks": "Line running smoothly, standard initial calibration."
}
```
- **Response `201 Created`**:
```json
{
  "success": true,
  "message": "Hourly production log recorded successfully",
  "data": {
    "id": "f5e9d3a1-2b4c-4e89-9a11-8c4d2e1b3a5f",
    "productionOrderId": "e4f8d5a1-7c9b-4e12-8f3a-9d2c1e4b5a6f",
    "productionOrderNumber": "PROD-2026-0001",
    "productionDate": "2026-11-26",
    "timeSlotLabel": "07:00 - 08:00",
    "startTime": "07:00:00",
    "endTime": "08:00:00",
    "targetHeads": 2000,
    "actualHeads": 1950,
    "varianceHeads": -50,
    "variancePercentage": -2.50,
    "targetAchievementRate": 97.50,
    "status": "RECORDED",
    "remarks": "Line running smoothly, standard initial calibration.",
    "recordedById": "b2f6b820-11a4-4f2a-8991-6cbbcf82b099",
    "recordedByName": "Juan LineLeader",
    "createdAt": "2026-11-26T08:05:00",
    "updatedAt": "2026-11-26T08:05:00"
  }
}
```

##### B. Order Hourly Monitoring & Missing Intervals (`GET /api/production/hourly-logs/order/{orderId}`)
- **Headers**: `Authorization: Bearer <JWT>`
- **Response `200 OK`**:
```json
{
  "success": true,
  "message": "Order hourly monitoring retrieved successfully",
  "data": {
    "productionOrderId": "e4f8d5a1-7c9b-4e12-8f3a-9d2c1e4b5a6f",
    "productionOrderNumber": "PROD-2026-0001",
    "productionDate": "2026-11-26",
    "productionLine": "Line 1",
    "orderStatus": "IN_PROGRESS",
    "orderTargetHeads": 12000,
    "actualHeadsProcessed": 7500,
    "orderProgressPercentage": 62.50,
    "totalHourlyTargetHeads": 8000,
    "totalHourlyActualHeads": 7500,
    "totalVarianceHeads": -500,
    "overallHourlyAchievementRate": 93.75,
    "totalLogsRecorded": 5,
    "operatingHoursRecorded": 4,
    "breakHours": 1,
    "stoppedHours": 0,
    "pendingHours": 0,
    "logs": [
      {
        "id": "...",
        "timeSlotLabel": "07:00 - 08:00",
        "startTime": "07:00:00",
        "endTime": "08:00:00",
        "targetHeads": 2000,
        "actualHeads": 1900,
        "varianceHeads": -100,
        "variancePercentage": -5.00,
        "targetAchievementRate": 95.00,
        "status": "RECORDED"
      },
      {
        "id": "...",
        "timeSlotLabel": "11:00 - 12:00",
        "startTime": "11:00:00",
        "endTime": "12:00:00",
        "targetHeads": 0,
        "actualHeads": 0,
        "varianceHeads": 0,
        "variancePercentage": 0.00,
        "targetAchievementRate": 0.00,
        "status": "BREAK",
        "remarks": "Scheduled Lunch Break"
      }
    ],
    "missingIntervals": [
      {
        "startTime": "12:00:00",
        "endTime": "16:00:00",
        "timeSlotLabel": "12:00 - 16:00",
        "reason": "Remaining unrecorded interval before scheduled shift end"
      }
    ]
  }
}
```

##### C. Pre-Generate Standard Shift Slots (`POST /api/production/hourly-logs/order/{orderId}/generate-slots`)
- **Headers**: `Authorization: Bearer <JWT>`
- **Query Params**: `shiftStart=07:00&operatingHours=8&breakIndex=4`
- **Response `201 Created`**: Pre-generates 9 consecutive 1-hour slots (`07:00-08:00`, `08:00-09:00`, ..., `11:00-12:00 BREAK`, ..., `15:00-16:00`), each ready with status `PENDING` (or `BREAK`), allowing the Line Leader to update actual counts directly each hour.

---

### 8.6 Phase 4 – Downtime Monitoring

Downtime is monitored independently of hourly production, recording incident durations, equipment affected, root causes, and corrective actions taken during plant stoppages.

#### 1. Core Operating Principles & Formulas
- **Independent Tracking**: Downtime events (`production_downtime_events`) are logged with exact timestamps and mapped to standard master categories (`production_downtime_categories`).
- **Standard Master Categories (Seeded in V27)**:
  1. `EQUIPMENT_BREAKDOWN` – Equipment Breakdown
  2. `ELECTRICAL_INTERRUPTION` – Electrical Interruption
  3. `WATER_INTERRUPTION` – Water Interruption
  4. `RAW_MATERIAL_SHORTAGE` – Raw Material Shortage
  5. `LABOR_SHORTAGE` – Labor Shortage
  6. `CLEANING_AND_SANITATION` – Cleaning and Sanitation
  7. `OPERATIONAL_ADJUSTMENT` – Operational Adjustment
  8. `OTHER` – Other
- **Duration Formula**:
  $$\text{Duration (Minutes)} = \max(1, \text{Minutes Between}(\text{StartTime}, \text{EndTime}))$$
- **Category Percentage Breakdown Formula**:
  $$\text{Category Downtime \%} = \frac{\sum \text{Duration for Category}}{\text{Total Order Downtime Minutes}} \times 100\%$$
- **Duration Formatting**:
  - Automatically formats totals as human-readable durations (e.g. `1h 35m`, `45m`, `0m`).
- **Sequential Identification**:
  - Automatically assigns unique document numbers per plant calendar year: `DT-YYYY-0001` (e.g. `DT-2026-0001`).
- **Lock Protection**:
  - Downtime incidents cannot be created, updated, or deleted once the parent Daily Production Order has been marked `CLOSED`.

---

#### 2. Database Schema (Flyway V27)

Managed via [`V27__create_production_downtime_tables.sql`](file:///C:/Users/Owner/Desktop/MST%20ONE/Backend/mstone/src/main/resources/db/migration/V27__create_production_downtime_tables.sql):

##### `production_downtime_categories`
- `id`: UUID (Primary Key)
- `category_code`: VARCHAR(50) NOT NULL UNIQUE
- `category_name`: VARCHAR(100) NOT NULL
- `description`: TEXT
- `is_active`: BOOLEAN NOT NULL DEFAULT true
- `display_order`: INTEGER NOT NULL DEFAULT 0
- `created_at`, `updated_at`: TIMESTAMPTZ

##### `production_downtime_events`
- `id`: UUID (Primary Key)
- `event_number`: VARCHAR(50) NOT NULL UNIQUE (e.g. `DT-2026-0001`)
- `production_order_id`: UUID NOT NULL (FK -> `production_orders.id` ON DELETE CASCADE)
- `downtime_category_id`: UUID NOT NULL (FK -> `production_downtime_categories.id` ON DELETE RESTRICT)
- `start_time`: TIMESTAMPTZ NOT NULL
- `end_time`: TIMESTAMPTZ NOT NULL
- `duration_minutes`: INTEGER NOT NULL CHECK (duration_minutes > 0)
- `equipment_affected`: VARCHAR(150)
- `action_taken`: TEXT
- `description`: TEXT
- `recorded_by`: UUID (FK -> `employees.id`)
- `created_at`, `updated_at`: TIMESTAMPTZ
- Constraints: `start_time < end_time`

---

#### 3. Endpoints Directory (`/api/production/downtime`)

| Method | Endpoint | Description | Request / Query Params | Who Has Access |
|---|---|---|---|---|
| `GET` | `/api/production/downtime/categories` | List downtime master categories | `?includeInactive=true/false` | Production Viewers |
| `POST` | `/api/production/downtime/categories` | Create new downtime category | `DowntimeCategoryCreateRequest` | Production Supervisor, Admin |
| `POST` | `/api/production/downtime/events` | Record a downtime incident | `DowntimeEventCreateRequest` | Line Leader, Supervisor, Admin |
| `GET` | `/api/production/downtime/events` | List downtime events with filters | `?orderId=...&categoryId=...&startDate=...&endDate=...` | Production Viewers |
| `GET` | `/api/production/downtime/events/{id}` | Get downtime incident details | None | Production Viewers |
| `PUT` | `/api/production/downtime/events/{id}` | Update downtime incident | `DowntimeEventUpdateRequest` | Line Leader, Supervisor, Admin |
| `DELETE` | `/api/production/downtime/events/{id}` | Delete downtime incident | None | Line Leader, Supervisor, Admin |
| `GET` | `/api/production/downtime/order/{orderId}/summary` | **Order downtime summary & category breakdown** | None | Production Viewers |

---

#### 4. Example Payloads & Responses

##### A. Record Downtime Incident (`POST /api/production/downtime/events`)
- **Headers**: `Authorization: Bearer <JWT>`, `Content-Type: application/json`
- **Request Body**:
```json
{
  "productionOrderId": "e4f8d5a1-7c9b-4e12-8f3a-9d2c1e4b5a6f",
  "downtimeCategoryId": "a1b2c3d4-e5f6-7a8b-9c0d-1e2f3a4b5c6d",
  "startTime": "2026-11-26T09:15:00",
  "endTime": "2026-11-26T09:40:00",
  "equipmentAffected": "Scalder #1",
  "actionTaken": "Replaced heating element gasket and restarted burner",
  "description": "Scalder temperature dropped below critical limit due to burner trip"
}
```
- **Response `201 Created`**:
```json
{
  "success": true,
  "message": "Downtime incident recorded successfully",
  "data": {
    "id": "7f8a9b0c-1d2e-3f4a-5b6c-7d8e9f0a1b2c",
    "eventNumber": "DT-2026-0001",
    "productionOrderId": "e4f8d5a1-7c9b-4e12-8f3a-9d2c1e4b5a6f",
    "productionOrderNumber": "PROD-2026-0001",
    "productionDate": "2026-11-26",
    "categoryId": "a1b2c3d4-e5f6-7a8b-9c0d-1e2f3a4b5c6d",
    "categoryCode": "EQUIPMENT_BREAKDOWN",
    "categoryName": "Equipment Breakdown",
    "startTime": "2026-11-26T09:15:00",
    "endTime": "2026-11-26T09:40:00",
    "durationMinutes": 25,
    "equipmentAffected": "Scalder #1",
    "actionTaken": "Replaced heating element gasket and restarted burner",
    "description": "Scalder temperature dropped below critical limit due to burner trip",
    "recordedById": "b2f6b820-11a4-4f2a-8991-6cbbcf82b099",
    "recordedByName": "Juan LineLeader",
    "createdAt": "2026-11-26T09:45:00",
    "updatedAt": "2026-11-26T09:45:00"
  }
}
```

##### B. Order Downtime Summary & Category Breakdown (`GET /api/production/downtime/order/{orderId}/summary`)
- **Headers**: `Authorization: Bearer <JWT>`
- **Response `200 OK`**:
```json
{
  "success": true,
  "message": "Order downtime summary retrieved successfully",
  "data": {
    "productionOrderId": "e4f8d5a1-7c9b-4e12-8f3a-9d2c1e4b5a6f",
    "productionOrderNumber": "PROD-2026-0001",
    "productionDate": "2026-11-26",
    "productionLine": "Line 1",
    "orderStatus": "IN_PROGRESS",
    "totalDowntimeIncidents": 3,
    "totalDowntimeMinutes": 60,
    "totalDowntimeFormatted": "1h",
    "categoryBreakdown": [
      {
        "categoryId": "a1b2c3d4-e5f6-7a8b-9c0d-1e2f3a4b5c6d",
        "categoryCode": "EQUIPMENT_BREAKDOWN",
        "categoryName": "Equipment Breakdown",
        "incidentCount": 2,
        "totalMinutes": 45,
        "percentageOfTotalDowntime": 75.00
      },
      {
        "categoryId": "b2c3d4e5-f6a7-8b9c-0d1e-2f3a4b5c6d7e",
        "categoryCode": "ELECTRICAL_INTERRUPTION",
        "categoryName": "Electrical Interruption",
        "incidentCount": 1,
        "totalMinutes": 15,
        "percentageOfTotalDowntime": 25.00
      }
    ],
    "events": [ ... ]
  }
}
```

---

### 8.7 Phase 5 – QA Inspection & Classification

The QA Inspection module records defect reasons, carcass classifications (`FCB`, `FCC`, `FULLY_CONDEMNED`), parts recovery weights, and order-level QA summaries evaluated against updated standard allowance rates (**4.0% for FCB**, **1.0% for FCC**).

#### 1. Core Operating Principles & Formulas

- **Product Dispositions (Mutually Exclusive Classification)**:
  - **`FCB` (Factory Condemned Bird - Whole Retained)**: Whole dressed chicken downgraded/retained for plant-level disposal or specific secondary handling.
  - **`FCC` (Factory Condemned Cut-up - Parts Recovery)**: Carcass unsuitable for whole sale, but usable portions (breast, wings, thighs, legs) are salvaged, and remaining condemned portions are weighed.
  - **`FULLY_CONDEMNED`**: Unfit for consumption; entire carcass condemned and weighed.
- **Updated Standard Allowance Rates (Phase 5 Override)**:
  - **FCB Allowance Rate**: **4.0% (`0.040000`)** of daily processed heads.
    $$\text{FCB Allowance Heads} = \text{round}(\text{Daily Processed Heads} \times 0.04)$$
  - **FCC Allowance Rate**: **1.0% (`0.010000`)** of daily processed heads.
    $$\text{FCC Allowance Heads} = \text{round}(\text{Daily Processed Heads} \times 0.01)$$
  - **Exceeded Flag Rules**:
    $$\text{fcbExceeded} = (\text{Total FCB Heads} > \text{FCB Allowance Heads})$$
    $$\text{fccExceeded} = (\text{Total FCC Heads} > \text{FCC Allowance Heads})$$
- **Single-Counting Integrity (No Double Counting)**:
  - An inspection batch may list multiple defect reasons (e.g. `QA-001 Broken Bones` and `QA-002 Cuts and Tears`), but each carcass belongs strictly to **one** disposition (`FCB`, `FCC`, or `FULLY_CONDEMNED`).
  - Total unique defective carcass count:
    $$\text{Total Unique Defective Heads} = \text{Total FCB Heads} + \text{Total FCC Heads} + \text{Total Fully Condemned Heads}$$
- **12 Master Defect Reasons (Seeded in Flyway V28)**:
  1. `QA-001` – Disjointed / Broken Bones with Hematoma
  2. `QA-002` – Cuts and Tears
  3. `QA-003` – Severely Emaciated
  4. `QA-004` – Skin Nodules
  5. `QA-005` – Breast Blisters
  6. `QA-006` – Ammonia Burn
  7. `QA-007` – Bile Stain
  8. `QA-008` – Scratching
  9. `QA-009` – Abscess
  10. `QA-010` – Underbled
  11. `QA-011` – Cannibalism
  12. `QA-012` – Hematoma

---

#### 2. Endpoints Summary

| Method | Endpoint | Description | Permitted Roles |
|---|---|---|---|
| `GET` | `/api/production/qa/defect-reasons` | List defect reasons | All Production View roles |
| `POST` | `/api/production/qa/defect-reasons` | Create defect reason | QA, Production Supervisor, Admin, CEO, COO |
| `POST` | `/api/production/qa/inspections` | Record QA inspection batch | QA, Production Supervisor, Admin, CEO, COO |
| `GET` | `/api/production/qa/inspections` | Filter inspections (`orderId`, `disposition`, `startDate`, `endDate`) | All Production View roles |
| `GET` | `/api/production/qa/inspections/{id}` | Get inspection details by ID | All Production View roles |
| `PUT` | `/api/production/qa/inspections/{id}` | Update QA inspection batch | QA, Production Supervisor, Admin, CEO, COO |
| `DELETE` | `/api/production/qa/inspections/{id}` | Delete QA inspection batch | QA, Production Supervisor, Admin, CEO, COO |
| `GET` | `/api/production/qa/order/{orderId}/summary` | Order QA summary (FCB 4%, FCC 1%, exceeded flags, defect breakdown) | All Production View roles |

---

#### 3. Endpoint Specifications & JSON Payloads

##### A. Record QA Inspection Batch (`POST /api/production/qa/inspections`)
- **Headers**: `Authorization: Bearer <JWT>`
- **Request Body (FCC with Parts Recovery)**:
```json
{
  "productionOrderId": "e4f8d5a1-7c9b-4e12-8f3a-9d2c1e4b5a6f",
  "disposition": "FCC",
  "affectedHeads": 50,
  "defectReasonIds": [
    "a1b2c3d4-e5f6-7a8b-9c0d-1e2f3a4b5c6d",
    "b2c3d4e5-f6a7-8b9c-0d1e-2f3a4b5c6d7e"
  ],
  "recoveredPartsWeightKg": 45.500,
  "condemnedPartsWeightKg": 12.200,
  "recoveryDetails": [
    {
      "partName": "Wings",
      "weightKg": 20.000,
      "remarks": "Salvaged wings from bruised carcasses"
    },
    {
      "partName": "Thighs",
      "weightKg": 25.500,
      "remarks": "Salvaged thighs"
    }
  ],
  "remarks": "Batch inspected during hour 3",
  "inspectedAt": "2026-11-26T10:15:00"
}
```

##### B. Order QA Summary (`GET /api/production/qa/order/{orderId}/summary`)
- **Headers**: `Authorization: Bearer <JWT>`
- **Response `200 OK`**:
```json
{
  "success": true,
  "message": "Order QA summary retrieved successfully",
  "data": {
    "productionOrderId": "e4f8d5a1-7c9b-4e12-8f3a-9d2c1e4b5a6f",
    "productionOrderNumber": "PROD-2026-0001",
    "productionDate": "2026-11-26",
    "orderStatus": "IN_PROGRESS",
    "dailyProcessedHeads": 12000,
    "totalInspectionsCount": 3,
    "fcbAllowanceRate": 0.040000,
    "fcbAllowanceHeads": 480,
    "totalFcbHeads": 450,
    "fcbRatePercent": 3.75,
    "fcbExceeded": false,
    "fccAllowanceRate": 0.010000,
    "fccAllowanceHeads": 120,
    "totalFccHeads": 80,
    "fccRatePercent": 0.67,
    "fccExceeded": false,
    "totalFccRecoveredWeightKg": 70.000,
    "totalFccCondemnedWeightKg": 15.000,
    "totalFullyCondemnedHeads": 50,
    "totalFullyCondemnedWeightKg": 75.000,
    "condemnationRatePercent": 0.42,
    "totalUniqueDefectiveHeads": 580,
    "defectFrequencies": [
      {
        "reasonId": "a1b2c3d4-e5f6-7a8b-9c0d-1e2f3a4b5c6d",
        "reasonCode": "QA-001",
        "reasonName": "Disjointed / Broken Bones with Hematoma",
        "occurrenceBatches": 2,
        "affectedHeadsTotal": 380
      },
      {
        "reasonId": "b2c3d4e5-f6a7-8b9c-0d1e-2f3a4b5c6d7e",
        "reasonCode": "QA-002",
        "reasonName": "Cuts and Tears",
        "occurrenceBatches": 1,
        "affectedHeadsTotal": 150
      }
    ],
    "inspections": [ ... ]
  }
}
```

---

### 8.8 Phase 6 – Daily Production Output & Reconciliation

The Daily Production Output module records one consolidated dressed chicken weight and product disposition record per production order, calculates dressing and saleable product yields, and verifies daily head balance reconciliation.

#### 1. Core Operating Principles & Formulas

- **Consolidated Daily Output Record**:
  - Exactly **one** consolidated output record per production order (`production_outputs`).
  - Recorded by the Line Leader, Production Supervisor, or Admin upon completion of daily processing.
  - Locked when the production order is `CLOSED`.
- **Daily Output Reconciliation Formula**:
  $$\text{Total Classified Heads} = \text{Regular Whole Heads} + \text{FCB Heads} + \text{FCC Heads} + \text{Fully Condemned Heads}$$
  $$\text{Reconciliation Variance Heads} = \text{Heads Processed} - \text{Total Classified Heads}$$
  $$\text{isReconciled} = (\text{Reconciliation Variance Heads} == 0)$$
  - Prevents double-counting and ensures every processed chicken is accounted for in regular saleable whole stock, FCB retained, FCC parts recovery, or condemnation.
- **Final Product Disposition Breakdown – Regular Whole Weight Formula**:
  $$\text{Regular Whole Weight (kg)} = \text{Total Dressed Chicken Weight (kg)} - \text{FCB Whole Weight (kg)} - \text{FCC Recovered Weight (kg)}$$
  - Automatically calculated by the backend on both create and update (`regularWholeWeightKg` is optional on input; `fcbWeightKg + fccRecoveredWeightKg` cannot exceed `dressedWeightKg`).
- **Production Yield Indicators (Maintained Separately)**:
  - **Dressing Yield (Operations Indicator)**:
    $$\text{Dressing Yield \%} = \frac{\text{Dressed Weight (kg)}}{\text{Live Weight Processed (kg)}} \times 100$$
  - **Saleable Product Yield (Commercial / Quality Indicator)**:
    $$\text{Saleable Product Yield \%} = \frac{\text{Regular Whole Wt} + \text{FCB Wt} + \text{FCC Recovered Wt}}{\text{Live Weight Processed (kg)}} \times 100$$
- **Automatic QA Integration (`autoPopulateFromQa = true`)**:
  - Line Leaders can set `autoPopulateFromQa: true` to automatically pull aggregated QA numbers (`fcbHeads`, `fccHeads`, `fccRecoveredWeightKg`, `fccCondemnedWeightKg`, `fullyCondemnedHeads`, `fullyCondemnedWeightKg`) from recorded QA inspections.

---

#### 2. Endpoints Summary

| Method | Endpoint | Description | Permitted Roles |
|---|---|---|---|
| `POST` | `/api/production/outputs` | Record consolidated daily production output | Line Leader, Supervisor, Admin, CEO, COO |
| `GET` | `/api/production/outputs` | List production outputs with filters (`orderId`, `startDate`, `endDate`) | All Production View roles |
| `GET` | `/api/production/outputs/{id}` | Get production output by ID | All Production View roles |
| `GET` | `/api/production/outputs/order/{orderId}` | Get production output for a specific order | All Production View roles |
| `PUT` | `/api/production/outputs/{id}` | Update production output | Line Leader, Supervisor, Admin, CEO, COO |
| `DELETE` | `/api/production/outputs/{id}` | Delete production output | Line Leader, Supervisor, Admin, CEO, COO |
| `GET` | `/api/production/outputs/order/{orderId}/reconciliation` | Preview reconciliation balance and yields | All Production View roles |

---

#### 3. Endpoint Specifications & JSON Payloads

##### A. Record Consolidated Output (`POST /api/production/outputs`)
- **Headers**: `Authorization: Bearer <JWT>`
- **Request Body** (`regularWholeWeightKg` is optional and auto-calculated as `dressedWeightKg - fcbWeightKg - fccRecoveredWeightKg`):
```json
{
  "productionOrderId": "e4f8d5a1-7c9b-4e12-8f3a-9d2c1e4b5a6f",
  "headsProcessed": 12000,
  "liveWeightProcessedKg": 24000.000,
  "dressedWeightKg": 17760.000,
  "regularWholeHeads": 11855,
  "fcbHeads": 80,
  "fcbWeightKg": 120.000,
  "fccHeads": 40,
  "fccRecoveredWeightKg": 50.000,
  "fccCondemnedWeightKg": 10.000,
  "fullyCondemnedHeads": 25,
  "fullyCondemnedWeightKg": 37.500,
  "autoPopulateFromQa": false,
  "remarks": "Standard daily production completed. All heads balanced.",
  "recordedAt": "2026-11-26T17:30:00"
}
```
- **Response `201 Created`**:
```json
{
  "success": true,
  "message": "Daily production output recorded successfully",
  "data": {
    "id": "c1d2e3f4-a5b6-7c8d-9e0f-1a2b3c4d5e6f",
    "outputNumber": "POUT-2026-0001",
    "productionOrderId": "e4f8d5a1-7c9b-4e12-8f3a-9d2c1e4b5a6f",
    "productionOrderNumber": "PROD-2026-0001",
    "productionDate": "2026-11-26",
    "headsProcessed": 12000,
    "liveWeightProcessedKg": 24000.000,
    "dressedWeightKg": 17760.000,
    "regularWholeHeads": 11855,
    "regularWholeWeightKg": 17590.000,
    "fcbHeads": 80,
    "fcbWeightKg": 120.000,
    "fccHeads": 40,
    "fccRecoveredWeightKg": 50.000,
    "fccCondemnedWeightKg": 10.000,
    "fullyCondemnedHeads": 25,
    "fullyCondemnedWeightKg": 37.500,
    "dressingYieldPercent": 74.00,
    "saleableProductYieldPercent": 74.00,
    "isReconciled": true,
    "reconciliationVarianceHeads": 0,
    "remarks": "Standard daily production completed. All heads balanced.",
    "recordedByName": "Juan Dela Cruz",
    "recordedAt": "2026-11-26T17:30:00"
  }
}
```

##### B. Reconciliation Preview (`GET /api/production/outputs/order/{orderId}/reconciliation`)
- **Headers**: `Authorization: Bearer <JWT>`
- **Response `200 OK`**:
```json
{
  "success": true,
  "message": "Production output reconciliation retrieved successfully",
  "data": {
    "productionOrderId": "e4f8d5a1-7c9b-4e12-8f3a-9d2c1e4b5a6f",
    "productionOrderNumber": "PROD-2026-0001",
    "productionDate": "2026-11-26",
    "headsProcessed": 12000,
    "regularWholeHeads": 11855,
    "fcbHeads": 80,
    "fccHeads": 40,
    "fullyCondemnedHeads": 25,
    "totalClassifiedHeads": 12000,
    "reconciliationVarianceHeads": 0,
    "isReconciled": true,
    "liveWeightProcessedKg": 24000.000,
    "dressedWeightKg": 17760.000,
    "dressingYieldPercent": 74.00,
    "saleableProductYieldPercent": 73.63,
    "qaFcbHeadsRecorded": 80,
    "qaFccHeadsRecorded": 40,
    "qaFullyCondemnedHeadsRecorded": 25,
    "qaFccRecoveredWeightKg": 50.000,
    "qaFccCondemnedWeightKg": 10.000,
    "qaFullyCondemnedWeightKg": 37.500,
    "reconciliationStatusMessage": "Reconciliation Balanced: Processed heads (12000) equal classified heads (12000)"
  }
}
```
