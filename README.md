# Demo — Items API con Kafka

API REST construida con Spring Boot 3 que expone un endpoint para crear items, los persiste en memoria y publica un evento en Apache Kafka.

---

## Tecnologías

| Tecnología | Versión |
|---|---|
| Java | 21 |
| Spring Boot | 3.5.13 |
| Spring Kafka | (gestionado por Spring Boot) |
| Lombok | (gestionado por Spring Boot) |
| Validation (Jakarta) | (gestionado por Spring Boot) |
| Docker / Docker Compose | — |

---

## Arquitectura y patrones de diseño

### Arquitectura en capas (Layered Architecture)

El proyecto está organizado en capas con responsabilidades claramente separadas:

```
Controller  →  Service  →  Repository
                  ↓
             KafkaProducer
```

| Capa | Paquete | Responsabilidad |
|---|---|---|
| Controller | `controller` | Recibir y validar requests HTTP |
| Service | `service` | Lógica de negocio |
| Repository | `repository` | Persistencia en memoria |
| Config | `config` | Configuración de infraestructura (Kafka) |
| Exception | `exception` | Manejo centralizado de errores |

---

### Patrones aplicados

#### 1. DTO (Data Transfer Object)
`ItemRequestDTO` e `ItemResponseDTO` desacoplan la representación HTTP del modelo de dominio `Item`. Esto evita exponer la entidad interna y permite evolucionar el contrato de la API de forma independiente al modelo.

#### 2. Mapper (Static Utility)
`ItemMapper` centraliza la transformación entre `Item` (dominio) e `ItemResponseDTO` (capa de presentación). Mantiene la lógica de conversión en un único lugar.

#### 3. Repository Pattern
`ItemRepository` abstrae el mecanismo de almacenamiento. Usa un `ConcurrentHashMap` internamente, lo que permite sustituir la implementación (por ejemplo, por una base de datos) sin modificar el service.

`ConcurrentHashMap` fue elegido sobre `HashMap` porque Tomcat maneja requests en múltiples hilos simultáneos — esta estructura garantiza operaciones thread-safe sin bloquear todo el mapa.

#### 4. Dependency Injection (Constructor Injection)
Todas las dependencias se inyectan por constructor, no por campo (`@Autowired`). Esto hace las clases explícitamente testeables sin Spring context y facilita la detección de dependencias circulares en tiempo de compilación.

#### 5. Global Exception Handler (Cross-Cutting Concern)
`GlobalExceptionHandler` con `@RestControllerAdvice` centraliza el manejo de errores en un único lugar. El controller no necesita manejar excepciones — cualquier `MethodArgumentNotValidException` producida por `@Valid` es capturada y transformada en una respuesta `400` con detalle de los campos fallidos.

#### 6. Publisher/Subscriber via Kafka
El service actúa como **producer** y `KafkaConsumerConfig` como **consumer** del mismo topic `items-topic`. El desacoplamiento es total: el service no sabe quién consume el mensaje.

---

## Estructura del proyecto

```
src/
└── main/
    └── java/com/example/demo/
        ├── config/
        │   ├── KafkaProducerConfig.java
        │   └── KafkaConsumerConfig.java
        ├── controller/
        │   └── ItemController.java
        ├── dto/
        │   ├── ItemRequestDTO.java
        │   └── ItemResponseDTO.java
        ├── exception/
        │   └── GlobalExceptionHandler.java
        ├── mapper/
        │   └── ItemMapper.java
        ├── model/
        │   └── Item.java
        ├── repository/
        │   └── ItemRepository.java
        └── service/
            ├── ItemService.java
            └── impl/
                └── ItemServiceImpl.java
```

---

## Ejecución local

### Prerrequisitos

- Java 21
- Maven 3.8+
- Docker y Docker Compose

---

### 1. Levantar la infraestructura (Kafka)

```bash
docker compose up -d
```

Esto levanta tres contenedores:

| Contenedor | Puerto | Descripción |
|---|---|---|
| `zookeeper` | 2181 | Coordinación del cluster Kafka |
| `kafka` | 9092 | Broker Kafka (accesible desde la app) |
| `kafka-ui` | 8090 | UI para explorar topics y mensajes |

Para ver los logs:

```bash
docker compose logs -f kafka
```

Para detener y eliminar los contenedores:

```bash
docker compose down
```

---

### 2. Levantar la aplicación Spring Boot

```bash
./mvnw spring-boot:run
```

O desde un IDE ejecutando `DemoApplication.java`.

La app queda disponible en `http://localhost:8080`.

---

### 3. Probar el endpoint

**Crear un item:**

```bash
curl -X POST http://localhost:8080/items \
  -H "Content-Type: application/json" \
  -d '{"name": "Laptop"}'
```

**Respuesta exitosa (`200`):**

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "name": "Laptop",
  "createdAt": "2024-01-01T10:00:00"
}
```

**Validación fallida (`400`):**

```bash
curl -X POST http://localhost:8080/items \
  -H "Content-Type: application/json" \
  -d '{"name": ""}'
```

```json
{
  "errors": ["name: El campo 'name' no puede ser nulo ni estar en blanco"]
}
```

---

### 4. Verificar los mensajes en Kafka UI

Abrir `http://localhost:8090` → cluster **local** → topic **items-topic**.

Cada item creado genera un mensaje con el formato:

```
hello world: <itemId>
```

---

### 5. Ejecutar los tests

```bash
./mvnw test
```

| Clase de test | Qué prueba |
|---|---|
| `ItemControllerTest` | Respuesta 200, validación 400 con nombre vacío y nulo |
| `ItemServiceImplTest` | Construcción del response, envío del mensaje Kafka, guardado en repositorio |
| `KafkaProducerConfigTest` | Configuración correcta del producer factory y el template |
| `KafkaConsumerConfigTest` | Procesamiento del mensaje sin excepciones |
