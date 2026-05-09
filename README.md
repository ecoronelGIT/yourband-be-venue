# yourband-be-venue

Microservicio de lugares (venues) para la plataforma **YourBand** — red social para músicos.

## ¿Qué hace?

- CRUD de venues (bares, teatros, estadios, estudios de grabación, etc.)
- Búsqueda por proximidad geográfica usando la fórmula de Haversine
- Sistema de reseñas con calificación (1-5 estrellas)
- Calificación promedio calculada automáticamente (una reseña por usuario por venue)

## Arquitectura general

```mermaid
graph TD
    FE[yourband-fe<br/>Angular] -->|HTTP| GW[yourband-be-api<br/>Spring Cloud Gateway]
    GW -->|/venue/**| VENUE[yourband-be-venue<br/>:8086]
    VENUE --> DB[(PostgreSQL<br/>:5438)]
```

## Búsqueda por proximidad

La búsqueda usa la **fórmula de Haversine** directamente en SQL para calcular la distancia entre dos puntos geográficos y ordenar los resultados por cercanía.

```mermaid
graph LR
    FE -->|lat, lon, radiusKm| VENUE
    VENUE -->|Haversine SQL| DB
    DB -->|venues ordenados por distancia| VENUE
    VENUE -->|VenueResponse + distancia| FE
```

## Tecnologías

| Tecnología | Uso |
|---|---|
| Java 21 | Lenguaje |
| Spring Boot 3.3.5 | Framework principal |
| Spring MVC | API REST |
| Spring Data JPA | Persistencia |
| PostgreSQL 16 | Base de datos (puerto 5438) |
| Haversine (SQL nativo) | Cálculo de distancia geográfica |
| Lombok | Reducción de boilerplate |
| Maven | Build tool |

## Endpoints principales

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | `/v1/venues` | Crear venue |
| `GET` | `/v1/venues/{id}` | Obtener venue por ID |
| `PUT` | `/v1/venues/{id}` | Editar venue |
| `DELETE` | `/v1/venues/{id}` | Eliminar venue |
| `GET` | `/v1/venues/nearby?lat=&lon=&radius=` | Buscar venues cercanos |
| `POST` | `/v1/venues/{id}/reviews` | Agregar o actualizar reseña |
| `GET` | `/v1/venues/{id}/reviews` | Listar reseñas |

> Todos los endpoints requieren el header `X-User-Id` (inyectado por el gateway).

## Modelo de datos

```mermaid
erDiagram
    venues {
        uuid id PK
        string name
        string type
        string address
        string city
        double latitude
        double longitude
        text description
        double average_rating
        uuid owner_id
        timestamp created_at
    }
    venue_reviews {
        uuid id PK
        uuid venue_id FK
        uuid user_id
        int rating
        text comment
        timestamp created_at
        timestamp updated_at
    }
    venues ||--o{ venue_reviews : tiene
```

## Lógica de reseñas

Cada usuario puede dejar **una sola reseña por venue**. Si ya existe, se actualiza (upsert). El `average_rating` del venue se recalcula automáticamente con cada reseña.

## Configuración

```properties
server.port=8086
server.servlet.context-path=/venue
spring.datasource.url=jdbc:postgresql://localhost:5438/yourband_venue_db
```

## Cómo correr

```bash
mvn spring-boot:run
```

Requiere PostgreSQL corriendo en el puerto `5438`. Podés levantarlo con:

```bash
docker-compose up postgres-venue -d
```
