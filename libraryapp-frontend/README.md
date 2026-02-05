Library Management Web Application (Spring Boot + JSP)

Quick start:

1. Update `src/main/resources/application.properties` with your MySQL credentials and optionally set `author.service.url`.
2. Build and run:

```
mvn spring-boot:run
```

3. Open `http://localhost:8080/books` and log in with credentials:
- admin / adminpass (ADMIN_LIBRARIAN)
- librarian / libpass (STANDARD_LIBRARIAN)

Notes:
- Author list is fetched from `author.service.url` (Application 2). Leave blank to skip.
- Uploaded cover images are stored under `file.upload-dir`.
