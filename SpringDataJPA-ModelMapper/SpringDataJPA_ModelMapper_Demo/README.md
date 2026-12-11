# SpringDataJPA_ModelMapper_Demo – User CRUD REST API with ModelMapper

Java 21 | Spring Boot 3.5.16 | Maven | MySQL | Port 2027

This classroom update keeps the original `com.cts` packages, `bupadb` database,
`user` table and existing API paths. Spring Boot 3.5.16 is the final public
3.5.x release; the 3.5 line is outside open-source support. For new production
systems use a currently supported Spring Boot line.

## 1. MySQL setup
Run `database/setup.sql` in MySQL Workbench or the MySQL client. Start MySQL
on port 3306. The default username is root. The original local training configuration uses root/root. Set your actual
MySQL credentials in application.properties or override them using Spring Boot
environment variables.

Windows PowerShell:
```powershell
$env:SPRING_DATASOURCE_USERNAME = "root"
$env:SPRING_DATASOURCE_PASSWORD = "root" # replace with your actual password
.\mvnw.cmd spring-boot:run
```
Alternatively configure the database credentials in application.properties for
local training only. Do not commit real passwords. Optional SPRING_DATASOURCE_URL overrides
`jdbc:mysql://localhost:3306/bupadb`.

## 2. Import in Eclipse / STS
File > Import > Maven > Existing Maven Projects. Extract the ZIP to a new directory and choose the `SpringDataJPA_ModelMapper_Demo` folder containing
pom.xml. The Maven artifactId and project name are distinct from SpringDataJPA and SpringDataJPA_DTO_Demo,
so both projects can coexist in the same workspace. Stop the previous app
before running this one because both use port 2027 and database bupadb. Use JDK 21. Maven > Update Project. Run SpringDataJpaApplication.java
as Spring Boot App or Java Application. If launching in Eclipse, set SPRING_DATASOURCE_PASSWORD
(and SPRING_DATASOURCE_USERNAME if needed) in Run Configurations > Environment.

## 3. Test in Postman
Use the Postman desktop application or the Postman web Desktop Agent.
Cloud Agent cannot access localhost; no Java/POM change can fix that limitation.
Import `postman/SpringDataJPA_ModelMapper_Demo.postman_collection.json`. All requests use
http://localhost:2027. Create a user first; its ID is saved as a collection
variable. For manual requests, replace the ID with an existing record.

| Method | Path | Result |
|---|---|---|
| POST | /users/save | 201 Created |
| GET | /users/all | 200 OK |
| GET | /users/{id} | 200 OK or 404 |
| PUT | /users/{id} | 200 OK or 404 |
| DELETE | /users/{id} | 200 OK or 404 |

POST and PUT: Body > raw > JSON; Content-Type: application/json.
```json
{"username":"shek","email":"shek@example.com"}
```
POST always generates a new ID. PUT updates the ID in the URL. Invalid names or
emails return HTTP 400. Missing users return HTTP 404 with a JSON message.

Windows PowerShell alternative (no Postman required):
```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:2027/users/save -ContentType 'application/json' -Body '{"username":"shek","email":"shek@example.com"}'
```

## 4. DTO design and request flow

- `entity/User.java`: JPA entity mapped to the database; entity validation is retained as a persistence safeguard.
- `dto/UserRequestDTO.java`: username and email, with request validation (`@Valid`). No ID field.
- `dto/UserResponseDTO.java`: ID, username and email; a response JavaBean with a no-argument constructor, getters and setters for ModelMapper.
- `mapper/UserMapper.java`: delegates conversion to the injected ModelMapper bean.
- `config/ModelMapperConfig.java`: registers ModelMapper with strict property matching and explicitly skips the entity ID for request mapping.
- `controller/UserController.java`: accepts request DTOs and returns response DTOs for create, read and update operations.
- `service/UserService.java`: performs mapping and coordinates database operations.
- `repository/UserRepository.java`: works only with the User entity.

```text
POST/PUT JSON -> UserRequestDTO -> Controller -> Service
                                                |
                                          UserMapper
                                                |
                                              User
                                                |
                                      Repository -> MySQL
                                                |
                           UserResponseDTO <- UserMapper
                                  |
                            JSON response
```

The API endpoints, request/response JSON shape, HTTP status codes and MySQL
configuration remain unchanged. POST generates the ID and PUT uses the path ID;
request data cannot change either ID. The existing DELETE response remains text.
ModelMapper 3.2.4 is declared in the POM. No MapStruct or Lombok is needed.

### Three mapping operations

```java
modelMapper.map(request, User.class);          // POST: new entity
modelMapper.map(request, existingUser);        // PUT: existing entity
modelMapper.map(user, UserResponseDTO.class);   // Response: new DTO
```

ModelMapper matches JavaBean properties by convention; no individual setter calls
are needed in UserMapper. The configuration explicitly skips User.id when mapping
requests, and validates both type maps when the bean is created.
See https://modelmapper.org/getting-started/ for documentation.
The validation starter remains in the POM.

## 5. Run automated tests
```powershell
.\mvnw.cmd clean test
```
Tests use an isolated H2 database, so MySQL is not required for tests. The
running application still uses MySQL. Maven dependencies require network access
on the first build. The H2 tests do not establish MySQL-specific compatibility.

Training only: ddl-auto=update is retained to demonstrate JPA; use controlled
schema migrations and dedicated least-privilege database accounts in production.
