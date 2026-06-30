# 🦊 ApexClient

API Client de escritorio de próxima generación — ligero como Insomnia, potente como Postman.

Construido con **Java 21 + Spring Boot 3.3 + Thymeleaf + HTMX**.

## Características

- **Interfaz minimalista** — Sidebar de colecciones | Request Builder | Response Viewer
- **Multi-protocolo** — REST, GraphQL, WebSocket, gRPC, SOAP
- **Variables de entorno** — `{{base_url}}` con entornos local/staging/prod (colores)
- **Tests automatizados** — Scripts JS con snippets visuales (click & listo)
- **Generación de código** — Export a cURL, Java, Python, JavaScript, Go
- **Debug Console** — Timing waterfall (DNS/TCP/TLS/TTFB/Content) + TLS info
- **Autenticación inteligente** — OAuth2 (auto-refresh), Bearer, Basic, API Key
- **Offline-first** — PostgreSQL local, export/import YAML
- **Dark theme** — Colores pastel, sin fatiga visual

## Requisitos

- Java 21+
- Maven 3.8+
- PostgreSQL 16+ (perfil default) o H2 (perfil test)

## Inicio rápido

```bash
# Clonar y compilar
cd apexclient
mvn clean compile

# Perfil default — PostgreSQL (puerto 5400)
mvn spring-boot:run

# Perfil test — H2 embebido (puerto 5401)
mvn spring-boot:run -Dspring-boot.run.profiles=test
```

Abre **http://localhost:5400** (o **:5401** para test).

## Perfiles

| | `default` | `test` |
|---|---|---|
| **BD** | PostgreSQL `postgresql.local:5432/apexclient_db` | H2 `file:./data/apexclient_test` |
| **Puerto** | 5400 | 5401 |
| **DDL** | Flyway migrations | `create-drop` (Hibernate) |
| **Consola BD** | — | `/h2-console` |

### Variables de entorno

Las credenciales de la base de datos se configuran por variables de entorno. Si no se definen, se usan los valores por defecto para desarrollo local.

| Variable | Default | Descripción |
|----------|---------|-------------|
| `APEX_DB_URL` | `jdbc:postgresql://postgresql.local:5432/apexclient_db` | JDBC URL |
| `APEX_DB_USER` | `postgres` | Usuario |
| `APEX_DB_PASSWORD` | `1234` | Password |

```bash
# Desarrollo local — usa defaults
mvn spring-boot:run

# Producción — credenciales reales por entorno
APEX_DB_URL=jdbc:postgresql://prod-db:5432/apexclient \
APEX_DB_USER=apex_admin \
APEX_DB_PASSWORD=secret123 \
mvn spring-boot:run

# O exportarlas en ~/.bashrc / ~/.zshrc
export APEX_DB_URL=jdbc:postgresql://postgresql.local:5432/apexclient_db
export APEX_DB_USER=postgres
export APEX_DB_PASSWORD=1234
```

## Estructura del proyecto

```
src/main/java/com/apexclient/
├── config/              # Spring Boot + OkHttp + Jackson config
├── workspace/           # Workspace entity, service, controller
├── collection/          # Collection tree, CRUD
├── request/             # SavedRequest, send/execute engine
├── environment/         # Environment variables, activation
├── auth/                # Auth profiles (OAuth2, Bearer, Basic, API Key)
├── test/                # Test scripts + GraalJS engine
├── history/             # Request/response history
├── protocol/            # Protocol handlers (REST, GraphQL, WS, gRPC, SOAP)
│   └── rest/            # OkHttp client, timing interceptor
├── codegen/             # Code generation (cURL, Java, Python, JS, Go)
├── variable/            # {{variable}} resolver
├── storage/             # File export/import, cloud sync
└── proxy/               # Proxy configuration

src/main/resources/
├── db/migration/        # Flyway SQL migrations
├── static/
│   ├── css/             # Dark/light themes + componentes
│   └── js/              # Módulos vanilla JS + HTMX
└── templates/           # Thymeleaf fragments
```

## API interna

Todos los endpoints bajo `/api/v1`:

| Verbo | Ruta | Descripción |
|-------|------|-------------|
| `GET` | `/workspaces` | Listar workspaces |
| `GET` | `/workspaces/{id}/collections` | Árbol de colecciones (HTML fragment) |
| `POST` | `/workspaces/{id}/collections` | Crear colección |
| `GET` | `/collections/{id}/requests` | Requests en una colección |
| `POST` | `/collections/{id}/requests` | Crear request |
| `POST` | `/requests/{id}/send` | Enviar request guardado |
| `POST` | `/requests/send-adhoc` | Enviar request sin guardar |
| `GET` | `/environments/active` | Entorno activo + variables |
| `POST` | `/environments/{id}/activate` | Activar entorno |
| `POST` | `/codegen/generate` | Generar código |
| `POST` | `/graphql/introspect` | Introspectar schema GraphQL |

## Atajos de teclado

| Tecla | Acción |
|-------|--------|
| `Ctrl+Enter` | Enviar request |
| `Ctrl+S` | Guardar request |
| `Ctrl+G` | Generar código |
| `Ctrl+E` | Gestor de entornos |
| `Ctrl+/` | Foco en barra URL |
| `Ctrl+N` | Nuevo request |
| `Ctrl+Shift+F` | Buscar en colecciones |
| `Ctrl+Shift+T` | Toggle tema claro/oscuro |
| `Ctrl+\`` | Toggle debug console |
| `Escape` | Cerrar modal |

## Flyway

Las migraciones se aplican automáticamente al iniciar:

```sql
-- Crear nueva migración
src/main/resources/db/migration/V3__descripcion.sql
```

## Empaquetado

```bash
mvn clean package
java -jar target/apexclient-1.0.0-SNAPSHOT.jar
```
