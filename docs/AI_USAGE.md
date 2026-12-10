# Use of AI in the Development of PCMod

## AI Usage #1 Logo generation for PCMod

* Date: 03/07/2026

* Phase: 1 – Definition of features and user interfaces.

* Objective: Generate logos for the application.

* Tool: Microsoft Copilot.

* Specific Version: Microsoft 365 Copilot.

* Tool Configuration:

  * Model: GPT-5 Chat.
  * Reasoning level: Automatic.
  * Mode: Chat.

* How it was used:

  **Prompt:**
  ```
  Generate logos for an e-commerce platform dedicated to buying and selling PC components. You may take inspiration from websites such as PCComponentes or Coolmod. Provide both an icon and a logo including the application name, PCMod.
  ```

* Tool Extensions: Image generation.

* Context Files Related to AI Usage in the Project: N/A.

* Tools using Repository Files: N/A.

## AI Usage #2 Testing Tools Assistant

* Date: 27/07/2026 and 01/08/2026

* Phase: 2 – Repository, testing and continuous integration.

* Objective: Assist the developer with testing tools and tests implementation.

* Tool: Google Gemini.

* Specific Version: Google Gemini.

* Tool Configuration:

  * Model: 3.6 Flash.
  * Reasoning level: Automatic.
  * Mode: Chat.

* How it was used:

  **Prompt:**
  ```
  I'm developing a Spring Boot (Java) + React (TypeScript) + MySQL project, and I'm implementing the unit, integration and system tests.
  Explain to me what [testing_tool_name] is, how it works, and show me how to integrate this tool into my project and some basic examples.
  ```

* Tool Extensions: N/A.

* Context Files Related to AI Usage in the Project: N/A.

* Tools using Repository Files: N/A.

## AI Usage #3 Test Development Assistant

* Date: 31/08/2026 - 03/12/2026

* Phase: 3 – Version 0.1: Basic functionality and Docker.

* Objective: Assist the developer in identifying issues in tests and implementing testing solutions.

* Tool: GitHub Copilot.

* Specific Version: GitHub Copilot Chat

* Tool Configuration:

  * Model: GPT-5.6 Luna | GPT-6 Luna.
  * Reasoning level: Automatic.
  * Mode: Agent.

* How it was used:

  **Prompt:**
  ```
  Based on [class name], identify the cause of the failure in the test [test name] located in [test class name].
  ```

* Tool Extensions: N/A.

* Context Files Related to AI Usage in the Project: N/A.

* Tools using Repository Files: N/A.

## AI Usage #4 Resolving Concurrent Stock Purchase Issues

* Date: 27/11/2026

* Phase 3 - Version 0.1: Basic functionality and Docker

* Objective: Explore strategies to prevent stock management issues when multiple concurrent purchases attempt to purchase the same product.

* Tool: Google Gemini.

* Specific Version: Google Gemini.

* Tool Configuration:

  * Model: 4 Hydrogen.
  * Reasoning level: Automatic.
  * Mode: Chat.

* How it was used:

  **Prompt:**
  ```
  I'm developing an ecommerce application using Java and Spring Boot, and I need to properly handle product stock management in concurrent purchase scenarios.

  Imagine a product has only 1 unit available in stock, and two different customers add it to their shopping carts. Both proceed to checkout and pass the stock availability check because neither has completed their purchase yet, meaning the stock hasn't been decremented.

  As a result, both customers could potentially complete their purchases, leading to overselling.

  How can I prevent this race condition and ensure that stock is correctly managed when multiple users attempt to purchase the same product simultaneously?

  What would be the best approach to handle this in Spring Boot using JPA/Hibernate and database transactions?
  ```

* Tool Extensions: N/A.

* Context Files Related to AI Usage in the Project: N/A.

* Tools using Repository Files: N/A.

## AI Usage #5 CSS Generation

* Date: 29/08/2026 - 03/12/2026

* Phase: 3 - Version 0.1: Basic functionality and Docker.

* Objective: Generate stylesheets according to the developer's instructions and the project's existing design guidelines.

* Tool: GitHub Copilot.

* Specific Version: GitHub Copilot Chat

* Tool Configuration:

  * Model: GPT-5.6 Luna | GPT-6 Luna.
  * Reasoning level: Automatic.
  * Mode: Agent.

* How it was used:

  **Prompt:**
  ```
  Apply styles to the pages and components added since the last commit, following the style, colors, and fonts defined at the beginning of the CSS file.
  ```

* Tool Extensions: N/A.

* Context Files Related to AI Usage in the Project: N/A.

* Tools using Repository Files: N/A.

## AI Usage #6 Code Documentatios Generation

* Date: 07/12/2026

* Phase: 3 - Version 0.1: Basic functionality and Docker.

* Objective: Assist the developer in documenting Java and TypeScript files.

* Tool: GitHub Copilot.

* Specific Version: GitHub Copilot Inline Suggestions.

* Tool Configuration:

  * Model: Default

* How it was used:

  Inline suggestions were used to assist with writing code documentation while the developer manually documented the files.

* Tool Extensions: N/A.

* Context Files Related to AI Usage in the Project: N/A.

* Tools using Repository Files: N/A.