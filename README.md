# Appliance store test(Spring Boot)

The purpose of this exercise is to check your knowledge and understanding Spring Boot technology.

Estimated workload of this exercise is **15 hrs**.

## Description

In this exercise, you will implement an "Appliances shop" using Spring Boot.
Your application has to imitate work of an online shop.

Employees should be able to do the following:
1. show every table;
2. add, correct, and delete `Employee`, `Client`, `Appliance`, `Manufacturer`;
3. approve orders.

Clients and employees should be able to do the following:
1. have navigation and provide access for permitted elements front-end;
2. add, correct, and delete orders.

Users must be able to work in two languages(native and English). 

The class diagram of the Domain model is shown in the figure below:
![img.png](img.png)

Your application must implement next layers:
* Repository - work with necessary entities (JPA);
* Service - contains business logic your application;
* Controller - is front end your application. 

### Requirements:
* Use a skeleton application;
* Use H2 database to realisation storage;
* Use annotations to describe DB entities. List of entities:
  * `User`;
  * `Client`;
  * `Employee`;
  * `Manufacturer`;
  * `Appliance`;
  * `Order`;
  * `OrderRow`.
* Use Spring JPA technology;
* Use Spring Security;
* Implement internationalization and localization in controllers;
* Implement validation for the Domain model and controllers.

### Would be nice
* to use logging;
* to implement pagination and sorting in controllers;
* to explore other Spring technologies;
* to write tests for controllers and services.

### Recommendations
* Use `Lombok`
* Implement In-Memory Authentication(Spring Security).
* You have files with initial data, but you can use other data.
  To load initial data, use
  `spring.sql.init.data-locations=classpath:manufacturer.sql, classpath:client.sql, classpath:employee.sql, classpath:appliance.sql`
  in `application.properties`.
* Files with initial data located `resources`. The list of files includes `manufacturer.sql`, `client.sql`, `employee.sql`, `appliance.sql`.
* Additionally, you may to using files to frond-end from `resources\templates\**`, or use yourself front-end.  
* If you do not have enough time to implement all the requirements, you can choose to implement only part of the functionality. For example, you can focus on add, delete, and update for employees and not implement them for clients.

Good luck.
---

## Implementation notes (final project)

### Run
* `mvn spring-boot:run` (or the green Run button in IntelliJ) - starts with the **test** profile:
  in-memory H2, seed data loaded from the SQL scripts, H2 console at `/h2-console`
  (JDBC URL `jdbc:h2:mem:store`, user `sa`, password `password`).
* Production profile: `-Dspring.profiles.active=prod` - file-based H2 in `./data`, logs in `./logs`.
* Tests and coverage: `mvn test` - coverage report in `target/site/jacoco/index.html`.

### Accounts
| Login | Password | Role | Authentication |
|---|---|---|---|
| `admin` | `Admin123!` | ADMIN | in-memory |
| `phobos@gmail.com` (and other employees) | `Employee123!` | EMPLOYEE | database |
| `mercury@gmail.com` (and other clients) | `Client123!` | CLIENT | database |

### Layers and packages
`controller` -> `service` (interfaces) / `service.impl` -> `repository` -> `model`, with
`dto` + `mapper` between web and persistence, plus `config`, `security`, `validation`,
`exception` and `aspect` (AOP logging).
