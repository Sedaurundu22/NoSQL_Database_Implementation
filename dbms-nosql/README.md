# NoSQL Lab (Redis, Hazelcast, MongoDB)

Small SparkJava service that exposes the same student record through three NoSQL backends.

## Requirements
- Java 19+, Maven 3.9+
- Running Redis, Hazelcast (3.x) cluster, and MongoDB

## Configuration
Environment variables (all optional):
- `HTTP_PORT` (default `8080`)
- `REDIS_HOST`, `REDIS_PORT`, `REDIS_PASSWORD`
- `HAZELCAST_MEMBERS` (comma separated, default `localhost:5701`)
- `HAZELCAST_CLUSTER_NAME` (default `dev`)
- `MONGODB_URI` (default `mongodb://localhost:27017`)
- `MONGODB_DATABASE` (default `nosqllab`)
- `MONGODB_COLLECTION` (default `ogrenciler`)
- `STUDENT_SEED_SIZE` (default `10000`)

## Run
```bash
mvn clean package
java -jar target/nosql-spark-lab-1.0-SNAPSHOT.jar
```

## Endpoints
- `GET /nosql-lab-rd/student_no/:id`
- `GET /nosql-lab-hz/student_no/:id`
- `GET /nosql-lab-mon/student_no/:id`
- `GET /health`

Responses are JSON. Missing students return 404 with `{"error": "student not found"}`.

## Data seeding
- On startup each store checks if it is empty; if empty, it seeds `STUDENT_SEED_SIZE` records with IDs `2025xxxxxx`.
- Redis seeding uses pipelining and a marker key `students:seeded`.
- Mongo creates a unique index on `studentNo`.
- Hazelcast seeds only when the map is empty.

## Basic load test (siege)
```bash
siege -H "Accept: application/json" -c10 -r100 "http://localhost:8080/nosql-lab-rd/student_no/2025000001" > ~/redis-siege.results
siege -H "Accept: application/json" -c10 -r100 "http://localhost:8080/nosql-lab-hz/student_no/2025000001" > ~/hz-siege.results
siege -H "Accept: application/json" -c10 -r100 "http://localhost:8080/nosql-lab-mon/student_no/2025000001" > ~/mongodb-siege.results
```

## Notes
- JSON schema is consistent across stores: `studentNo`, `name`, `department`.
- 404 and server errors return JSON bodies; `Content-Type` is always `application/json`.
