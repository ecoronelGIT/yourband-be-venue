# yourband-be-venue

Venue management microservice for the **YourBand** platform — a social network for musicians.

## What does it do?

- Full CRUD for venues (bars, theaters, stadiums, recording studios, etc.)
- Proximity-based search using the **Haversine formula**
- Review system with star ratings (1–5)
- Average rating calculated automatically (one review per user per venue)

## Architecture

```mermaid
graph TD
    FE[yourband-fe<br/>Angular] -->|HTTP| GW[yourband-be-api<br/>Spring Cloud Gateway]
    GW -->|/venue/**| VENUE[yourband-be-venue<br/>:8086]
    VENUE --> DB[(PostgreSQL<br/>:5438)]
```

## Proximity Search

The search uses the **Haversine formula** directly in SQL to calculate the distance between two geographic points and sort results by proximity.

```mermaid
graph LR
    FE -->|lat, lon, radiusKm| VENUE
    VENUE -->|Haversine native SQL| DB
    DB -->|venues sorted by distance| VENUE
    VENUE -->|VenueResponse + distance| FE
```

## Tech Stack

| Technology | Purpose |
|---|---|
| Java 21 | Language |
| Spring Boot 3.3.5 | Main framework |
| Spring MVC | REST API |
| Spring Data JPA | Persistence |
| PostgreSQL 16 | Database (port 5438) |
| Haversine (native SQL) | Geographic distance calculation |
| Lombok | Boilerplate reduction |
| Maven | Build tool |

## Main Endpoints

| Method | Path | Description |
|---|---|---|
| `POST` | `/v1/venues` | Create a venue |
| `GET` | `/v1/venues/{id}` | Get venue by ID |
| `PUT` | `/v1/venues/{id}` | Update a venue |
| `DELETE` | `/v1/venues/{id}` | Delete a venue |
| `GET` | `/v1/venues/nearby?lat=&lon=&radius=` | Search nearby venues |
| `POST` | `/v1/venues/{id}/reviews` | Add or update a review |
| `GET` | `/v1/venues/{id}/reviews` | List reviews |

> All endpoints require the `X-User-Id` header (injected by the gateway).

## Data Model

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
    venues ||--o{ venue_reviews : has
```

## Review Logic

Each user can leave **only one review per venue**. If a review already exists, it is updated (upsert). The venue's `average_rating` is recalculated automatically with every review.

## Configuration

```properties
server.port=8086
server.servlet.context-path=/venue
spring.datasource.url=jdbc:postgresql://localhost:5438/yourband_venue_db
```

## Running locally

```bash
mvn spring-boot:run
```

Requires PostgreSQL running on port `5438`. Start it with:

```bash
docker-compose up postgres-venue -d
```
