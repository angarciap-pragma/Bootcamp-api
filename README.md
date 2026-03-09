# bootcamp-api

Microservicio para gestionar bootcamps.

## HU4 - Registrar bootcamp

Endpoint:

- `POST /api/v1/bootcamps`

Payload ejemplo:

```json
{
  "name": "Bootcamp Backend Abril",
  "description": "Programa intensivo backend",
  "launchDate": "2026-04-01",
  "durationWeeks": 12,
  "capabilityIds": [1, 2]
}
```

Reglas implementadas:

1. Minimo 1 capacidad.
2. Maximo 4 capacidades.
3. No se permiten capacidades repetidas.
4. `durationWeeks` debe ser mayor que 0.

## HU5 - Listar bootcamps

Endpoint:

- `GET /api/v1/bootcamps`

Query params:

1. `page` (default `0`)
2. `size` (default `10`)
3. `sortBy`: `name` o `capabilityCount`
4. `direction`: `asc` o `desc`

Ejemplo curl:

```bash
curl --location "http://localhost:8082/api/v1/bootcamps?page=0&size=5&sortBy=capabilityCount&direction=desc"
```

Notas de integracion:

1. HU5 consume `capability-api` por WebClient usando `capability.api.base-url`.
2. Por defecto `capability.api.base-url=http://localhost:8081`.

