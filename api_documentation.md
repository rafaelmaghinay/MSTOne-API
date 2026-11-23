# MST ONE Backend API & Architecture Documentation

This document provides a comprehensive specification of the backend services, database schema, security mechanisms, and REST API endpoints built within the **MST ONE (`mstone`)** service.

---

## 1. System Overview & Technology Stack

- **Runtime & Language**: Java 17 (Eclipse Temurin / HotSpot)
- **Framework**: Spring Boot 4.1.2 (Spring Framework 7.0.10)
- **Persistence**: Spring Data JPA / Hibernate 7.4.x
- **Database Engine**: PostgreSQL (Production / Supabase), H2 in-memory mode for unit testing
- **Schema Management**: Flyway DB Migration (`V1` through `V12`)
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
| `email` | `VARCHAR(255)` | `NOT NULL`, `UNIQUE` | Company email address |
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
| `GET` | `/api/employees` | List all employees | None | `List<EmployeeResponse>` *(returns `deptName`, `employment_classification`)* |
| `GET` | `/api/employees/{id}` | Get employee by UUID | None | `EmployeeResponse` |
| `POST` | `/api/employees` | Create employee record | `EmployeeCreateRequest` | `EmployeeResponse` |
| `PUT` | `/api/employees/{id}` | Update employee profile | `EmployeeUpdateRequest` *(accepts `employment_classification`)* | `EmployeeResponse` |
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
| `GET` | `/api/inventory/items` | Search item masterlist with stock aggregation | `?categoryId=...&trackingType=...&isActive=...&search=...&lowStockOnly=true` | All authorized |
| `GET` | `/api/inventory/items/{id}` | Get single item with on-hand & reserved stock | None | All authorized |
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

