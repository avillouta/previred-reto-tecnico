# Reto Técnico – Fullstack (React + Spring Boot) con Resiliencia (Staging + RabbitMQ) y Tests

**Package base:** `com.previred.people`  
**Stack:** React 18 + Vite + TS | Spring Boot 3 (Java 21) | PostgreSQL 16 | RabbitMQ | H2 (staging) | Flyway | Testcontainers | Swagger | Logging JSON

---

## 0) Requisitos previos
- **Docker** y **Docker Compose v2**
- Puertos libres:
  - FE `5173`
  - API `8080`
  - Postgres `5432`
  - RabbitMQ AMQP `5672` y UI `15672`
- Opcional: `curl` para probar API

---

## 1) Levantar el proyecto
```bash
docker compose build --no-cache
docker compose up
```
URLs:
- **Frontend**: http://localhost:5173
- **API** (base): http://localhost:8080/api/v1/persons
- **Swagger UI**: http://localhost:8080/swagger-ui/index.html
- **RabbitMQ UI**: http://localhost:15672  (user/pass: `guest`/`guest`)

> `docker-compose.yml` incluye **healthcheck** para Postgres y `depends_on` para que **backend** arranque cuando DB esté lista.

---

## 2) Endpoints principales
### Crear persona
```http
POST /api/v1/persons
Content-Type: application/json

{
  "rut": "12345678-5",
  "nombre": "Ana",
  "apellido": "Pérez",
  "fechaNacimiento": "1990-06-01",
  "calle": "Av. Siempre Viva 123",
  "comuna": "Ñuñoa",
  "region": "RM"
}
```
**Respuestas posibles:**
- `201 Created` → persistido en Postgres; body incluye `status: "OK"`
- `202 Accepted` → **BD caída**: guardado en **staging** (H2) + evento en **cola RabbitMQ**; header **`X-Staged: true`**; body con `status: "STAGED"`
- `400` Validación | `409` RUT duplicado | `500` Error genérico

### Listar personas
```http
GET /api/v1/persons
```
Devuelve el listado (cuando BD está disponible).

---

## 3) ¿Cómo garantizamos persistencia si la BD está caída?
**Estrategia combinada (simple y robusta):**

1. **Staging (H2 en archivo)**  
   - Segundo `DataSource` (`staging.datasource`) que persiste en `./backend/data/staging`.  
   - Modelo `PersonStaging` y `StagingService`.  
   - **Job `StagingFlushJob`**: cada `staging.flush-ms` (10s por defecto) intenta mover batch de staging → Postgres.  
   - Idempotencia: existe **índice único de RUT** en la tabla real. Si ya existe, se evita duplicidad.

2. **Cola RabbitMQ (`person.create`)**  
   - Cuando la BD falla, además de staging, se **publica un evento** con el DTO.  
   - **Consumer** `PersonCreateConsumer` intenta guardar; si la BD sigue caída → **lanza excepción** y el broker **requeuea** el mensaje para reintentar.  
   - Si el RUT ya existe, se **ACKea** y no reintenta (**idempotente**).

3. **Contrato API**  
   - En caso de fallback, el **Controller** retorna `202 Accepted` con **`X-Staged: true`** y `status: "STAGED"` en el body.  
   - El **frontend** muestra un **toast** y una **badge “STAGED”** en la tabla cuando corresponda.

---

## 4) Playbook: Validar “caída de BD” de punta a punta

### A. Preparar
```bash
docker compose up -d
docker compose logs -f backend # (en otra terminal para ver logs)
```

### B. Simular caída de Postgres
```bash
docker compose stop db
```

### C. Crear persona durante la caída
```bash
curl -i -X POST http://localhost:8080/api/v1/persons   -H 'Content-Type: application/json'   -d '{"rut":"12345678-5","nombre":"Ana","apellido":"Pérez","fechaNacimiento":"1990-06-01","calle":"Av. Siempre Viva 123","comuna":"Ñuñoa","region":"RM"}'
```
**Esperado:**
- HTTP **`202 Accepted`**
- Header **`X-Staged: true`**
- Body JSON con `status: "STAGED"`
- En logs del **backend**:
  - _“BD primaria no disponible… Enviando a staging…”_
  - _“Persistido en staging RUT=…”_
  - _“Evento encolado en ‘person.create’ rut=…”_

**RabbitMQ UI:** http://localhost:15672  
- Verás la cola **`person.create`** con mensajes **Ready** (pendientes).

### D. Levantar la BD nuevamente
```bash
docker compose start db
```
**Esperado (en ~10s):**
- Logs del **job de flush**: _“Intentando flush…”_ y _“Flush OK RUT=…”_
- Logs del **consumer**: _“Insert OK desde cola. rut=…”_ o _“Mensaje duplicado… ACK…”_  
  *(No habrá duplicados funcionales: RUT es único)*

### E. Consultar listado
```bash
curl http://localhost:8080/api/v1/persons
```
Deberías ver la persona creada. En UI: **Refrescar** y verás la fila (sin badge si ya está en Postgres).

---

## 5) Logging profesional (JSON + MDC)
- Config **logback-spring.xml** con `logstash-logback-encoder` (JSON).  
- Filtro `RequestLoggingFilter` agrega `requestId`, `method`, `path`, `status`, `elapsedMs` al **MDC**.  
- Útil para centralizar en ELK/OpenSearch posteriormente.

Ejemplo de `curl` para ver `X-Request-Id` propagado:
```bash
curl -H "X-Request-Id: demo-123" http://localhost:8080/api/v1/persons
```

---

## 6) Tests locales (incluye Testcontainers)
```bash
cd backend
mvn -q -DskipTests=false test
```
- `PersonControllerIT`: crea y lista contra **PostgreSQL en Testcontainers**.  
- `RutValidatorTest`: pruebas unitarias del validador de RUT.

> Requiere Docker en ejecución.

---

## 7) Rebuild limpio
```bash
docker compose down -v
docker compose build --no-cache
docker compose up
```

---
