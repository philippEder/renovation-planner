# Tasks

## 1. Project scaffold

- [x] 1.1 Create a monorepo with `frontend/` (Angular) and `backend/` (Spring Boot) skeletons and verify both build successfully.
- [x] 1.2 Add a `docker-compose.yml` for PostgreSQL and verify the database starts and accepts connections.
- [x] 1.3 Configure Spring Boot with Flyway and a `/api/health` endpoint, and verify the endpoint returns UP.
- [x] 1.4 Configure the Angular app shell with routing and an API client that calls `/api/health`, and verify the app loads and shows a healthy status.

## 2. Floor plan

- [ ] 2.1 Add the `Floor` and `Room` entities (position x/y and width/depth in millimetres) and a Flyway migration, and verify the migration applies and the schema matches.
- [ ] 2.2 Add the `RoomObject` and `Connection` entities and a migration (object belongs to a room; connection references two rooms on the same floor with a type), and verify the migration applies and cascade delete works.
- [ ] 2.3 Implement the floor REST API (create, rename, reorder, delete) and verify tests cover ordering and deletion.
- [ ] 2.4 Implement the room REST API (create, list, update, delete) with geometry validation, grid snapping, and derived gross area; verify backend tests cover valid/invalid inputs and snapping.
- [ ] 2.5 Implement the room-object and connection REST APIs (create, update, delete; reject self and cross-floor connections) and derive usable area; verify tests cover usable-area calculation and rejection cases.
- [ ] 2.6 Implement per-floor and project gross/usable area totals and axis-aligned overlap detection; verify backend tests cover totals and overlap warnings.
- [ ] 2.7 Build the Angular SVG floor canvas that renders rooms, objects, and connections for the selected floor; verify component tests render a room and a connection.
- [ ] 2.8 Add drag/resize with grid snapping and numeric geometry fields to the floor editor; verify component tests cover snapping and numeric override.
- [ ] 2.9 Add the floor switcher plus object-editing and connection-creation UI; verify component tests cover adding an object and a connection.
- [ ] 2.10 Document the floor-plan API in `docs/` and verify the documented example request works against a running backend.

## 3. Task tracking

- [ ] 3.1 Add the `Task` entity and migration with the OPEN/DOING/DONE status enum and verify the migration applies with the constraint.
- [ ] 3.2 Implement the task REST API (create, change status, list, filter by status) and verify tests cover each status transition.
- [ ] 3.3 Implement next-task selection (first open task) and progress (done out of total) in the backend and verify with unit tests.
- [ ] 3.4 Build the Angular task list with status changes, status filtering, next-task highlighting, and progress, and verify component tests cover filtering and progress.

## 4. Cost estimation

- [ ] 4.1 Add `UnitPrice` and `Variant` entities and a migration (variant belongs to a task; active flag; quantity mode; price in cents), and verify the migration applies and the service enforces exactly one active variant per task.
- [ ] 4.2 Implement unit price create/list/update and verify tests cover editing and reuse.
- [ ] 4.3 Implement variant create/update/activate and task cost calculation (quantity x unit price, optional usable-area linking) using `BigDecimal`, and verify unit tests cover calculation and rounding.
- [ ] 4.4 Implement the project total including a user-set reserve percentage and verify tests cover the sum-plus-reserve case.
- [ ] 4.5 Build the Angular variant comparison UI (add variants, show price per variant, activate one) plus totals and reserve, and verify component tests cover activation changing the total.

## 5. Renovation guide

- [ ] 5.1 Seed the ten standard phases with order and guidance text via a migration and verify the seeded data and ordering.
- [ ] 5.2 Implement the guide API to list phases with guidance and to generate tasks from a phase (open status, phase reference), and verify tests.
- [ ] 5.3 Implement current-phase selection (earliest phase with an open task) and the out-of-order warning, and verify with unit tests.
- [ ] 5.4 Build the Angular guide screen (ordered phases, guidance, generate tasks, current phase, warning) and verify component tests cover generation and the warning.

## 6. Integration

- [ ] 6.1 Wire usable-area-linked task quantities so changing a room dimension or its objects updates the task cost; verify with an integration test.
- [ ] 6.2 Verify the end-to-end scenario (room -> task -> variants -> activate variant -> total with reserve) with an integration test.
- [ ] 6.3 Verify that guide-generated tasks appear in the task list and that completing them advances the current phase, with an integration test.
- [ ] 6.4 Write a top-level `README.md` with run instructions and verify a fresh checkout runs using the documented commands.

## Workflow follow-up

- Archive the change after review requirements are satisfied.
