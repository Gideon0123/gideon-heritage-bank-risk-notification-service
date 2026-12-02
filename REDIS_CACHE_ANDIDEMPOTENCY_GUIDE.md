# Risk Notification Service — Caching, Idempotency, API Documentation and Controller Validation

This update is applied only to **Risk Notification Service**. The Identity Service archive was used as the reference; its files are not modified in this output.

## 1. What is now implemented

### Redis caching

The service now uses Spring Cache with Redis as its cache manager. Cache regions and TTLs are centralized in `cache/CacheNames.java` and `config/CacheConfig.java`.

| Cache region | TTL | Data |
|---|---:|---|
| `notification-inbox` | 1 minute | User inbox pages and individual notifications |
| `notification-history` | 1 minute | User notification history pages |
| `notification-unread-count` | 30 seconds | User unread count |
| `notification-delivery-history` | 30 seconds | User delivery history pages and individual deliveries |
| `notification-preferences` | 5 minutes | User preference pages |
| `notification-templates` | 30 minutes | Template pages and individual templates |
| `risk-rules` | 5 minutes | Paginated risk rules |
| `risk-assessments` | 2 minutes | Assessment pages and individual assessments |
| `risk-cases` | 1 minute | Case pages and individual cases |

Cache keys for user-owned notification data include the authenticated user's UUID. Pagination keys include the page, size and relevant filters/sort options. This prevents one user's inbox or preferences from being returned to another user.

Cache eviction is attached to the write services. Notification changes and newly processed inbound notification events evict inbox/history/unread caches. Delivery state transitions evict delivery history. Preference, template, risk-rule, assessment and case changes evict their corresponding regions.

Operational outbox snapshots are deliberately not cached because they are live operational information.

### Idempotency

The implementation follows the Identity Service Redis reservation/replay pattern:

- Every annotated write endpoint requires `Idempotency-Key`.
- The key is scoped to the authenticated user's UUID.
- The client key is SHA-256 hashed before it becomes part of the Redis key.
- Redis `SET NX` reserves a key atomically, so concurrent requests cannot both execute.
- A request fingerprint includes user, HTTP method, URI, query string and normalized request arguments.
- Reusing a key with a different request returns an idempotency conflict.
- Reusing a key while the original request is processing returns a processing response.
- A completed response is replayed with its original HTTP status, content type, body and replayable headers.
- The default retention is 20 minutes. Controller annotations currently use a 3-minute TTL, matching the Identity Service's short mutation TTL pattern.

All state-changing notification, preference, template, risk assessment, risk case and risk rule controller methods are annotated. GET endpoints are not.

**Important:** clients must reuse the same key only when retrying the same logical request. A new logical operation must use a new key. The Postman collection generates a fresh key for each write request by default.

### API documentation

All nine REST controllers now have OpenAPI tags and security requirements. Every controller operation has an `@Operation` summary and a standard `@ApiResponses` declaration. Request and response DTO records have `@Schema` descriptions at the record and field/component level. Write operations document the required `Idempotency-Key` header.

OpenAPI remains available through the service's Springdoc endpoints:

- Swagger UI: `http://localhost:8085/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8085/v3/api-docs`

Use the service port for Swagger UI unless the API Gateway has an explicit documentation route.

### Pagination

Notification preference retrieval and default initialization now return `PagedResponse`, consistent with the other collection endpoints. Use `page` and `size`; page numbering is one-based and size is capped at 100.

Template and risk-rule listings were already paginated in the supplied Risk Notification archive. Their existing pagination was preserved.

### Earlier outstanding items verified

- PUSH is disabled by default in the entity factory and by Flyway migration `V10__disable_unsupported_push_preferences.sql`. Existing enabled PUSH preferences are switched off by that migration. Users cannot enable PUSH until a device-token resolver and provider are implemented.
- SMS remains as a deprecated enum value solely for legacy row deserialization. Preference updates and template creation reject SMS; no SMS delivery consumer is implemented.
- Risk-case assignment validates the assignee through the actual Identity Service endpoints:
  - `GET /api/v1/identity/admin/staff-profiles/user/{userId}`
  - `GET /api/v1/identity/admin/staff/{userId}/lifecycle/status`
- Assignment fails closed if Identity Service is unavailable or the assignee is missing, disabled, unverified, locked, suspended, closed, not actively employed, or lacks the `ADMIN` / `RISK_OFFICER` staff role. The caller must be an authenticated administrator.

## 2. Configuration

The service still imports its main settings from Config Server. The local `application.properties` adds only the idempotency fallback:

```properties
idempotency.expiration-minutes=20
```

Redis must be reachable by Risk Notification Service. Caching and idempotency both use the configured Redis connection, but they use separate key namespaces:

- Cache keys: `ghb:cache:risk-notification:<cache-name>::...`
- Idempotency keys: `ghb:idempotency:risk-notification:user:<user-uuid>:<sha256-key>`

No database migration is needed for idempotency because its records are stored in Redis. Existing Flyway migrations, including V10 for PUSH, remain unchanged.

## 3. Importing the Postman collection

Files:

- `postman/Risk-Notification-Service.postman_collection.json`
- `postman/Local-Gateway.postman_environment.json`

Steps:

1. Import both JSON files into Postman.
2. Select the **Gideon Heritage Bank - Local Gateway** environment.
3. Set `accessToken` to a fresh Identity Service access token. Do not save or share a real token in the project.
4. Set `assignedStaffUserId` to the UUID of an active Identity Service staff member with `ADMIN` or `RISK_OFFICER` staff role.
5. Keep `baseUrl` as `http://localhost:8080` to exercise the Gateway.
6. Run folders in order. The collection stores returned notification, delivery, template, rule, assessment and case IDs when available.

The collection contains 34 requests across all nine REST controllers. It exercises list/detail operations, mutations, pagination, risk-rule-driven assessment, case assignment and both outbox monitoring endpoints.

### Recommended order

1. **Notifications:** retrieve the inbox first so the collection can capture a `notificationId`; then test get/read/unread/archive/restore.
2. **Preferences:** retrieve the paginated preferences, update an EMAIL preference, and initialize defaults.
3. **Delivery history:** retrieve the page and then retrieve one delivery if the page contains a record.
4. **Templates:** list, create a template version, retrieve it, activate it, deactivate it.
5. **Risk rules:** list, create a transaction-amount rule, update it, activate/deactivate it.
6. **Risk assessments:** submit an event whose amount exceeds the active rule threshold; capture `assessmentId` and `caseId`.
7. **Risk cases:** list cases, retrieve one, update it, assign it to the verified staff member, and add a note.
8. **Operations:** inspect notification and risk decision outbox snapshots.

Some requests require existing data. If no notification or delivery exists, the corresponding detail/state-change request cannot be exercised until the service has generated one. Risk-case assignment requires a real active staff UUID; do not use an arbitrary UUID.

### Idempotency checks

The collection adds a new `Idempotency-Key` automatically to each POST, PUT and PATCH request when you have not supplied one yourself. If you add an explicit key to a request header, the collection script preserves it so you can test replay and fingerprint conflicts.

To verify replay behavior manually:

1. Choose one write request and copy its `Idempotency-Key` value from the Postman request headers after the first send.
2. Send the exact same request again with the exact same key and body. The response should replay the original status and body; the underlying operation should not execute a second time.
3. Keep the same key but change a request-body field. The service should reject the request with an idempotency conflict.
4. Start two identical requests at nearly the same time with the same key. Only one should acquire the Redis reservation; the other should receive an in-progress response.

Do not use the same key for unrelated operations.

## 4. WebSocket/STOMP verification

The previously supplied Node test remains under `websocket-stomp-test/`. It should be run with a fresh access token in PowerShell:

```powershell
$env:ACCESS_TOKEN = "YOUR_FRESH_ACCESS_TOKEN"
node .\stomp-test.mjs
```

A successful run should show `STOMP CONNECTED` and `Notification subscriptions established`. The initial unread count request is an additional REST check; it is not the STOMP subscription itself.

## 5. Build and verification notes

The source archive did not include the Maven Wrapper configuration, so `.mvn/wrapper/maven-wrapper.properties` has been added and points to Maven 3.9.11. Maven is not installed in the execution environment used to prepare this update, and the wrapper distribution could not be downloaded here. Therefore a Maven compile/package could not be run. Java source delimiter checks and source-level consistency checks were performed, but they do not replace a real Maven build.

On the Windows development machine, run:

```powershell
.\mvnw.cmd clean compile
```

The updated archive includes the wrapper configuration. If you prefer your installed Maven, use:

```powershell
mvn clean compile
```

After compilation, start Redis, PostgreSQL, RabbitMQ, Config Server, Eureka, Identity Service, API Gateway and Risk Notification Service. Then import the Postman collection and run the controller folders. Do not run production database migrations against a database whose existing Flyway history has not been backed up.

