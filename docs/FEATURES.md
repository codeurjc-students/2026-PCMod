# 💻 Developed features (v0.1)

* **Main page:**

  The main page displays a welcome message and a list of the three most recently published PC components in the shop catalog.

  It allows all users to navigate to the components listing page.

  ![Main Page](/docs/img/UI/MainPage.png)

* **Available components listing:**

  The components listing page displays the PC components catalog, with pagination (10 items per page) and a button to load more components.

  Admin users have access to a button that allows them to add new PC components to the catalog.

  All users can navigate to a component's detail page, while only admins can access the component creation form.

  ![Products Page](/docs/img/UI/ComponentsPage.png)

* **Component detail page:**

  The component detail page displays detailed information about a PC component, along with its reviews.

  If the user is logged in, the page displays an "Add to cart" button if the component is not already in their cart. Otherwise, a message indicates that the component is already in the cart.

  Additionally, if the user has not reviewed the component, a review submission form is displayed. If the user has already submitted a review, buttons to edit or delete it are available instead.

  Admin users have access to buttons that allow them to edit or delete the component.

  The page can be accessed through the "Componentes" link in the header or the "Ver todos los componentes" button on the home page.

  Admin users can also navigate from this page to the component editing form.

  ![Detail Product Page](/docs/img/UI/DetailComponentPage.png)

  **NOTE:** *Review editing form is the same as creation form but with the review data loaded in the form fields.*

* **Component creation / editing form:**

  The component form is used to create new components or update existing ones.

  It can be accessed from the components listing page (creation) or the component detail page (editing) (only admin).

  Upon successful submission with valid data, the user is redirected to the corresponding PC component detail page.

  ![Add / Modify Component Form](/docs/img/UI/ComponentForm.png)

  **NOTE:** *Editing form is the same as creation form but with the component data loaded in the form fields.*

* **Shopping cart page:**

  The shopping cart page displays the products added to the user's cart, including the quantity and price of each item, as well as the total price.

  It provides a button to clear the cart and another to complete the purchase. Completing a purchase creates an order and automatically empties the cart.

  This page is only accessible to registered users and can be accessed through the cart icon in the header.

  ![Cart Page](/docs/img/UI/CartPage.png)
  
* **Order detail page:**

  The order detail page displays information about the selected order, including the customer, order date, delivery address, total price, and purchased PC components.

  It is only accessible to the order owner and admin users.

  It can be accessed from the orders section of the user profile page or from the administration dashboard (admins only).

  ![Order Detail Page](/docs/img/UI/DetailOrderPage.png)

* **Login page:**

  The login page displays a form where users can enter their email address and password to access their accounts.

  It can be accessed through the "Iniciar sesión" button in the header.

  ![LogIn Page](/docs/img/UI/LoginPage.png)

* **Registration page:**

  The registration page displays a form where users can enter their personal information to create a PCMod account.

  It can be accessed through the "Registrarse" button in the header.

  ![Register Page](/docs/img/UI/RegisterPage.png)

* **Administration panel:**

  The administration dashboard displays a list of all purchases and a list of all registered users. Both lists are paginated (10 items per page) and include a button to load more entries.

  Admin users can navigate to the order detail page and edit user accounts (using a modal form) or delete them.

  It can be accessed through the user dropdown menu in the header (admins only).

  ![Admin Page](/docs/img/UI/AdminDashboard.png)

  ![Admin Page Editing User](/docs/img/UI/AdminDashboardEditingUser.png)

* **User profile page:**

  The profile page displays the user's personal information and purchase history.

  Users can edit their personal information, delete their accounts, and navigate to their order detail pages.

  It can be accessed through the user dropdown menu in the header (logged-in users only).

  ![User Profile Page No Editing](/docs/img/UI/ProfilePageNoEditing.png)

  ![User Profile Page Editing](/docs/img/UI/ProfilePageEditing.png)

* **Deletion modal:**

  An example of the confirmation modal displayed when deleting a component, review, or user account.

  ![Deletion Modal](/docs/img/UI/DeleteModal.png)

  **NOTE:** *Deleting users or reviews displays a modal similar to the one shown when deleting a component*

* **User menu:**

  The user dropdown menu allows logged-in users to navigate to their profile page, access the administration dashboard (admins only), and log out.

  It can be accessed by clicking the user avatar in the header (logged-in users only).

  ![Dropdown User Menu](/docs/img/UI/DropdownMenu.png)

* **Error page:**

  The error page displays the HTTP status code and a user-friendly error message, following the application's visual style.

  It also allows users to navigate back to the previous page, when permitted.

  ![Error Page](/docs/img/UI/ErrorPage.png)