# Exception Handling and Validation Standards

## 1. Layer ownership

- Business exceptions belong in `core.exception`.
- HTTP exception translation belongs in `adapter.input.exception`.
- Use the existing `GlobalExceptionHandler` or equivalent central handler.
- Do not put HTTP status codes, `ResponseEntity`, or web framework types in `core`.
- Do not use controllers as scattered exception handlers.

## 2. Error response contract

Use the established response shape:

```json
{
  "errors": [
    {
      "field": "sku",
      "message": "SKU is required."
    }
  ]
}
```

Requirements:
- Return all applicable validation errors in one response when validation produces multiple errors.
- Include `field` when the error is associated with a request field.
- Keep messages in English.
- Do not require numeric error codes.
- Preserve the project's established response wrapper and naming.
- Do not add timestamp, path, or status fields unless explicitly required by the API contract.

## 3. Message resources

Use the existing message-resolution mechanism. When resource bundles are used:
- Keep the canonical messages in English.
- Follow the current `messages.properties` and locale-specific bundle arrangement.
- Do not introduce a new internationalization framework without approval.
- Do not change application configuration to activate a locale without approval.

## 4. Validation

- Put request-boundary validation at the input adapter.
- Use Bean Validation where it is already part of the project.
- Keep business invariants in the core; request annotations alone must not be the only enforcement of a business rule.
- Test all relevant validation rules and boundary conditions in the applicable non-excluded classes.
- Return stable, clear English messages.
- Avoid duplicate validation when one layer can reliably enforce the same invariant, but do not remove core protection for business invariants.

## 5. Business exceptions

Use specific business exceptions where they improve clarity, such as not-found, duplicate, or invalid-state exceptions. Follow existing naming and hierarchy. Do not create a new exception class for every trivial branch without a reason.

## 6. Swagger/OpenAPI

When a controller has Swagger/OpenAPI documentation:
- Update the endpoint documentation when request, response, status, or error behavior changes.
- Keep examples consistent with the actual DTOs and response contract.
- Do not claim an endpoint behavior in Swagger that is not implemented.
