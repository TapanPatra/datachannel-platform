# Java Concepts – Reference Notes

Junior engineer reference notes. Each topic has: short description, key points, Java example (with explanation) and reference links.

## Table of Contents

1. [Environment Setup](#1-environment-setup)
2. [Core Java](#2-core-java)
3. [Spring and Spring Boot](#3-spring-and-spring-boot)
4. [MySQL and SQL](#4-mysql-and-sql)
5. [JUnit 5 and Mockito](#5-junit-5-and-mockito)
6. [Git and GitHub](#6-git-and-github)
7. [Docker](#7-docker)
8. [Microsoft Azure](#8-microsoft-azure)
9. [CI/CD](#9-cicd)
10. [Apache Kafka](#10-apache-kafka)
11. [REST API Basics](#11-rest-api-basics)
12. [Java Project Stage 1](#12-java-project-stage-1)
13. [Postman](#13-postman)

---

## 1. Environment Setup

| Tool | Purpose |
|------|---------|
| Java JDK | Write, compile and run Java programs (`javac`, `java`) |
| Apache Maven | Dependency management, build, run tests |
| Git | Version control, push projects to GitHub |
| Eclipse IDE | Write, debug and run code |
| JUnit 5 | Automated unit tests |

### Step-by-step setup

1. Install JDK (17 or 21 LTS). Set `JAVA_HOME` to the JDK folder and add `%JAVA_HOME%\bin` to `PATH`.
2. Verify: `java -version` and `javac -version`.
3. Install Maven. Add `bin` folder to `PATH`. Verify: `mvn -version`.
4. Install Git. Verify: `git --version`.
5. Install Eclipse IDE for Java Developers (Eclipse already bundles m2e Maven plugin).
6. Configure JDK in Eclipse: *Window > Preferences > Java > Installed JREs*.

### Create Maven project in Eclipse

1. *File > New > Maven Project*.
2. Select *Create a simple project* > Next.
3. Enter `Group Id` (e.g. `com.example`), `Artifact Id` (e.g. `demo-app`), packaging `jar`.
4. Finish. Standard layout:

```
demo-app/
 ├─ pom.xml
 ├─ src/main/java        (application code)
 ├─ src/main/resources   (config files)
 └─ src/test/java        (tests)
```

Minimal `pom.xml` with Java 17 and JUnit 5:

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0">
  <modelVersion>4.0.0</modelVersion>
  <groupId>com.example</groupId>
  <artifactId>demo-app</artifactId>
  <version>1.0.0</version>

  <properties>
    <maven.compiler.source>17</maven.compiler.source>
    <maven.compiler.target>17</maven.compiler.target>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
  </properties>

  <dependencies>
    <dependency>
      <groupId>org.junit.jupiter</groupId>
      <artifactId>junit-jupiter</artifactId>
      <version>5.10.2</version>
      <scope>test</scope>
    </dependency>
  </dependencies>

  <build>
    <plugins>
      <plugin>
        <artifactId>maven-surefire-plugin</artifactId>
        <version>3.2.5</version>
      </plugin>
    </plugins>
  </build>
</project>
```

Common Maven commands: `mvn clean`, `mvn compile`, `mvn test`, `mvn package`, `mvn clean install`.

References:
- JDK: https://adoptium.net/
- Maven: https://maven.apache.org/guides/getting-started/
- Eclipse: https://www.eclipse.org/downloads/
- JUnit 5: https://junit.org/junit5/docs/current/user-guide/

---

## 2. Core Java

### 2.1 OOP (Object-Oriented Programming)

Four pillars:
- **Encapsulation** – hide data, expose through methods.
- **Inheritance** – child class reuses parent class (`extends`).
- **Polymorphism** – same method, different behaviour (overloading / overriding).
- **Abstraction** – expose what, hide how (`abstract class`, `interface`).

```java
interface Shape {                       // abstraction
    double area();
}

class Circle implements Shape {
    private final double radius;        // encapsulation
    Circle(double radius) { this.radius = radius; }
    public double area() { return Math.PI * radius * radius; }
}

class Rectangle implements Shape {
    private final double w, h;
    Rectangle(double w, double h) { this.w = w; this.h = h; }
    public double area() { return w * h; }
}

public class OopDemo {
    public static void main(String[] args) {
        Shape[] shapes = { new Circle(2), new Rectangle(3, 4) };
        for (Shape s : shapes) {                       // polymorphism
            System.out.println(s.area());
        }
    }
}
```

Explanation: `Shape` is the contract. Each class provides its own `area()`. The loop calls `area()` without caring about the concrete type.

Reference: https://docs.oracle.com/javase/tutorial/java/concepts/

### 2.2 Classes, Objects, Methods, Interfaces

- **Class** – blueprint. **Object** – instance created with `new`.
- **Method** – behaviour. **Interface** – contract with method signatures (a class can implement many).

```java
public class Student {
    String name;
    int age;

    void introduce() {
        System.out.println("Hi, I am " + name + ", age " + age);
    }

    public static void main(String[] args) {
        Student s = new Student();   // object
        s.name = "Asha";
        s.age = 21;
        s.introduce();
    }
}
```

### 2.3 Encapsulation

Make fields `private`, expose via getters/setters with validation.

```java
public class BankAccount {
    private double balance;

    public double getBalance() { return balance; }

    public void deposit(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Amount must be positive");
        balance += amount;
    }
}
```

Explanation: outside code cannot set `balance` to an invalid value directly.

### 2.4 Constructors

Special method with the class name, no return type; runs when an object is created. Can be overloaded. `this(...)` calls another constructor.

```java
public class Employee {
    private final String name;
    private final double salary;

    public Employee() { this("Unknown", 0); }          // default values

    public Employee(String name, double salary) {
        this.name = name;
        this.salary = salary;
    }

    public static void main(String[] args) {
        Employee e = new Employee("Ravi", 50000);
        System.out.println(e.name + " " + e.salary);
    }
}
```

### 2.5 Enum

Fixed set of constants. Can have fields, constructors and methods. Safer than `int`/`String` constants.

```java
public enum OrderStatus {
    NEW("Order created"), PAID("Payment done"), SHIPPED("On the way");

    private final String description;
    OrderStatus(String description) { this.description = description; }
    public String getDescription() { return description; }
}

class EnumDemo {
    public static void main(String[] args) {
        OrderStatus s = OrderStatus.PAID;
        System.out.println(s + " - " + s.getDescription());
        for (OrderStatus o : OrderStatus.values()) System.out.println(o);
        switch (s) {
            case NEW -> System.out.println("Start");
            case PAID -> System.out.println("Pack it");
            case SHIPPED -> System.out.println("Track it");
        }
    }
}
```

### 2.6 Collections Framework (List, Set, Map, Queue)

| Interface | Implementations | Notes |
|-----------|-----------------|-------|
| `List` | `ArrayList`, `LinkedList` | Ordered, allows duplicates |
| `Set` | `HashSet`, `LinkedHashSet`, `TreeSet` | No duplicates |
| `Map` | `HashMap`, `LinkedHashMap`, `TreeMap` | Key-value pairs, unique keys |
| `Queue` | `LinkedList`, `ArrayDeque`, `PriorityQueue` | FIFO processing |

```java
import java.util.*;

public class CollectionsDemo {
    public static void main(String[] args) {
        List<String> names = new ArrayList<>(List.of("Ann", "Bob", "Ann"));
        names.add("Cid");
        System.out.println(names);                 // [Ann, Bob, Ann, Cid]

        Queue<String> queue = new LinkedList<>();
        queue.offer("job1");
        queue.offer("job2");
        System.out.println(queue.poll());          // job1 (FIFO)
    }
}
```

Reference: https://docs.oracle.com/javase/tutorial/collections/

#### HashMap

Stores key-value pairs using hashing; average O(1) get/put; allows one `null` key; not thread-safe; no order guarantee.

```java
import java.util.HashMap;
import java.util.Map;

public class HashMapDemo {
    public static void main(String[] args) {
        Map<String, Integer> marks = new HashMap<>();
        marks.put("Math", 90);
        marks.put("Science", 85);
        marks.put("Math", 95);                    // replaces old value

        System.out.println(marks.get("Math"));    // 95
        System.out.println(marks.getOrDefault("Art", 0)); // 0
        System.out.println(marks.containsKey("Science")); // true

        for (Map.Entry<String, Integer> e : marks.entrySet()) {
            System.out.println(e.getKey() + " = " + e.getValue());
        }
        marks.remove("Science");
    }
}
```

Note: keys used in a `HashMap` must correctly implement `equals()` and `hashCode()`.

#### HashSet

Stores unique elements (backed by a `HashMap`); no order guarantee.

```java
import java.util.HashSet;
import java.util.Set;

public class HashSetDemo {
    public static void main(String[] args) {
        Set<String> cities = new HashSet<>();
        cities.add("Pune");
        cities.add("Delhi");
        boolean added = cities.add("Pune");       // false - duplicate ignored
        System.out.println(added + " " + cities.size());   // false 2
        System.out.println(cities.contains("Delhi"));      // true
    }
}
```

### 2.7 Exception Handling

Handles runtime problems (API failures, bad input, DB errors) without crashing the app.

- **Checked** exceptions (`IOException`) – must be caught or declared.
- **Unchecked** (`RuntimeException`, e.g. `NullPointerException`) – optional handling.
- Keywords: `try`, `catch`, `finally`, `throw`, `throws`.
- Use `try-with-resources` for auto-closing resources.

```java
// Custom exception for application failure
class ResourceNotFoundException extends RuntimeException {
    ResourceNotFoundException(String message) { super(message); }
}

public class ExceptionDemo {
    static String findUser(int id) {
        if (id != 1) throw new ResourceNotFoundException("User not found: " + id);
        return "Alice";
    }

    public static void main(String[] args) {
        try {
            System.out.println(findUser(2));
        } catch (ResourceNotFoundException e) {
            System.out.println("Handled: " + e.getMessage());
        } finally {
            System.out.println("Always runs");
        }

        // try-with-resources
        try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader("data.txt"))) {
            System.out.println(br.readLine());
        } catch (java.io.IOException e) {
            System.out.println("API/file failure: " + e.getMessage());
        }
    }
}
```

Reference: https://docs.oracle.com/javase/tutorial/essential/exceptions/

### 2.8 Java Streams

Process collections in a declarative pipeline: **source -> intermediate ops (`filter`, `map`, `sorted`) -> terminal op (`collect`, `forEach`, `count`)**. Streams do not modify the source.

```java
import java.util.*;
import java.util.stream.Collectors;

record Employee(String name, String dept, double salary) {}

public class StreamDemo {
    public static void main(String[] args) {
        List<Employee> list = List.of(
            new Employee("Ann", "IT", 70000),
            new Employee("Bob", "HR", 50000),
            new Employee("Cid", "IT", 90000));

        // filter + map + collect
        List<String> itNames = list.stream()
            .filter(e -> e.dept().equals("IT"))
            .map(Employee::name)
            .collect(Collectors.toList());
        System.out.println(itNames);               // [Ann, Cid]

        // average
        double avg = list.stream().mapToDouble(Employee::salary).average().orElse(0);
        System.out.println(avg);

        // group by department
        Map<String, List<Employee>> byDept =
            list.stream().collect(Collectors.groupingBy(Employee::dept));
        System.out.println(byDept.keySet());
    }
}
```

Reference: https://docs.oracle.com/javase/tutorial/collections/streams/

### 2.9 Optional

Container that may or may not hold a value; avoids `NullPointerException`. Use for return types, not fields/parameters.

```java
import java.util.Optional;

public class OptionalDemo {
    static Optional<String> findEmail(int userId) {
        return userId == 1 ? Optional.of("a@x.com") : Optional.empty();
    }

    public static void main(String[] args) {
        System.out.println(findEmail(1).orElse("no-email"));          // a@x.com
        System.out.println(findEmail(2).orElse("no-email"));          // no-email
        findEmail(1).ifPresent(e -> System.out.println("Found " + e));
        String upper = findEmail(1).map(String::toUpperCase).orElseThrow();
        System.out.println(upper);
    }
}
```

### 2.10 Record (Java 16+)

Immutable data carrier. Compiler generates constructor, getters (`name()`), `equals`, `hashCode`, `toString`. Good for DTOs.

```java
public record Product(int id, String name, double price) {
    public Product {                                  // compact constructor - validation
        if (price < 0) throw new IllegalArgumentException("price < 0");
    }
}

class RecordDemo {
    public static void main(String[] args) {
        Product p = new Product(1, "Pen", 10.5);
        System.out.println(p.name());   // Pen
        System.out.println(p);          // Product[id=1, name=Pen, price=10.5]
    }
}
```

### 2.11 Dependency Injection (DI) and IoC Container

- **IoC (Inversion of Control)** – object creation and wiring is handled by a framework instead of the class itself.
- **DI** – the dependencies are supplied (injected) from outside, typically through the constructor.
- **IoC Container** – (Spring `ApplicationContext`) creates, wires and manages beans.
- Benefits: loose coupling, easy testing (inject mocks).

Without a framework (manual DI):

```java
interface MessageService { void send(String msg); }

class EmailService implements MessageService {
    public void send(String msg) { System.out.println("Email: " + msg); }
}

class NotificationManager {
    private final MessageService service;               // depends on abstraction

    NotificationManager(MessageService service) {       // constructor injection
        this.service = service;
    }
    void notifyUser(String m) { service.send(m); }
}

public class DiDemo {
    public static void main(String[] args) {
        MessageService svc = new EmailService();        // wiring done outside
        new NotificationManager(svc).notifyUser("Hello");
    }
}
```

With Spring (container does the wiring):

```java
@Service
class EmailService implements MessageService { /* ... */ }

@Service
class NotificationManager {
    private final MessageService service;
    NotificationManager(MessageService service) { this.service = service; } // injected by Spring
}
```

Reference: https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html

### 2.12 DTO (Data Transfer Object)

Simple object used to carry data between layers/systems (request and response models). Prevents exposing internal entities directly.

```java
// Request DTO
public record CreateUserRequest(String name, String email) {}

// Response DTO
public record UserResponse(Long id, String name) {}

// Entity (internal)
class User {
    Long id; String name; String email; String passwordHash;
}

// Mapping entity -> DTO (password hash is never exposed)
class UserMapper {
    static UserResponse toResponse(User u) { return new UserResponse(u.id, u.name); }
}
```

### 2.13 JSON Serialization / Deserialization

- **Serialization**: Java object -> JSON string.
- **Deserialization**: JSON string -> Java object.
- Common library: Jackson (`com.fasterxml.jackson.core:jackson-databind`), included in Spring Boot.

```xml
<dependency>
  <groupId>com.fasterxml.jackson.core</groupId>
  <artifactId>jackson-databind</artifactId>
  <version>2.17.0</version>
</dependency>
```

```java
import com.fasterxml.jackson.databind.ObjectMapper;

public class JsonDemo {
    public static class Person {
        public String name;
        public int age;
        public Person() {}                                   // needed for deserialization
        public Person(String name, int age) { this.name = name; this.age = age; }
    }

    public static void main(String[] args) throws Exception {
        ObjectMapper mapper = new ObjectMapper();

        // Serialization: object -> JSON
        String json = mapper.writeValueAsString(new Person("Asha", 25));
        System.out.println(json);                            // {"name":"Asha","age":25}

        // Deserialization: JSON -> object
        Person p = mapper.readValue("{\"name\":\"Ravi\",\"age\":30}", Person.class);
        System.out.println(p.name + " " + p.age);
    }
}
```

Reference: https://github.com/FasterXML/jackson-docs

---

## 3. Spring and Spring Boot

### 3.1 What is Spring Boot / Create a Spring Boot project

Spring Boot is an opinionated layer over Spring Framework: auto-configuration, starter dependencies, embedded server, no XML config.

Create project:
1. Go to https://start.spring.io.
2. Choose Maven, Java 17+, latest stable Spring Boot.
3. Add dependencies: *Spring Web, Spring Data JPA, MySQL Driver, Spring Security, Validation*.
4. Generate, unzip, import in Eclipse (*Import > Existing Maven Projects*).

```java
@SpringBootApplication
public class DemoApplication {
    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }
}
```

`@SpringBootApplication` = `@Configuration` + `@EnableAutoConfiguration` + `@ComponentScan`.

Run: `mvn spring-boot:run` (default port `8080`).

Reference: https://spring.io/projects/spring-boot

### 3.2 Embedded Tomcat (HTTP server)

Spring Boot Web starter bundles Tomcat. The app runs as a plain `java -jar app.jar`; no separate server install. Change port in `application.properties`:

```properties
server.port=8081
```

### 3.3 What is a Controller in MVC?

MVC = **Model** (data), **View** (UI/response), **Controller** (handles requests). In Spring, a controller receives HTTP requests, calls services and returns a response.

```java
@Controller                         // returns a view name (e.g. HTML template)
public class HomeController {
    @GetMapping("/home")
    public String home(Model model) {
        model.addAttribute("msg", "Welcome");
        return "home";              // home.html
    }
}
```

`@RestController` = `@Controller` + `@ResponseBody` (returns JSON directly).

### 3.4 Spring Beans (Service and Repository objects)

A **bean** is an object managed by the Spring IoC container. Stereotype annotations:

| Annotation | Layer |
|------------|-------|
| `@Component` | Generic bean |
| `@Controller` / `@RestController` | Web layer |
| `@Service` | Business logic |
| `@Repository` | Data access |
| `@Bean` (in `@Configuration`) | Manually defined bean |

```java
@Repository
class UserRepo { String find(int id) { return "Alice"; } }

@Service
class UserService {
    private final UserRepo repo;
    UserService(UserRepo repo) { this.repo = repo; }       // constructor injection
    String getUser(int id) { return repo.find(id); }
}
```

### 3.5 Controllers, Services and Repositories (layered architecture)

```
Client -> Controller -> Service -> Repository -> Database
          (HTTP)        (logic)    (data access)
```

- Controller: no business logic, only request/response handling.
- Service: business rules, transactions.
- Repository: DB access only.

### 3.6 Spring Web and REST – Build first REST API

```java
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService service;
    public UserController(UserService service) { this.service = service; }

    @GetMapping("/{id}")                                  // GET /api/users/1
    public UserResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @GetMapping                                           // GET /api/users?name=ann
    public List<UserResponse> search(@RequestParam(required = false) String name) {
        return service.search(name);
    }

    @PostMapping                                          // POST /api/users
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Valid @RequestBody CreateUserRequest req) {
        return service.create(req);
    }

    @PutMapping("/{id}")
    public UserResponse update(@PathVariable Long id, @RequestBody CreateUserRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
}
```

Global exception handling:

```java
@RestControllerAdvice
class GlobalExceptionHandler {
    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    Map<String, String> notFound(ResourceNotFoundException e) {
        return Map.of("error", e.getMessage());
    }
}
```

Reference: https://spring.io/guides/gs/rest-service

### 3.7 Spring Data JPA and Hibernate

- **JPA (Jakarta Persistence API)** – specification for mapping Java objects to relational tables (ORM).
- **Hibernate** – most popular JPA implementation (does the actual SQL generation).
- **Spring Data JPA** – abstraction on top of JPA; you write interfaces, Spring generates the implementation.
- **JDBC** – low-level API for DB connectivity (JPA/Hibernate use it internally).

#### Configure for MySQL

Dependencies: `spring-boot-starter-data-jpa`, `mysql-connector-j`.

`application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/demo_db
spring.datasource.username=root
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
```

Note: do not commit real passwords; use environment variables.

#### Create entities (convert Java classes into JPA entities)

```java
import jakarta.persistence.*;
import java.util.*;

@Entity
@Table(name = "customers")
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL)   // relationship
    private List<Order> orders = new ArrayList<>();

    // getters and setters
}

@Entity
@Table(name = "orders")
class Order {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private double amount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;
}
```

Relationship annotations: `@OneToOne`, `@OneToMany`, `@ManyToOne`, `@ManyToMany`.

#### Repository and CRUD

```java
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    List<Customer> findByNameContaining(String name);          // derived query
    Optional<Customer> findByEmail(String email);

    @Query("select c from Customer c where c.name = :name")   // JPQL
    List<Customer> searchByName(@Param("name") String name);
}
```

```java
@Service
public class CustomerService {
    private final CustomerRepository repo;
    public CustomerService(CustomerRepository repo) { this.repo = repo; }

    public Customer create(Customer c)        { return repo.save(c); }          // Create
    public Customer get(Long id)              { return repo.findById(id)
                                                   .orElseThrow(() -> new ResourceNotFoundException("Not found")); } // Read
    public List<Customer> all()               { return repo.findAll(); }
    public Customer update(Long id, Customer in) {                               // Update
        Customer c = get(id);
        c.setName(in.getName());
        return repo.save(c);
    }
    public void delete(Long id)               { repo.deleteById(id); }          // Delete
}
```

#### Pagination and sorting

```java
public Page<Customer> list(int page, int size) {
    Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
    return repo.findAll(pageable);
}
// Controller: GET /api/customers?page=0&size=10
```

`Page` gives `getContent()`, `getTotalElements()`, `getTotalPages()`.

References:
- https://spring.io/projects/spring-data-jpa
- https://hibernate.org/orm/documentation/
- https://spring.io/guides/gs/accessing-data-mysql

### 3.5 Spring Security – Authentication, Authorization, JWT

- **Authentication** – who are you? (login with username/password)
- **Authorization** – what can you do? (roles/permissions, e.g. `ADMIN`, `USER`)
- **JWT (JSON Web Token)** – signed token `header.payload.signature` returned after login; client sends it in `Authorization: Bearer <token>` header; server stays stateless.

Flow:

```
1. POST /auth/login (user, password)
2. Server validates -> creates JWT -> returns it
3. Client calls APIs with  Authorization: Bearer <JWT>
4. Filter validates token -> sets authentication -> controller runs
```

Dependency: `spring-boot-starter-security` (+ `io.jsonwebtoken:jjwt-api`, `jjwt-impl`, `jjwt-jackson`).

Security configuration (Spring Security 6):

```java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http, JwtAuthFilter jwtFilter) throws Exception {
        http.csrf(csrf -> csrf.disable())                         // stateless API
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(a -> a
                .requestMatchers("/auth/**").permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
}
```

JWT creation (jjwt 0.12 style):

```java
@Component
public class JwtUtil {
    private final SecretKey key = Keys.hmacShaKeyFor(
        System.getenv("JWT_SECRET").getBytes(StandardCharsets.UTF_8)); // min 32 bytes

    public String generate(String username, String role) {
        return Jwts.builder()
            .subject(username)
            .claim("role", role)
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + 3600_000))  // 1 hour
            .signWith(key)
            .compact();
    }

    public String extractUsername(String token) {
        return Jwts.parser().verifyWith(key).build()
            .parseSignedClaims(token).getPayload().getSubject();
    }
}
```

Best practices: hash passwords with BCrypt, keep secrets out of source code, short token expiry, always use HTTPS.

References:
- https://docs.spring.io/spring-security/reference/
- https://jwt.io/introduction

---

## 4. MySQL and SQL

SQL = language for querying relational databases.

```sql
-- Create tables
CREATE TABLE customers (
  id   BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL
);
CREATE TABLE orders (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  amount      DECIMAL(10,2),
  customer_id BIGINT,
  FOREIGN KEY (customer_id) REFERENCES customers(id)
);

-- CRUD
INSERT INTO customers (name) VALUES ('Asha');
SELECT * FROM customers WHERE name LIKE 'A%' ORDER BY name LIMIT 10;
UPDATE customers SET name = 'Asha K' WHERE id = 1;
DELETE FROM customers WHERE id = 1;

-- Joins
SELECT c.name, o.amount
FROM customers c
INNER JOIN orders o ON o.customer_id = c.id;        -- only matching rows

SELECT c.name, o.amount
FROM customers c
LEFT JOIN orders o ON o.customer_id = c.id;         -- all customers, even with no orders

-- Aggregation
SELECT c.name, SUM(o.amount) AS total
FROM customers c JOIN orders o ON o.customer_id = c.id
GROUP BY c.name HAVING SUM(o.amount) > 1000;
```

Join types: `INNER`, `LEFT`, `RIGHT`, `FULL` (not native in MySQL; use `UNION`).

### JDBC example (database connectivity)

```java
import java.sql.*;

public class JdbcDemo {
    public static void main(String[] args) throws SQLException {
        String url = "jdbc:mysql://localhost:3306/demo_db";
        try (Connection con = DriverManager.getConnection(url, "root", System.getenv("DB_PASSWORD"));
             PreparedStatement ps = con.prepareStatement("SELECT id, name FROM customers WHERE name = ?")) {
            ps.setString(1, "Asha");                      // parameter binding prevents SQL injection
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    System.out.println(rs.getLong("id") + " " + rs.getString("name"));
                }
            }
        }
    }
}
```

Always use `PreparedStatement` instead of string concatenation (SQL injection).

### Run Spring Boot with MySQL (quick start using Docker)

```bash
docker run --name mysql-demo -e MYSQL_ROOT_PASSWORD=secret -e MYSQL_DATABASE=demo_db -p 3306:3306 -d mysql:8
```

References:
- https://dev.mysql.com/doc/refman/8.0/en/
- https://www.w3schools.com/sql/

---

## 5. JUnit 5 and Mockito

- **JUnit 5** – testing framework (`@Test`, assertions).
- **Mockito** – creates mock objects to isolate the class under test.

Dependencies: `junit-jupiter`, `mockito-core`, `mockito-junit-jupiter` (all included in `spring-boot-starter-test`).

Class under test:

```java
public class Calculator {
    public int add(int a, int b) { return a + b; }
    public int divide(int a, int b) { return a / b; }
}
```

Basic unit test:

```java
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class CalculatorTest {
    private Calculator calc;

    @BeforeEach
    void setUp() { calc = new Calculator(); }          // runs before each test

    @Test
    @DisplayName("add returns sum")
    void addShouldReturnSum() {
        assertEquals(5, calc.add(2, 3));
    }

    @Test
    void divideByZeroShouldThrow() {
        assertThrows(ArithmeticException.class, () -> calc.divide(1, 0));
    }
}
```

Common annotations: `@Test`, `@BeforeEach`, `@AfterEach`, `@BeforeAll`, `@AfterAll`, `@Disabled`, `@ParameterizedTest`.
Common assertions: `assertEquals`, `assertTrue`, `assertNotNull`, `assertThrows`.

Mockito test (service with mocked repository):

```java
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    CustomerRepository repo;

    @InjectMocks
    CustomerService service;

    @Test
    void getShouldReturnCustomer() {
        Customer c = new Customer();
        c.setName("Asha");
        when(repo.findById(1L)).thenReturn(Optional.of(c));   // stub

        Customer result = service.get(1L);

        assertEquals("Asha", result.getName());
        verify(repo, times(1)).findById(1L);                  // verify interaction
    }

    @Test
    void getShouldThrowWhenMissing() {
        when(repo.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.get(99L));
    }
}
```

Run: `mvn test`.

References:
- https://junit.org/junit5/docs/current/user-guide/
- https://site.mockito.org/

---

## 6. Git and GitHub

- **Git** – distributed version control system (local).
- **GitHub** – cloud hosting for Git repositories (collaboration, pull requests, Actions).

### Git workflow

```
Working Directory --git add--> Staging Area --git commit--> Local Repo --git push--> GitHub (remote)
                                                          <--git pull/fetch--
```

### Create `.gitignore` in Eclipse / project

Create a file named `.gitignore` in the project root (Eclipse: *New > File*):

```gitignore
# Build output
target/
bin/
*.class

# Eclipse
.classpath
.project
.settings/

# IDE / OS
.idea/
*.iml
.DS_Store

# Secrets
*.env
application-local.properties
```

### Step-by-step: upload a Java project to GitHub

1. Create an empty repository on GitHub (no README).
2. In the project folder:

```bash
git init
git add .
git commit -m "Initial commit"
git branch -M main
git remote add origin https://github.com/<username>/<repo>.git
git push -u origin main
```

Eclipse alternative: right-click project > *Team > Share Project > Git*, then *Team > Commit* and *Push to Upstream*.

### Common commands (commit and branching)

```bash
git status
git add <file>
git commit -m "feat: add customer API"    # GitHub commit
git log --oneline
git checkout -b feature/login             # new branch
git push -u origin feature/login
git pull origin main
git merge feature/login
```

Commit message tips: short, present tense, e.g. `fix: handle null email`.

References:
- https://git-scm.com/doc
- https://docs.github.com/en/get-started
- https://github.com/github/gitignore

---

## 7. Docker

Docker packages an app with its dependencies into a **container** (image = template, container = running instance).

### Dockerize the backend (Spring Boot)

`Dockerfile` (multi-stage):

```dockerfile
# Stage 1 - build
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q dependency:go-offline
COPY src ./src
RUN mvn -q clean package -DskipTests

# Stage 2 - run
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

```bash
docker build -t demo-backend .
docker run -p 8080:8080 demo-backend
```

### Dockerize the frontend (e.g. React/Angular static build served by Nginx)

```dockerfile
FROM node:20 AS build
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
RUN npm run build

FROM nginx:alpine
COPY --from=build /app/dist /usr/share/nginx/html
EXPOSE 80
```

### Docker Compose for local development

`docker-compose.yml`:

```yaml
services:
  db:
    image: mysql:8
    environment:
      MYSQL_ROOT_PASSWORD: secret
      MYSQL_DATABASE: demo_db
    ports:
      - "3306:3306"
    volumes:
      - db_data:/var/lib/mysql

  backend:
    build: ./backend
    ports:
      - "8080:8080"
    environment:
      SPRING_DATASOURCE_URL: jdbc:mysql://db:3306/demo_db
      SPRING_DATASOURCE_USERNAME: root
      SPRING_DATASOURCE_PASSWORD: secret
    depends_on:
      - db

  frontend:
    build: ./frontend
    ports:
      - "3000:80"
    depends_on:
      - backend

volumes:
  db_data:
```

```bash
docker compose up --build      # start all
docker compose down            # stop all
```

Note: inside Compose, services reach each other by service name (`db`), not `localhost`.

References:
- https://docs.docker.com/get-started/
- https://docs.docker.com/compose/

---

## 8. Microsoft Azure

### Deploy to Azure

Common options for a Spring Boot app:
- **Azure App Service** – managed web hosting (simple, JAR or container).
- **Azure Container Apps / AKS** – container-based.
- **Azure Database for MySQL** – managed database.

Deploy JAR to App Service with Azure CLI:

```bash
az login
az group create --name demo-rg --location eastus
az appservice plan create --name demo-plan --resource-group demo-rg --sku B1 --is-linux
az webapp create --name demo-app-12345 --resource-group demo-rg --plan demo-plan --runtime "JAVA:17-java17"
mvn clean package
az webapp deploy --resource-group demo-rg --name demo-app-12345 --src-path target/demo-1.0.0.jar --type jar
```

Set configuration (secrets) as app settings, not in code:

```bash
az webapp config appsettings set -g demo-rg -n demo-app-12345 --settings SPRING_DATASOURCE_URL="..." JWT_SECRET="..."
```

### Publish deployment documentation

Write a `DEPLOYMENT.md` in the repo covering:
1. Prerequisites (Azure subscription, CLI, JDK, Maven).
2. Architecture overview (App Service + MySQL).
3. Build and deploy commands.
4. Environment variables / app settings list.
5. How to verify (health URL, logs: `az webapp log tail`).
6. Rollback and troubleshooting steps.

References:
- https://learn.microsoft.com/azure/app-service/quickstart-java
- https://learn.microsoft.com/azure/developer/java/

---

## 9. CI/CD

- **CI (Continuous Integration)** – every push is automatically built and tested.
- **CD (Continuous Delivery/Deployment)** – successful builds are automatically released/deployed.

### GitHub Actions

Workflow file: `.github/workflows/ci.yml`

```yaml
name: Java CI

on:
  push:
    branches: [ main ]
  pull_request:
    branches: [ main ]

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '17'
          cache: maven
      - name: Build and test
        run: mvn -B clean verify
      - name: Upload JAR
        uses: actions/upload-artifact@v4
        with:
          name: app-jar
          path: target/*.jar
```

Store secrets in *Repo > Settings > Secrets and variables > Actions* and use `${{ secrets.NAME }}`.

### Jenkins

Self-hosted automation server. Pipeline defined in a `Jenkinsfile`:

```groovy
pipeline {
    agent any
    tools { maven 'Maven3'; jdk 'JDK17' }
    stages {
        stage('Checkout') { steps { checkout scm } }
        stage('Build')    { steps { sh 'mvn -B clean package -DskipTests' } }
        stage('Test')     { steps { sh 'mvn -B test' } }
        stage('Docker')   { steps { sh 'docker build -t demo-backend:${BUILD_NUMBER} .' } }
    }
    post {
        always { junit 'target/surefire-reports/*.xml' }
    }
}
```

| | GitHub Actions | Jenkins |
|---|---|---|
| Hosting | GitHub-hosted runners | Self-managed server |
| Config | YAML in `.github/workflows` | `Jenkinsfile` |
| Setup effort | Low | Higher |

References:
- https://docs.github.com/en/actions
- https://www.jenkins.io/doc/book/pipeline/

---

## 10. Apache Kafka

### What is Kafka?

Distributed event streaming platform used for high-throughput, fault-tolerant messaging between systems.

### Messaging concepts

- **Pub/Sub (Publish/Subscribe)** – publishers send messages to a channel without knowing who reads them; subscribers receive messages they are interested in. Decouples systems.
- **Topic** – named category/feed of messages (like a table or channel), e.g. `order-events`.

### Kafka components

| Component | Description |
|-----------|-------------|
| **Producer** | Sends (publishes) messages to a topic |
| **Broker** | Kafka server that stores messages and serves clients; a cluster has many brokers |
| **Consumer** | Reads (subscribes to) messages from a topic |
| **Consumer Group** | Consumers sharing the work; each partition is read by one consumer in the group |
| **Topic** | Logical stream of messages |
| **Partition** | Topic split into ordered, append-only logs for parallelism; ordering is guaranteed only within a partition |
| **Offset** | Sequential ID of a message within a partition; consumer tracks the position it has read |
| **Key** | Messages with same key go to the same partition (keeps order per key) |

```
Producer --> [Topic: orders]
               Partition 0: [0][1][2][3]...  (offsets)
               Partition 1: [0][1][2]...
                       |
                       v
               Consumer Group A (Consumer 1, Consumer 2)
```

### Create topics

Using CLI:

```bash
kafka-topics.sh --create --topic order-events --partitions 3 --replication-factor 1 --bootstrap-server localhost:9092
kafka-topics.sh --list --bootstrap-server localhost:9092
```

Or in Spring Boot:

```java
@Configuration
public class KafkaTopicConfig {
    @Bean
    NewTopic orderTopic() {
        return TopicBuilder.name("order-events").partitions(3).replicas(1).build();
    }
}
```

### Producer (Spring Kafka)

Dependency: `org.springframework.kafka:spring-kafka`.

`application.properties`:

```properties
spring.kafka.bootstrap-servers=localhost:9092
spring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer
spring.kafka.producer.value-serializer=org.apache.kafka.common.serialization.StringSerializer
spring.kafka.consumer.group-id=order-group
spring.kafka.consumer.auto-offset-reset=earliest
spring.kafka.consumer.key-deserializer=org.apache.kafka.common.serialization.StringDeserializer
spring.kafka.consumer.value-deserializer=org.apache.kafka.common.serialization.StringDeserializer
spring.kafka.consumer.enable-auto-commit=false
```

```java
@Service
public class OrderProducer {
    private final KafkaTemplate<String, String> kafkaTemplate;
    public OrderProducer(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(String orderId, String payloadJson) {
        kafkaTemplate.send("order-events", orderId, payloadJson)   // key = orderId
            .whenComplete((result, ex) -> {
                if (ex != null) System.err.println("Send failed: " + ex.getMessage());
                else System.out.println("Sent to partition "
                        + result.getRecordMetadata().partition()
                        + " offset " + result.getRecordMetadata().offset());
            });
    }
}
```

### Consumer

```java
@Service
public class OrderConsumer {
    @KafkaListener(topics = "order-events", groupId = "order-group")
    public void consume(ConsumerRecord<String, String> record) {
        System.out.printf("key=%s value=%s partition=%d offset=%d%n",
            record.key(), record.value(), record.partition(), record.offset());
    }
}
```

### Publish metadata notifications

Send small event messages describing something that happened (event metadata) so other services can react.

```java
public record NotificationEvent(String eventId, String type, String entityId, Instant occurredAt) {}

// Publishing
NotificationEvent evt = new NotificationEvent(UUID.randomUUID().toString(),
        "DOCUMENT_UPLOADED", "doc-42", Instant.now());
String json = new ObjectMapper().registerModule(new JavaTimeModule()).writeValueAsString(evt);
kafkaTemplate.send("metadata-notifications", evt.entityId(), json);
```

### Handle retries and duplicate messages

**Retries**
- Producer: `spring.kafka.producer.retries=3`, `acks=all`.
- Consumer: use `DefaultErrorHandler` with backoff and a Dead Letter Topic (DLT) for messages that keep failing.

```java
@Bean
DefaultErrorHandler errorHandler(KafkaTemplate<String, String> template) {
    DeadLetterPublishingRecoverer dlt = new DeadLetterPublishingRecoverer(template);
    return new DefaultErrorHandler(dlt, new FixedBackOff(1000L, 3));   // 3 retries, 1s apart
}
```

**Duplicates** – Kafka gives *at-least-once* delivery, so the same message can arrive twice. Make the consumer **idempotent**: track processed IDs.

```java
@Service
public class IdempotentConsumer {
    private final Set<String> processed = ConcurrentHashMap.newKeySet();   // use DB/Redis in real apps

    @KafkaListener(topics = "metadata-notifications", groupId = "order-group")
    public void handle(ConsumerRecord<String, String> record) {
        String eventId = extractEventId(record.value());
        if (!processed.add(eventId)) {
            System.out.println("Duplicate ignored: " + eventId);
            return;
        }
        // process event...
    }
    private String extractEventId(String json) { /* parse JSON */ return "..."; }
}
```

Other options: unique DB constraint on `eventId`; producer `enable.idempotence=true`.

References:
- https://kafka.apache.org/documentation/
- https://docs.spring.io/spring-kafka/reference/
- https://spring.io/projects/spring-kafka

---

## 11. REST API Basics

### What is an API?

Application Programming Interface – a defined way for two software systems to communicate.

### What is HTTP?

HyperText Transfer Protocol – request/response protocol used by web clients and servers. Stateless. HTTPS = HTTP over TLS.

### What is a REST API?

API that follows REST (Representational State Transfer) principles: resources identified by URLs, standard HTTP methods, stateless, data usually JSON.

### Four important HTTP methods (CRUD)

| Method | Purpose | CRUD | Example |
|--------|---------|------|---------|
| `GET` | Read data | Read | `GET /users/1` |
| `POST` | Create data | Create | `POST /users` |
| `PUT` | Update/replace data | Update | `PUT /users/1` |
| `DELETE` | Remove data | Delete | `DELETE /users/1` |

(`PATCH` = partial update.)

### What is JSON?

JavaScript Object Notation – lightweight text data format.

```json
{
  "id": 1,
  "name": "Asha",
  "active": true,
  "skills": ["Java", "SQL"],
  "address": { "city": "Pune" }
}
```

### HTTP status codes

| Code | Meaning |
|------|---------|
| 200 OK | Success |
| 201 Created | Resource created |
| 204 No Content | Success, no body |
| 400 Bad Request | Invalid input |
| 401 Unauthorized | Not authenticated |
| 403 Forbidden | Authenticated but not allowed |
| 404 Not Found | Resource missing |
| 409 Conflict | Duplicate/conflict |
| 500 Internal Server Error | Server failure |

Groups: 1xx info, 2xx success, 3xx redirect, 4xx client error, 5xx server error.

### Headers, Parameters and Request Body

- **Headers** – metadata: `Content-Type: application/json`, `Authorization: Bearer <token>`, `Accept`.
- **Parameters**
  - *Path parameter*: `/users/5` (`5` identifies a resource).
  - *Query parameter*: `/users?page=1&size=10` (filter/sort/paging).
- **Request body** – data sent with `POST`/`PUT`, usually JSON.

```http
POST /api/users HTTP/1.1
Host: localhost:8080
Content-Type: application/json
Authorization: Bearer eyJhbGciOi...

{ "name": "Asha", "email": "asha@example.com" }
```

### First REST API client using Core Java (`HttpClient`, Java 11+)

Uses the public test API https://jsonplaceholder.typicode.com.

```java
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class RestClientDemo {
    public static void main(String[] args) throws Exception {
        HttpClient client = HttpClient.newHttpClient();

        // GET
        HttpRequest get = HttpRequest.newBuilder()
            .uri(URI.create("https://jsonplaceholder.typicode.com/posts/1"))
            .header("Accept", "application/json")
            .GET()
            .build();
        HttpResponse<String> getResp = client.send(get, HttpResponse.BodyHandlers.ofString());
        System.out.println("Status: " + getResp.statusCode());
        System.out.println("Body: " + getResp.body());

        // POST
        String json = "{\"title\":\"hello\",\"body\":\"test\",\"userId\":1}";
        HttpRequest post = HttpRequest.newBuilder()
            .uri(URI.create("https://jsonplaceholder.typicode.com/posts"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(json))
            .build();
        HttpResponse<String> postResp = client.send(post, HttpResponse.BodyHandlers.ofString());
        System.out.println("Status: " + postResp.statusCode());   // 201
        System.out.println("Body: " + postResp.body());
    }
}
```

Explanation: `HttpClient` sends the request, `BodyHandlers.ofString()` reads the response as text. Use Jackson to convert the body to Java objects.

References:
- https://developer.mozilla.org/docs/Web/HTTP
- https://docs.oracle.com/en/java/javase/17/docs/api/java.net.http/java/net/http/HttpClient.html
- https://restfulapi.net/

---

## 12. Java Project Stage 1

**Stage 1 – Java fundamentals:** classes, objects, methods, interfaces, collections, exceptions and streams.

Mini example combining all concepts (library book manager):

```java
import java.util.*;
import java.util.stream.Collectors;

// Interface
interface BookRepository {
    void add(Book book);
    Optional<Book> findById(int id);
    List<Book> findAll();
}

// Record (data class)
record Book(int id, String title, String author, boolean available) {}

// Custom exception
class BookNotFoundException extends RuntimeException {
    BookNotFoundException(int id) { super("Book not found: " + id); }
}

// Collections: in-memory implementation using HashMap
class InMemoryBookRepository implements BookRepository {
    private final Map<Integer, Book> store = new HashMap<>();
    public void add(Book book) { store.put(book.id(), book); }
    public Optional<Book> findById(int id) { return Optional.ofNullable(store.get(id)); }
    public List<Book> findAll() { return new ArrayList<>(store.values()); }
}

// Service (business logic, constructor injection)
class BookService {
    private final BookRepository repo;
    BookService(BookRepository repo) { this.repo = repo; }

    Book get(int id) {
        return repo.findById(id).orElseThrow(() -> new BookNotFoundException(id));
    }

    List<String> availableTitles() {                        // Streams
        return repo.findAll().stream()
            .filter(Book::available)
            .map(Book::title)
            .sorted()
            .collect(Collectors.toList());
    }
}

public class LibraryApp {
    public static void main(String[] args) {
        BookRepository repo = new InMemoryBookRepository();
        repo.add(new Book(1, "Clean Code", "Robert Martin", true));
        repo.add(new Book(2, "Effective Java", "Joshua Bloch", false));
        repo.add(new Book(3, "Head First Java", "Kathy Sierra", true));

        BookService service = new BookService(repo);
        System.out.println(service.availableTitles());      // [Clean Code, Head First Java]

        try {
            service.get(99);
        } catch (BookNotFoundException e) {                  // Exception handling
            System.out.println(e.getMessage());
        }
    }
}
```

Suggested next stages: Spring Boot REST API -> JPA + MySQL -> Security (JWT) -> Docker -> CI/CD -> Azure -> Kafka.

---

## 13. Postman

Postman is a tool to build, send and test API requests without writing client code.

### Send a request

1. Open Postman > *New > HTTP Request*.
2. Select the method (`GET`, `POST`, ...) and enter the URL, e.g. `http://localhost:8080/api/users`.
3. **Params** tab – query parameters.
4. **Headers** tab – e.g. `Content-Type: application/json`.
5. **Authorization** tab – choose *Bearer Token* and paste the JWT.
6. **Body** tab > *raw* > *JSON*:

```json
{ "name": "Asha", "email": "asha@example.com" }
```

7. Click **Send**. Check status code, response body, time and headers.

### Test using Postman (Tests tab)

```javascript
pm.test("Status is 201", function () {
    pm.response.to.have.status(201);
});

pm.test("Response has id", function () {
    const body = pm.response.json();
    pm.expect(body.id).to.exist;
    pm.collectionVariables.set("userId", body.id);   // reuse in next request as {{userId}}
});
```

Tips:
- Use **Environments/Variables** (`{{baseUrl}}`, `{{token}}`) for dev/test/prod.
- Group requests in **Collections**; run with the **Collection Runner**.
- Test sequence for CRUD: create (POST) -> read (GET) -> update (PUT) -> delete (DELETE) -> verify 404.

References:
- https://learning.postman.com/docs/getting-started/overview/
- https://learning.postman.com/docs/tests-and-scripts/write-scripts/test-scripts/

---

## Quick Revision Cheat Sheet

| Topic | One-line summary |
|-------|------------------|
| Encapsulation | Private fields + public methods |
| Constructor | Initializes object on creation |
| Enum | Fixed set of constants |
| HashMap / HashSet | Key-value / unique values via hashing |
| Optional | Safe wrapper for possibly-absent values |
| Record | Immutable data class, minimal code |
| DI / IoC | Container supplies dependencies |
| DTO | Data carrier between layers |
| JPA / Hibernate | ORM spec / implementation |
| Spring Data JPA | Repository interfaces with auto CRUD |
| JWT | Signed stateless auth token |
| JUnit / Mockito | Tests / mocks |
| Docker Compose | Run multi-container app locally |
| Kafka | Topic -> partitions -> offsets; producers and consumers |
| REST | Resources + HTTP methods + JSON + status codes |
