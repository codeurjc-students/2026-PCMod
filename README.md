# 🖥️2026 - PCMod: A Web Application for managing an e-commerce platform for PC components

![Logo PCMod](/docs/img/Full_Logo.png)

## 🖥️ Introduction

PCMod is a web-based application designed for buying or selling PC components online.

Its primary functionality is to facilitate the purchase and sale of computer hardware, including CPUs, GPUs, RAM modules, and other components. Additionally, the platform allows users to submit reviews for the products. The application provides a searchable and filterable product catalog, detailed product pages, secure payment processing, an AI-powered chatbot that acts as a virtual assistant, automated email notifications for user registration and purchase confirmation, and the generation of PDF invoices for completed transactions.

The functionalities available within the application depend on the user's assigned role, with each role having access to a specific set of features.

⚠️ **NOTE:** *At this stage, the basic functionalities have been developed and are operational. The intermediate and advanced functionalities have not yet been developed.*

## <img src="./docs/img/favicon.ico" width=30 height=30 style="vertical-align: middle"> PCMod v0.1

In version 0.1 of PCMod, the following features have been developed:

* CRUD operations for PC components.
* CRUD operations for reviews.
* CRUD operations for user accounts and authentication.
* A simulated purchase process, including add-to-cart, delete-from-cart, clear-cart, and update-cart operations (payment processing is not yet implemented).
* A detailed purchase page.
* An admin dashboard, including a list of purchases and a list of users.

All these functionalities have been implemented with appropriate access control and security rules.

Demo video: [PCMod v0.1](https://youtu.be/UyvqKyt-4-k)

## 📐 UI and Wireframes (v0.1)

* **Main page:**

  ![Main Page](/docs/img/UI/MainPage.png)

* **Available components listing:**

  ![Products Page](/docs/img/UI/ComponentsPage.png)

* **Component detail page:**

  ![Detail Product Page](/docs/img/UI/DetailComponentPage.png)

  **NOTE:** *Review editing form is the same as creation form but with the review data loaded in the form fields.*

* **Component creation / editing form:**

  ![Add / Modify Component Form](/docs/img/UI/ComponentForm.png)

  **NOTE:** *Editing form is the same as creation form but with the component data loaded in the form fields.*

* **Shopping cart page:**

  ![Cart Page](/docs/img/UI/CartPage.png)
  
* **Order detail page:**

  ![Order Detail Page](/docs/img/UI/DetailOrderPage.png)

* **Login page:**

  ![LogIn Page](/docs/img/UI/LoginPage.png)

* **Registration page:**

  ![Register Page](/docs/img/UI/RegisterPage.png)

* **Administration panel:**

  ![Admin Page](/docs/img/UI/AdminDashboard.png)

  ![Admin Page Editing User](/docs/img/UI/AdminDashboardEditingUser.png)

* **User profile page:**

  ![User Profile Page No Editing](/docs/img/UI/ProfilePageNoEditing.png)

  ![User Profile Page Editing](/docs/img/UI/ProfilePageEditing.png)

* **Deletion modal:**

  ![Deletion Modal](/docs/img/UI/DeleteModal.png)

  **NOTE:** *Deleting users or reviews displays a modal similar to the one shown when deleting a component*

* **User menu:**

  ![Dropdown User Menu](/docs/img/UI/DropdownMenu.png)

* **AI chatbot prototype:**

  ![Wireframe AI Chatbot](/docs/img/wireframes/wireframe-chatbot-AI.png)

* **Error page:**

  ![Error Page](/docs/img/UI/ErrorPage.png)

## <img src="./docs/img/favicon.ico" width=30 height=30 style="vertical-align: middle"> PCMod v0.2 (Planned Features)

The following features are planned for version 0.2 of PCMod:

* Email notifications: Sending emails upon user registration and successful purchase.
* PDF invoice generation: Generating PDF invoices and sending them to customers via email.
* Advanced search and filtering: Enhanced search and filtering capabilities for the PC components catalog.
* Admin dashboard – Numerical statistics: Displaying statistics and key metrics in the admin dashboard.
* Admin dashboard – Graphical statistics: Visualizing statistics and key metrics through charts and graphs.

## 📄 Documentation of the project

* [Objectives](/docs/OBJECTIVES.md): Functional and technical objectives of the project.
* [Methodology](/docs/METHODOLOGY.md): Development methodology, phases and planned delivery scheduled. 
* [Initial Features](/docs/INITIAL-FEATURES.md): Feature classification by complexity (basic, intermediate, and advanced) and availability across user roles.
* [Features](/docs/FEATURES.md): Developed features shown in the demo video, with screenshots and description.
* [Detailed Features](/docs/DETAILED-FEATURES.md): Features classification by developed or pending, and descriptions.
* [Development Guide](/docs/DEVELOPMENT-GUIDE.md): Architecture, technology stack, development tools, quality assurance, deployment, development workflow, CI/CD, testing, and application execution.
* [Analysis](/docs/ANALYSIS.md): Pages and navigation, entities, user permissions and ownership, images and charts, additional technologies, and advanced query.
* [Application Execution](/docs/APPLICATION-EXECUTION.md): Steps to execute the application without clonning the repository.
* [Project Tracking](/docs/PROJECT-TRACKING.md): Links to Medium blog and GitHub Project.
* [Authors](/docs/AUTHORS.md): Thesis author and supervisor information.

## 🤖 Use of AI Tools

The following section outlines the AI tools used during the different stages of the development of this Bachelor's Thesis:

| Phase | Tools | Goals |
|-------|-------|-------|
| 1 - Definition of features and user interfaces | Microsoft Copilot | #1 Logo generation for PCMod |
| 2 - Repository, testing and continuous integration| Google Gemini | #2 Testing tools assistant |
| 3 - Version 0.1: Basic functionality and Docker| Google Gemini & GitHub Copilot | #3 Test Development Assistant <br>#4 Resolving Concurrent Stock Purchase Issues <br> #5 CSS generation <br> #6 Code Documentation Generation |
| 4 - Version 0.2: Intermediate functionality | - | - |
| 5 - Version 1.0: Advanced functionality | - | - |
| 6 - Thesis report | - | - |
| 7 - Thesis defense | - | - |

Detailed information regarding the use of these tools can be found in [AI_USAGE.md](/docs/AI_USAGE.md).
