[⬅️ Back to Index](../../../README.md)

# Set 5: Important Annotations
## Batch 57: Conditional Config & REST Basics (Questions 41-50)

---

## 41. What is `@ConditionalOnProperty` and where is it useful?

### 1. ðŸ“Œ What it does (Definition)
`@ConditionalOnProperty` allows a bean or a configuration class to be loaded into the Spring context only if a specific environment property is present and matches a specific value. It is the primary way to implement **Feature Toggles** at the configuration level.

atleast 200 words.
For a Senior Technical Architect, `@ConditionalOnProperty` is the **"Dynamic Infrastructure Switch."** 
It prevents the application from initializing expensive or unnecessary resources if they haven't been enabled by the operator. 
- **The "Kill Switch"**: You can have a `KafkaConsumer` bean that only starts if `kafka.enabled=true`. This allows you to deploy the same code to a "Batch only" server vs a "Real-time" server by just changing a flag. 
- **Third-Party Integration**: If you have two different payment providers (Stripe and PayPal), you can use this annotation to decide which one to instantiate based on `payment.provider=stripe`. 
- **The "Match If Missing"**: A Senior Architect uses `matchIfMissing = true` to define **Default Enabled** features. It says: "Only disable this if the user explicitly says so in the config." 
- **Relaxed Binding Support**: Just like `@ConfigurationProperties`, it handles different casing for the property name automatically. 
In production-level **Cloud-Native Deployments**, this is essential for **Configuration-driven Microservices.** You might have a "Monitoring" module that exports metrics to Datadog. By using `@ConditionalOnProperty`, you can ensure that the Datadog client bean is **Never Created** in the Local/Development environment, saving on API costs and preventing noise in your dashboard without changing a single line of code.

### 2. ðŸ” Where it is used & Target
- **Target**: TYPE (Class), METHOD (on @Bean).
- **Attributes**: `name` or `value` (The property key), `havingValue` (The expected value), `matchIfMissing` (Default behavior).
- **Example**: `@ConditionalOnProperty(name="app.feature.new-ui", havingValue="true")`.

### 3. âš™ï¸ How it works Internally
This is handled by the **`OnPropertyCondition`** class during the context refresh. 
1. Spring evaluates the `@Conditional` annotation before the bean is created. 
2. It looks up the property in the `Environment` (Properties, YAML, Env Variables). 
3. If `havingValue` is provided, it performs a string comparison. 
4. If the condition fails, the `BeanDefinition` is marked as skipped and the factory never tries to call its constructor. 
This is a **Binary decision** made at startup time. Once the app has started, changing the property value will not "re-toggle" the bean.

### 4. ðŸ­ Real-World Use Case
**Scenario**: "The SMS Notification Toggle."
To save money during testing, the `prod` profile has `notifications.sms.enabled=true`, but `test` has it `false`. The `SmsService` is marked with `@ConditionalOnProperty`. This ensures that even if a developer accidentally calls `sendSms()`, the bean won't even exist in the container in the test environment, preventing accidental costs.

### 5. âš ï¸ Common Mistakes & Pitfalls
- **Case Sensitivity**: Assuming a boolean `true` in YAML is the same as a string `TRUE` in code (usually handled by Relaxed Binding, but can be tricky).
- **Missing Property**: Forgetting `matchIfMissing=true`, leading to a feature being "mysteriously off" when a new property file is created without that key.
- **Runtime Toggling**: Trying to use this to turn features on/off **while the app is running** (It only works at startup). Use a "Feature Flag Service" for runtime changes.

---

## 42. What is `@ConditionalOnMissingBean`?

### 1. ðŸ“Œ What it does (Definition)
`@ConditionalOnMissingBean` ensures that a bean is created only if no other bean of the same type (or name) already exists in the Spring application context. It is the cornerstone of **"Optional Defaults"** in Spring Boot.

atleast 200 words.
For a Senior Technical Architect, `@ConditionalOnMissingBean` is the **"Extensibility Hook."** 
It is the heart of every **Spring Boot Starter.** 
- **The "Opinionated" Default**: As a library author, you provide a default tool (e.g., a `JSONMapper`). You want the app to have a mapper immediately. 
- **The "User Overrides Everything" Rule**: If the application developer creates their own `JSONMapper` bean (perhaps with custom date formatting), Spring Boot's default one "Backs off." Your custom bean is used, and the framework's bean is **not created.** 
- **Conflict Prevention**: It avoids the "NoUniqueBeanDefinitionException" by ensuring that only one of the two competing beans (the framework's vs the user's) survives. 
In production-level **Shared Framework Development**, this is essential for **Pluggable Architectures.** A Senior Architect uses this to say: "Here is our standard Corporate Security Filter. It will work out-of-the-Box. HOWEVER, if your specific microservice needs a custom LDAP filter, just define it yourself, and our standard one will gracefully disappear." It allows for global standards that don't block local innovation.

### 2. ðŸ” Where it is used & Target
- **Target**: TYPE, METHOD.
- **Attribute**: `value` (The class type to look for), `name` (The bean name).
- **Context**: Almost exclusively used in `@Configuration` classes within Auto-configuration jars.

### 3. âš™ï¸ How it works Internally
1. During the registration of bean definitions, Spring Boot evaluates auto-configurations **After** user-defined configurations. 
2. When it encounters `@ConditionalOnMissingBean(MyService.class)`, it checks the `BeanDefinitionRegistry`. 
3. If it finds any existing bean definition that is a subtype of `MyService`, the condition fails. 
4. The auto-config bean is discarded. 
Because user beans are registered first, the "user wins" the race every time.

### 4. ðŸ­ Real-World Use Case
**Scenario**: "The Custom Error Page."
Spring Boot has a default `ErrorController`. It is marked with `@ConditionalOnMissingBean(ErrorController.class)`. If you create your own `MyBeautifulCustomErrorController`, Spring sees it, and the boring default one is never initialized.

### 5. âš ï¸ Common Mistakes & Pitfalls
- **Incorrect Order**: Using it on a regular `@Component`. If it's not part of an auto-configuration, the "Creation order" of beans is non-deterministic, and it might "fail" just because your bean happened to be scanned 1ms before the other one.
- **Broad Type Checking**: Putting it on a very generic type (like `Object.class` or `List.class`), which might catch unintended beans.
- **Confusion with @Primary**: Thinking it's a tie-breaker (It's not; it prevents the other bean from even existing).

---

## 43. What is `@ConditionalOnBean`?

### 1. ðŸ“Œ What it does (Definition)
`@ConditionalOnBean` is the opposite of `OnMissingBean`. It ensures that a bean is created **only if** another specific bean already exists in the context. It is used to define "Add-on" features that depend on an underlying service.

atleast 200 words.
For a Senior Technical Architect, `@ConditionalOnBean` is the **"Infrastructure Dependency Check."** 
It is used to implement **"Progressive Enhancement"** of a microservice. 
- **Scenario**: You have a "Monitoring" module. You don't want to start the `PrometheusExporter` unless you are absolutely sure that a `MeterRegistry` bean has been initialized (perhaps by a different starter). 
- **Scenario**: You have a `RedisCachingService`. You only want to create it if a `RedisConnectionFactory` exists. If the user hasn't added Redis to their app, your caching service shouldn't crash; it should simply not be created. 
- **Logic**: It says: "Only if 'A' is present, then 'B' makes sense." 
In production-level **Flexible Platforms**, this annotation allows for **"Automatic Discovery of Capabilities."** A Senior Architect uses it to weave together different technologies seamlessly. If you add both the "Audit Library" and the "Postgres Library," the "Audit-to-Postgres-Exporter" bean appears automatically correctly. If you use "Audit" with "Mongo," the Postgres exporter vanishes, and the "Audit-to-Mongo-Exporter" takes its place. It creates an **Emergent Architecture** based on the available components.

### 2. ðŸ” Where it is used & Target
- **Target**: TYPE, METHOD.
- **Attribute**: `value` (class type) or `name` (bean name to look for).

### 3. âš™ï¸ How it works Internally
Similar to other conditionals, it queries the `BeanFactory` during the startup phase. 
1. It looks for any registered `BeanDefinition` that matches the target type. 
2. If it finds at least one, the condition is true. 
3. If not, the bean is skipped. 
Note: It is safer than checking for class presence (via `Class.forName`) because a class might be on the classpath but never actually instantiated as a Spring bean.

### 4. ðŸ­ Real-World Use Case
**Scenario**: "The Search Index Synchronizer."
You define an `ElasticSearchSync` bean. It is marked with `@ConditionalOnBean(ElasticsearchClient.class)`. If the developer removes the Elasticsearch dependency from the project, the sync bean automatically stops being created, preventing "Bean Creation Exception" crashes.

### 5. âš ï¸ Common Mistakes & Pitfalls
- **Hiding Errors**: If a bean is missing due to a bug, `@ConditionalOnBean` will silently skip its dependent beans, leading to an application that "starts fine" but has half its features missing without any log warning.
- **Ordering Issues**: If the "required" bean is defined in a different configuration class that hasn't been processed yet, the condition will incorrectly fail (Use `@AutoConfigureAfter` to solve this).

---

## 44. What is `@Import` in Spring?

### 1. ðŸ“Œ What it does (Definition)
`@Import` is used to logically group configuration classes or to explicitly register additional beans into the Spring context. It allows you to split a giant configuration into smaller, manageable files and then "Combine" them into a single entry point.

atleast 200 words.
For a Senior Technical Architect, `@Import` is the **"Composition over Inheritance"** tool for system configuration. 
In large projects, you cannot have one `AppConfig` class; it would be 5000 lines long and a merge-conflict nightmare. 
- **Structural Organization**: You create `DatabaseConfig.java`, `SecurityConfig.java`, and `CloudConfig.java`. Then, in your `MainConfig.java`, you simply put `@Import({DatabaseConfig.class, SecurityConfig.class, CloudConfig.class})`. 
- **Non-Scan Registration**: You used to use `@ComponentScan` for everything, but that's slow. If you know exactly which configuration classes you need, `@Import` is **Faster and more Precise.** 
- **Importing Regular Classes**: You can even `@Import` a regular class that *isn't* marked with `@Configuration`. Spring will simply treat it as a bean and add it to the context. 
- **ImportSelectors**: (Advanced) You can import a class that implements `ImportSelector` to dynamically decide which configurations to load based on the environment (this is how `@EnableAutoConfiguration` works). 
In production-level **Enterprise Frameworks**, `@Import` is used to create **"Feature Packages."** If a user wants to enable "Corporate Auditing," they don't have to copy-paste 20 bean definitions; they just put `@Import(CorpAuditConfig.class)` once, and the entire auditing subsystem is wired into their app. It enables a **Modular, Package-based** approach to architecture.

### 2. ðŸ” Where it is used & Target
- **Target**: TYPE (Class level).
- **Retention**: RUNTIME.
- **Example**: `@Import(MySecondaryConfig.class)`.

### 3. âš™ï¸ How it works Internally
During the processing of the "Configuration Classes," the **`ConfigurationClassParser`** finds the `@Import` annotation. 
1. It recursively parses the imported classes. 
2. It adds all the `@Bean` definitions found in those imported classes to the current context's registry. 
3. If an `ImportSelector` or `ImportBeanDefinitionRegistrar` is imported, Spring executes their custom code to "inject" bean definitions dynamically. 
This happens before the actual "Instantiate Beans" phase.

### 4. ðŸ­ Real-World Use Case
**Scenario**: "The Multi-Region Config."
Your app runs in AWS and Azure. You have `AwsS3Config` and `AzureBlobConfig`. In your main bootstrap, you use a custom selector that reads the `CLOUD_PROVIDER` env variable and `@Import`s only the relevant vendor's configuration class.

### 5. âš ï¸ Common Mistakes & Pitfalls
- **Hidden Dependencies**: Over-using `@Import` and creating a "Deep Web" of config files that is hard for new developers to untangle.
- **Redundant Imports**: Importing Class A which also imports Class B, and then importing Class B again manually.
- **Scanning Conflict**: Using `@Import` on a class that is already being scanned by `@ComponentScan`.

---

## 45. What is `@ImportResource` and when would you use it?

### 1. ðŸ“Œ What it does (Definition)
`@ImportResource` is used to load **XML configuration files** into a modern Java-based Spring application. It provides a "Bridge" for legacy systems that are being modernized one step at a time.

atleast 200 words.
For a Senior Technical Architect, `@ImportResource` is the **"Legacy Modernization Bridge."** 
Refactoring a 15-year-old enterprise application into a "Pure Java" Spring Boot app is a high-risk multi-year journey. You cannot migrate everything at once. 
- **The "Migration Strategy"**: You start by writing your new `MainApp.java` in Spring Boot. But you have 200 legacy beans for a specialized Mainframe connection defined in an `old-beans.xml`. 
- **The Solution**: Instead of re-writing that complex XML (which no one fully understands), you use `@ImportResource("classpath:legacy-context.xml")`. 
- **Hybrid Context**: Spring Boot will now manage both the new Java beans and the old XML beans in the same `ApplicationContext`. This allows the new Java services to `@Autowired` the old XML beans and vice versa. 
- **Safety**: It ensures that you don't break the stability of the core business logic while you refactor the web or cloud layer. 
In production-level **Digital Transformation** projects, this is a lifesaver. A Senior Architect uses it to implement the **"Strangler Fig" pattern.** You slowly move the "Good" beans into Java config and use `@ImportResource` for the "Black box" legacy components. Once the XML file is empty, you delete it and the annotation, completing the modernization without a single day of downtime.

### 2. ðŸ” Where it is used & Target
- **Target**: TYPE (Main Config).
- **Format**: Takes a string array of resource locations (e.g., `beans.xml`, `application-context.xml`).

### 3. âš™ï¸ How it works Internally
Spring uses the **`XmlBeanDefinitionReader`** to parse the imported file. 
1. The `ConfigurationClassPostProcessor` identifies the `@ImportResource`. 
2. It triggers the XML reader to load the file from the classpath or filesystem. 
3. The reader parses the XML and registers the resulting `BeanDefinitions` into the same registry as your Java beans. 
They all end up in the same "Bucket," allowing for cross-communication between the two configuration styles.

### 4. ðŸ­ Real-World Use Case
**Scenario**: "The Mainframe Connection Client."
Your project has a proprietary library from IBM that requires a specific `beans-mainframe.xml` to initialize its encrypted sockets. You can't convert this to Java because it uses specialized IBM XML namespaces. You use `@ImportResource` to keep that one specific part in XML while the rest of your 500-class app is modern Java.

### 5. âš ï¸ Common Mistakes & Pitfalls
- **Overstaying the welcome**: Keeping XML files for years when they could have been migrated in a week.
- **Path errors**: Not using the correct `classpath:` prefix, leading to "File not found" errors during deployment.
- **Namespace Conflicts**: Using a bean name in Java that already exists in the legacy XML (Java config beans usually get registered later and might overwrite the XML beans depending on settings).

---

## 46. What is `@RestController`?

### 1. ðŸ“Œ What it does (Definition)
`@RestController` is a specialized version of `@Controller` used specifically for building **RESTful Web Services**. It combines the behavior of `@Controller` and `@ResponseBody`, ensuring that every method's return value is automatically serialized into JSON or XML and written directly to the HTTP response body.

atleast 200 words.
For a Senior Technical Architect, `@RestController` is the **"Modern API Entry Point."** 
In the old "Model-View-Controller" (MVC) days, a Controller returned a "View Name" (like `index.jsp`). In the API economy, we don't return pages; we return **Data.** 
- **The Semantic Shift**: It tells Spring MVC: "This class doesn't handle HTML templates. It handles Data Transfers." 
- **Boilerplate Reduction**: Without it, you would have to add `@ResponseBody` to every single method in the class. In a controller with 50 endpoints, that's a lot of noise. 
- **Serialization Control**: It works with **HttpMessageConverters** (like Jackson for JSON). When your method returns a `User` object, the `@RestController` ensures it becomes `{"id":1, "name":"Admin"}` without you writing a single line of serialization code. 
- **Stereotype Benefits**: It's picked up by classpath scanning and treated as a specialized Spring Bean. 
In production-level **Microservice Architectures**, `@RestController` is the standard. It provides a clean, declarative way to define the **HTTP Contract.** A Senior Architect uses it to ensure that the **Separation of Concerns** remains clear: the Controller handles the "HTTP Mechanics" (status codes, headers, body mapping), while the `@Service` layer handles the "Business Logic."

### 2. ðŸ” Where it is used & Target
- **Target**: TYPE (Class level).
- **Retention**: RUNTIME.
- **Components**: `@Controller` + `@ResponseBody`.

### 3. âš™ï¸ How it works Internally
When the **`DispatcherServlet`** receives a request: 
1. It finds the matching `@RestController` using its `HandlerMapping`. 
2. It executes the method. 
3. Because the class is a `@RestController`, the `HandlerAdapter` sees the implicit `@ResponseBody`. 
4. It calls the `RequestResponseBodyMethodProcessor`. 
5. This processor looks at the "Accept" header of the request and chooses the correct **`HttpMessageConverter`** to transform the Java object into a JSON/XML string.

### 4. ðŸ­ Real-World Use Case
**Scenario**: "The Global Product API."
Mapping a `GET /products/{id}` endpoint. By annotating the class with `@RestController`, you ensure that your Product Java entity is delivered to the web browser or mobile app in a standard JSON format, ready for consumer consumption.

### 5. âš ï¸ Common Mistakes & Pitfalls
- **Confusing with `@Controller`**: Returning a string "error" and expecting an error page to load (Instead, the browser literally displays the word "error").
- **Putting Logic in Controller**: Writing SQL queries or complex business math inside the Controller methods.
- **Ignoring Status Codes**: Defaulting to `200 OK` for everything. Use `@ResponseStatus` or `ResponseEntity` to return proper `201 Created` or `404 Not Found`.

---

## 47. What is the difference between `@Controller` and `@RestController`?

### 1. ðŸ“Œ What it does (Definition)
The fundamental difference is in the **Implicit Handling of Return Values**. A `@Controller` is meant for Web Pages (View-based), while a `@RestController` is meant for Data APIs (Body-based).

atleast 200 words.
For a Senior Technical Architect, this is a **"Platform Intent"** decision. 
- **`@Controller` (The Web Weaver)**: 
    - **Intent**: Server-Side Rendering (SSR). 
    - **Return Value**: A `String` (path to a template like Thymeleaf/JSP) or a `ModelAndView` object. 
    - **Internal**: Every method **expects** a View Resolver to handle the response. If you want to return raw data, you MUST add `@ResponseBody` manually. 
- **`@RestController` (The Data Provider)**: 
    - **Intent**: Client-Side Rendering (CSR) for React, Angular, or Mobile. 
    - **Return Value**: A Java Object (DTO, List, Map). 
    - **Internal**: `@ResponseBody` is applied to every method by default. It **bypassses** the View Resolver and goes straight to the Message Converter. 
In production-level **Modern Enterprise Projects**, we often use **both.** You have a `@Controller` that serves the main "Dashboard HTML" page, but you have 20 `@RestControllers` that provide the "AJAX Data" that populates the charts on that page. A Senior Architect uses this distinction to separate the **"User Interface Gateway"** from the **"Application Data Services."**

### 2. ðŸ” Where it is used & Target
- **@Controller**: Used for traditional multi-page applications.
- **@RestController**: Used for Microservices and single-page apps (SPAs).

### 3. âš™ï¸ How it works Internally
`@RestController` is literally defined as:
```java
@Controller
@ResponseBody
public @interface RestController { ... }
```
Because of Spring's **Meta-annotation support**, any class with `@RestController` is automatically a `@Controller`. The framework's internal `requestMappingHandlerAdapter` checks for the presence of `@ResponseBody` on either the method or the class to decide whether to look for a HTML template or use a JSON converter.

### 4. ðŸ­ Real-World Use Case
**Scenario**: "The Corporate Intranet."
- `HomeController` (`@Controller`): Serves the `index.html` file when the user visits the root URL.
- `EmployeeApiController` (`@RestController`): Provides a JSON list of employees when the JavaScript in `index.html` calls `fetch('/api/employees')`.

### 5. âš ï¸ Common Mistakes & Pitfalls
- **Returning Objects from @Controller**: Forgetting `@ResponseBody`, leading to the framework trying to find a JSP file named after the object, resulting in a `404 View Not Found`.
- **Mixing Concerns**: Trying to make one class do both SSR and JSON API (Messy for maintenance).
- **Security Scoping**: Failing to apply different security filters to REST endpoints (stateless) vs Page endpoints (session-based).

---

## 48. What is `@RequestMapping`?

### 1. ðŸ“Œ What it does (Definition)
`@RequestMapping` is used to map web requests onto specific handler classes and handler methods. It defines the **URL Patterns**, **HTTP Methods**, and **Media Types** (headers, params) that a controller can accept.

atleast 200 words.
For a Senior Technical Architect, `@RequestMapping` is the **"Traffic Controller of the Web Layer."** 
It establishes the **Web Contract** for your service. 
- **Hierarchical Routing**: You can use it at the **Class level** to define a base path (e.g., `/api/v1/orders`) and then at the **Method level** for sub-paths (e.g., `/{id}`). 
- **Media Type Negotiation**: Using `produces` and `consumes`. You can say: "This method handles JSON input but produces XML output." This allows your API to be flexible for different types of clients (Web vs. Legacy Enterprise systems). 
- **Request Filtering**: You can map requests based on headers (e.g., `headers="X-API-VERSION=2"`) or parameters (`params="type=premium"`). This allows for **"API Versioning"** and **"Routing by Feature"** without bloating your URL structure. 
In production-level **API Design**, a Senior Architect prefers the specialized shortcuts (`@GetMapping`, `@PostMapping`, etc.) for readability, but uses the base `@RequestMapping` at the class level to implement **API Versioning Strategies.** It ensures that the URL structure is **Semantic, Clean, and Consistent** across a team of 50 developers.

### 2. ðŸ” Where it is used & Target
- **Target**: TYPE (Base path), METHOD (Action path).
- **Arguments**: `value` (URL), `method` (GET/POST/etc), `params`, `headers`, `consumes`, `produces`.

### 3. âš™ï¸ How it works Internally
At startup, Spring's **`RequestMappingHandlerMapping`** bean scans all Controller classes. 
1. It finds every `@RequestMapping` (and its shortcuts). 
2. It build a **Map** where the Key is a `RequestMappingInfo` (URL + Method + Headers) and the Value is the `HandlerMethod` (The Java method). 
When a request comes in, the **DispatcherServlet** queries this map to find the destination. This lookup is highly optimized for performance and is the reason Spring can handle high-throughput routing.

### 4. ðŸ­ Real-World Use Case
**Scenario**: "The Unified User API."
```java
@RequestMapping("/users")
public class UserController {
    @RequestMapping(method=RequestMethod.GET) // handles GET /users
    @RequestMapping(value="/{id}", method=RequestMethod.GET) // /users/123
}
```

### 5. âš ï¸ Common Mistakes & Pitfalls
- **Path Overlap**: Having two methods with the same `@RequestMapping`, causing an "Ambiguous handler mapping" error at startup.
- **Missing Leading Slash**: Writing `@RequestMapping("orders")` instead of `"/orders"`. (Spring usually handles it, but it's bad practice).
- **Using @RequestMapping for everything**: Not using the more semantic `@GetMapping` etc., which makes the code harder to scan visually.

---

## 49. What is the difference between `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`, and `@PatchMapping`?

### 1. ðŸ“Œ What it does (Definition)
These are **Composed Annotations** that act as shortcuts for `@RequestMapping` with a fixed `method` attribute. They implement the standard **HTTP Verbs** used in RESTful architecture.

atleast 200 words.
For a Senior Technical Architect, these annotations are the **"Semantic Grammar of APIs."** 
Using them correctly ensures your API follows the global standards of the web, which improves **Predictability** and **Caching.** 
- **`@GetMapping` (Read)**: Used for retrieving resources. It is **Idempotent** (calling it twice doesn't change anything) and its responses are **Cacheable** by proxies and browsers. 
- **`@PostMapping` (Create)**: Used for submitting data. It is **Non-idempotent** (clicking "Order" twice creates 2 orders). 
- **`@PutMapping` (Replace)**: Used for updating a source entirely. If I PUT a user object, the server should replace the whole record. 
- **`@PatchMapping` (Partial Update)**: (Often confused with PUT) Used to update only specific fields (e.g., just the user's password). Saves bandwidth. 
- **`@DeleteMapping` (Remove)**: Destroys a resource. 
In production-level **API Governance**, a Senior Architect enforces strict adherence to these verbs. If a developer uses a `GET` method to "Delete" a record from the database, it's a **Security and Performance risk** because browsers or crawlers might "Pre-fetch" the URL and accidentally trigger the deletion. These annotations turn "Generic Requests" into "Safe, Semantic Actions."

### 2. ðŸ” Where it is used & Target
- **Target**: METHOD (ONLY).
- **Context**: Used directly on controller methods to define the entry point.

### 3. âš™ï¸ How it works Internally
Each of these is meta-annotated with `@RequestMapping`. For example, `@GetMapping` is `@RequestMapping(method = RequestMethod.GET)`. The Spring runtime treats them exactly like the base annotation. They exist primarily for **Developer Experience (DX)**â€”making the code more concise and easier for IDEs and documentation tools (like Swagger/OpenAPI) to understand correctly.

### 4. ðŸ­ Real-World Use Case
**Scenario**: "The Social Media API."
- `@GetMapping("/post/{id}")` -> View a post.
- `@PostMapping("/post")` -> Create a new post.
- `@PatchMapping("/post/{id}/like")` -> Just increment the like count (Partial update).

### 5. âš ï¸ Common Mistakes & Pitfalls
- **PUT vs PATCH**: Using PUT when you only want to change one field. It can lead to "Nulling out" other fields if not handled carefully.
- **GET for State Change**: Using a GET request to trigger a financial transaction. Extremely dangerous.
- **Implicit Body Parsing**: Assuming `@GetMapping` can have a `@RequestBody`. While technically possible in some specs, it is largely unsupported by common web clients and proxies.

---

## 50. What is `@RequestParam`?

### 1. ðŸ“Œ What it does (Definition)
`@RequestParam` is used to bind **HTTP Query Parameters** (the part after the `?` in a URL) or **Form Data** to a Java method parameter. It is the core way to implement filtering, pagination, and sorting in APIs.

atleast 200 words.
For a Senior Technical Architect, `@RequestParam` is the **"Contextual Filter"** of the URL. 
- **Search and Filter**: In an endpoint like `GET /products?category=electronics&minPrice=100`, `@RequestParam` allows the Java code to capture "electronics" and "100" as variables. 
- **Pagination**: The most critical production use. Parameters like `?page=0&size=20` allow the API to return data in chunks, preventing **Server Memory Overload** during broad queries. 
- **Defaulting/Optionality**: It includes a `required` flag and `defaultValue`. This ensures that if a user forgets to provide the page number, the API safely defaults to `0`. 
- **Binding to Maps**: If you have 20 dynamic filters, you don't need 20 method parameters. You can do `@RequestParam Map<String, String> allParams` and iterate through them for a generic search engine. 
In production-level **Performant Systems**, `@RequestParam` is used to implement **"Lazy Data Fetching."** Instead of the frontend requesting 5000 records at once, the `@RequestParam` enforces a `size` limit. A Senior Architect uses this to protect the database from **"Exhaustive Queries"** that could slow down the entire platform.

### 2. ðŸ” Where it is used & Target
- **Target**: PARAMETER.
- **Example**: `public List<User> list(@RequestParam(name="limit", defaultValue="10") int limit)`.

### 3. âš™ï¸ How it works Internally
1. When a request hits the controller, Spring's **`HandlerMethodArgumentResolver`** kicks in. 
2. Specifically, the `RequestParamMethodArgumentResolver` extracts the value from the `HttpServletRequest.getParameter()` map. 
3. It uses the **`DataBinder`** and **`ConversionService`** to turn the "String" value from the URL into the target Java type (e.g., Integer, Boolean, or even a custom Object if a converter exists). 
If `required=true` (the default) and the param is missing, it throws a `400 Bad Request`.

### 4. ðŸ­ Real-World Use Case
**Scenario**: "The E-commerce Search Page."
`GET /search?q=laptop&sort=price_desc`.
Captured as:
`public Page<Item> search(@RequestParam String q, @RequestParam String sort) { ... }`

### 5. âš ï¸ Common Mistakes & Pitfalls
- **Confusion with `@PathVariable`**: Using RequestParam for parts of the path (e.g., `/user?id=1`) when a clean RESTful path (`/user/1`) is much better.
- **Complex Objects**: Trying to pass a complex nested JSON structure through a query parameter (Use `@RequestBody` for that).
- **Missing Defaults**: Not setting a `defaultValue` for pagination fields, causing the server to crash if it receives a `null` when it expected a number.

---
[⬅️ Back to Index](../../../README.md)
