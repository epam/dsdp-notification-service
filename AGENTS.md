# ddm-notification-service — Agent Guide

## Build Commands

```bash
# Package (skip tests)
mvn package -DskipTests

# Unit tests only
mvn test

# Unit + integration tests
mvn verify -P test

# Full verify (unit + integration)
mvn verify
```

Integration tests boot the app via `spring-boot-maven-plugin` using the `test` Spring profile before failsafe runs.

OpenAPI spec is generated automatically to `openapi/swagger.yml` during the integration-test phase.

---

## Architecture

**Stack:** Spring Boot 4.1.x · Spring Cloud 2025.1.x · Java 21 · Maven (multi-module)

**Entry point:** `com.epam.digital.data.platform.notification.DdmNotificationServiceApplication`

### Modules

| Module | Role |
|---|---|
| `ddm-notification-service` | Main app: Kafka listener, facade, REST, config |
| `ddm-notification-service-api` | Shared DTOs/entities (no Spring config) |
| `ddm-notification-service-core` | Template resolution (FreeMarker), base services, JPA repositories |
| `ddm-notification-service-email` | Email channel: SMTP/OAuth2, audit |
| `ddm-notification-service-inbox` | In-app inbox: Kafka listener/producer, REST storage |
| `ddm-notification-service-spi-ext-api` | SPI interfaces for adding new channels |
| `ddm-notification-service-client` | Feign client (external use) |

### Key Classes

- `UserNotificationListener` — `@KafkaListener` on topic `user-notifications`
- `UserNotificationFacade` — dispatches notifications to channels via `Map<Channel, NotificationProducer>`
- `InboxNotificationController` — REST API at `/api/notifications/inbox`, enabled via `@ConditionalOnProperty`
- `FreemarkerTemplateResolver` — renders FreeMarker templates
- `NotificationProducer` — SPI interface; implement to add a channel

### Infrastructure

- **Config:** Spring Cloud Kubernetes reads ConfigMaps/Secrets from `/app/config/main/`, `/app/secrets` (disabled on `test`/`local` profiles)
- **Caching:** Caffeine, `expireAfterAccess=2h`
- **Tracing:** OpenTelemetry (`spring-boot-starter-opentelemetry`), W3C + B3 propagation
- **Audit:** Custom `ddm-starter-audit` via Kafka
- **Security:** Keycloak (`ddm-idm-client`), Nimbus JOSE+JWT, BouncyCastle
- **DB:** PostgreSQL (runtime), H2 (tests)

---

## Code Style

- **Base package:** `com.epam.digital.data.platform.notification[.module-segment]`
- **Lombok everywhere:** `@Slf4j`, `@RequiredArgsConstructor`, `@Builder`, `@Setter` on services/facades
- **Constructor injection only** — no `@Autowired` on fields; Lombok `@RequiredArgsConstructor` handles it
- **Channel enablement** via `@ConditionalOnProperty`
- **OpenAPI annotations on controllers:** `@Tag`, `@Operation`, `@ApiResponse`, `@Parameter`
- **Apache 2.0 license header** required on all source files

---

## Testing Conventions

### Frameworks

JUnit 5 (Jupiter) · Mockito · Spring Boot Test · WireMock · GreenMail · Awaitility · H2

### Layout

| Type | Location | Suffix | Runner |
|---|---|---|---|
| Unit | `src/test/java` | `*Test.java` | maven-surefire-plugin |
| Integration | `src/it/java` | `*IT.java` | maven-failsafe-plugin |

### Patterns

- Unit tests: `@ExtendWith(MockitoExtension.class)`, `@Mock` fields, setup in `@BeforeEach`
- Integration tests: extend `BaseIT` annotated with `@SpringBootTest`, `@ActiveProfiles("test")`, `@ContextConfiguration(initializers = {WireMockContextInitializer.class})`
- Kafka ITs: extend `BaseKafkaIT`
- SMTP in ITs: `GreenMailExtension` registered via `@RegisterExtension`
- **Test naming convention:** `shouldDoSomethingWhenCondition` (e.g., `shouldNotNotifyInactiveChannel`)

---

## Deployment

### Docker

```dockerfile
# Base image
amazoncorretto:21-al2023

# Runs as non-root user: ddm-notification-service (UID/GID 1001)
# Entry point
java $JAVA_OPTS -jar /app.jar
```

Fat JAR uses Spring Boot `PropertiesLauncher` (`ZIP` layout) to support add-on JARs via `-Dloader.path`.

### Helm Chart (`deploy-templates/`)

Key templates:

| Template | Purpose |
|---|---|
| `deployment.yaml` | K8s Deployment; 3 init containers (dbchecker, kafkachecker, auditchecker); Istio sidecar |
| `service.yaml` | ClusterIP on port 8080 |
| `configmap.yaml` | Mounted at `/app/config/main` |
| `servicemonitor.yaml` | Prometheus scrape at `/actuator/prometheus` every 15s |
| `horizontalpodautoscaler.yaml` | HPA, disabled by default, max 3 replicas |
| `authorizationpolicy.yaml` | Istio mTLS/JWT auth |
| `external-secrets/smtp-credentials.yaml` | ESO + Vault for SMTP credentials |

**Health probes:**
- Liveness: `/actuator/health/liveness` (180s initial delay)
- Readiness: `/actuator/health/readiness` (50s initial delay); checks `user-settings-service` and `keycloak`

### Key Helm Values

- PostgreSQL connection from K8s secret
- Kafka bootstrap with SSL/PEM certs
- Keycloak realm config
- SMTP: basic auth or OAuth2
- OpenTelemetry exporter endpoint
