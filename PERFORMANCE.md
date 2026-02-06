# PERFORMANCE – Pruebas de Carga

Este documento describe cómo se realizaría una **prueba de carga** para asegurar que el microservicio de **Pagos Interbancarios** soporta **30 TPS (Transactions Per Second)** de forma estable, manteniendo tiempos de respuesta aceptables y sin degradación del sistema.

---

## 🎯 Objetivo de la prueba

Validar que el componente:

- Soporta **30 TPS sostenidos**
- Mantiene **latencia estable** (p95 dentro de lo esperado)
- No presenta errores funcionales (HTTP 4xx / 5xx)
- Opera dentro de los **límites de CPU y memoria** configurados

---

## 🧪 Tipo de prueba

Se ejecutarían principalmente:

- **Load Test**: carga constante de 30 TPS
- **Stress Test (opcional)**: incremento progresivo hasta identificar el punto de degradación

---

## 🛠️ Herramientas

### Apache JMeter (principal)

He utilizado **Apache JMeter** para pruebas de carga por las siguientes razones:

- Soporte nativo de HTTP/REST
- Control preciso de TPS
- Manejo de headers personalizados
- Generación de reportes de latencia y throughput
- Fácil integración en pipelines CI/CD

### Herramientas complementarias

- **Docker / Docker Compose**: levantar dependencias locales
- **kubectl / metrics-server** (si está en Kubernetes): métricas de CPU y memoria
- **Spring Actuator + Micrometer**: métricas internas

---

## ⚙️ Escenario de prueba (JMeter)

### Configuración principal

- **Thread Group**
    - Threads: 30
    - Ramp-up: 30 segundos
    - Loop Count: infinito (controlado por duración)

- **Throughput Shaping Timer** (o Constant Throughput Timer)
    - Target: **30 TPS**

- **HTTP Request**
    - Endpoint: `/payments/interbank`
    - Método: `POST`

---

## 🔐 Headers simulados

Cada request incluye:

```text
X-Request-Id: UUID dinámico
X-Timestamp: timestamp UTC ISO-8601
X-Channel: API
Idempotency-Key: UUID dinámico
```

Los valores dinámicos se generan usando funciones de JMeter (`__UUID`, `__time`).

---

## 📈 Métricas evaluadas

### Métricas funcionales

- % de errores (esperado: 0%)
- Códigos HTTP

### Métricas de rendimiento

- **Throughput (TPS)**
- **Response Time promedio**
- **p95 / p99**

### Métricas de infraestructura

- Uso de CPU
- Uso de memoria
- Garbage Collection

---

## ⏱️ Duración de la prueba

- Prueba de carga sostenida: **10 – 15 minutos**
- Warm-up previo: **2 – 3 minutos**

Esto permite identificar problemas de estabilidad, leaks de memoria o degradación progresiva.

---

## ✅ Criterios de aceptación

La prueba se considera exitosa si:

- Se mantienen **30 TPS sostenidos**
- Error rate < 1%
- p95 < 500 ms (valor de referencia)
- Sin consumo excesivo de CPU/memoria

---

## 🔮 Mejoras futuras

- Automatizar pruebas en CI/CD
- Integrar Gatling para pruebas basadas en código
- Pruebas de resiliencia (timeouts, fallos de bancos externos)

---

## ✍️ Nota final

Las pruebas de carga deben ejecutarse en un entorno lo más cercano posible a producción para obtener resultados representativos.
