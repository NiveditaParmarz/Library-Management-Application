# 📚 Library Management System

A full-stack library management application split into two Spring Boot services: manage books and authors, upload cover images, and control access with role-based authentication.

---

## 📖 Overview

| | |
|---|---|
| 🏷️ **Project Name** | Library Management System |
| 🧩 **Architecture** | Two Spring Boot apps -> a JSP frontend service that calls a separate REST API service |
| 🛠️ **Tech Stack** | Spring Boot, Java 17, JSP, HTML5, CSS3, MySQL, Maven, JPA/Hibernate, Spring Security |

This project splits the code into two separately runnable Spring Boot applications that share one MySQL database:

- **📗 Library Frontend** — the main web app. Server-rendered JSP views, book CRUD with cover-image uploads, search/filter/pagination, and Spring Security login.
- **📘 Author API** — a small REST service for author data, called synchronously by the frontend over HTTP.
---

## ✨ Features

- 🔐 **Role-based authentication** — Admin Librarian and Librarian roles via Spring Security
- 📚 **Book management** — create, edit, delete, and browse books
- 🔍 **Search & filter** — by title, author, genre, and publication date range, with pagination and sorting
- 🖼️ **Cover image upload** — attach a cover photo to each book (stored on the local filesystem)
- ✍️ **Author management** — add and list authors through the dedicated Author API service
- 🧾 **Form validation** — server-side validation with error feedback on the JSP forms

---

## 🏗️ Architecture

```
┌─────────────────────────┐        REST (HTTP)        ┌──────────────────────────┐
│   📗 Library Frontend    │ ─────────────────────────▶ │    📘 Author API          │
│   (JSP + Spring MVC)     │  GET/POST /api/v1/authors  │   (Spring REST + JPA)    │
│   Port: 8090             │ ◀───────────────────────── │   Port: 8091             │
└─────────────────────────┘                             └──────────────────────────┘
            │                                                        │
            ▼                                                        ▼
       MySQL: librarydb (books table)                 MySQL: librarydb (author table)
```

- **Library Frontend** (`libraryapp-frontend/`) — port `8090`
- **Author API** (`library-api/`) — port `8091`

Both services connect to the same MySQL database, `librarydb`, but own different tables.

---

## 🧰 Tech Stack

**Backend**
- Spring Boot (4.0.1 for the Author API, 3.1.6 for the Frontend)
- Java 17
- Spring Security (BCrypt password hashing, role-based access control)
- Spring Data JPA / Hibernate
- MySQL 8

**Frontend (server-rendered)**
- JSP + JSTL
- HTML5 / CSS3
- Bootstrap-style responsive styling

**Build & Tooling**
- Maven

---

## 🖼️ Screenshots

### 📚 Book List (Search, Filter & Pagination)

#### For Admin, Delete functionality enabled:
<img width="1864" height="947" alt="image" src="https://github.com/user-attachments/assets/5ea18f88-b232-413d-8b96-849534f4ab49" />

#### For Librarian, only Edit functionality enabled:
<img width="1864" height="947" alt="image" src="https://github.com/user-attachments/assets/82bc9bb2-2803-4eb9-91eb-fae28e077cf3" />


### ➕ Add Book Form

<img width="1894" height="963" alt="image" src="https://github.com/user-attachments/assets/5003b931-9ac1-46a1-8c73-bc4642d09e4e" />

### ✍️ Author List

<img width="1890" height="957" alt="image" src="https://github.com/user-attachments/assets/909933d2-92a8-4eca-a6d5-8a93b4f595ee" />


### ➕ Add Author Form

<img width="1892" height="953" alt="image" src="https://github.com/user-attachments/assets/0f70d543-47a4-4dd3-8e5e-10935e463014" />


---

## 🚀 Getting Started

### ✅ Prerequisites

- Java 17+
- Maven 3.6+ (or use the included Maven Wrapper for the Author API)
- MySQL 8.0+

### 1️⃣ Set up the database

```sql
CREATE DATABASE IF NOT EXISTS librarydb;
```

Tables are created automatically on startup (`spring.jpa.hibernate.ddl-auto=update`).

> Update the MySQL username/password in each service's `application.properties` if they differ from the default `root` / `root`.

### 2️⃣ Start the Author API (port 8091)

```bash
cd library-api
./mvnw spring-boot:run
```

### 3️⃣ Start the Library Frontend (port 8090)

```bash
cd libraryapp-frontend
mvn spring-boot:run
```

> ⚠️ Start the Author API **first** — the frontend calls it at `http://localhost:8091/api/v1/authors` for author data.

### 4️⃣ Open the app

```
http://localhost:8090/books
```

---

## 🔑 Default Credentials

> Accounts are fixed, in-memory users defined in `SecurityConfig` — there is currently **no self-registration/sign-up feature**.

| Username | Password | Role |
|---|---|---|
| `admin` | `adminpass` | `ADMIN_LIBRARIAN` |
| `librarian` | `libpass` | `LIBRARIAN` |

---

## 🔐 Role-Based Access Control

Access is enforced with Spring Security (`@PreAuthorize`) at the controller level in `SecurityConfig.java` and `BookController.java`.

| Action | Public / Unauthenticated | `LIBRARIAN` | `ADMIN_LIBRARIAN` |
|---|---|---|---|
| View login page, static resources | ✅ | ✅ | ✅ |
| Browse `/books` (list, search, filter) | ✅ | ✅ | ✅ |
| Add / edit a book (`/books/add`, `/books/save`) | ❌ | ✅ | ✅ |
| Delete a book (`/books/delete/{id}`) | ❌ | ❌ | ✅ |
| Manage authors (`/authors/**`) | ❌ | ✅ | ✅ |

- Any request under `/books/**` requires authentication (redirects to `/login` if not signed in).
- Book **deletion** is gated with `@PreAuthorize("hasRole('ADMIN_LIBRARIAN')")` — only the admin librarian role can delete.
- Book **create/edit** is gated with `@PreAuthorize("hasAnyRole('ADMIN_LIBRARIAN','LIBRARIAN')")` — both roles can save books.
- Passwords are hashed with BCrypt; users are currently defined in-memory (no database-backed user table yet).

---

## 🔌 API Endpoints

### 📘 Author API — `http://localhost:8091`

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/v1/authors` | List all authors |
| `POST` | `/api/v1/authors` | Create a new author |
| `DELETE` | `/api/v1/authors/{id}` | Delete an author |

### 📗 Library Frontend — `http://localhost:8090`

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/books` | Book list with search, filter & pagination |
| `GET` | `/books/add` | Add-book form |
| `POST` | `/books/save` | Save (create/update) a book |
| `GET` | `/books/edit/{id}` | Edit-book form |
| `POST` | `/books/delete/{id}` | Delete a book *(ADMIN_LIBRARIAN only)* |
| `GET` | `/books/image/{filename}` | Serve an uploaded cover image |
| `GET` | `/authors` | Author list (via Author API) |
| `GET` | `/authors/add` | Add-author form |
| `POST` | `/authors/save` | Save a new author |
| `GET` | `/login` | Login page |

---

## 🗄️ Database Schema

**`book`**
| Column | Type |
|---|---|
| id | Long (PK) |
| title | String |
| genre | String |
| author_id | String |
| author_name | String |
| publication_date | Date |
| isbn | String |
| cover_image_path | String |

**`author`**
| Column | Type |
|---|---|
| id | Long (PK) |
| name | String |
| bio | String |

---

## 📁 Project Structure

```
Complete-Library-App/
├── library-api/                # 📘 Author API service (port 8091)
│   └── src/main/java/com/nagarro/library_api/
│       ├── Author.java
│       ├── AuthorApiController.java
│       ├── AuthorRepository.java
│       └── AuthorService.java
│
└── libraryapp-frontend/        # 📗 Library frontend service (port 8090)
    ├── src/main/java/org/example/
    │   ├── config/              # Security & REST client config
    │   ├── controller/          # Auth, Book, Author controllers
    │   ├── model/                # Book entity
    │   ├── repository/           # BookRepository
    │   └── service/              # BookService, AuthorService
    ├── src/main/resources/
    │   └── application.properties
    └── src/main/webapp/WEB-INF/jsp/   # JSP views
```

---

## ⚠️ Known Limitations

- No user self-registration — only the two hardcoded in-memory accounts exist
- Cover images are stored on the local filesystem (not cloud storage)
- No containerization yet (Docker) — services must be run manually

## 🔮 Future Enhancements

- 🐳 Docker containerization
- ☁️ Cloud deployment (AWS/Azure)
- 👤 User registration & profile management
- 📅 Book borrowing & return workflow
- 📧 Email notifications for due dates
