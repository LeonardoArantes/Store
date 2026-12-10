# Product Management — TODO

## 1. Exception Handling and Validation

- [X] Implement `GlobalExceptionHandler` using `@RestControllerAdvice`.
- [X] Create custom exceptions.
- [X] Implement request validations using Jakarta Bean Validation (`@Valid`, `@NotBlank`, `@NotNull`, `@Positive`, etc.).
- [X] Validate required fields.
- [X] Validate prices (cost and selling price).
- [X] Handle duplicate SKU exceptions.
- [X] Standardize API error responses.

## 2. Automated Tests

- [X] Create Use Case unit tests.
- [X] Create Controller tests.
- [X] Create Repository tests.
- [X] Create PostgreSQL integration tests.

## 3. Product Operations

- [X] Implement product update.
- [X] Implement product deactivation (soft delete).
- [X] Implement product search by SKU.
- [X] Implement paginated product listing.

## 4. Database Management

- [X] Add Flyway.
- [X] Create the initial database migration.
- [X] Version future database changes.

## 5. Documentation and Configuration

- [X] Create `.env.example`.
- [X] Implement Swagger/OpenAPI.
- [X] Document environment setup.
- [X] Document API endpoints(Swagger). 

## 6. Infrastructure and Security

- [X] Add Docker support.
- [X] Create Docker Compose configuration.
- [ ] Implement authentication.
- [ ] Implement authorization.


## 7. Improvements

- [X] add a validation to numbers, return the error 'Only numbers are accepted in this field.'
- [X] create a CI pipeline on github sonar/mend for code quality and dependency control
- [ ] create a CD pipeline on github to deploy the application on the cloud
- [X] add lombok to remove boiler plate code
---

**Note:** Physical product deletion is not planned. Product records must be preserved for historical purposes.
