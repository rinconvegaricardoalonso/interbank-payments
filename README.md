# Banking – Pagos Interbancarios

API de pagos interbancarios diseñada bajo **arquitectura hexagonal**, orientada a alta disponibilidad, resiliencia y correcta orquestación entre un **Procesador Central de Pagos** y **Nodos Bancarios externos**.

---

## 🎯 Objetivo

Exponer un microservicio capaz de:
- Validar headers obligatorios (trazabilidad e idempotencia)
- Orquestar pagos interbancarios
- Consumir servicios externos de bancos
- Manejar errores de validación y fallos externos de forma controlada
- Garantizar integridad de datos y observabilidad

---

## 🧱 Arquitectura

El proyecto sigue **Arquitectura Hexagonal (Ports & Adapters)**:

```
application
 ├── service        → Casos de uso
 ├── context        → Contexto de request (headers)
 └── port
     ├── in         → Use cases
     └── out        → Repositorios / clientes externos

domain
 └── model          → Entidades y modelos de negocio

infrastructure
 ├── controller     → REST API
 ├── filter         → Validación de headers
 ├── client         → WebClient bancos externos
 ├── persistence    → JPA / Repositorios
 ├── exception      → Excepciones técnicas
 └── security       → GlobalExceptionHandler
```

---

## 🔐 Headers obligatorios

Todos los endpoints requieren:

| Header | Descripción |
|------|------------|
| `X-Request-Id` | Identificador único de la petición |
| `X-Timestamp` | Fecha UTC ISO-8601 |
| `X-Channel` | API / BATCH / MOBILE |
| `Idempotency-Key` | Control de duplicidad |

Estos headers se validan en `RequestFilter` y se propagan vía `RequestContextHolder`.

---

## ⚠️ Manejo de errores

### Errores de validación (400)

```json
{
  "requestId": "uuid",
  "status": "REJECTED",
  "errorCode": "VALIDATION_ERROR",
  "errors": [
    { "field": "X-Request-Id", "message": "Header not found" }
  ]
}
```

### Error externo banco (500)

```json
{
  "requestId": "uuid",
  "code": "BANK_TIMEOUT",
  "message": "External bank unavailable"
}
```

---

## 🌐 Consumo de bancos externos

- Implementado con **WebClient**
- Reintentos configurables
- Manejo explícito de `onStatus`
- Adaptadores desacoplados (`BankClientPort`)

---

## 🐳 Docker

### Build

```bash
docker build -t banking .
```

### Run

```bash
docker run -p 8080:8080 banking
```

Dockerfile optimizado con **multi-stage build**.

---

## ☸️ Kubernetes

Manifiestos ubicados en:

```
k8s/
 ├── deployment.yaml
 └── service.yaml
```

Incluyen:
- Requests / Limits
- Exposición vía Service

Despliegue:

```bash
kubectl apply -f k8s/
```

---

## 🧪 Pruebas

- Solo **pruebas unitarias**
- Mockito + JUnit 5
- Sin dependencias de infraestructura

Clases cubiertas:
- Services
- Adapters
- Validaciones
- Manejo de excepciones

---

## 🧠 Decisiones clave

- Arquitectura hexagonal para desacoplar infraestructura
- Validación temprana vía filtros
- Contexto de request thread-safe
- WebClient con control explícito de errores

---

## 📊 Diagramas de la solución

### Diagrama de flujo

flowchart TD
A[Cliente] --> B[API REST]
B --> C[RequestFilter]

    C -->|Headers inválidos| D[ErrorValidationException]
    D --> E[400 VALIDATION_ERROR]

    C -->|Headers válidos| F[RequestContextHolder.set]
    F --> G[Service - Caso de Uso]

    G --> H[Cliente Banco Externo]

    H -->|Respuesta OK| I[Persistencia]
    I --> J[Respuesta EXITOSA]

    H -->|Error externo| K[BankExternalException]
    K --> L[500 ERROR EXTERNO]

### Diagrama de secuencia

sequenceDiagram
participant C as Cliente
participant API as Controller
participant F as RequestFilter
participant S as Service
participant B as Banco Externo

    C->>API: HTTP POST /payments
    API->>F: Intercept request

    F->>F: Validar headers
    alt Headers inválidos
        F-->>API: ErrorValidationException
        API-->>C: 400 VALIDATION_ERROR
    else Headers válidos
        F->>F: RequestContextHolder.set()
        F->>S: Delegar ejecución
        S->>B: Enviar pago
        alt Banco responde OK
            B-->>S: Respuesta exitosa
            S-->>API: Resultado
            API-->>C: 200 OK
        else Error banco
            B-->>S: Error
            S-->>API: BankExternalException
            API-->>C: 500 ERROR EXTERNO
        end
        F->>F: RequestContextHolder.clear()
    end

### Modelo Entidad Relación (MER)

erDiagram
PAYMENT {
string id
string requestId
string channel
string idempotencyKey
datetime timestamp
decimal amount
string status
}

    BANK_TRANSACTION {
        string id
        string paymentId
        string bankCode
        string externalReference
        string status
        datetime processedAt
    }

    ERROR_LOG {
        string id
        string requestId
        string errorCode
        string message
        datetime createdAt
    }

    PAYMENT ||--o{ BANK_TRANSACTION : generates
    PAYMENT ||--o{ ERROR_LOG : logs

## 🧠 Preguntas de Diseño

1. Si el banco externo tarda 15 segundos en responder, ¿cómo evitas que el servicio degrade su rendimiento para otros bancos?

Para evitar que la latencia de un banco externo impacte negativamente el rendimiento general del servicio, se aplican las siguientes estrategias:

- Timeouts explícitos y agresivos: Cada integración con bancos externos define un timeout máximo (por ejemplo, 3–5 segundos). Esto evita que hilos de ejecución queden bloqueados indefinidamente.

- Circuit Breaker (Resilience4j): Se implementa un circuit breaker por banco externo.
Si un banco presenta tiempos de respuesta elevados o errores recurrentes, el circuito se abre y las solicitudes posteriores fallan rápidamente (fail fast), sin consumir recursos innecesarios.

- Thread pools aislados (Bulkhead pattern): Cada banco externo se atiende con un pool de hilos independiente.
De esta forma, un banco lento no bloquea la capacidad de atención para otros bancos.

- Procesamiento asíncrono cuando aplique: Para operaciones no críticas en tiempo real, se puede desacoplar la llamada mediante mensajería (Kafka / RabbitMQ), evitando dependencias sincrónicas.

- Monitoreo y métricas por banco: Se recolectan métricas de latencia, error rate y disponibilidad por banco para detectar degradaciones tempranas y tomar acciones correctivas.

Con estas medidas, el sistema mantiene su estabilidad y throughput incluso cuando uno o más bancos externos presentan problemas de desempeño.

2. ¿Cómo garantizamos la integridad de la transacción si el servicio se cae justo después de que el banco destino confirmó el pago, pero antes de guardar en la DB local?

La integridad transaccional se garantiza mediante una combinación de idempotencia, persistencia de estado y diseño orientado a eventos, evitando dependencias en transacciones distribuidas.

- Idempotency Key obligatoria: Cada solicitud de pago incluye un Idempotency-Key.
Esto permite reintentar la operación sin riesgo de duplicar pagos, incluso si el servicio se reinicia.

- Persistencia previa del estado (pre-commit): Antes de invocar al banco destino, se guarda un registro local con estado PENDING.
Esto asegura que la intención de pago queda registrada incluso si ocurre una caída posterior.

- Confirmación y actualización de estado: Cuando el banco externo confirma el pago, el estado se actualiza a CONFIRMED.
Si el servicio se cae antes de esta actualización, el pago puede ser reconciliado posteriormente.

- Proceso de reconciliación automática: Un job de recuperación consulta periódicamente pagos en estado PENDING y valida su estado real contra el banco externo.
Si el banco confirma el pago, se actualiza el estado local sin reprocesar la transacción.

- Eventual Consistency (Saga pattern): El sistema acepta consistencia eventual, priorizando confiabilidad y tolerancia a fallos sobre transacciones distribuidas (2PC), que no escalan bien en entornos de microservicios.

Este enfoque garantiza que no se pierdan pagos ni se dupliquen, incluso ante fallos inesperados del servicio.

## ✍️ Autor

Proyecto Banking – Pagos Interbancarios
