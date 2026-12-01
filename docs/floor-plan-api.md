# Floor-plan API

The floor-plan API is served by the Spring Boot backend under `/api`. Geometry is sent in integer millimetres. Room and object requests snap geometry to the 50 mm grid by default; send `"snapToGrid": false` when saving an exact numeric value.

## Floors

Create a floor:

```bash
curl -X POST http://localhost:8080/api/floors \
  -H "Content-Type: application/json" \
  -d '{"name":"EG"}'
```

List floors with `GET /api/floors`, rename with `PUT /api/floors/{floorId}`, and delete with `DELETE /api/floors/{floorId}`. Reorder the complete floor list with `PUT /api/floors/reorder`:

```json
{ "floorIds": [2, 1] }
```

## Rooms, objects, and connections

Create a room with `POST /api/floors/{floorId}/rooms`:

```json
{
  "name": "Bad",
  "xMm": 0,
  "yMm": 0,
  "widthMm": 3000,
  "depthMm": 2400,
  "snapToGrid": false
}
```

Use `PUT` and `DELETE` on `/api/rooms/{roomId}` to edit or remove it. Add room objects through `POST /api/rooms/{roomId}/objects`; valid `type` values are `CHIMNEY`, `WALL`, `COLUMN`, `SHAFT`, and `STAIRS`. Create a same-floor connection with `POST /api/floors/{floorId}/connections`:

```json
{ "fromRoomId": 10, "toRoomId": 11, "type": "DOOR" }
```

Valid connection types are `DOOR`, `PASSAGE`, and `OPENING`. Self-connections and cross-floor connections are rejected with a structured `400` response.

`GET /api/floors/{floorId}/plan` returns the selected floor, rooms, room objects, connections, derived gross/usable areas, and overlap warnings. `GET /api/project/areas` returns gross and usable area totals for every floor and the project.

## Verification

Start PostgreSQL with `docker compose up -d`, then start the backend from `backend/` with `./mvnw spring-boot:run`. The first request above should return `201 Created` and a JSON floor object. Run `./mvnw test` to verify migrations and API behaviour.
