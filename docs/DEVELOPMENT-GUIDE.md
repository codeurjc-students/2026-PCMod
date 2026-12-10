# 🖥️ Development Guide

## 📄 Table of contents
* [Introduction](#-introduction)
* [Technologies](#️-technologies)
* [Tools](#️-tools)
* [Architecture](#️-architecture)
* [Quality Control](#-quality-control)
* [Deployment](#-deployment)
* [Development Process](#-development-process)
* [Application Execution and Code Edition](#-application-execution-and-code-edition)

## 🗒️ Introduction

This project is based on a Single-Page Application (SPA) architecture, in which the interface only updates the components that change, rather than reloading the entire page. This makes the web application faster and improves the user experience. The server exposes a REST API from which the frontend retrieves the data to display.

PCMod follows a Client-Server model, clearly separating the frontend, backend, and database:

* Client (Frontend): A React (TypeScript) SPA that communicates with the server's REST API.

* Server (Backend): A Spring Boot (Java) application that provides the REST API. It isolates controllers, services, and repositories. It uses Spring Security, JWT and Spring Data JPA.

* Database: A MySQL database managed by the server via Spring Data JPA.

This project includes a full suite of unit, integration, and system tests for both frontend and backend.

The REST API is documented using the OpenAPI Specification and Swagger UI.

CI/CD workflows are configured via GitHub Actions to run tests, perform SonarCloud analysis, and upload Docker images and OCI Artifacts to Docker Hub.

### Summary

| Element | Description |
|---------|-------------|
| Architecture | Web SPA with REST API |
| Technologies | React 19, React Router 8, TypeScript, Zustand, Java 25, Spring Boot 4, Spring Security (JWT), Spring Data JPA, MapStruct, MySQL 8+|
| Tools | VS Code, Postman, MySQL Workbench, Maven 3.9+, Node.js 24.X.X+, npm 11.X.X+, Vite, OpenAPI Specification, Swagger UI |
| Quality Control | JUnit, Mockito, Testcontainers, REST Assured, Selenium, Vitest, JSDOM, SonarCloud, JaCoCo, Istanbul |
| Deployment | Docker, Docker Hub |
| Development Process |  Iterative and incremental using Git, GitHub, GitHub Flow, GitHub Projects, and GitHub Actions |

## ⚙️ Technologies

This section describes the technologies powering the PCMod application.

### 🖥️ Frontend:

* ### <img src="https://cdn.jsdelivr.net/gh/devicons/devicon/icons/react/react-original.svg" width="20"/> React

  React is a library for building dynamic user interfaces. It bases interfaces on components instead of pages, and only updates the parts of the DOM that have changed. It was chosen because it enables building a SPA and integrates seamlessly with Spring Boot.

  [React Official Site](https://react.dev/)

* ### <img src="https://cdn.simpleicons.org/reactrouter/CA4245" width="20"/> React Router

  React Router is a React-based routing framework that enables routing in a SPA. It manages data loading, generates the layout, and integrates with Vite for hot reloading.

  [React Router Official Site](https://reactrouter.com/)

* ### <img src="https://cdn.jsdelivr.net/gh/devicons/devicon/icons/typescript/typescript-original.svg" width="20"/> TypeScript

  TypeScript is a typed superset of JavaScript. It was chosen to implement the frontend along with React Router.
  
  [TypeScript Official Site](https://www.typescriptlang.org/)

* ### <img src="https://cdn.jsdelivr.net/gh/devicons/devicon@latest/icons/zustand/zustand-original.svg" width="30" height="30" style="vertical-align: bottom"/> Zustand

  Zustand is a lightweight state management library for React that allows developers to manage and share application state across components. It was chosen because is simple, flexible, and easy to integrate with TypeScript.

  [Zustand Official Site](https://zustand.docs.pmnd.rs/)

### ⚙️ Backend:

* ### <img src="https://cdn.jsdelivr.net/gh/devicons/devicon/icons/java/java-original.svg" width="20"/> Java

  Java 25 (LTS) is the selected programming language for implementing the backend of PCMod. It provides an object-oriented foundation, strong typing, and JVM-based platform independence, offering high performance and security for the system's core business logic.
  
  [Java Official Site](https://www.java.com/)

* ### <img src="https://cdn.jsdelivr.net/gh/devicons/devicon/icons/spring/spring-original.svg" width="20"/> Spring Boot

  Spring Boot is a Spring-based framework that simplifies web application development. It includes an embedded web server, makes configuration easier, and accelerates development.

  [Spring Boot Official Site](https://spring.io/projects/spring-boot)

* ### <img src="https://spring.io/img/projects/spring-security.svg" width="15"/>  Spring Security + JWT

  Spring Security is a framework that provides authentication and authorization for Spring-based applications. It uses JWTs for stateless sessions and offers HTTPS support.

  [Spring Security Official Site](https://spring.io/projects/spring-security)

* ### <img src="https://spring.io/img/projects/spring-data.svg" width="15"/> Spring Data JPA

  Spring Data JPA is part of the Spring ecosystem and enables the implementation of a data access layer by simplifying queries and providing supporting pagination.

  [Spring Data JPA Official Site](https://spring.io/projects/spring-data-jpa)

* ### <img src="https://www.pngkit.com/png/detail/223-2231944_mapstruct-logo.png" width="30"/> MapStruct

  MapStruct is an automatic code generator that simplifies the mapping between Java classes and DTOs.

  [MapStruct Official Site](https://mapstruct.org/)

### 🗄️ Database:

* ### <img src="https://cdn.jsdelivr.net/gh/devicons/devicon/icons/mysql/mysql-original.svg" width="20"/> MySQL

  MySQL is the open-source relational database management system chosen to store PCMod's data. It use benefits the application through Spring Data JPA mapping while ensuring data integrity and fast queries.

  [MySQL Official Site](https://www.mysql.com/)

## 🛠️ Tools

This section describes the tools used to develop the PCMod application.

### 🧑‍💻 Code Development:

* ### <img src="https://cdn.jsdelivr.net/gh/devicons/devicon/icons/vscode/vscode-original.svg" width="20"/> VS Code

  VS Code is the code editor chosen for developing this project. It supports multiple programming languages, such as Java (Backend) and TypeScript (Frontend), and Git integration. It also offers a large collection of extensions that simplifies the development process.

  [VS Code Official Site](https://code.visualstudio.com/)

* ### <img src="https://cdn.jsdelivr.net/gh/devicons/devicon/icons/postman/postman-original.svg" width="20"/> Postman

  Postman is the platform used to design, test and document PCMod's REST API. It allows sending requests to the application server and receiving the corresponding responses, as well as exporting the REST API endpoint collection.

  [Postman Official Site](https://www.postman.com/)

* ### <img src="https://cdn.jsdelivr.net/gh/devicons/devicon/icons/mysql/mysql-original.svg" width="20"/> MySQL Workbench

  MySQL Workbench is a visual tool that simplifies MySQL database management and querying while allowing users to create and visualize database diagrams.

  [MySQL Workbench Official Site](https://www.mysql.com/products/workbench/)

### 📦 Build and Package Management:

* ### <img src="https://cdn.jsdelivr.net/gh/devicons/devicon@latest/icons/maven/maven-original.svg" width="20"/> Maven

  Maven is a build automation tool for Java projects. It is used to compile code, manage dependencies, run tests, and generate distribution files.

  [Maven Official Site](https://maven.apache.org/)

* ### <img src="https://cdn.jsdelivr.net/gh/devicons/devicon@latest/icons/nodejs/nodejs-original.svg" width="20"/> Node.js

  Node.js is a runtime environment that allows executing JavaScript outside the browser.

  [Node.js Official Site](https://nodejs.org/)

* ### <img src="https://cdn.jsdelivr.net/gh/devicons/devicon@latest/icons/npm/npm-original.svg" width="20"/> npm

  npm is the package manager for Node.js. It allows installing, managing, updating, and sharing JavaScript packages and dependencies.

  [npm Official Site](https://www.npmjs.com/)

* ### <img src="https://cdn.jsdelivr.net/gh/devicons/devicon@latest/icons/vitejs/vitejs-original.svg" width="20"/> Vite

  Vite is a fast frontend build tool. It simplifies the configuration of React projects, handles paths resolution, runs the local development server, and enables instant hot module reloading in the browser.

  [Vite Official Site](https://vite.dev/)

### 📁 Version Control and Repository:

* ### <img src="https://cdn.jsdelivr.net/gh/devicons/devicon@latest/icons/git/git-original.svg" width="20"/> Git

  Git is the distributed version control system selected for this project. It is used to track, manage, and collaborate on code changes throughout development.

  [Git Official Site](https://git-scm.com/)

* ### <img src="https://cdn.jsdelivr.net/gh/devicons/devicon@latest/icons/github/github-original.svg" width="20"/> GitHub

  GitHub is the platform chosen to host this project's Git repository. It provides an intuitive interface for creating, reviewing and merging pull requests, as well as managing and publishing project releases.

  [GitHub Official Site](https://github.com/)

* ### <img src="https://cdn.jsdelivr.net/gh/devicons/devicon@latest/icons/github/github-original.svg" width="20"/> GitHub Projects

  GitHub Projects is a project management tool integrated with GitHub for tracking issues. In this project, it is used as a Kanban board with three stages: To Do, In Progress, and Done.

  [GitHub Projects Official Site](https://docs.github.com/es/issues/planning-and-tracking-with-projects/learning-about-projects/about-projects)

### 🧪 Testing:

* ### <img src="https://junit.org/assets/img/junit-logo.svg" width="50"/> JUnit

  JUnit 6 is a testing framework for Java code. In this project, it is used for backend unit testing.

  [JUnit Official Site](https://junit.org/)

* ### <img src="https://raw.githubusercontent.com/mockito/mockito/main/config/javadoc/resources/org/mockito/logo@2x.png" width="40"/> Mockito

  Mockito is a Java mocking framework used to create stubs, mocks, and spies for unit testing. In PCMod, it is used to isolate database-related dependencies in backend unit tests.

  [Mockito Official Site](https://site.mockito.org/)

* ### <img src="https://testcontainers.com/images/testcontainers-logo.svg" width="50"/> Testcontainers

  Testcontainers is an open-source library used to create and manage Docker containers during tests. PCMod uses it to run a MySQL container during backend integration tests.

  [Testcontainers Official Site](https://testcontainers.com/)

* ### <img src="https://rest-assured.io/img/logo-transparent.png" width="20"/> REST Assured

  REST Assured is a library that simplifies testing REST APIs. This dependency is used for backend system tests.

  [REST Assured Official Site](https://rest-assured.io/)

* ### <img src="https://cdn.simpleicons.org/selenium/43B02A" width="20"/> Selenium

  Selenium is a framework used to automate browser-based testing. It is used to verify frontend functionality during system end-to-end tests.

  [Selenium Official Site](https://www.selenium.dev/)

* ### <img src="https://cdn.jsdelivr.net/gh/callback-io/allogo@main/public/logos/vitest/icon.svg" width="20"/> Vitest

  Vitest is a testing framework for JavaScript and TypeScript projects, designed to implement unit, integration, and component tests. It offers fast execution and Vite integration. PCMod uses it for frontend unit and integration testing.

  [Vitest Official Site](https://vitest.dev/)

* ### <img src="https://raw.githubusercontent.com/jsdom/jsdom/main/logo.svg" width="20"/> JSDOM

  JSDOM is a JavaScript-based tool for Node.js that emulates a browser environment without a graphical interface. It allows manipulating and testing HTML documents.

  [JSDOM Official Site](https://github.com/jsdom/jsdom)

### ✅ CI/CD and Quality Reports:

* ### <img src="https://cdn.jsdelivr.net/gh/devicons/devicon@latest/icons/githubactions/githubactions-original.svg" width="20"/> GitHub Actions

  GitHub Actions is a tool that allows developers to run automated workflows, which can include build, test, and deployment jobs. In this project, it is also used to run jobs that analyze code quality and test coverage, and upload the results to SonarCloud.

  [GitHub Actions Official Site](https://github.com/features/actions)

* ### <img src="https://cdn.simpleicons.org/sonarqubecloud" width="20"/> SonarCloud

  SonarCloud is a cloud-based static code analysis tool used to detect code smells, security vulnerabilities, and maintainability issues, as well as to track test coverage.

  [SonarCloud Official Site](https://www.sonarsource.com/products/sonarqube/cloud/)

* ### <img src="https://cdn.jsdelivr.net/gh/jacoco/jacoco@master/org.jacoco.doc/docroot/doc/resources/report.gif" width="20"/> JaCoCo

  JaCoCo is a Java code coverage tool used to measure how many lines of code, methods, branches, and classes are covered by tests. In PCMod, it generates coverage reports during backend testing to be uploaded to SonarCloud.

  [JaCoCo Official Site](https://www.jacoco.org/jacoco/)

* ### <img src="https://avatars.githubusercontent.com/u/13523395?s=200&v=4" width="20" height="20" style="vertical-align: middle"/> Istanbul

  Istanbul is a JavaScript code coverage tool that measures how much of the source code is executed during automated tests. In PCMod, it generates coverage reports during frontend testing to be uploaded to SonarCloud.

  [Istanbul Official Site](https://istanbul.js.org/)

* ### <img src="https://cdn.jsdelivr.net/gh/devicons/devicon@latest/icons/docker/docker-original.svg" width="30" height="30" style="vertical-align: middle"/> Docker

  Docker is a platform used to develop, package, and run applications inside lightweight and isolated enviroments. It allows developers to bundle an application with all its dependencies, ensuring consistent behavior across different environments. In PCMod, Docker is used to containerize the application and the MySQL database, simplifying development, deployment, and environment configuration.

  [Docker Official Site](https://www.docker.com/)

* ### <img src="https://cdn.jsdelivr.net/gh/devicons/devicon@latest/icons/docker/docker-original.svg" width="30" height="30" style="vertical-align: middle"/> Docker Hub

  Docker Hub is a cloud-based container registry used to store, manage, and distribute Docker images. It allows developers to upload, download, and share container images through public or private repositories. In PCMod, Docker Hub is used to store and distribute application images, making them available for deployment and ensuring consistent container versions across environments.

  [Docker Hub Official Site](https://hub.docker.com/)

### 📄 API Documentation:

* ### <img src="https://cdn.jsdelivr.net/gh/OAI/OpenAPI-Style-Guide@main/graphics/vector/OpenAPI_Specification_Logo_Pantone.svg" width="40"/> OpenAPI Specification

  OpenAPI Specification is a standard for describing and documenting REST APIs. It defines endpoints, request and response formats, parameters, authentication methods, and other contract details.

  [OpenAPI Specification Official Site](https://www.openapis.org/)

* ### <img src="https://cdn.simpleicons.org/swagger" width="20"/> Swagger UI

  Swagger UI is a tool that allows users to visualize and interact with APIs based on their OpenAPI specification.

  [Swagger UI Official Site](https://swagger.io/open-source/swagger-ui/)

## 🏗️ Architecture

PCMod is divided into three processes:

* Client (Frontend): A React SPA available on port 5173 that communicates with the REST API through HTTP requests. It allows users to interact with the application.
* Server (Backend): A Spring Boot REST API available on port 443 that communicates with the frontend via HTTP and with the database via TCP. It contains the business logic and operate with the database.
* Database: A MySQL database available on port 3306, that communicates with the backend via TCP. It is a relational database that ensures data integrity and persistence.

Communication between the frontend and backend is carried out using JSON format.

### 🧩 Domain Model

This section describes the entities present in the PCMod application, along with their corresponding attributes. They are represented in the following diagram:

![Domain Model](/docs/img/architecture/domain_model.png)

| Class | Attributes |
|-------|------------|
| User | ID (PK), name, surname, username, email, encodedPassword, address, orders, reviews, cart, image, roles |
| Review | ID (PK), title, message, rating, component (FK), user (FK), date |
| Component | ID (PK), name, description, type, brand, price, stock, reviews, cartItems, image (FK) |
| Order | ID (PK), totalPrice, shippingAddress, createdAt, items, status, user (FK), userUsername |
| OrderItem | ID (PK), order (FK), unitPriceAtPurchase, quantity, component (FK), componentName |
| Cart | ID (PK), user (FK), items |
| CartItem | ID (PK), cart (FK), quantity, component (FK) |
| Image | ID (PK), imageFile |

**NOTE:** *PK = Primary Key | FK = Foreign Key*

Two enumerated types have been added in order to improve maintainability and facilitate future extensions if required:

| Enum | Values |
|------|--------|
| OrderStatus | PENDING, PAYMENT_IN_PROGRESS, FINISHED |
| ComponentType | CPU, GPU, RAM, STORAGE, MOTHERBOARD, PSU, CASE |

### 🌐 REST API

The REST API is documented using the OpenAPI Specification and Swagger UI. It can be accessed at [PCMod API Documentation](https://raw.githack.com/codeurjc-students/2026-PCMod/main/docs/api/api-docs.html).

The available endpoints of PCMod API are:

| HTTP Method | Endpoints |
|:-----------:|-----------|
| GET | `/components/`, `/components/recent`, `/components/{id}`, `/components/{id}/image`, `/components/{id}/reviews/`, `/components/{id}/reviews/has-reviewed`, `/users/1/public`, `/users/me`, `/users/1/image`, `/users/all`, `/cart/`, `/orders/`, `/orders/{id}`, `/orders/all` |
| POST | `/components/`, `components/{id}/image`, `/components/{id}/reviews/`, `/auth/register`, `/auth/login`, `/auth/logout`, `/users/{id}/image`, `/cart/items/{id}`, `/cart/checkout` |
| PUT | `/components/{id}`, `/components/{id}/image`, `/components/{componentId}/reviews/{reviewId}`, `/users/{id}`, `/users/{id}/image`, `/cart/` |
| DELETE | `/components/{id}`, `/components/{componentId}/reviews/{reviewId}`, `/users/{id}`, `/cart/items/{id}`, `/cart/` |

### ⚙️ Server Architecture

PCMod's server-side architecture separates the different layers: controllers (Green), services (Red), repositories (Blue), and domain (Yellow + White).

* **Controllers:** Receive HTTP requests, call the services, and return the corresponding responses.
* **Services:** Contain the core business logic and functionalities. They communicate with the repositories and perform tasks such as data validation and business operations.
* **Repositories:** Handle data management and provide access to the data stored in the database.
* **Domain:** Represents the entities within PCMod, defining their attributes and methods.

![Server Architecture](/docs/img/architecture/server_architecture.png)

### 🖥️ Client Architecture

PCMod's client-side architecture separates the different layers: routes/pages (Brown), components (Purple), store (Red), services (Blue), hooks (Green), and utilities (Yellow).

* **Routes (`@Route`)**: Represent the application's views and pages. They organize the UI components, subscribe to global state, and orchestrate calls to services, hooks, and utilities.
* **Components (`@Component`)**: Reusable UI building blocks that render specific parts of the interface, handle local user interactions, and connect to the store, services, hooks, or utilities when needed.
* **Store (`@Store`)**: Manages global client-side application state, sharing user and session data across different routes and components.
* **Services (`@Service`)**: Handle API communication with the backend, centralizing HTTP requests through a base `http-service`.
* **Hooks (`@Hook`)**: Encapsulate reusable stateful UI and form logic, bridging views/components with validation and formatting utilities.
* **Utilities (`@Util`)**: Provide pure helper functions for getting data from forms, data formatting, calculations, and form validation.

The following diagram illustrates the structural relationships between the application routes and the UI components they render (as well as nested component dependencies):

![Client Architecture Components-Pages](/docs/img/architecture/client_architecture_components_pages.png)

This diagram shows how each route interacts with the global store, API services, custom hooks, and utility functions:

![Client Architecture Pages-Logic](/docs/img/architecture/client_architecture_pages_logic.png)

Finally, this diagram details the connections between individual UI components and the underlying logic layers (store, services, hooks, and utilities):

![Client Architecture Components-Logic](/docs/img/architecture/client_architecture_components_logic.png)

## ✅ Quality Control

In this project, there is a complete test suite for both the frontend and backend.

### 🖥️ Frontend Tests

#### Frontend Unit Tests

Frontend unit tests are implemented with Vitest. They cover page and component rendering, CRUD operations for components, reviews, and users, as well as cart and order logic, all using mocked frontend services.

#### Frontend Integration Tests

Frontend integration tests are implemented with Vitest. They cover pages, components, and frontend services, all using a real backend server.

#### Frontend System Tests

Frontend system tests are implemented with Selenium and JUnit. They cover pages, components, and frontend services, all using a real backend server and simulating real user interactions.

### ⚙️ Backend Tests

#### Backend Unit Tests

Backend unit tests are implemented with JUnit and Mockito. They cover all service methods, using mocks to simulate server responses.

#### Backend Integration Tests

Backend integration tests are implemented with JUnit and Testcontainers. They cover all service methods using real repositories and a MySQL database running in a Docker container.

#### Backend System Tests

Backend system tests are implemented with JUnit and REST Assured. They cover all REST controller endpoints, using real services with the backend running.

---

A summary of these tests can be found in the table below:

| Test | Quantity | Technologies and tools |
|------|:--------:|------------------------|
| Frontend Unit Tests | 139 | Vitest |
| Frontend Integration Tests | 124 | Vitest |
| Frontend System Tests | 106 | Selenium, JUnit |
| Backend Unit Tests | 129 | JUnit, Mockito |
| Backend Integration Tests | 163 | JUnit, Testcontainers |
| Backend System Tests | 132 | JUnit, REST Assured |

The images below are the results of executing the complete test suite with the coverage reports:

* Frontend Tests:

  ![Frontend Tests Execution and Coverage](/docs/img/testing/frontend_tests_execution_and_coverage.png)

  ![Frontend System Tests Execution](/docs/img/testing/frontend_system_tests_execution.png)

  **Note:** *Frontend system tests are executed from the backend folder.*

* Backend Tests:

  ![Backend Tests Execution](/docs/img/testing/backend_tests_execution.png)

  ![Backend Tests Coverage](/docs/img/testing/backend_tests_coverage.png)

---

### ☁️ SonarCloud Analysis

To execute a quality analysis with SonarCloud, the GitHub Actions workflows generate JaCoCo and a LCOV reports after passing the tests.

The metrics reported by SonarCloud after merging all feature and test branches into main are shown below:

![Sonar Analysis Results](/docs/img/sonar_results.png)

The analysis done has reviewed the quality of:
* Lines of code: 4822 (Java: 2235 | TypeScript: 2587)
* Functions: 433 (Backend: 269 | Frontend: 164)
* Classes: 49
* Files: 92 (Backend: 47 | Frontend: 45)

## 🌐 Deployment

The `Dockerfile` uses a multi-stage build process. First, it builds the frontend using Node.js. Then, it compiles the backend using Maven and Eclipse Temurin 25, copying the frontend build into `/project/src/main/resources/static/`. Finally, it creates the runtime image using Eclipse Temurin 25 JRE, exposing port 443 and running the generated JAR file.

The `docker-compose.yml` file defines two services:
* `web`: Runs the published PCMod Docker image, exposing port 443 and configuring the database connection and application passwords through environment variables. It waits for the database health check before starting.
* `db`: Runs the official MySQL image, configuring the database name and root password through environment variables. It uses the `db_data` volume to persist database data and a health check to ensure MySQL is ready before starting the application.

| Object | Link |
|--------|------|
| Image | [Docker Image](https://hub.docker.com/repository/docker/jaimeeg5/pcmod/general) |
| OCI Artifact | [Docker OCI Artifact](https://hub.docker.com/repository/docker/jaimeeg5/pcmod-compose/general) |

## 🧑‍💻 Development Process

This project is based on an iterative and incremental process, following the Agile Manifesto principles and good practices of Extreme Programming (XP).

### 📝 Issues Management

GitHub Issues and GitHub Projects are used to manage issues, using a Kanban board with three columns: To Do, In Progress, and Done. Issues are classified into "Task", "Feature", and "Documentation". Once a feature and its corresponding tests are completed, the issue can be moved to the Done column.

![Project Kanban Board](/docs/img/kanban_github_projects.png)

### 🗂️ Repository and Version Control System

As a version control system, PCMod uses Git to track and manage changes. The Git repository is hosted on GitHub to take advantage of its features (Github Issues, GitHub Projects, GitHub Actions).

Development follows GitHub Flow strategy, using the branches main and feature/fix:

* `main`: Stable branch, ready for deployment.
* `feature/*`: Branch for new functionalities. It is merged into main once the feature is completed and all tests pass.
* `fix/*`: Branch for bug fixes. It is merged to main once the bug is resolved and all corresponding tests pass.

#### Metrics:

| Element | Metric |
|---------|:--------:|
| Commits | ~140 |
| Branches | 35 |
| Issues | 61 |

### 🔄 Continuous Integration and Continuous Delievry (CI/CD)

In the PCMod repository, three CI/CD workflows are active:

* Basic Workflow: Triggered on every push to a feature or fix branch.

  * Frontend unit tests.
  * Backend unit tests.
  * Sonar Cloud branch analysis.

* Complete Workflow: Triggered when a pull request to main is opened, reopened, or synchronized. It blocks merging into main if any test fails.

  * Backend unit tests.
  * Backend integration tests.
  * Backend system tests.
  * Frontend unit tests.
  * Frontend integration tests.
  * Frontend system tests.
  * Sonar Cloud analysis.

* Build and Publish Docker Image and OCI Artifact: Triggered when a PR is merged into main or a release is published.

  * Determine tag for Docker image and OCI Artifact.
  * Login to Docker Hub.
  * Create and push image to Docker Hub.
  * Push OCI Artifact to Docker Hub.

All the workflows contain the workflow_dispatch trigger, allowing the developer to run them manually without pushing commits, opening a PR, or publishing a release.

Additionally, these testing workflows ignore changes in `.md` files, the `/workflows` directory, the `/docs` directory, the `/docker` directory or `sonar.properties` files.

### 📦 Releases

PCMod releases follows these steps:

1. Ensure all tests pass.
2. Verify that the SonarCloud quality gate passes.
3. On GitHub, navigate to "Releases" and click "Draft a new release"
4. Specify the release title, description, and tag version, and click "Publish release".
5. Update the version of the app in pom.xml, package.json, and docker-compose.yml.

#### 📅 Releases dates:
| Release | Date | Features |
|---------|:----:|----------|
| 0.1 | 10/12/2026 | CRUD components operations <br> CRUD reviews operations <br> CRUD users operations and login <br> Simulated purchase process (cart and orders) <br> Administration dashboard |
| 0.2 | - | - |
| 0.3 | - | - |

## 🌐 Application Execution and Code Edition

This section provides the steps to clone the repository, run the PCMod application and execute the full test suite locally.

### ⬇️ Clone the repository

Requirements:
* Git

You can check if Git is installed by running the following command in a terminal:
```
git --version
```
If the output shows a message like `git version X.XX.X`, Git is installed. 
If not, please download and install it from  [Git Official Installation Site](https://git-scm.com/install/)

Once Git is installed, clone the repository by running the following command in a terminal:

```
git clone https://github.com/codeurjc-students/2026-PCMod.git
```

The application can be run in two different modes: development and production.

### 🧑‍💻  Run in development mode

#### ⚙️ Backend and database

Requirements:

* MySQL Server 8.0+
* Java 25
* Maven 3.9+
* Docker

Verify that Java and Maven are installed by running the following commands in a terminal:
```
java -version
mvn -version
```
If the output shows `java version 25.X.X` for Java and `Apache Maven 3.9.X` for Maven, they are installed. 
If not, please download Java from  [Java Official Site](https://www.oracle.com/java/technologies/javase/jdk25-archive-downloads.html) and Maven from [Maven Official Site](https://maven.apache.org/download.cgi).

To run the database, ensure that Docker Engine is installed and running. You can check this with:
```
docker --version
docker info
```
If the first command returns an error, please download and install Docker from  [Docker Official Site](https://www.docker.com/products/docker-desktop/). If the second command returns an error, make sure the Docker daemon is running.

Once Docker is installed and running, execute:
```
docker run --rm -e MYSQL_ROOT_PASSWORD=password \
-e MYSQL_DATABASE=pcmod -p 3306:3306 -d mysql:8.0
```

Then, open a terminal in the cloned repository's directory and run the following commands to start the backend:
```
cd backend/pcmod
mvn spring-boot:run
```

#### 🖥️ Frontend

Requirements:

* Node.js 24.X.X+
* npm 11.X.X+

You can check if Node.js and npm are installed with:
```
node -v
npm -v
```
If the output displays `v.24.XX.X` for Node.js and `11.XX.X` for npm, they are installed. 
If not, please download both from  [Node + npm Official Site](https://nodejs.org/en/download).

Open a terminal on the cloned repository's directory and execute:
```
cd frontend
npm install
npm run dev
```

Finally, open a browser and navigate to https://localhost:5173/.

#### 🛑 Stop application

To stop running PCMod, terminate the terminal tasks or press `Ctrl + C` in both backend and frontend terminals.

To stop the MySQL Docker container execute in a terminal:
```
docker ps # Locate the CONTAINER ID for MySQL
docker stop <CONTAINER ID>
```

### 🌐 Run in production mode

#### ⚙️ Build and run

Requirements:

* MySQL Server 8.0+
* Java 25
* Maven 3.9+
* Node.js 24.X.X+
* npm 11.X.X+
* Docker

Verify that Java and Maven are installed by running the following commands in a terminal:
```
java -version
mvn -version
```
If the output shows `java version 25.X.X` for Java and `Apache Maven 3.9.X` for Maven, they are installed.
If not, please download Java from  [Java Official Site](https://www.oracle.com/java/technologies/javase/jdk25-archive-downloads.html) and Maven from [Maven Official Site](https://maven.apache.org/download.cgi).

Verify that Node.js and npm are installed with:
```
node -v
npm -v
```
If the output displays `v.24.XX.X` for Node.js and `11.XX.X` for npm, they are installed. 
If not, please download both from  [Node + npm Official Site](https://nodejs.org/en/download).

Open a terminal in the cloned repository's directory and execute the following commands to build the frontend:
```
cd frontend
npm install
npm run build
```
Then, copy the files generated in `/frontend/build/client/` to `/backend/pcmod/src/main/resources/static/`.

To run the database, ensure that Docker Engine is installed and running. You can check this with:
```
docker --version
docker info
```
If the first command returns an error, please download and install Docker from  [Docker Official Site](https://www.docker.com/products/docker-desktop/). If the second command returns an error, make sure the Docker daemon is running.

Once Docker is installed and running, execute:
```
docker run --rm -e MYSQL_ROOT_PASSWORD=password \
-e MYSQL_DATABASE=pcmod -p 3306:3306 -d mysql:8.0
```

Finally, in a terminal on the cloned repository's directory, execute the following commands to run the application:
```
cd backend/pcmod
mvn spring-boot:run
```

Open a browser and navigate to https://localhost:443/.

#### 🛑 Stop application

To stop running PCMod, terminate the terminal task or press `Ctrl + C` in the backend terminal.

To stop the MySQL Docker container execute in a terminal:
```
docker ps # Locate the CONTAINER ID for MySQL
docker stop <CONTAINER ID>
```

### 🛠️ Development tools

#### Code

To view and edit the code, use VS Code: [VS Official Site](https://code.visualstudio.com/Download). 

It is recommended to install "Extension Pack for Java" and "Spring Boot Extension Pack" extensions in VS Code.

If you have already cloned the repository, open the folder where it is saved. 
If not, execute in a terminal:
```
git clone https://github.com/codeurjc-students/2026-PCMod.git
```
The project is organized as follows:

* `/backend/pcmod`: Contains the source files for the REST API (server side). 

* `/frontend`: Contains the source files for the client side.

* `/docker`: Contains the Dockerfile, docker-compose.yml and docker-compose-dev.yml.

* `/docs`: Contains REST API specifications and project documentation.

* `/.github`: Contains GitHub Actions workflows files.

You can navigate and open source files using the file explorer in the left sidebar.

#### REST API

To test and interact with the REST API, download Postman from [Postman Official Site](https://www.postman.com/downloads/) if you haven't already.

First, navigate to the backend directory in your terminal and start the server:
```
cd backend/pcmod
mvn spring-boot:run
```

Then, import the Postman collection included in the repository (File > Import):
[Postman PCMod Collection](/docs/api/postman/PCMod.postman_collection.json)

Select an endpoint from the left sidebar. You can customize request parameters in the "Params" tab. Click the "Send" button in the top right corner to view the server response.

### 🧪 Run Tests

> [!NOTE]
> Before executing tests, execute the following commands in a terminal from the cloned repository's directory to make the Maven wrapper executable:
> ```
> cd backend/pcmod
> chmod +x mvnw
> ```

To run all backend tests:
> [!NOTE]
> Before executing these commands, verify that the Docker daemon is running.
```
# Unit + Integration + System

cd backend/pcmod
./mvnw verify '-Dtest=!es.codeurjcstudents.pcmod.e2e.ui.**'
```

To run all frontend tests:
```
# Unit + Integration

cd frontend
npm install
cd ../backend/pcmod
./mvnw spring-boot:run > /dev/null 2>&1 < /dev/null &          
npx wait-on https-get://localhost:443/api/v1/components/          
cd ../../frontend
npm run test
```
```
# System (requires both frontend and backend to be running)

cd frontend
npm run dev > /dev/null 2>&1 < /dev/null &
cd ../backend/pcmod
./mvnw spring-boot:run > /dev/null 2>&1 < /dev/null &     
npx wait-on http-get://localhost:5173 https-get://localhost:443/api/v1/components/
./mvnw test -Dgroups="client-system"
```

#### Backend Unit Tests

From the root directory of the cloned repository:
```
cd backend/pcmod
./mvnw clean test -Dgroups="server-unit"
```

#### Backend Integration Tests

To run integration tests, ensure Docker Engine is installed and running:
```
docker --version
docker info
```
If the first command returns an error, please download and install Docker from  [Docker Official Site](https://www.docker.com/products/docker-desktop/). If the second command returns an error, make sure the Docker daemon is running.

From the root directory of the cloned repository:
```
cd backend/pcmod
./mvnw clean test -Dgroups="server-integration"
```

#### Backend System Tests

From the root directory of the cloned repository:
```
cd backend/pcmod
./mvnw clean test -Dgroups="server-system"
```

#### Frontend Unit Tests

From the root directory of the cloned repository:
```
cd frontend
npm run test:unit
```

#### Frontend Integration Tests

> [!NOTE]
> The backend must be running before executing integration tests.

First, start the backend:
```
cd backend/pcmod
./mvnw spring-boot:run
```
In a new terminal, run:
```
cd frontend
npm run test:integration
```

#### Frontend System Tests

> [!NOTE]
> The backend and the frontend must be running before executing system tests.

First, start the frontend:
```
cd frontend
npm run dev
```
In a second terminal, start the backend:
```
cd backend/pcmod
./mvnw spring-boot:run
```
In a third terminal, run the system tests:
```
cd backend/pcmod
./mvnw test -Dgroups="client-system"
```