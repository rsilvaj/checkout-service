# Checkout Service

A small, focused service to handle a checkout flow:
- create a checkout
- add/remove items
- confirm or cancel
- check current status

This project is intentionally simple and easy to follow.

---

### Requirements
- Java 21
- Maven

### Run

```bash
./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
.\mvnw spring-boot:run
```

Service base URL:
`http://localhost:8080`
Access Swagger page:
`http://localhost:8080/swagger-ui/index.html`

---

## Typical checkout flow

### 1) Create checkout

```http
POST /checkout/john
```

Response: checkout code (string), for example:
`9f6f0b8f-35f6-4f97-9c8e-2a2449d9e1d5`

---

### 2) Add item

```http
POST /checkout/add-item/{checkoutCode}
Content-Type: application/json

{
  "productId": "P100",
  "productName": "Mechanical Keyboard",
  "price": 120.00,
  "quantity": 1
}
```

---

### 3) Add another item (optional)

```http
POST /checkout/add-item/{checkoutCode}
Content-Type: application/json

{
  "productId": "P200",
  "productName": "Wireless Mouse",
  "price": 60.00,
  "quantity": 2
}
```

---

### 4) Check current checkout

```http
GET /checkout/{checkoutCode}
```

---

### 5) Confirm checkout

```http
POST /checkout/confirm/{checkoutCode}
```

---

## Other useful endpoints

### Remove item

```http
POST /checkout/remove-item/{checkoutCode}/{productCode}
```

### Cancel checkout

```http
POST /checkout/cancel/{checkoutCode}
```

### Get only status

```http
GET /checkout/{checkoutCode}/status
```

---

## Error behavior (simple view)

You’ll get clear API errors for common cases:
- checkout code not found
- trying to modify a completed/cancelled checkout
- trying to confirm an empty checkout
- trying to remove from an empty checkout

This helps clients fail fast with understandable messages.

---

## Example with curl (copy/paste)

Create checkout:

```bash
curl -X POST http://localhost:8080/checkout/john
```

Add item:

```bash
curl -X POST http://localhost:8080/checkout/add-item/{checkoutCode} \
  -H "Content-Type: application/json" \
  -d '{
    "productId": "P100",
    "productName": "Mechanical Keyboard",
    "price": 120.00,
    "quantity": 1
  }'
```

Get checkout:

```bash
curl -X GET http://localhost:8080/checkout/{checkoutCode}
```

Confirm:

```bash
curl -X POST http://localhost:8080/checkout/confirm/{checkoutCode}
```

---

## Testing

Run all tests:

```bash
./mvnw test
```

On Windows PowerShell:

```powershell
.\mvnw test
```

---

## Further notes

- Keep business rules in the domain model.
- Keep controllers thin.
- Add tests with every behavior change.

---

## Next practical improvements

- Add a persistent repository (database) adapter.
- Add CI test + coverage badge.
- Add a few end-to-end API tests.

