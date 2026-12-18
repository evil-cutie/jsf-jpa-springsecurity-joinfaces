# PawfectBuddy

PawfectBuddy is a Java web application for publishing and browsing animal adoption listings. Users can create an account, share details about an animal looking for a home, browse listings by animal type and city, and view contact information.

Developed as a university project, the application combines Spring Boot, Jakarta Faces, and PostgreSQL. It has since been extended with automated browser tests using Playwright for Java and JUnit Jupiter.

## Features

- **Account registration and login:** register with a unique username and sign in using a username and password. Registration includes validation and feedback for invalid submissions.
- **Adoption listings:** create a listing with a title, description, contact number, animal type, city, and an optional photo.
- **Browsing and filtering:** explore listings in paginated grid or list layouts and filter them by animal type and city.
- **Personal listings:** view the listings created by the signed-in user.
- **Contact information:** use the **Adopt** button to reveal the contact number associated with a listing.

## Technology Stack

| Area | Technologies |
| --- | --- |
| Language and backend | Java 21, Spring Boot |
| Web interface | Jakarta Faces (JSF), JoinFaces, PrimeFaces |
| Persistence | Spring Data JPA, Hibernate, PostgreSQL |
| Authentication and access control | Spring Security |
| Build and code generation | Maven, Lombok |
| Browser testing | Playwright for Java, JUnit Jupiter (JUnit 5) |

## Getting Started

### Prerequisites

- JDK 21
- Maven
- PostgreSQL; the local setup below uses PostgreSQL 18

pgAdmin is optional and can be used to inspect the database.

Clone or download the repository, then open the directory containing `pom.xml`. Run the Maven commands below from that directory.

Run `mvn -v` to confirm that Maven is using JDK 21.

### 1. Install and Start PostgreSQL

On macOS, install PostgreSQL 18 with [Homebrew](https://formulae.brew.sh/formula/postgresql@18):

```bash
brew install postgresql@18
brew services start postgresql@18
```

### 2. Create the Database Using the Project Settings

Open `src/main/resources/application.properties` and check these existing settings:

- `spring.datasource.url`: the PostgreSQL server address, port, and database name.
- `spring.datasource.username`: the database login.
- `spring.datasource.password`: the login password.

Create a local database and login that match these values. The database name is the name at the end of the JDBC URL, not the complete URL. The local server's address and port must also match the configuration.

Connect to PostgreSQL using an administrative account that can create roles and databases:

```bash
psql postgres
```

If your terminal reports `command not found: psql` after installing PostgreSQL 18 with Homebrew, use its full installation path:

```bash
"$(brew --prefix postgresql@18)/bin/psql" postgres
```

Replace `DB_USER`, `DB_PASSWORD`, and `DB_NAME` below with the values from `application.properties`. If the configured login already exists with the matching password, create only the database:

```sql
CREATE ROLE "DB_USER" WITH LOGIN PASSWORD 'DB_PASSWORD';
CREATE DATABASE "DB_NAME" OWNER "DB_USER";
```

Exit the PostgreSQL shell:

```text
\q
```

### 3. Initialize a Fresh Database

For the first start against a newly created database, ensure the following properties are set in `application.properties`. Update existing entries rather than adding duplicate keys:

```properties
spring.jpa.hibernate.ddl-auto=update
spring.jpa.defer-datasource-initialization=true
spring.sql.init.mode=always
```

Start the application:

```bash
mvn spring-boot:run
```

Hibernate initializes the tables, then `src/main/resources/data.sql` loads the initial data.

After the application starts successfully and the data is loaded, stop it with **Ctrl+C** and change this property before starting it again:

```properties
spring.sql.init.mode=never
```

This prevents the seed script from running again on subsequent starts. Keep `spring.jpa.hibernate.ddl-auto=update` for this local setup.

See [Spring Boot database initialization](https://docs.spring.io/spring-boot/3.5/how-to/data-initialization.html) for the initialization settings.

### 4. Run the Application

For subsequent starts:

```bash
mvn spring-boot:run
```

Open [http://localhost:8080/](http://localhost:8080/) in your browser.

Keep PostgreSQL running while using the application or running its browser tests. After stopping the application, you can stop the database service with:

```bash
brew services stop postgresql@18
```

### IDE Setup

Import the repository as a Maven project and select JDK 21 as the project SDK. You can run the Spring Boot application directly from your IDE using the existing project configuration.

The project uses Lombok for generated constructors and accessor methods. If your IDE does not recognize generated code, check its Lombok support and annotation-processing settings. For IntelliJ IDEA, see the [official Lombok setup instructions](https://projectlombok.org/setup/intellij).

## Automated Testing

The project includes end-to-end browser tests written with **Playwright for Java** and **JUnit Jupiter**. The current suites exercise:

| Suite | Scenarios |
| --- | --- |
| Registration | Successful registration, required fields, invalid email and username input, mismatched passwords, duplicate usernames, and registration with a shared email address |
| Login | Valid and invalid credentials, empty fields, and unauthenticated access to the protected profile page |
| Listings | Listing creation, photo upload, finding created listings across pagination, and checking displayed listing details |

Registration interactions are encapsulated in a `RegistrationPage` page object. Test methods supply scenario data and assert the expected outcomes.

The registration rules allow multiple accounts to share an email address, while usernames must be unique.

### Test Prerequisites

1. Start PostgreSQL and the application. The browser tests currently target `http://localhost:8080`.
2. For login and listing tests, ensure that a local test account exists with credentials matching those used in `LoginTest` and `ListingTest`.
3. Run tests from the project root so relative paths to upload fixtures resolve correctly.

Tests use a fresh browser session for each test. Registration scenarios generate test data and create prerequisite accounts within the scenarios that need them. Browser isolation does not reset the database: these tests create users and listings in the configured local database.

### Run the Tests

Keep the application running and execute the tests in a second terminal:

```bash
mvn test
```

To run only the registration suite:

```bash
mvn -Dtest=RegistrationTest test
```

Use `LoginTest` or `ListingTest` in place of `RegistrationTest` to run those suites separately.

## Project Layout

| Location | Contents |
| --- | --- |
| `src/main/java/com/pawfectbuddy/` | Application code |
| `src/main/resources/application.properties` | Application configuration |
| `src/main/resources/data.sql` | Initial database data |
| `src/main/resources/META-INF/resources/` | Facelets pages and web resources |
| `src/test/java/com/pawfectbuddy/e2e/` | Browser test classes |
| `src/test/java/com/pawfectbuddy/e2e/pages/` | Page objects, including `RegistrationPage` |

