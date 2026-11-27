\# RentAnything



RentAnything is a full-stack peer-to-peer rental web application built with \*\*Java (Spring Boot)\*\*, \*\*MySQL\*\*, and a \*\*HTML/CSS/JavaScript/Bootstrap\*\* frontend. Users can list everyday items for rent, browse available products, book rentals, and manage bookings and incoming requests through an interactive dashboard.



\---



\## Key Features



\- \*\*User Authentication \& Profile Management\*\*

&#x20; - Secure user registration and login using Spring Security (`BCryptPasswordEncoder`).

&#x20; - Client-side session management (`localStorage`) with profile viewing and editing (`profile.html`, `edit-profile.html`).

\- \*\*Product Listing \& Discovery\*\*

&#x20; - Browse available items with category, description, pricing, location, and availability status (`index.html`).

&#x20; - List new products for rent (`add-product.html`).

\- \*\*Rental Booking \& Dashboard\*\*

&#x20; - Book products for specific start and end dates (`book.html`).

&#x20; - Dynamic dashboard (`dashboard.html`) with separate views for:

&#x20;   - \*\*My Rentals\*\* (items rented by the user)

&#x20;   - \*\*My Listed Items\*\* (products listed by the user)

&#x20;   - \*\*Incoming Requests\*\* (booking requests from renters with contact details)



\---



\## Tech Stack



\- \*\*Backend:\*\* Java, Spring Boot, Spring Security, Spring Data JPA (Hibernate), Maven

\- \*\*Database:\*\* MySQL

\- \*\*Frontend:\*\* HTML5, CSS3, JavaScript (Fetch API), Bootstrap



\---



\## Project Structure



```text

rent-anything/

├── src/

│   └── main/

│       ├── java/com/rentanything/

│       │   ├── config/          # Security configuration (BCrypt, endpoint rules)

│       │   ├── controller/      # REST controllers (Auth, Product, Booking)

│       │   ├── dto/             # Data Transfer Objects

│       │   ├── entity/          # JPA entities (User, Product, Booking, Payment)

│       │   ├── repository/      # Spring Data JPA repositories

│       │   ├── service/         # Business logic layer

│       │   └── RentAnythingApplication.java

│       └── resources/

│           ├── static/          # Frontend HTML, CSS, and JS files

│           └── application.properties

├── .gitignore

└── pom.xml

